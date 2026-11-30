# Oficina Campus

Trabalho das disciplinas de Requisitos de Software e Fundamentos de Computação
Concorrente, Paralela e Distribuída (FCCPD). O sistema reúne informações de
oficinas acadêmicas, contatos, recursos, orientações e tarefas da organização.

## Equipe

| Integrante | Parte |
|---|---|
| Artur Antunes | Catálogo: oficinas, interesses, instrutores e espaços |
| Ricardo | Relacionamento: participantes, sugestões, atendimentos e avaliações |
| Luca | Recursos: equipamentos, kits, acessibilidade e instituições parceiras |
| Victor | Conteúdo: materiais, guias, perguntas frequentes e comunicados |
| João Cláudio | Operação: tarefas, procedimentos, trilhas e ocorrências |

## Executar

Para executar a Parte 2, rode na raiz do projeto com Docker Compose:

```sh
docker compose up --build -d --wait
```

Abra http://127.0.0.1:8080, crie uma ficha em **Oficinas**, abra seus detalhes
e selecione **Publicar**. Confira o resultado em **Portal da comunidade**.
Use **Baixar PDFs por categoria** no portal para gerar um ZIP com um catálogo
por categoria de oficina publicada.
O [relatório final de FCCPD](docs/fccpd.md) reúne a arquitetura, o benchmark e
as evidências dos seis critérios. O [roteiro de demonstração](docs/roteiro-demonstracao-fccpd.md)
orienta o ensaio da queda do worker e a execução do benchmark.

### Relatório curto da Parte 2

```mermaid
flowchart LR
    portal["Navegador"] --> api["API Spring Boot"]
    api -->|"Cadastro e outbox"| db[("PostgreSQL")]
    api -->|"Evento persistente"| broker["RabbitMQ"]
    broker --> worker["Worker do catálogo"]
    worker -->|"Projeção pública"| db
    db -->|"Leitura da projeção"| api
```

**Arquitetura.** A API responde pelo HTTP e pelas regras de negócio. O PostgreSQL
grava cadastro e outbox na mesma transação. O RabbitMQ desacopla a API do worker
e guarda eventos em uma fila durável. O worker grava a projeção pública em
processo separado e confirma a mensagem após persistir.

**Paralelismo.** [`CatalogosPdf.java`](apresentacao-backend/src/main/java/br/edu/oficinacampus/apresentacao/catalogo/CatalogosPdf.java)
usa um pool de até quatro threads para renderizar um PDF por categoria. A API
consulta a projeção uma vez e monta o ZIP depois da renderização.

**Benchmark.** A comparação mediu a requisição HTTP até o recebimento do ZIP
em Docker Desktop com OpenJDK 21. Foram oito categorias sintéticas, quatro pares
de aquecimento e dez pares medidos por volume. As medianas sequencial e paralela
foram de 83,86 ms e 35,70 ms para 320 oficinas (2,35×), e de 563,31 ms e
209,21 ms para 4.000 (2,69×). Gerar os PDFs foi o gargalo. A etapa caiu de
523,51 ms para 157,72 ms no maior lote.
[Metodologia e resultados completos](docs/benchmark-catalogos.md).

**Consistência.** O cadastro usa controle otimista de versão. No teste de duas
edições simultâneas, uma retornou HTTP 200, a outra recebeu HTTP 409
e a versão avançou uma vez. O catálogo tem consistência eventual. O worker
aplica a versão mais recente e ignora eventos duplicados ou antigos.

**Falhas.** Com o worker parado, a API aceitou a publicação, a fila guardou uma
mensagem e a oficina permaneceu ausente no portal. Na retomada, apareceu uma
vez e a fila esvaziou. Com o broker parado, a outbox persistiu o evento até a
retomada. [Resultados e logs do ensaio](docs/fccpd.md#queda-e-recuperação).

### Execução single-node

É preciso ter JDK 17 ou superior e Maven 3.6.3 ou superior.

```sh
mvn verify
java -jar apresentacao-backend/target/oficina-campus.jar
```

Abra http://127.0.0.1:8080. Os dados são salvos em `dados/` com H2.
Execute os comandos a partir da raiz do projeto.

No Windows, `scripts/executar.bat` compila e inicia a aplicação.
Em Linux/macOS, use `bash scripts/executar.sh`.
O arquivo [prototipo.html](prototipo.html) abre uma demonstração sem servidor,
com dados fictícios armazenados no navegador.

## Organização

A estrutura segue o [exemplo do professor](https://github.com/profsauloaraujo/sgb-2025-01):
`pai`, `dominio-compartilhado`, módulos `dominio-*`, `aplicacao`, `infraestrutura`,
`apresentacao-backend` e `apresentacao-frontend`. O modelo do Context Mapper
fica em [oficina-campus.cml](oficina-campus.cml).

| Material | Conteúdo |
|---|---|
| [Domínio](docs/dominio.md) | Problema, personas e vocabulário |
| [Requisitos](docs/requisitos.md) | Histórias, campos e regras das vinte funcionalidades |
| [Mapa de histórias](docs/mapa-historias.md) | Atividades e incrementos |
| [Arquitetura](docs/arquitetura.md) | Módulos, DDD e padrões utilizados |
| [API](docs/api.md) | Rotas e exemplos de requisições |
| [FCCPD · Parte 2](docs/fccpd.md) | Relatório final com os seis critérios |
| [Roteiro de demonstração](docs/roteiro-demonstracao-fccpd.md) | Queda e recuperação do worker, conflito de versão e benchmark |
| [Desenvolvimento e apoio de IA](docs/interacoes/desenvolvimento.md) | Relato do processo e das ferramentas utilizadas |
| [Declaração de uso de IA](docs/DECLARACAO_IA.pdf) | Registro de usos por integrante e evidências da Parte 2 |

## Testes

`mvn verify` executa os testes Java e os cenários Cucumber. Para os testes de
interface, instale Node 22+ e execute:

```sh
npm ci
npm test
npx playwright install chromium
npm run test:e2e
```

O teste de navegador salva fichas pelas telas e verifica os dados depois de
reiniciar a aplicação, usando um banco temporário. Os relatórios ficam em
`target/` nos módulos correspondentes. A validação opcional dos modelos usa
Python 3.10+: `python scripts/verificar_cml.py`.

O [relatório de FCCPD](docs/fccpd.md#conferência-dos-seis-critérios) inclui o
comando para rodar o teste de navegador contra um projeto Compose dedicado.
Nesse modo, o teste reinicia a API e salva os resultados em
`apresentacao-backend/target/e2e-distribuido/`.

No Windows, defina `CAMPUS_JAVA_EXECUTABLE` com o caminho do `bin/java.exe`
do JDK se o comando `java` passar por um iniciador intermediário.

O grupo trabalha na branch `main`. Antes de enviar uma alteração, atualize com
`git pull --ff-only`, revise os arquivos e execute os testes da parte alterada.
