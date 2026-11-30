# Roteiro de demonstração da Parte 2

Reserve de oito a dez minutos. Use o [relatório final](fccpd.md) como apoio para
o diagrama e deixe as [medições de referência](benchmark-catalogos.md) abertas.

## Antes de apresentar

Com Docker Desktop iniciado e Python 3.10 ou superior, abra dois terminais
PowerShell na raiz do repositório. Suba dois projetos Compose com bancos
separados. O primeiro fica para a aplicação e a queda do worker. O segundo
recebe as oficinas sintéticas do benchmark.

**Terminal da aplicação**

```powershell
$env:FCCPD_PORT = '18084'
docker compose -p oficina-fccpd-demo up --build -d --wait
docker compose -p oficina-fccpd-demo ps
```

**Terminal do benchmark**

```powershell
$env:FCCPD_PORT = '18085'
$env:FCCPD_PDF_THREADS = '4'
docker compose -p oficina-fccpd-benchmark up --no-build -d --wait
```

Abra [Oficinas](http://127.0.0.1:18084/#oficinas) e o
[Portal da comunidade](http://127.0.0.1:18084/#portal) em duas abas. Deixe duas
oficinas de categorias diferentes publicadas no ambiente da aplicação. Use,
por exemplo, **Robótica criativa** em Tecnologia e **Medição em campo** em
Ciência. No portal, baixe o ZIP que será aberto durante a apresentação.

## 0–2 min · Sistema e arquitetura

Mostre os cinco contextos no menu, o cadastro de uma oficina e o portal. Abra
o ZIP de exemplo para mostrar um PDF por categoria. Volte ao diagrama e
aponte os quatro serviços no `docker compose ps`.

> A API grava a oficina e o evento na mesma transação. O RabbitMQ entrega o
> evento ao worker, que grava a projeção usada pelo portal.

## 2–5 min · Queda e recuperação do worker

No terminal da aplicação, rode o cenário com pausas.

```powershell
python -X utf8 scripts/testar_catalogo_distribuido.py --projeto oficina-fccpd-demo --porta 18084 --pausar-worker
```

**Primeira pausa.** O script cria uma oficina, para o worker e publica a ficha
pela API. Mostre o HTTP 200 no terminal. Atualize **Oficinas publicadas** na
aba do portal e procure o título impresso pelo script. A oficina ainda está
ausente do portal. Em outro terminal na raiz, mostre o worker parado e a fila
com mensagem pronta e zero consumidores.

```powershell
$env:FCCPD_PORT = '18084'
docker compose -p oficina-fccpd-demo ps -a
docker compose -p oficina-fccpd-demo exec -T rabbitmq rabbitmqctl -q list_queues name messages_ready messages_unacknowledged consumers
```

**Segunda pausa.** Pressione Enter no terminal do script. Ele inicia o worker,
espera a oficina aparecer exatamente uma vez e confirma que a fila esvaziou.
Atualize o portal e mostre o título. Confira nos logs a confirmação do RabbitMQ
e a gravação da projeção pelo worker.

```powershell
docker compose -p oficina-fccpd-demo logs --since 10m api worker
```

> Parar o worker atrasou o catálogo público. A API continuou gravando, e o
> consumidor retomou a fila quando voltou.

Se o terminal do script for fechado na primeira pausa, retome o worker com
`docker compose -p oficina-fccpd-demo start worker` no terminal da aplicação.

## 5–6 min · Consistência

Pressione Enter de novo. O script dispara duas edições da mesma oficina com a
mesma versão. Mostre HTTP 200, HTTP 409 e o incremento único da versão. O
script também confirma que o portal recebeu a edição vencedora, que a outbox
segurou uma edição com o broker parado e que uma mensagem antiga ficou sem
efeito depois de ocultar a oficina.

## 6–9 min · Paralelismo e benchmark

No terminal do benchmark, execute a comparação completa.

```powershell
python -X utf8 scripts/benchmark_catalogos.py --projeto oficina-fccpd-benchmark --porta 18085 --por-categoria 40 500 --aquecimento 4 --pares 10
```

Mostre os dois volumes, as medianas e o ganho de cada rodada. Explique que cada
PDF é uma tarefa independente, que os modos usam o mesmo renderizador e que
a consulta e a montagem do ZIP são sequenciais. Use o resultado documentado
de 4.000 oficinas como referência. A mediana HTTP caiu de **563,31 ms** para
**209,21 ms**, e a geração dos PDFs foi a etapa mais demorada. Os resultados
ao vivo variam com a máquina e a carga.

## Encerrar

Com o cenário concluído, pare os projetos de demonstração. Os volumes e os
logs dos contêineres ficam disponíveis para um novo ensaio.

```powershell
$env:FCCPD_PORT = '18084'
docker compose -p oficina-fccpd-demo stop
$env:FCCPD_PORT = '18085'
docker compose -p oficina-fccpd-benchmark stop
```
