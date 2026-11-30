# Benchmark dos catálogos em PDF

## Trabalho medido

O **Portal da comunidade** exporta as oficinas publicadas em um ZIP com um PDF
por categoria. O renderizador quebra títulos e descrições em linhas, pagina as
oficinas em folhas A4 e escreve os documentos em PDF. Cada categoria é uma
tarefa independente. Cada tarefa possui seu próprio documento e suas próprias
fontes, conforme o modelo de concorrência do [Apache PDFBox](https://pdfbox.apache.org/3.0/faq.html).

Os dois modos consultam a mesma projeção no PostgreSQL, agrupam e ordenam
os mesmos dados, usam o mesmo renderizador e entregam o mesmo conjunto de
arquivos. O modo sequencial renderiza uma categoria de cada vez. O modo paralelo
envia uma tarefa por categoria para um pool de até quatro threads. O ZIP é
montado em ordem estável depois que os PDFs ficam prontos. O catálogo aceita
uma exportação em andamento por instância da API.

## Metodologia

- **Ambiente.** Windows com Docker Desktop, Docker Engine 29.6.1 e Compose
  5.2.0. Intel Core Ultra 9 185H, 22 vCPUs disponíveis na VM e 4,80 GiB de RAM
  na VM. Sem limites adicionais de CPU ou memória no contêiner da API.
  OpenJDK Temurin 21.0.13.1, Apache PDFBox 3.0.8 e PostgreSQL 16.14.
- **Dados.** Dois lotes sintéticos de 320 e 4.000 oficinas, distribuídos em oito
  categorias com 40 e 500 oficinas por categoria, respectivamente. As fichas
  têm títulos distintos, descrições em dois parágrafos e variação de modalidade
  e duração. O script insere os dados diretamente na projeção de um ambiente
  dedicado. A medição começa na exportação e cobre a leitura da projeção, a
  geração e a entrega dos arquivos.
- **Repetições.** Quatro pares de aquecimento por volume, descartados, seguidos
  por dez pares medidos, com uma execução de cada modo por par. A ordem dos
  modos alterna a cada par. Há uma requisição por vez no cliente.
- **Métricas.** O cronômetro do cliente começa antes da chamada HTTP em loopback
  e termina após o recebimento de todo o ZIP. O cabeçalho `Server-Timing`
  registra no servidor os tempos de consulta, agrupamento e ordenação,
  renderização dos PDFs, montagem do ZIP e lote completo. O ganho é a mediana
  sequencial dividida pela mediana paralela. O p90 usa a posição
  `ceil(0,90 × n)` na amostra ordenada.
- **Checagem.** Fora do intervalo cronometrado, o script verifica o volume
  retornado pela API, o CRC do ZIP e a ordem, os nomes e os tamanhos dos
  arquivos nos dois modos. A suíte Java também reabre os PDFs e compara o texto
  extraído dos dois modos, incluindo um registro sem categoria.

## Resultados

Execução de 28 de novembro de 2026. Tempos em milissegundos. As
[40 medições brutas](benchmark-catalogos.csv) incluem a ordem de cada par e
os tempos registrados pelo servidor.

| Oficinas | PDFs | Mediana HTTP sequencial | Mediana HTTP paralela | P90 HTTP sequencial | P90 HTTP paralelo | Ganho na mediana |
|---:|---:|---:|---:|---:|---:|---:|
| 320 | 8 | 83,86 | 35,70 | 99,66 | 42,27 | 2,35× |
| 4.000 | 8 | 563,31 | 209,21 | 878,08 | 337,93 | 2,69× |

O paralelo foi mais rápido nos dez pares de cada volume. No lote de 4.000
oficinas, a redução na mediana HTTP foi de **62,9%**. O ZIP teve 119.452 bytes
no lote de 320 oficinas e 1.373.539 bytes no lote de 4.000 oficinas em ambos
os modos.

### Gargalo

Medianas registradas pelo servidor para 4.000 oficinas.

| Etapa | Sequencial | Paralelo |
|---|---:|---:|
| Consulta ao PostgreSQL | 21,31 | 22,28 |
| Agrupamento e ordenação | 0,85 | 0,98 |
| Geração dos PDFs | 523,51 | 157,72 |
| Montagem do ZIP | 1,89 | 1,81 |
| Lote completo no servidor | 547,39 | 180,51 |

A geração dos PDFs foi o gargalo nos dois modos. Essa fase reúne cálculo de
larguras, quebra de linhas e páginas e escrita dos documentos. Sua mediana caiu
**3,32×** com quatro threads. Mesmo após o ganho, a fase correspondeu a cerca
de **87%** da mediana do lote no servidor. A consulta ficou em torno de 22 ms e
a montagem do ZIP em menos de 2 ms. As medianas de cada etapa são calculadas
separadamente.

Os volumes medidos têm categorias equilibradas. Quando uma categoria concentra
quase todas as oficinas, o documento maior tende a determinar o tempo do lote.
Um lote de uma categoria usa uma thread. Os números descrevem este ambiente e
estes volumes.

## Reproduzir

Na raiz do projeto, com Docker Compose e Python 3.10 ou superior, use um
projeto Compose dedicado, com o banco de teste vazio e a porta 8080 livre.

```sh
docker compose -p oficina-catalogo-benchmark up --build -d --wait
python -X utf8 scripts/benchmark_catalogos.py --projeto oficina-catalogo-benchmark --por-categoria 40 500 --aquecimento 4 --pares 10
docker compose -p oficina-catalogo-benchmark down
```

O script grava as amostras em `apresentacao-backend/target/benchmark-catalogos.csv`.
Para trocar a porta, defina `FCCPD_PORT` ao subir o Compose e passe o mesmo
valor em `--porta`. Use `FCCPD_PDF_THREADS` antes de subir a API para variar o
tamanho do pool. O cabeçalho `X-Catalogo-Threads` informa o limite efetivo no lote.
