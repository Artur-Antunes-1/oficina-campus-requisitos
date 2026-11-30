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
| [FCCPD](docs/fccpd.md) | Concorrência e relação com a primeira entrega |
| [Desenvolvimento e apoio de IA](docs/interacoes/desenvolvimento.md) | Registro solicitado no enunciado |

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

O grupo trabalha na branch `main`. Antes de enviar uma alteração, atualize com
`git pull --ff-only`, revise os arquivos e execute os testes da parte alterada.
