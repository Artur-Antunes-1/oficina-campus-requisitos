# Requisitos

Cada integrante fica responsável por quatro funcionalidades. A classificação
como baixa complexidade é a proposta do grupo e depende da avaliação do professor.
Todas permitem cadastro, consulta, alteração, arquivamento e restauração.

Textos são normalizados retirando espaços nas extremidades. Campos opcionais
podem ficar vazios; números opcionais podem ser nulos. Nomes e títulos não
precisam ser únicos. Uma edição deve informar a versão recebida na consulta;
versões antigas são recusadas com conflito, sem modificar a ficha.

As histórias abaixo usam as personas de [dominio.md](dominio.md). Os cenários
automatizados ficam em `apresentacao-backend/src/test/resources/features/<contexto>/`.

## Catálogo — Artur Antunes

### Oficinas (`oficinas`)

Como organizadora, quero manter fichas de oficinas para apresentar propostas de aprendizagem com informações claras.

| Campo | Regra |
|---|---|
| Título | Obrigatório. 1 a 100 caracteres. |
| Apresentação | Obrigatório. 1 a 2000 caracteres. |
| Modalidade | Obrigatório. Opções: Presencial, Online, Híbrida. |
| Duração em minutos | Obrigatório. Inteiro de 1 a 480. |
| Categoria | Opcional. Arte e cultura, Bem-estar, Ciência, Comunicação, Educação, Empreendedorismo, Sustentabilidade ou Tecnologia. |

O estado inicial é **ATIVO**. Depois de arquivada, continua disponível para consulta. Para editar, restaure a ficha; os dados são mantidos.
Oficinas com publicação ativa aparecem no portal e no catálogo em PDF da sua categoria.
As publicadas com a categoria em branco entram no PDF **Sem categoria**.

### Manifestações de interesse (`interesses`)

Como organizadora, quero registrar interesses declarados para conhecer temas e formatos desejados, sem efetuar inscrições.

| Campo | Regra |
|---|---|
| Nome declarado | Obrigatório. 1 a 100 caracteres. |
| E-mail | Obrigatório. 1 a 254 caracteres. Formato de e-mail; não confirma existência nem exclusividade. |
| Tema desejado | Obrigatório. 1 a 150 caracteres. |
| Preferência de modalidade | Obrigatório. Opções: Presencial, Online, Híbrida, Sem preferência. |

O estado inicial é **ATIVO**. Depois de arquivada, continua disponível para consulta. Para editar, restaure a ficha; os dados são mantidos.

### Instrutores (`instrutores`)

Como organizadora, quero manter perfis informativos de instrutores para consultar suas especialidades e contatos.

| Campo | Regra |
|---|---|
| Nome | Obrigatório. 1 a 100 caracteres. |
| Apresentação | Obrigatório. 1 a 2000 caracteres. |
| Especialidade | Obrigatório. 1 a 150 caracteres. |
| Contato profissional | Opcional. 0 a 254 caracteres. |

O estado inicial é **ATIVO**. Depois de arquivada, continua disponível para consulta. Para editar, restaure a ficha; os dados são mantidos.

### Espaços (`espacos`)

Como organizadora, quero manter fichas de espaços para consultar localização e capacidade informativa.

| Campo | Regra |
|---|---|
| Nome | Obrigatório. 1 a 100 caracteres. |
| Localização | Obrigatório. 1 a 200 caracteres. |
| Descrição | Opcional. 0 a 2000 caracteres. |
| Capacidade informativa | Opcional. Inteiro de 1 a 1000. |

O estado inicial é **ATIVO**. Depois de arquivada, continua disponível para consulta. Para editar, restaure a ficha; os dados são mantidos.

## Relacionamento — Ricardo

### Participantes (`participantes`)

Como equipe de relacionamento, quero manter fichas declaradas de participantes para organizar contatos e interesses.

| Campo | Regra |
|---|---|
| Nome | Obrigatório. 2 a 100 caracteres. |
| Contato declarado | Obrigatório. 5 a 120 caracteres. |
| Área de interesse | Obrigatório. Opções: Programação, Dados, Design, Outros. |
| Observações | Opcional. 0 a 500 caracteres. |

O estado inicial é **ATIVO**. Depois de arquivada, continua disponível para consulta. Para editar, restaure a ficha; os dados são mantidos.

### Sugestões (`sugestoes`)

Como equipe de relacionamento, quero registrar sugestões para preservar propostas e suas justificativas.

| Campo | Regra |
|---|---|
| Título | Obrigatório. 5 a 100 caracteres. Uma única linha. |
| Descrição | Obrigatório. 10 a 500 caracteres. |
| Justificativa | Obrigatório. 10 a 500 caracteres. |
| Público pretendido | Obrigatório. Opções: Iniciantes, Intermediários, Público geral. |

O estado inicial é **ATIVO**. Depois de arquivada, continua disponível para consulta. Para editar, restaure a ficha; os dados são mantidos.

### Atendimentos (`atendimentos`)

Como equipe de relacionamento, quero registrar solicitações e respostas internas para manter o histórico de atendimento.

| Campo | Regra |
|---|---|
| Assunto | Obrigatório. 5 a 120 caracteres. |
| Descrição | Obrigatório. 10 a 1000 caracteres. |
| Categoria | Obrigatório. Opções: Dúvida, Problema no portal, Outro. |
| Resposta interna | Opcional. 0 a 1000 caracteres. |

O estado inicial é **ATIVO**. Depois de arquivada, continua disponível para consulta. Para editar, restaure a ficha; os dados são mantidos.

### Avaliações (`avaliacoes`)

Como equipe de relacionamento, quero registrar avaliações do portal para conhecer percepções sobre a experiência.

| Campo | Regra |
|---|---|
| Nota | Obrigatório. Inteiro de 1 a 5. |
| Aspecto | Obrigatório. Opções: Facilidade de uso, Clareza das informações, Organização visual. |
| Comentário | Obrigatório. 5 a 500 caracteres. |
| Nome opcional | Opcional. 2 a 100 caracteres. |

O estado inicial é **ATIVO**. Depois de arquivada, continua disponível para consulta. Para editar, restaure a ficha; os dados são mantidos.

## Recursos — Luca

### Equipamentos (`equipamentos`)

Como equipe de recursos, quero manter fichas de equipamentos para consultar suas características e instruções.

| Campo | Regra |
|---|---|
| Nome | Obrigatório. 2 a 80 caracteres. |
| Tipo | Obrigatório. Opções: Audiovisual, Informática, Ferramenta, Outro. |
| Instruções de uso | Opcional. 0 a 500 caracteres. |

O estado inicial é **ATIVO**. Depois de arquivada, continua disponível para consulta. Para editar, restaure a ficha; os dados são mantidos.

### Kits de materiais (`kits`)

Como equipe de recursos, quero manter modelos de kits para registrar os materiais necessários em uma lista textual.

| Campo | Regra |
|---|---|
| Nome | Obrigatório. 2 a 80 caracteres. |
| Finalidade | Opcional. 0 a 300 caracteres. |
| Componentes | Obrigatório. Pelo menos um componente textual não vazio, até 100 caracteres por componente; preservar ordem. Sem vínculo com estoque. |

O estado inicial é **ATIVO**. Depois de arquivada, continua disponível para consulta. Para editar, restaure a ficha; os dados são mantidos.

### Acessibilidade (`acessibilidade`)

Como equipe de recursos, quero registrar recursos de acessibilidade para orientar sua utilização.

| Campo | Regra |
|---|---|
| Nome | Obrigatório. 2 a 80 caracteres. |
| Categoria | Obrigatório. Opções: Visual, Auditiva, Mobilidade, Comunicação, Outra. |
| Orientação de utilização | Obrigatório. 1 a 500 caracteres. |

O estado inicial é **ATIVO**. Depois de arquivada, continua disponível para consulta. Para editar, restaure a ficha; os dados são mantidos.

### Instituições parceiras (`parceiras`)

Como equipe de recursos, quero manter fichas de instituições parceiras para consultar modalidades de apoio e contatos.

| Campo | Regra |
|---|---|
| Nome | Obrigatório. 2 a 120 caracteres. |
| Modalidade de apoio | Obrigatório. Opções: Divulgação, Cultural, Institucional. |
| Informações de contato | Opcional. 0 a 300 caracteres. |

O estado inicial é **ATIVO**. Depois de arquivada, continua disponível para consulta. Para editar, restaure a ficha; os dados são mantidos.

## Conteúdo — Victor

### Materiais de apoio (`materiais`)

Como organizadora de conteúdo, quero manter e publicar links de apoio para orientar a consulta da comunidade.

| Campo | Regra |
|---|---|
| Título | Obrigatório. 3 a 100 caracteres. |
| Endereço do material | Obrigatório. Sem limite de comprimento definido na base. URL absoluta HTTP/HTTPS com host. |
| Descrição | Opcional. 0 a 300 caracteres. |

Começa **OCULTO**. Publicação manual torna **VISÍVEL** no portal; ocultar remove dessa consulta. Arquivar preserva dados e bloqueia edição. Restaurar retorna **OCULTO**, exigindo nova publicação.

### Guias de preparação (`guias`)

Como organizadora de conteúdo, quero publicar guias de preparação para oferecer orientações textuais à comunidade.

| Campo | Regra |
|---|---|
| Título | Obrigatório. 3 a 100 caracteres. |
| Resumo | Opcional. 0 a 200 caracteres. |
| Instruções | Obrigatório. 10 a 4000 caracteres. |

Começa **OCULTO**. Publicação manual torna **VISÍVEL** no portal; ocultar remove dessa consulta. Arquivar preserva dados e bloqueia edição. Restaurar retorna **OCULTO**, exigindo nova publicação.

### Perguntas frequentes (`faq`)

Como organizadora de conteúdo, quero publicar perguntas frequentes para facilitar o acesso a respostas comuns.

| Campo | Regra |
|---|---|
| Pergunta | Obrigatório. 5 a 200 caracteres. |
| Resposta | Obrigatório. 5 a 2000 caracteres. |
| Assunto | Opcional. 0 a 50 caracteres. |

Começa **OCULTO**. Publicação manual torna **VISÍVEL** no portal; ocultar remove dessa consulta. Arquivar preserva dados e bloqueia edição. Restaurar retorna **OCULTO**, exigindo nova publicação.

### Comunicados (`comunicados`)

Como organizadora de conteúdo, quero publicar comunicados no mural para compartilhar informações gerais.

| Campo | Regra |
|---|---|
| Título | Obrigatório. 3 a 100 caracteres. |
| Mensagem | Obrigatório. 10 a 2000 caracteres. |
| Etiqueta informativa | Opcional. 0 a 40 caracteres. |

Começa **OCULTO**. Publicação manual torna **VISÍVEL** no portal; ocultar remove dessa consulta. Arquivar preserva dados e bloqueia edição. Restaurar retorna **OCULTO**, exigindo nova publicação.

## Operação — João Cláudio

### Tarefas (`tarefas`)

Como organizadora, quero manter tarefas e sua situação manual para acompanhar o trabalho da equipe.

| Campo | Regra |
|---|---|
| Título | Obrigatório. 3 a 100 caracteres. |
| Instruções | Opcional. 0 a 1000 caracteres. |
| Responsável declarado | Opcional. 0 a 100 caracteres. |
| Situação | Obrigatório. Opções: Pendente, Em andamento, Concluída. |

Começa **ATIVO**. Arquivar preserva os dados; **a edição continua permitida enquanto arquivado**, sem mudar a situação de negócio. Restaurar retorna ativo e mantém a situação declarada.

### Procedimentos (`procedimentos`)

Como organizadora, quero manter procedimentos textuais para documentar orientações operacionais.

| Campo | Regra |
|---|---|
| Título | Obrigatório. 3 a 100 caracteres. |
| Finalidade | Opcional. 0 a 300 caracteres. |
| Passos | Obrigatório. 1 a 2000 caracteres. |
| Situação | Obrigatório. Opções: Rascunho, Disponível. |

Começa **ATIVO**. Arquivar preserva os dados; **a edição continua permitida enquanto arquivado**, sem mudar a situação de negócio. Restaurar retorna ativo e mantém a situação declarada.

### Trilhas de estudo (`trilhas`)

Como organizadora, quero manter trilhas temáticas textuais para estruturar sugestões de estudo.

| Campo | Regra |
|---|---|
| Título | Obrigatório. 3 a 100 caracteres. |
| Objetivo | Opcional. 0 a 300 caracteres. |
| Etapas | Obrigatório. 1 a 2000 caracteres. |
| Situação | Obrigatório. Opções: Rascunho, Disponível. |

Começa **ATIVO**. Arquivar preserva os dados; **a edição continua permitida enquanto arquivado**, sem mudar a situação de negócio. Restaurar retorna ativo e mantém a situação declarada.

### Ocorrências (`ocorrencias`)

Como organizadora, quero registrar ocorrências e sua situação para manter um histórico operacional.

| Campo | Regra |
|---|---|
| Título | Obrigatório. 3 a 100 caracteres. |
| Descrição | Obrigatório. 1 a 1000 caracteres. |
| Local declarado | Opcional. 0 a 150 caracteres. |
| Situação | Obrigatório. Opções: Aberta, Em atendimento, Resolvida. |

Começa **ATIVO**. Arquivar preserva os dados; **a edição continua permitida enquanto arquivado**, sem mudar a situação de negócio. Restaurar retorna ativo e mantém a situação declarada.
