# Mapa de histórias do usuário

Versão visual interativa: abra `prototipo.html#mapa`. A interface também permite imprimir o mapa em PDF.

Persona principal: Marina, organizadora. Lucas (pessoa interessada) e Beatriz (apoio) são personas secundárias hipotéticas.

## Backbone — atividades da jornada

### Ouvir a comunidade

- **Manifestações de interesse** — Como organizadora, quero registrar interesses declarados para conhecer temas e formatos desejados, sem efetuar inscrições.
- **Participantes** — Como equipe de relacionamento, quero manter fichas declaradas de participantes para organizar contatos e interesses.
- **Sugestões** — Como equipe de relacionamento, quero registrar sugestões para preservar propostas e suas justificativas.

### Preparar a base

- **Oficinas** — Como organizadora, quero manter fichas de oficinas para apresentar propostas de aprendizagem com informações claras.
- **Instrutores** — Como organizadora, quero manter perfis informativos de instrutores para consultar suas especialidades e contatos.
- **Espaços** — Como organizadora, quero manter fichas de espaços para consultar localização e capacidade informativa.
- **Equipamentos** — Como equipe de recursos, quero manter fichas de equipamentos para consultar suas características e instruções.
- **Kits de materiais** — Como equipe de recursos, quero manter modelos de kits para registrar os materiais necessários em uma lista textual.
- **Acessibilidade** — Como equipe de recursos, quero registrar recursos de acessibilidade para orientar sua utilização.
- **Instituições parceiras** — Como equipe de recursos, quero manter fichas de instituições parceiras para consultar modalidades de apoio e contatos.

### Organizar a realização

- **Tarefas** — Como organizadora, quero manter tarefas e sua situação manual para acompanhar o trabalho da equipe.
- **Procedimentos** — Como organizadora, quero manter procedimentos textuais para documentar orientações operacionais.
- **Trilhas de estudo** — Como organizadora, quero manter trilhas temáticas textuais para estruturar sugestões de estudo.

### Orientar a comunidade

- **Materiais de apoio** — Como organizadora de conteúdo, quero manter e publicar links de apoio para orientar a consulta da comunidade.
- **Guias de preparação** — Como organizadora de conteúdo, quero publicar guias de preparação para oferecer orientações textuais à comunidade.
- **Perguntas frequentes** — Como organizadora de conteúdo, quero publicar perguntas frequentes para facilitar o acesso a respostas comuns.
- **Comunicados** — Como organizadora de conteúdo, quero publicar comunicados no mural para compartilhar informações gerais.

### Aprender e manter

- **Atendimentos** — Como equipe de relacionamento, quero registrar solicitações e respostas internas para manter o histórico de atendimento.
- **Avaliações** — Como equipe de relacionamento, quero registrar avaliações do portal para conhecer percepções sobre a experiência.
- **Ocorrências** — Como organizadora, quero registrar ocorrências e sua situação para manter um histórico operacional.

## Fatias de entrega

1. **Primeiro uso:** cadastrar e consultar uma ficha de cada conceito; buscar informações.
2. **Manutenção:** corrigir as fichas e escolher estados manuais; publicar/ocultar os conteúdos; consultar o portal.
3. **Preservação:** arquivar e restaurar fichas, respeitando a política de cada contexto.

As três fatias compõem a versão integrada. No mapa visual, cada ficha tem uma história por fatia, com ID estável. As histórias descrevem valor para a persona e se conectam às telas. A consulta pública é uma história complementar, dependente da publicação manual, e não é contabilizada como uma 21ª funcionalidade.

## Dependências e ordem de apresentação

Os documentos definem fichas sem referências obrigatórias entre agregados. Não se deve inventar um vínculo instrutor-oficina, vaga-participante ou equipamento-kit. Kits contêm descrições textuais locais. Trilhas contêm etapas textuais locais.

Apresentação: catálogo → recursos → relacionamento → operação → conteúdo → consulta pública. Esta é uma ordem narrativa entre cadastros independentes; a dependência funcional efetiva está na consulta pública após a publicação.
