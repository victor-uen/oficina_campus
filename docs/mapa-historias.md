# Mapa de histórias do usuário

O mapa em formato de planilha (atividades nas colunas, fatias de entrega nas linhas) está em [mapa-historias.xlsx](mapa-historias.xlsx), com as abas Mapa de histórias, Histórias (uma por linha, com integrante e cenário BDD), Complexidade e Dependências. A versão visual apresentada em 03/11 continua em `prototipo.html#mapa`, como registro daquela versão.

Persona principal: Marina, administradora. Beatriz (professora, apoio) e Lucas (aluno, comunidade) são personas secundárias hipotéticas, cada uma com seu perfil de telas.

## Atividades da jornada

### Preparar a base

- **Oficinas** (Marina; Cadastros): Como organizadora, quero manter oficinas com data, local, instrutores, limite de participantes e o link da reunião das oficinas online, sem conflito de agenda, para planejar a programação.
- **Calendário** (Marina e Beatriz): Como organizadora, quero ver as oficinas em um calendário interativo, com instrutores e locais, para evitar conflitos de data e horário.
- **Instrutores** (Marina; Cadastros): Como organizadora, quero manter perfis de instrutores para escolher quem ministra cada oficina.
- **Espaços** (Marina; Cadastros): Como organizadora, quero manter os espaços com sua capacidade para escolher onde cada oficina acontece.
- **Instituições parceiras** (Marina; aba Recursos): Como equipe de recursos, quero manter as instituições parceiras e as oficinas que cada uma apoia.
- **Contas de acesso** (Marina; Cadastros): Como organizadora, quero criar as contas da equipe com uma senha provisória e desativá-las quando a pessoa sair, para controlar quem entra no sistema.
  - *Pelo portal (Lucas):* Como aluno, quero criar minha conta no portal e entrar com ela para me inscrever nas oficinas, avaliar e acompanhar minhas inscrições.
- **Equipamentos** (Marina; aba Recursos): Como equipe de recursos, quero manter os equipamentos da instituição e reservá-los para as oficinas, sem dois usos no mesmo horário.

### Ouvir a comunidade

- **Sugestões** (Marina; Atividades internas): Como organizadora, quero responder às sugestões da comunidade, indicando se estão em análise, aprovadas ou não aprovadas. Beatriz apenas consulta.
  - *Pelo portal (Lucas):* Como aluno, quero sugerir pelo portal uma oficina que ainda não existe e saber se ela foi aprovada.
- **Inscrições** (Marina; aba Pessoas): Como organizadora, quero consultar as inscrições de cada oficina e cancelar uma inscrição quando preciso, liberando a vaga. Beatriz apenas consulta.
  - *Pelo portal (Lucas):* Como aluno, quero me inscrever em uma oficina com vaga pelo portal, com a minha conta, e cancelar a inscrição se não puder ir.
  - *Pelo portal (Lucas):* Como aluno inscrito, quero abrir o menu da oficina para ver data, local, link da reunião, materiais e recursos, sem precisar pedir à organização.
  - *Pelo portal (Lucas):* Como aluno, quero ver em Minhas inscrições as minhas inscrições e as respostas da organização às minhas dúvidas e sugestões.

### Organizar a realização

- **Participantes** (Beatriz; aba Pessoas): Como equipe de relacionamento, quero manter os participantes de cada oficina, respeitando o limite de vagas.
- **Kits de materiais** (Beatriz; aba Recursos): Como equipe de recursos, quero manter o kit de materiais de cada oficina para registrar, em uma lista textual, o que precisa ser separado.
- **Acessibilidade** (Beatriz; aba Recursos): Como equipe de recursos, quero registrar os recursos de acessibilidade de cada oficina para orientar sua utilização.
- **Tarefas** (Marina; aba Execução): Como organizadora, quero manter as tarefas de cada oficina e sua situação manual para acompanhar o trabalho da equipe.

### Orientar a comunidade

- **Perguntas frequentes** (Marina; Atividades internas): Como organizadora de conteúdo, quero publicar perguntas frequentes para facilitar o acesso a respostas comuns.
- **Comunicados** (Marina; Atividades internas): Como organizadora de conteúdo, quero publicar comunicados no mural para compartilhar informações gerais.
- **Materiais de apoio** (Marina; aba Preparação): Como organizadora de conteúdo, quero publicar links de apoio de cada oficina para orientar quem vai participar.
- **Guias de preparação** (Marina; aba Preparação): Como organizadora de conteúdo, quero publicar o guia de preparação de cada oficina para orientar quem vai participar.
- **Leituras complementares** (Marina; aba Preparação): Como organizadora de conteúdo, quero indicar leituras complementares para cada oficina, em ordem sugerida, para aprofundar o estudo de quem participa.
  - *Consulta pública (Lucas):* Como aluno, quero encontrar no portal, no cartão de cada oficina, os materiais, guias e leituras publicados, além das abas Comunicados e Perguntas frequentes.

### Aprender e manter

- **Atendimentos** (Marina; Atividades internas): Como organizadora, quero responder às dúvidas enviadas pelo portal e acompanhar a situação de cada atendimento. Beatriz apenas consulta.
  - *Pelo portal (Lucas):* Como aluno, quero enviar pelo portal uma dúvida ou um problema e acompanhar a resposta da organização.
- **Avaliações** (Beatriz; aba Pessoas): Como equipe de relacionamento, quero registrar avaliações das oficinas realizadas para conhecer a percepção de quem participou.
  - *Pelo portal (Lucas):* Como aluno, quero avaliar pelo portal uma oficina de que participei, depois que ela acontecer, para contar como foi a experiência.
- **Ocorrências** (Marina; aba Execução): Como organizadora, quero registrar as ocorrências de cada oficina e sua situação para manter um histórico operacional.

## Fatias de entrega

1. **Primeiro uso:** entrar com a conta (ou criar a conta da comunidade); cadastrar e consultar uma ficha de cada conceito, ligando-a à oficina quando for o caso; inscrever-se, sugerir e avaliar pelo portal; cancelar inscrições; responder a atendimentos e sugestões.
2. **Manutenção:** corrigir as fichas e escolher estados manuais; reservar equipamentos sem conflito; publicar e ocultar conteúdos; consultar o portal e o calendário.
3. **Preservação:** arquivar e restaurar fichas, respeitando a política de cada contexto, a agenda e as vagas; desativar e reativar contas.

As três fatias compõem a versão integrada. No mapa visual, cada ficha tem uma história por fatia, com ID estável e a persona que usa a tela. As histórias do portal complementam funcionalidades existentes e não são contadas como novas funcionalidades.

## Dependências e ordem de apresentação

| Conceito | Depende de |
|---|---|
| Instrutores, Espaços | Nenhum: são a base dos cadastros |
| Oficinas e Calendário | Instrutores (ao menos um) e Espaços (exceto online), ativos; capacidade do espaço |
| Equipamentos, Instituições parceiras | Nenhum para existir; ligam-se a várias oficinas (equipamentos sem conflito de horário) |
| Kits, Acessibilidade | Uma oficina ativa |
| Inscrições | Uma oficina ativa, não realizada e com vaga; a inscrição cria o participante |
| Participantes | Uma oficina ativa com vaga |
| Avaliações | Uma oficina ativa já realizada |
| Materiais, Guias, Leituras, Tarefas, Ocorrências | Uma oficina ativa |
| Contas de acesso | Nenhum; contas de apoio podem se ligar a um instrutor ativo |
| Ações do portal (inscrição, avaliação, atendimento, sugestão) | Uma conta da comunidade; a avaliação exige ter participado da oficina |
| Atendimentos, Sugestões, Comunicados, Perguntas frequentes | Nenhum |
| Portal da comunidade | Oficinas ativas, vagas e conteúdos publicados manualmente |

Apresentação: Cadastros e Acesso (Artur), Recursos (Luca), Relacionamento (Ricardo), Conteúdo (Victor) e Operação (João Cláudio). Instrutores e espaços vêm primeiro porque a oficina depende deles; a oficina vem antes dos demais contextos porque as fichas deles dependem dela.
