# Oficina Campus · Relatório de FCCPD, Parte 2

O Oficina Campus reúne 20 funcionalidades de cadastro e consulta em cinco
contextos. A versão distribuída preserva esses fluxos e usa um worker separado
para atualizar o catálogo público. O portal exporta um ZIP com um PDF por
categoria de oficina publicada.

## Execução

Com Docker Compose, rode na raiz do repositório e abra
[Oficina Campus](http://127.0.0.1:8080).

```sh
docker compose up --build -d --wait
docker compose ps
```

Crie uma ficha em **Oficinas**, selecione **Publicar** nos detalhes e confira o
resultado no **Portal da comunidade**. O botão **Baixar PDFs por categoria**
exporta o lote. Fichas publicadas sem categoria entram em **Sem categoria**.
As fontes padrão do PDF substituem caracteres sem glifo, como emojis, por `?`.
O [roteiro de demonstração](roteiro-demonstracao-fccpd.md) usa ambientes
separados para a queda do worker e para o benchmark.

## Arquitetura e comunicação assíncrona

```mermaid
flowchart LR
    navegador["Navegador"] -->|"Cadastros, portal e download"| api["API Spring Boot"]
    api -->|"Grava a oficina e a outbox"| pg[("PostgreSQL")]
    api -->|"Publica mensagem persistente"| rabbit["RabbitMQ"]
    rabbit -->|"Entrega o evento"| worker["Worker do catálogo"]
    worker -->|"Aplica a versão à projeção pública"| pg
    api -->|"Lê uma fotografia da projeção"| pg
    api -->|"Uma tarefa por categoria"| pdf["Pool de geração PDF"]
```

| Serviço | Responsabilidade e motivo da separação |
|---|---|
| API | Mantém os cinco contextos, as regras de negócio e as rotas HTTP. Também lê a projeção para o portal e coordena a exportação de PDFs. |
| RabbitMQ | Desacopla a API do consumidor. A fila durável mantém mensagens persistentes enquanto o worker estiver indisponível. |
| Worker | Atualiza a projeção pública em processo separado. Pode parar e reiniciar enquanto a API continua aceitando cadastros e edições. |
| PostgreSQL | Persiste os cadastros, a outbox e a projeção em tabelas distintas. Fornece transações e controle de versão para as edições. |

A API grava a alteração e seu evento na mesma transação. Uma rotina tenta
publicar o evento pendente e só o remove da outbox após a confirmação de
enfileiramento pelo RabbitMQ. O consumidor envia o ack depois de gravar a
projeção. Se um evento for entregue novamente, a comparação de versões
impede uma segunda aplicação. Mensagens inválidas vão para a fila
`catalogo.oficinas.v1.rejeitadas`.

## Consistência

As edições da mesma oficina têm consistência forte no cadastro. O PostgreSQL,
via controle otimista de versão, aceita apenas uma atualização para cada
versão. Na disputa entre duas requisições HTTP simultâneas, a vencedora recebe
200 e a concorrente recebe 409. A versão aumenta uma vez.

A projeção pública tem consistência eventual. Após uma publicação, a API pode
exibir o novo estado antes de o portal receber o evento. O worker aplica
apenas versões mais recentes. Uma oficina ocultada ou arquivada deixa de
aparecer no portal e sua última versão é mantida na projeção para impedir que
uma mensagem antiga a publique de novo.

## Paralelismo e avaliação de desempenho

A API lê a projeção uma vez e ordena as oficinas por categoria. Cada PDF é um
trabalho independente. O modo sequencial gera um por vez. O paralelo usa até
quatro threads para gerar documentos com o mesmo renderizador. A montagem do
ZIP mantém a ordem dos arquivos e roda depois da geração.

O benchmark usou dados sintéticos em oito categorias equilibradas, com
320 e 4.000 oficinas. Foram quatro pares de aquecimento e dez pares medidos
por volume, com ordem alternada. Cada medida HTTP inclui consulta,
agrupamento, geração, montagem e transferência do ZIP em loopback.
O ambiente foi Docker Desktop com 22 vCPUs na VM e OpenJDK 21.

| Oficinas | Mediana HTTP sequencial | Mediana HTTP paralela | Ganho |
|---:|---:|---:|---:|
| 320 | 83,86 ms | 35,70 ms | 2,35× |
| 4.000 | 563,31 ms | 209,21 ms | 2,69× |

O gargalo medido foi a geração dos PDFs. Com 4.000 oficinas, a etapa caiu de
523,51 ms para 157,72 ms, cerca de 87% do tempo paralelo no servidor. A consulta
ficou em torno de 22 ms e a montagem do ZIP em menos de 2 ms.
A [metodologia completa](benchmark-catalogos.md) detalha o ambiente, o p90,
os tempos por etapa e a reprodução. As [40 medições](benchmark-catalogos.csv)
registram cada execução.

Na revalidação em um novo projeto Compose, as medianas HTTP foram de 63,63 ms
e 31,89 ms para 320 oficinas (2,00×), e de 463,71 ms e 173,39 ms para 4.000
oficinas (2,67×), na ordem sequencial e paralela.
[Medições da revalidação](benchmark-catalogos-revalidacao.csv).

## Queda e recuperação

O ensaio para o worker, publica uma oficina e verifica que a API responde
200. Enquanto o consumidor está parado, a oficina permanece ausente do portal
e a fila tem uma mensagem pronta. Ao iniciar o worker, a oficina aparece uma
vez e a fila volta a ficar vazia. Com o RabbitMQ parado, uma edição também é
aceita e seu evento permanece no PostgreSQL até o broker voltar.

A topologia de demonstração usa uma instância de cada serviço. O teste cobre
a interrupção e a retomada do consumidor e do broker.

### Evidência do ensaio

A mesma oficina foi acompanhada pelo ID
`325f683c-a335-4ed7-b976-81e55bd501c9` no ambiente Docker de teste.

| Momento | Cadastro administrativo | Mensagens prontas | Consumidores | Ocorrências no portal |
|---|---|---:|---:|---:|
| Worker parado | HTTP 200, estado `VISIVEL`, versão 1 | 1 | 0 | 0 |
| Worker recuperado | Estado `VISIVEL`, versão 1 | 0 | 1 | 1 |

Trechos dos logs da API e do worker de 28 de novembro de 2026, em UTC.
O intervalo inclui a pausa do roteiro para inspecionar a fila.

```text
23:39:23.810Z api     RabbitMQ confirmou o evento de oficina 1
23:40:32.709Z worker  Catálogo atualizado para a oficina 325f683c-a335-4ed7-b976-81e55bd501c9 na versão 1. Visível: true
23:41:08.995Z worker  Catálogo atualizado para a oficina 325f683c-a335-4ed7-b976-81e55bd501c9 na versão 2. Visível: true
23:41:15.001Z api     Evento de oficina 3 pendente na outbox
23:41:25.036Z worker  Catálogo atualizado para a oficina 325f683c-a335-4ed7-b976-81e55bd501c9 na versão 3. Visível: true
23:41:27.049Z worker  Versão 1 da oficina 325f683c-a335-4ed7-b976-81e55bd501c9 já aplicada ou superada.
```

## Conferência dos seis critérios

O Playwright executou os 20 fluxos de cadastro no Compose, incluindo a
publicação de uma oficina, a leitura no portal e o download do ZIP. Após
reiniciar o contêiner da API, as 20 fichas foram conferidas novamente no
PostgreSQL.

| Critério do enunciado | Evidência |
|---|---|
| 1. Sistema completo e distribuído | Quatro serviços no Compose e fluxos da interface validados nos cinco contextos com PostgreSQL. |
| 2. Comunicação assíncrona | Publicação recebida pela API enquanto a fila guarda a mensagem para o worker. Confirmação do produtor, ack do consumidor e reentrega por versão. |
| 3. Paralelismo com ganho | Geração independente por categoria. Lote de 4.000 oficinas completado 2,69× mais rápido na mediana HTTP. |
| 4. Avaliação de desempenho | Dois volumes, aquecimento, dez pares medidos por volume, CSV, percentis e gargalo identificado. |
| 5. Consistência | Duas edições concorrentes, resposta 200 para a vencedora, 409 para a outra e projeção atualizada para a versão vencedora. |
| 6. Tolerância a falhas | Worker parado e retomado com fila verificada antes e depois. Edição persistida na outbox durante a indisponibilidade do RabbitMQ. |

Para repetir a validação completa da interface, instale as dependências Node
e o Chromium conforme o README. No PowerShell, use um projeto dedicado.

```powershell
$env:FCCPD_PORT = '18084'
docker compose -p oficina-fccpd-validacao up --build -d --wait
python -X utf8 scripts/testar_catalogo_distribuido.py --projeto oficina-fccpd-validacao --porta 18084
npm run test:e2e -- --projeto oficina-fccpd-validacao --porta 18084
docker compose -p oficina-fccpd-validacao stop
```

## Apêndice · Recorte single-node da Parte 1

Este recorte continua disponível com o perfil padrão e H2. A publicação nesse
perfil usa a leitura direta do cadastro de oficinas.

### Relação com a primeira entrega

| Parte | Primeira entrega | Perfil single-node |
|---|---|---|
| Servidor | `HttpServer` com pool de threads | Spring Boot com Tomcat |
| Persistência | JDBC e HSQLDB | JPA/Hibernate e H2 |
| Concorrência | `ReentrantReadWriteLock` e atualização SQL condicional | Transações JPA e `@Version` |
| Conflito | Versão antiga retorna 409 | Mesmo comportamento, nas rotas atuais |
| Demonstração automatizada | Vinte clientes disputando uma edição | Teste com dois e vinte clientes HTTP |
| Execução | Uma JVM com banco em arquivo | Uma JVM com banco em arquivo |

O lock do protótipo antigo não foi copiado: a persistência atual controla o
conflito na transação do banco. Os arquivos HSQLDB da entrega antiga não são
compatíveis com o H2 e não devem ser copiados para `dados/`.

### Teste de concorrência

```sh
mvn -pl apresentacao-backend -am -Dtest=ConcorrenciaHttpTest test
```

`ConcorrenciaHttpTest` cria uma oficina e prepara todos os clientes antes de
liberar a largada com `CountDownLatch`. Os clientes enviam títulos diferentes
usando a mesma versão. O teste verifica uma edição aceita, as demais respostas
409, a versão incrementada uma vez e os dados da edição vencedora no banco.

O teste verifica que uma edição vence a disputa e que todas as outras são
rejeitadas, independentemente de qual cliente chegue primeiro.

### Demonstração manual no perfil single-node

1. Execute a aplicação e crie uma oficina.
2. Abra a mesma ficha para edição em duas abas.
3. Salve na primeira e tente salvar na segunda sem recarregar.
4. Confira o aviso de conflito e recarregue a ficha.
5. Reinicie a aplicação e confira que a alteração aceita continua salva.

O [contrato Protobuf anterior](contratos/oficinas.proto) foi preservado como
material da proposta de comunicação da primeira entrega. O servidor atual usa
REST; as rotas e os campos em execução estão em [api.md](api.md).
