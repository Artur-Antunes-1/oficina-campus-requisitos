"""Verifica o catálogo em um projeto Compose de teste já em execução."""

import argparse
from concurrent.futures import ThreadPoolExecutor
import json
import os
from pathlib import Path
import subprocess
from threading import Barrier
from time import monotonic, sleep
from urllib.error import HTTPError
from urllib.request import Request, urlopen
from uuid import uuid4


ROOT = Path(__file__).resolve().parents[1]
PORTAL = "/api/portal/oficinas"
REGISTROS = "/api/registros/oficinas"


def request(base, path, method="GET", body=None, status=200):
    data = json.dumps(body).encode() if body is not None else None
    req = Request(base + path, data=data, method=method, headers={"Content-Type": "application/json"})
    try:
        response = urlopen(req, timeout=5)
    except HTTPError as error:
        response = error
    with response:
        result = json.load(response)
        if status is None:
            return response.status, result
        if response.status != status:
            raise AssertionError(f"{method} {path}: esperado {status}, obtido {response.status}: {result}")
        return result


def compose(project, *args, entrada=None):
    process = subprocess.run(
        ["docker", "compose", "-p", project, *args], cwd=ROOT, input=entrada,
        capture_output=True, encoding="utf-8", errors="replace", timeout=90,
    )
    if process.returncode:
        raise RuntimeError(process.stderr)
    return process.stdout.strip()


def postgres(project, sql):
    return compose(project, "exec", "-T", "postgres", "psql", "-X", "-v", "ON_ERROR_STOP=1",
                   "-U", "campus", "-d", "oficina", "-tA", entrada=sql)


def aguardar(condicao, descricao):
    limite = monotonic() + 60
    while monotonic() < limite:
        if condicao():
            return
        sleep(0.5)
    raise AssertionError(descricao)


def estado_fila(projeto):
    filas = compose(projeto, "exec", "-T", "rabbitmq", "rabbitmqctl", "-q", "list_queues",
                    "name", "messages_ready", "messages_unacknowledged", "consumers")
    for linha in filas.splitlines():
        campos = linha.split()
        if len(campos) == 4 and campos[0] == "catalogo.oficinas.v1":
            return tuple(map(int, campos[1:]))
    raise AssertionError(f"Fila do catálogo não encontrada: {filas}")


def disputar_edicao(base, registro, publicada):
    largada = Barrier(2)

    def editar(sufixo):
        dados = {**publicada["dados"], "titulo": f"{publicada['dados']['titulo']} ({sufixo})"}
        largada.wait(timeout=5)
        return request(base, registro, "PUT", {"dados": dados, "versao": publicada["versao"]}, status=None)

    with ThreadPoolExecutor(max_workers=2) as executor:
        respostas = list(executor.map(editar, ("edição A", "edição B")))

    codigos = sorted(codigo for codigo, _ in respostas)
    assert codigos == [200, 409], f"Respostas inesperadas da disputa: {respostas}"
    vencedora = next(ficha for codigo, ficha in respostas if codigo == 200)
    assert vencedora["versao"] == publicada["versao"] + 1
    assert request(base, registro) == vencedora
    print(f"Edições simultâneas da versão {publicada['versao']}: HTTP 200 e HTTP 409. "
          f"Versão {vencedora['versao']} salva.", flush=True)
    return vencedora


def testar(projeto, base, pausar_worker=False):
    dados = {
        "titulo": f"Oficina de teste {uuid4().hex[:8]}",
        "apresentacao": "Publicação de uma oficina de teste.",
        "modalidade": "Presencial",
        "duracao": 60,
        "categoria": "Ciência",
    }
    criada = request(base, REGISTROS, "POST", {"dados": dados}, status=201)
    oficina_id = criada["id"]
    registro = f"{REGISTROS}/{oficina_id}"

    def no_portal():
        return [oficina for oficina in request(base, PORTAL) if oficina["id"] == oficina_id]

    assert not no_portal(), "Uma oficina nova precisa de publicação."
    compose(projeto, "stop", "worker")
    try:
        publicada = request(base, f"{registro}/publicar", "POST", {"versao": criada["versao"]})
        assert publicada["estado"] == "VISIVEL" and not no_portal()
        request(base, f"{registro}/publicar", "POST", {"versao": criada["versao"]}, status=409)
        aguardar(
            lambda: int(postgres(projeto, "SELECT count(*) FROM oficinas_outbox;")) == 0,
            "O RabbitMQ não confirmou a publicação.",
        )
        aguardar(lambda: estado_fila(projeto)[0] > 0, "A fila não exibiu a publicação pendente.")
        prontas, em_entrega, consumidores = estado_fila(projeto)
        assert em_entrega == consumidores == 0, "O worker deveria estar parado."
        print(f"Worker parado: HTTP 200 ao publicar {dados['titulo']} ({oficina_id}). "
              f"No portal: 0. Na fila: {prontas} pronta(s), {consumidores} consumidor(es).", flush=True)
        if pausar_worker:
            input("Mostre o portal e a fila. Pressione Enter para iniciar o worker novamente. ")
    finally:
        compose(projeto, "start", "worker")
    aguardar(lambda: no_portal() == [{"id": oficina_id, **dados}], "O worker não atualizou o catálogo.")
    aguardar(lambda: estado_fila(projeto) == (0, 0, 1), "A fila não ficou vazia após a retomada.")
    print(f"Worker recuperado: {dados['titulo']} aparece uma vez no portal. "
          "Fila vazia, 1 consumidor.", flush=True)
    if pausar_worker:
        input("Mostre a oficina no portal. Pressione Enter para executar os testes restantes. ")

    vencedora = disputar_edicao(base, registro, publicada)
    dados_vencedores = vencedora["dados"]
    aguardar(lambda: no_portal() == [{"id": oficina_id, **dados_vencedores}],
             "O catálogo não refletiu a edição vencedora.")

    compose(projeto, "stop", "rabbitmq")
    try:
        novos_dados = {**dados_vencedores, "titulo": f"{dados['titulo']} (atualizada)", "categoria": "Educação"}
        editada = request(base, registro, "PUT", {"dados": novos_dados, "versao": vencedora["versao"]})
        assert no_portal() == [{"id": oficina_id, **dados_vencedores}]
        pendencias = postgres(projeto, "SELECT count(*) FROM oficinas_outbox;")
        assert int(pendencias) >= 1, "A edição deveria ficar na outbox enquanto o RabbitMQ estiver parado."
        print("RabbitMQ parado: edição confirmada pela API e evento preservado no PostgreSQL.", flush=True)
    finally:
        compose(projeto, "start", "rabbitmq")
    aguardar(lambda: no_portal() == [{"id": oficina_id, **novos_dados}], "A edição se perdeu durante a falha.")

    request(base, f"{registro}/ocultar", "POST", {"versao": editada["versao"]})
    aguardar(lambda: not no_portal(), "A oficina ocultada continuou no catálogo.")
    dados_antigos = {chave: valor for chave, valor in dados.items() if chave != "categoria"}
    evento_antigo = json.dumps({
        "id": oficina_id, "versao": publicada["versao"], "publicada": {"id": oficina_id, **dados_antigos},
    }).replace("'", "''")
    postgres(projeto, f"INSERT INTO oficinas_outbox (payload) VALUES ('{evento_antigo}');")
    aguardar(
        lambda: "já aplicada ou superada" in "\n".join(
            linha for linha in compose(projeto, "logs", "worker").splitlines() if oficina_id in linha
        ),
        "O worker não registrou a rejeição lógica do evento antigo.",
    )
    assert not no_portal(), "O evento antigo republicou a oficina indevidamente."
    print("Recuperação, conflito de versão, ocultação e reentrega fora de ordem verificados.", flush=True)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--projeto", required=True, help="Nome do projeto Compose dedicado ao teste")
    parser.add_argument("--porta", default=os.environ.get("FCCPD_PORT", "8080"))
    parser.add_argument("--pausar-worker", action="store_true", help="Pausa durante a queda e após a recuperação")
    args = parser.parse_args()
    testar(args.projeto, f"http://127.0.0.1:{args.porta}", args.pausar_worker)
