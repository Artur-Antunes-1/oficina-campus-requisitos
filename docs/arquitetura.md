# Arquitetura

O sistema é um monólito modular: uma aplicação Java e um banco relacional.
A organização dos módulos usa o [SGB do professor](https://github.com/profsauloaraujo/sgb-2025-01)
como referência. Os nomes dos subdomínios correspondem ao nosso problema.

| Módulo | Responsabilidade |
|---|---|
| `pom.xml` | Reúne os módulos Maven |
| `pai` | Define versões e configuração de compilação |
| `dominio-compartilhado` | Identidade, versão, validações e contratos comuns |
| `dominio-catalogo` | Oficinas, interesses, instrutores e espaços |
| `dominio-relacionamento` | Participantes, sugestões, atendimentos e avaliações |
| `dominio-recursos` | Equipamentos, kits, acessibilidade e parceiros |
| `dominio-conteudo` | Materiais, guias, perguntas e comunicados |
| `dominio-operacao` | Tarefas, procedimentos, trilhas e ocorrências |
| `aplicacao` | Coordena os casos de uso |
| `infraestrutura` | Implementa repositórios com JPA e configura os serviços |
| `apresentacao-backend` | Recebe requisições REST e inicia o servidor |
| `apresentacao-frontend` | Interface HTML, CSS e JavaScript |

O frontend chama o backend pela mesma origem. O backend recebe um formulário,
constrói o agregado e chama o serviço de aplicação. O serviço depende de uma
interface de repositório, implementada na infraestrutura. O domínio e a aplicação
não importam Spring nem JPA.

## DDD

- Preliminar: problema, personas e vocabulário em [dominio.md](dominio.md).
- Estratégico: cinco contextos no [modelo CML](../oficina-campus.cml).
- Tático: agregados, valores e interfaces de repositório em `dominio-*`.
- Operacional: serviços, adaptadores JPA e controladores executam os casos de uso.

Cada ficha é um agregado com suas próprias validações. Os contextos não exigem
referências entre fichas. Os arquivos JSON de `formularios/` descrevem as telas;
as regras de negócio também são verificadas nas classes do domínio.

## Padrões

| Padrão | Classe | Uso |
|---|---|---|
| Strategy | `PoliticaCiclo` | Define edição e mudanças de estado conforme o contexto |
| Template Method | `MutacaoCadastro` | Organiza consulta, conferência da versão, alteração e gravação |
| Decorator | `RepositorioObservavel` | Acrescenta notificações após a gravação |
| Observer | `Eventos` e `Historico` | Distribui alterações aos observadores |

O histórico mantém até cem eventos da execução em memória. As fichas ficam no H2
em arquivo; cada conceito possui sua entidade JPA. A versão do registro é conferida
na aplicação e por `@Version` no banco. Duas edições da mesma versão não podem
ser confirmadas. Os testes de [FCCPD](fccpd.md) exercitam essa disputa por HTTP.

O professor também demonstra Angular e Vaadin. Aqui foi mantido o frontend
HTML/CSS/JavaScript existente, servido pelo backend. Essa escolha preserva a
separação entre domínio, aplicação, infraestrutura e apresentação.
