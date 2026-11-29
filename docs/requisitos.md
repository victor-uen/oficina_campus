# Requisitos

Cada integrante fica responsável por quatro funcionalidades; o calendário faz parte
da parte de Cadastros, e Artur também cuida do login e das contas de acesso. A
classificação de complexidade é a proposta do grupo e depende da avaliação do
professor. Todas as funcionalidades permitem consulta. As fichas da organização
também permitem cadastro, alteração, arquivamento e restauração; sugestões e
atendimentos são enviados por Lucas no portal, com a conta da comunidade, e a
organização responde, arquiva e restaura.

Textos são normalizados retirando espaços nas extremidades. Campos opcionais
podem ficar vazios; números opcionais podem ser nulos. Nomes e títulos não
precisam ser únicos. Uma edição deve informar a versão recebida na consulta;
versões antigas são recusadas com conflito, sem modificar a ficha.

As histórias abaixo usam as personas de [dominio.md](dominio.md). Os cenários
automatizados ficam em `apresentacao-backend/src/test/resources/features/<contexto>/`.

## Regras comuns

### Vínculo com a oficina

A oficina é o conceito central. As fichas que existem por causa de uma oficina
guardam a identidade dela no campo **Oficina**, sempre obrigatório, e aparecem nas
abas da página da oficina. Equipamentos e instituições parceiras são cadastros
gerais que se relacionam com várias oficinas.

| Situação | Regra |
|---|---|
| Criar ficha com oficina | A oficina precisa existir (senão, 400) e estar ativa (senão, 409). |
| Editar ficha mantendo a oficina | Permitido, mesmo que a oficina tenha sido arquivada depois. |
| Editar ficha trocando a oficina | A nova oficina precisa existir e estar ativa. |
| Arquivar uma oficina | Permitido. As fichas ligadas mantêm o vínculo e continuam consultáveis. |
| Consulta por oficina | `GET /api/registros/{modulo}?oficina={id}` lista as fichas da oficina (também para equipamentos e parceiras). |

A oficina segue a mesma regra para o espaço e os instrutores. Não há exclusão
definitiva, então um vínculo nunca aponta para um registro apagado.

### Perfis e login

Cada pessoa entra com e-mail e senha. O papel da conta define o perfil de telas,
e o servidor confere a permissão de cada rota (401 sem login, 403 sem permissão).

| Perfil | Persona | Como ganha acesso | Telas |
|---|---|---|---|
| Organização | Marina | A primeira conta vem da configuração; as demais são criadas por outra conta de organização | Visão geral, Calendário, Cadastros (com Contas de acesso), Atividades internas, página da oficina com abas, apresentação e prévia do portal |
| Apoio | Beatriz | Conta criada pela organização, com senha provisória, ligada a um instrutor | Minhas próximas oficinas (as que ela conduz, com minicalendário e checklist), Calendário, Oficinas para consulta, abas da oficina, Atendimentos e Sugestões (somente consulta). Não altera os dados principais da oficina nem as contas |
| Comunidade | Lucas | Cria a própria conta no portal | Portal com as abas Oficinas, Comunicados, Perguntas frequentes e Minhas inscrições; Tenho interesse, Avaliar (oficinas de que participou), Sugerir uma oficina e Falar com a organização |

- Sem login, o visitante consulta as oficinas, as vagas, os conteúdos publicados e as perguntas frequentes. Para manifestar interesse, avaliar, sugerir ou falar com a organização, o portal pede para entrar ou criar a conta.
- A organização não se cadastra pelo site. Contas com senha provisória precisam trocá-la no primeiro acesso; até lá, só acessam o login e as consultas públicas.
- Conta desativada não entra (401 "Esta conta está desativada") e perde a sessão aberta na próxima requisição.
- Os envios de Lucas usam rotas `/api/public/...` com a conta da comunidade e seguem as mesmas validações das fichas criadas pela organização. Essas histórias complementam as funcionalidades existentes e não são contadas como funcionalidades novas.
- O protótipo (`prototipo.html`) roda sem servidor: nele, o seletor "Ver como" substitui o login.

## Cadastros e Acesso (Artur Antunes)

### Oficinas (`oficinas`)

Como organizadora, quero manter oficinas com data, local, instrutores e limite de participantes, sem conflito de agenda, para planejar a programação.

| Campo | Regra |
|---|---|
| Título | Obrigatório. 1 a 100 caracteres. |
| Apresentação | Obrigatório. 1 a 2000 caracteres. |
| Modalidade | Obrigatório. Opções: Presencial, Online, Híbrida. |
| Duração em minutos | Obrigatório. Inteiro de 1 a 480. |
| Limite de participantes | Obrigatório. Inteiro de 1 a 1000. |
| Data e horário | Obrigatório. Data e horário de início válidos (AAAA-MM-DDTHH:MM). |
| Espaço | Espaço ativo do cadastro de Espaços. Obrigatório para Presencial e Híbrida; opcional para Online. |
| Instrutores | Obrigatório. Uma ou mais fichas ativas de Instrutores, sem repetição. |

**Persona:** Marina. **Onde fica:** menu Cadastros.

- O limite de participantes de uma oficina presencial ou híbrida não pode passar da capacidade do espaço (400).
- Conflito de agenda (409): duas oficinas ativas com horários sobrepostos não podem usar o mesmo espaço, o mesmo instrutor ou o mesmo equipamento reservado. Uma oficina termina no horário de início mais a duração; começar exatamente quando a outra termina é permitido. Oficinas online ocupam o instrutor, mas não ocupam espaço.
- A agenda também é conferida ao editar e ao restaurar uma oficina arquivada. Oficinas arquivadas não ocupam a agenda.
- O limite não pode ficar abaixo do número de participantes ativos (409).
- A oficina é **realizada** quando o horário de término passa. Ela aparece acinzentada nas telas de Marina e no portal até ser arquivada; o portal desativa "Tenho interesse" e mostra "Avaliar".
- Enquanto ativa, aparece no portal com as vagas restantes. Arquivar a retira do portal e do calendário e impede novos vínculos; as fichas já ligadas a ela são preservadas.

O estado inicial é **ATIVO**. Depois de arquivada, a ficha continua disponível para consulta. Para editar, restaure a ficha; os dados são mantidos.

### Calendário

Como organizadora, quero ver as oficinas em um calendário interativo, com instrutores e locais, para evitar conflitos de data e horário.

- Mostra, mês a mês, as oficinas ativas com horário, título, local e instrutores; as realizadas aparecem acinzentadas.
- Clicar em uma oficina abre a página dela. Marina pode criar uma oficina a partir de um dia do calendário.
- Abaixo da grade, a agenda do mês lista as mesmas oficinas, também usada em telas estreitas.
- O calendário não guarda dados próprios: ele é uma consulta das oficinas. Os conflitos são recusados ao salvar a oficina ou a reserva de equipamento.

**Persona:** Marina e Beatriz. **Depende de:** Oficinas.

### Instrutores (`instrutores`)

Como organizadora, quero manter perfis de instrutores para escolher quem ministra cada oficina.

| Campo | Regra |
|---|---|
| Nome | Obrigatório. 1 a 100 caracteres. |
| Apresentação | Obrigatório. 1 a 2000 caracteres. |
| Especialidade | Obrigatório. 1 a 150 caracteres. |
| Contato profissional | Opcional. 0 a 254 caracteres. |

**Persona:** Marina. **Onde fica:** menu Cadastros.

- Na consulta de um instrutor aparecem as oficinas que ele ministra.

O estado inicial é **ATIVO**. Depois de arquivada, a ficha continua disponível para consulta. Para editar, restaure a ficha; os dados são mantidos.

### Espaços (`espacos`)

Como organizadora, quero manter os espaços com sua capacidade para escolher onde cada oficina acontece.

| Campo | Regra |
|---|---|
| Nome | Obrigatório. 1 a 100 caracteres. |
| Localização | Obrigatório. 1 a 200 caracteres. |
| Descrição | Opcional. 0 a 2000 caracteres. |
| Capacidade | Obrigatório. Inteiro de 1 a 1000. |

**Persona:** Marina. **Onde fica:** menu Cadastros.

- A capacidade limita as oficinas presenciais e híbridas que usam o espaço. Reduzir a capacidade depois é permitido: as oficinas ativas com limite acima da nova capacidade mostram o alerta "Limite acima da capacidade do espaço" e precisam de ajuste na próxima edição.

O estado inicial é **ATIVO**. Depois de arquivada, a ficha continua disponível para consulta. Para editar, restaure a ficha; os dados são mantidos.

### Contas de acesso (`usuarios`)

Como organizadora, quero criar as contas da equipe com uma senha provisória e desativá-las quando a pessoa sair, para controlar quem entra no sistema.

| Campo | Regra |
|---|---|
| Nome | Obrigatório. 2 a 100 caracteres. |
| E-mail | Obrigatório. Formato de e-mail; não se repete entre contas (409). Guardado em minúsculas. |
| Papel | Obrigatório. Opções: Organização, Apoio, Comunidade. A organização cria somente contas de Organização e de Apoio. |
| Instrutor | Opcional. Ficha ativa de Instrutores; somente em contas de Apoio. |
| Telefone | Opcional para a equipe; obrigatório nas contas da comunidade. De 8 a 15 dígitos, com DDD. |
| Profissão | Opcional para a equipe; obrigatória nas contas da comunidade. 2 a 100 caracteres. |

**Persona:** Marina. **Onde fica:** menu Cadastros. Beatriz e Lucas não veem esta tela (403).

- Ao criar a conta, o sistema gera uma **senha provisória** de 10 caracteres e a mostra uma única vez. A pessoa troca a senha no primeiro acesso. A senha só é guardada codificada (BCrypt).
- **Redefinir senha** gera nova senha provisória e invalida a anterior. Contas da comunidade trocam a senha pelo próprio portal.
- Editar a conta não muda a senha. Uma conta da comunidade não muda de papel, e contas da equipe não viram contas da comunidade (409).
- **Desativar** (arquivar) impede o login e encerra a sessão aberta; **Reativar** (restaurar) devolve o acesso com a mesma senha. Marina não desativa a própria conta, e sempre resta uma conta de organização ativa (409).
- Uma conta de apoio ligada a um instrutor mostra a Beatriz somente as oficinas daquele instrutor em Minhas próximas oficinas.

**Pelo portal (Lucas):** Como aluno, quero criar minha conta no portal e entrar com ela para manifestar interesse, avaliar e acompanhar minhas inscrições.

- O cadastro pede nome, e-mail, telefone, profissão e senha (8 a 72 caracteres, com letras e números, diferente do e-mail). A conta é sempre da comunidade e já entra em seguida.
- Lucas troca a própria senha informando a atual. "Minhas inscrições" mostra seus interesses, avaliações, atendimentos e sugestões, com a situação e as respostas da organização.

O estado inicial é **ATIVO**. Arquivada, a conta fica desativada e continua disponível para consulta.

## Recursos (Luca)

### Equipamentos (`equipamentos`)

Como equipe de recursos, quero manter os equipamentos da instituição e reservá-los para as oficinas, sem dois usos no mesmo horário.

| Campo | Regra |
|---|---|
| Nome | Obrigatório. 2 a 80 caracteres. |
| Tipo | Obrigatório. Opções: Audiovisual, Informática, Ferramenta, Outro. |
| Instruções de uso | Opcional. 0 a 500 caracteres. |
| Reservado para | Opcional. Nenhuma ou várias fichas ativas de Oficinas, sem repetição. |

**Persona:** Marina. **Onde fica:** aba Recursos da oficina e menu Atividades internas. Beatriz também usa esta tela.

- O equipamento é um cadastro geral da instituição (menu Atividades internas) e pode ser reservado para várias oficinas.
- Na aba Recursos de uma oficina, "Reservar equipamento" acrescenta a oficina ao equipamento, e "Cancelar reserva" a remove.
- Conflito de agenda (409): o mesmo equipamento não pode estar reservado para duas oficinas ativas em horários sobrepostos. Remarcar ou restaurar uma oficina também confere as reservas.

O estado inicial é **ATIVO**. Depois de arquivada, a ficha continua disponível para consulta. Para editar, restaure a ficha; os dados são mantidos.

### Instituições parceiras (`parceiras`)

Como equipe de recursos, quero manter as instituições parceiras e as oficinas que cada uma apoia.

| Campo | Regra |
|---|---|
| Nome | Obrigatório. 2 a 120 caracteres. |
| Modalidade de apoio | Obrigatório. Opções: Divulgação, Cultural, Institucional. |
| Informações de contato | Opcional. 0 a 300 caracteres. |
| Oficinas apoiadas | Opcional. Nenhuma ou várias fichas ativas de Oficinas, sem repetição. |

**Persona:** Marina. **Onde fica:** aba Recursos da oficina e menu Cadastros. Beatriz também usa esta tela.

- A instituição é um cadastro geral (menu Cadastros) e pode apoiar várias oficinas.
- Na aba Recursos de uma oficina, "Adicionar instituição" acrescenta a oficina às apoiadas, e "Remover apoio" a retira.

O estado inicial é **ATIVO**. Depois de arquivada, a ficha continua disponível para consulta. Para editar, restaure a ficha; os dados são mantidos.

### Kits de materiais (`kits`)

Como equipe de recursos, quero manter o kit de materiais de cada oficina para registrar, em uma lista textual, o que precisa ser separado.

| Campo | Regra |
|---|---|
| Nome | Obrigatório. 2 a 80 caracteres. |
| Finalidade | Opcional. 0 a 300 caracteres. |
| Componentes | Obrigatório. Lista com pelo menos um item, cada um com até 100 caracteres. |
| Oficina | Obrigatório. Ficha ativa de Oficinas. |

**Persona:** Beatriz. **Onde fica:** aba Recursos da oficina.

- Aparece na aba Recursos da oficina.

O estado inicial é **ATIVO**. Depois de arquivada, a ficha continua disponível para consulta. Para editar, restaure a ficha; os dados são mantidos.

### Acessibilidade (`acessibilidade`)

Como equipe de recursos, quero registrar os recursos de acessibilidade de cada oficina para orientar sua utilização.

| Campo | Regra |
|---|---|
| Nome | Obrigatório. 2 a 80 caracteres. |
| Categoria | Obrigatório. Opções: Visual, Auditiva, Mobilidade, Comunicação, Outra. |
| Orientação de utilização | Obrigatório. 1 a 500 caracteres. |
| Oficina | Obrigatório. Ficha ativa de Oficinas. |

**Persona:** Beatriz. **Onde fica:** aba Recursos da oficina.

- Aparece na aba Recursos da oficina.

O estado inicial é **ATIVO**. Depois de arquivada, a ficha continua disponível para consulta. Para editar, restaure a ficha; os dados são mantidos.

## Relacionamento (Ricardo)

### Manifestações de interesse (`interesses`)

Como organizadora, quero aceitar ou recusar as manifestações de interesse; ao aceitar, o participante entra na oficina.

| Campo | Regra |
|---|---|
| Nome | Obrigatório. 2 a 100 caracteres. |
| E-mail | Obrigatório. Formato de e-mail; não confirma existência nem exclusividade. |
| Telefone | Obrigatório. De 8 a 15 dígitos, com DDD; aceita espaços, parênteses, hífen e "+". |
| Profissão | Obrigatório. 2 a 100 caracteres. |
| Oficina | Obrigatório. Ficha ativa de Oficinas. |
| Situação | Definida pelo sistema; não aparece no formulário. Opções: Pendente, Aceita, Recusada. |

**Persona:** Marina. **Onde fica:** aba Pessoas da oficina. Beatriz também usa esta tela.

**Pelo portal (Lucas):** Como aluno, quero manifestar interesse em uma oficina pelo portal, com a minha conta, para ser incluído como participante.

- Lucas envia pelo botão "Tenho interesse" no cartão da oficina. Sem login, o portal pede para entrar ou criar a conta. Nome, e-mail, telefone e profissão vêm da conta (o servidor ignora outros valores enviados). Depois do envio, a tela avisa que ele receberá mais informações por e-mail (não há envio real).
- A mesma conta não manifesta interesse duas vezes na mesma oficina enquanto o pedido estiver pendente ou aceito (409); depois de recusado, pode pedir de novo. O cartão mostra a situação do interesse, e Minhas inscrições também.
- A manifestação começa **Pendente**. Não é cadastrada nem editada pela organização: Marina ou Beatriz, na aba Pessoas da oficina, escolhem **Aceitar** ou **Recusar**.
- Aceitar inclui a pessoa como participante da oficina, com os mesmos dados, e muda a situação para **Aceita**. Recusar muda para **Recusada**. Uma manifestação aceita ou recusada não muda mais de situação (409).
- Não é possível manifestar interesse nem aceitar quando a oficina está arquivada, já aconteceu ou não tem vagas (409). No portal, o botão fica desativado com o texto "Vagas esgotadas".

O estado inicial é **ATIVO**, com situação **Pendente**. Arquivar preserva a manifestação; para aceitar ou recusar, ela precisa estar ativa.

### Participantes (`participantes`)

Como equipe de relacionamento, quero manter os participantes de cada oficina, respeitando o limite de vagas.

| Campo | Regra |
|---|---|
| Nome | Obrigatório. 2 a 100 caracteres. |
| E-mail | Obrigatório. Formato de e-mail; não confirma existência nem exclusividade. |
| Telefone | Obrigatório. De 8 a 15 dígitos, com DDD; aceita espaços, parênteses, hífen e "+". |
| Profissão | Obrigatório. 2 a 100 caracteres. |
| Observações | Opcional. 0 a 500 caracteres. |
| Oficina | Obrigatório. Ficha ativa de Oficinas. |

**Persona:** Beatriz. **Onde fica:** aba Pessoas da oficina.

- As vagas ocupadas são os participantes ativos. Um novo participante, a troca de oficina ou a restauração exigem vaga (409 "Vagas esgotadas").
- Arquivar um participante libera a vaga. Aparece na aba Pessoas da oficina.

O estado inicial é **ATIVO**. Depois de arquivada, a ficha continua disponível para consulta. Para editar, restaure a ficha; os dados são mantidos.

### Avaliações (`avaliacoes`)

Como equipe de relacionamento, quero registrar avaliações das oficinas realizadas para conhecer a percepção de quem participou.

| Campo | Regra |
|---|---|
| Nota | Obrigatório. Inteiro de 1 a 5. |
| Aspecto | Obrigatório. Opções: Conteúdo da oficina, Condução do instrutor, Organização e espaço. |
| Comentário | Obrigatório. 5 a 500 caracteres. |
| Nome opcional | Opcional. 2 a 100 caracteres. |
| Oficina | Obrigatório. Ficha ativa de Oficinas. |

**Persona:** Beatriz. **Onde fica:** aba Pessoas da oficina.

**Pelo portal (Lucas):** Como aluno, quero avaliar pelo portal uma oficina de que participei, depois que ela acontecer, para contar como foi a experiência.

- Só é aceita depois que a oficina acontece (409 antes do término). Aparece na aba Pessoas da oficina.
- Pelo portal, só avalia quem é participante ativo da oficina (pelo e-mail da conta) e uma única vez por oficina (409). No portal, "Avaliar" aparece apenas nas oficinas realizadas de que Lucas participou; depois do envio, o cartão mostra "Avaliação enviada". Se a organização editar a avaliação, a conta que avaliou é preservada.

O estado inicial é **ATIVO**. Depois de arquivada, a ficha continua disponível para consulta. Para editar, restaure a ficha; os dados são mantidos.

### Atendimentos (`atendimentos`)

Como organizadora, quero responder às dúvidas enviadas pelo portal e acompanhar a situação de cada atendimento.

| Campo | Regra |
|---|---|
| Assunto | Obrigatório. 5 a 120 caracteres. |
| Descrição | Obrigatório. 10 a 1000 caracteres. |
| Categoria | Obrigatório. Opções: Dúvida, Problema no portal, Outro. |
| Situação | Definida pela organização ao responder. Opções: Aberto (inicial), Respondido, Encerrado. |
| Resposta | Escrita pela organização ao responder. 5 a 1000 caracteres. |

**Persona:** Marina. **Onde fica:** menu Atividades internas. Envio feito pelo portal; Marina responde e Beatriz apenas consulta.

**Pelo portal (Lucas):** Como aluno, quero enviar pelo portal uma dúvida ou um problema e acompanhar a resposta da organização.

- Lucas envia, com a conta da comunidade, pelo botão "Atendimento", no topo do portal, ou "Tirar uma dúvida", no destaque da página. O formulário "Falar com a organização" pede assunto, descrição e categoria. O atendimento começa **Aberto** e sem resposta.
- A organização não cadastra nem edita o que Lucas escreveu (409). Marina **responde**, escolhendo a situação (Respondido ou Encerrado) e escrevendo a resposta; pode responder de novo para atualizar. Resposta vazia ou situação inválida é recusada (400).
- Lucas lê a situação e a resposta em Minhas inscrições. Beatriz consulta, mas não responde (403). A tela inicial de Beatriz mostra quantos atendimentos foram recebidos.

O estado inicial é **ATIVO**. Arquivar preserva o atendimento; para responder, ele precisa estar ativo (409).

## Conteúdo (Victor)

### Materiais de apoio (`materiais`)

Como organizadora de conteúdo, quero publicar links de apoio de cada oficina para orientar quem vai participar.

| Campo | Regra |
|---|---|
| Título | Obrigatório. 3 a 100 caracteres. |
| Endereço do material | Obrigatório. URL HTTP ou HTTPS com host. |
| Descrição | Opcional. 0 a 300 caracteres. |
| Oficina | Obrigatório. Ficha ativa de Oficinas. |

**Persona:** Marina. **Onde fica:** aba Preparação da oficina. Beatriz também usa esta tela.

- Material de apoio é um **link**. Aparece na aba Preparação e, quando publicado, no cartão da oficina no portal.

O estado inicial é **OCULTO**. A publicação é manual: só fichas **VISÍVEIS** aparecem no portal. Restaurar uma ficha arquivada a devolve como oculta.

### Guias de preparação (`guias`)

Como organizadora de conteúdo, quero publicar o guia de preparação de cada oficina para orientar quem vai participar.

| Campo | Regra |
|---|---|
| Título | Obrigatório. 3 a 100 caracteres. |
| Resumo | Opcional. 0 a 200 caracteres. |
| Instruções | Obrigatório. 10 a 4000 caracteres. |
| Oficina | Obrigatório. Ficha ativa de Oficinas. |

**Persona:** Marina. **Onde fica:** aba Preparação da oficina. Beatriz também usa esta tela.

- Aparece na aba Preparação e, quando publicado, no cartão da oficina no portal.

O estado inicial é **OCULTO**. A publicação é manual: só fichas **VISÍVEIS** aparecem no portal. Restaurar uma ficha arquivada a devolve como oculta.

### Leituras complementares (`leituras`)

Como organizadora de conteúdo, quero indicar leituras complementares para cada oficina, em ordem sugerida, para aprofundar o estudo de quem participa.

| Campo | Regra |
|---|---|
| Título | Obrigatório. 3 a 150 caracteres. |
| Autor | Obrigatório. 2 a 150 caracteres. |
| Tipo | Obrigatório. Opções: Livro, Capítulo, Artigo, Outro. |
| Trecho indicado | Opcional. 0 a 150 caracteres. |
| Obrigatoriedade | Obrigatório. Opções: Obrigatória, Opcional. |
| Ordem sugerida | Obrigatório. Inteiro de 1 a 50. |
| Oficina | Obrigatório. Ficha ativa de Oficinas. |

**Persona:** Marina. **Onde fica:** aba Preparação da oficina. Beatriz também usa esta tela.

- Diferente do material de apoio, a leitura indica um livro, capítulo ou artigo, com autor, trecho, obrigatoriedade e ordem sugerida. Aparece na aba Preparação, em ordem, e, quando publicada, no cartão da oficina no portal.

O estado inicial é **OCULTO**. A publicação é manual: só fichas **VISÍVEIS** aparecem no portal. Restaurar uma ficha arquivada a devolve como oculta.

### Comunicados (`comunicados`)

Como organizadora de conteúdo, quero publicar comunicados no mural para compartilhar informações gerais.

| Campo | Regra |
|---|---|
| Título | Obrigatório. 3 a 100 caracteres. |
| Mensagem | Obrigatório. 10 a 2000 caracteres. |
| Etiqueta informativa | Opcional. 0 a 40 caracteres. |

**Persona:** Marina. **Onde fica:** menu Atividades internas.

- Quando publicados, aparecem na aba Comunicados do portal.

O estado inicial é **OCULTO**. A publicação é manual: só fichas **VISÍVEIS** aparecem no portal. Restaurar uma ficha arquivada a devolve como oculta.

## Operação (João Cláudio)

### Tarefas (`tarefas`)

Como organizadora, quero manter as tarefas de cada oficina e sua situação manual para acompanhar o trabalho da equipe.

| Campo | Regra |
|---|---|
| Título | Obrigatório. 3 a 100 caracteres. |
| Instruções | Opcional. 0 a 1000 caracteres. |
| Responsável declarado | Opcional. 0 a 100 caracteres. |
| Situação | Obrigatório. Opções: Pendente, Em andamento, Concluída. |
| Oficina | Obrigatório. Ficha ativa de Oficinas. |

**Persona:** Marina. **Onde fica:** aba Execução da oficina. Beatriz também usa esta tela.

- Aparece na aba Execução e no checklist de Beatriz enquanto não estiver concluída.

O estado inicial é **ATIVO**. Mesmo arquivada, a ficha continua editável, para registrar o desfecho da situação.

### Ocorrências (`ocorrencias`)

Como organizadora, quero registrar as ocorrências de cada oficina e sua situação para manter um histórico operacional.

| Campo | Regra |
|---|---|
| Título | Obrigatório. 3 a 100 caracteres. |
| Descrição | Obrigatório. 1 a 1000 caracteres. |
| Local declarado | Opcional. 0 a 150 caracteres. |
| Situação | Obrigatório. Opções: Aberta, Em atendimento, Resolvida. |
| Oficina | Obrigatório. Ficha ativa de Oficinas. |

**Persona:** Marina. **Onde fica:** aba Execução da oficina. Beatriz também usa esta tela.

- Aparece na aba Execução e no checklist de Beatriz enquanto não estiver resolvida.

O estado inicial é **ATIVO**. Mesmo arquivada, a ficha continua editável, para registrar o desfecho da situação.

### Sugestões (`sugestoes`)

Como organizadora, quero responder às sugestões da comunidade, indicando se estão em análise, aprovadas ou não aprovadas.

| Campo | Regra |
|---|---|
| Título | Obrigatório. 5 a 100 caracteres. Uma única linha. |
| Descrição | Obrigatório. 10 a 500 caracteres. |
| Justificativa | Obrigatório. 10 a 500 caracteres. |
| Público pretendido | Obrigatório. Opções: Iniciantes, Intermediários, Público geral. |
| Situação | Definida pela organização ao responder. Opções: Recebida (inicial), Em análise, Aprovada, Não aprovada. |
| Resposta | Escrita pela organização ao responder. 5 a 1000 caracteres. |

**Persona:** Marina. **Onde fica:** menu Atividades internas. Envio feito pelo portal; Marina responde e Beatriz apenas consulta.

**Pelo portal (Lucas):** Como aluno, quero sugerir pelo portal uma oficina que ainda não existe e saber se ela foi aprovada.

- Lucas envia, com a conta da comunidade, pelo botão "Sugerir uma oficina" do portal. A sugestão começa **Recebida** e sem resposta.
- A organização não cadastra nem edita o que Lucas escreveu (409). Marina **responde**, escolhendo a situação (Em análise, Aprovada ou Não aprovada) e escrevendo a resposta. Resposta vazia ou situação inválida é recusada (400).
- Lucas acompanha a situação e a resposta em Minhas inscrições. Beatriz consulta, mas não responde (403).

O estado inicial é **ATIVO**. Arquivar preserva a sugestão; para responder, ela precisa estar ativa (409).

### Perguntas frequentes (`faq`)

Como organizadora de conteúdo, quero publicar perguntas frequentes para facilitar o acesso a respostas comuns.

| Campo | Regra |
|---|---|
| Pergunta | Obrigatório. 5 a 200 caracteres. |
| Resposta | Obrigatório. 5 a 2000 caracteres. |
| Assunto | Opcional. 0 a 50 caracteres. |

**Persona:** Marina. **Onde fica:** menu Atividades internas.

- Quando publicadas, aparecem na aba Perguntas frequentes do portal.

O estado inicial é **OCULTO**. A publicação é manual: só fichas **VISÍVEIS** aparecem no portal. Restaurar uma ficha arquivada a devolve como oculta.
