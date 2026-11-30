"""Mede a exportação de PDFs em um projeto Compose exclusivo para o benchmark."""

import argparse
import csv
from io import BytesIO
import json
from pathlib import Path
import re
from statistics import median
from time import perf_counter_ns
from urllib.request import urlopen
from zipfile import ZipFile
from testar_catalogo_distribuido import postgres


MODOS = ("sequencial", "paralelo")
FORMULARIO = (Path(__file__).resolve().parents[1]
              / "apresentacao-backend/src/main/resources/formularios/catalogo.json")


def categorias():
    oficina = next(m for m in json.loads(FORMULARIO.read_text(encoding="utf-8")) if m["id"] == "oficinas")
    return next(campo["options"] for campo in oficina["fields"] if campo["key"] == "categoria")


def preparar_dados(projeto, temas, por_categoria, maior_lote):
    nomes = ", ".join(f"({i}, '{nome.replace(chr(39), chr(39) * 2)}')" for i, nome in enumerate(temas, 1))
    postgres(projeto, f"""
        WITH categorias(posicao, tema) AS (VALUES {nomes})
        INSERT INTO oficinas_publicas
            (oficina_id, versao, visivel, titulo, apresentacao, modalidade, duracao, categoria)
        SELECT md5('fccpd-benchmark-catalogos-v1/' || posicao || '/' || numero)::uuid::text,
               1, numero <= {por_categoria},
               'Oficina simulada de ' || tema || ' - grupo ' || lpad(numero::text, 4, '0'),
               format('A turma %s trabalha em pequenos grupos com um desafio de %s. '
                      'A atividade começa com uma demonstração guiada. Depois, cada grupo '
                      'escolhe um problema do cotidiano, registra as hipóteses e prepara uma solução. '
                      'Ao final, os participantes comparam os resultados e apresentam o que aprenderam.', numero, tema)
               || E'\n\n'
               || (ARRAY[
                      'Traga um exemplo que você gostaria de investigar. As equipes vão testar suas ideias com materiais simples '
                      'e discutir o que mudariam em uma segunda tentativa. Reserve tempo para documentar o caminho seguido.',
                      'A programação inclui leitura em pares, discussão de um caso e apresentação de uma proposta. '
                      'O objetivo é conectar os conceitos a uma situação de trabalho ou estudo e comunicar as decisões.',
                      'A atividade final usa um roteiro de observação para registrar resultados. Cada grupo elabora explicações, '
                      'recebe comentários da turma e revê a própria proposta antes de apresentar a versão final.'
                   ])[1 + numero % 3],
               (ARRAY['Presencial', 'Online', 'Híbrida'])[1 + numero % 3], 45 + 15 * (numero % 7), tema
        FROM categorias CROSS JOIN generate_series(1, {maior_lote}) AS n(numero)
        ON CONFLICT (oficina_id) DO UPDATE SET visivel = EXCLUDED.visivel
        WHERE oficinas_publicas.titulo = EXCLUDED.titulo;
    """)


def medir(porta, modo, oficinas, total_categorias):
    url = f"http://127.0.0.1:{porta}/api/portal/oficinas/catalogos.zip?modo={modo}"
    inicio = perf_counter_ns()
    with urlopen(url, timeout=90) as resposta:
        corpo = resposta.read()
        duracao = (perf_counter_ns() - inicio) / 1_000_000
        tempos = {fase: float(ms) for fase, ms in re.findall(r"(\w+);dur=([\d.]+)", resposta.headers["Server-Timing"])}
        assert int(resposta.headers["X-Catalogo-Oficinas"]) == oficinas, "Use um banco exclusivo para o benchmark."
        assert int(resposta.headers["X-Catalogo-Categorias"]) == total_categorias
        threads = int(resposta.headers["X-Catalogo-Threads"])
        assert resposta.headers.get_content_type() == "application/zip"
    with ZipFile(BytesIO(corpo)) as zip_pdf:
        arquivos = tuple((pdf.filename, pdf.file_size) for pdf in zip_pdf.infolist())
        assert len(arquivos) == total_categorias and all(nome.endswith(".pdf") for nome, _ in arquivos)
        assert zip_pdf.testzip() is None
    return {
        "threads": threads, "bytes_zip": len(corpo), "http_ms": round(duracao, 3),
        **{f"{fase}_ms": ms for fase, ms in tempos.items()},
    }, arquivos


def benchmark(args):
    temas = categorias()
    dados = []
    for por_categoria in args.por_categoria:
        total = por_categoria * len(temas)
        preparar_dados(args.projeto, temas, por_categoria, max(args.por_categoria))
        amostras = []
        for par in range(args.aquecimento + args.pares):
            ordem = MODOS if par % 2 == 0 else MODOS[::-1]
            referencia = None
            for posicao, modo in enumerate(ordem, 1):
                medidas, arquivos = medir(args.porta, modo, total, len(temas))
                assert referencia is None or arquivos == referencia, "Os modos produziram lotes diferentes."
                referencia = arquivos
                if par >= args.aquecimento:
                    amostras.append({
                        "oficinas": total, "categorias": len(temas), "par": par - args.aquecimento + 1,
                        "posicao": posicao, "modo": modo, **medidas,
                    })
        dados.extend(amostras)
        medianas = {modo: median(linha["http_ms"] for linha in amostras if linha["modo"] == modo) for modo in MODOS}
        ganho = medianas["sequencial"] / medianas["paralelo"]
        print(f"{total} oficinas: {medianas['sequencial']:.2f} ms sequencial, "
              f"{medianas['paralelo']:.2f} ms paralelo, {ganho:.2f}x.", flush=True)
    args.saida.parent.mkdir(parents=True, exist_ok=True)
    with args.saida.open("w", encoding="utf-8", newline="") as arquivo:
        csv_benchmark = csv.DictWriter(arquivo, fieldnames=dados[0], lineterminator="\n")
        csv_benchmark.writeheader()
        csv_benchmark.writerows(dados)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--projeto", required=True, help="Projeto Compose isolado e sem dados de usuários")
    parser.add_argument("--porta", type=int, default=8080)
    parser.add_argument("--por-categoria", type=int, nargs="+", default=[40, 500])
    parser.add_argument("--aquecimento", type=int, default=4, help="Pares de aquecimento por volume")
    parser.add_argument("--pares", type=int, default=10, help="Pares medidos por volume")
    parser.add_argument("--saida", type=Path, default=Path("apresentacao-backend/target/benchmark-catalogos.csv"))
    args = parser.parse_args()
    if min(args.por_categoria) < 1 or args.aquecimento < 0 or args.pares < 1:
        parser.error("Use volumes e repetições positivos e aquecimento igual ou superior a zero.")
    benchmark(args)
