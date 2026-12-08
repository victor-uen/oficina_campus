# Requisitos

Cada integrante fica responsável por quatro funcionalidades; o calendário faz parte
da parte de Cadastros, e Artur também cuida do login e das contas de acesso. A
classificação de complexidade está na tabela abaixo. Todas as funcionalidades permitem consulta. As fichas da organização
também permitem cadastro, alteração, arquivamento e restauração; sugestões e
atendimentos são enviados por Lucas no portal, com a conta da comunidade, e a
organização responde, arquiva e restaura. As inscrições também são feitas por
Lucas no portal; a organização consulta e pode cancelar.

## Complexidade por integrante

O enunciado pede, de cada integrante, 2 funcionalidades de alta complexidade, ou
1 de média e 2 de baixa, ou 4 de baixa. A mesma tabela está na aba Complexidade
de [mapa-historias.xlsx](mapa-historias.xlsx).

| Integrante | Funcionalidade | Complexidade | Justificativa |
|---|---|---|---|
| Artur Antunes | Oficinas | Alta | Conflito de espaço, instrutor e equipamento; capacidade do espaço; link obrigatório nas online e híbridas; regras de outros contextos (`RegraOficina`) |
| Artur Antunes | Contas de acesso e login | Alta | Spring Security com três papéis, senha provisória, troca no primeiro acesso e desativação |
| Artur Antunes | Instrutores | Baixa | Cadastro com validações |
| Artur Antunes | Espaços | Baixa | Cadastro com capacidade, que limita as oficinas |
| Artur Antunes | Calendário | Somente consulta | Não entra na contagem |
| Luca | Equipamentos | Média | Reserva para várias oficinas sem sobreposição de horário |
| Luca | Instituições parceiras | Baixa | Cadastro ligado a várias oficinas |
| Luca | Kits de materiais | Baixa | Lista de componentes |
| Luca | Acessibilidade | Baixa | Cadastro com categoria e orientação |
| Ricardo | Inscrições | Alta | Vaga garantida com controle de concorrência, cancelamento, nova inscrição e menu da oficina |
| Ricardo | Avaliações | Alta | Só quem participou, depois da oficina e uma vez por conta |
| Ricardo | Participantes | Média | Limite de vagas ao incluir e ao restaurar |
| Ricardo | Atendimentos | Baixa | Resposta da organização com situação |
| Victor | Materiais de apoio | Baixa | Publicar e ocultar; endereço validado |
| Victor | Guias de preparação | Baixa | Publicar e ocultar |
| Victor | Leituras complementares | Baixa | Publicar e ocultar; ordem sugerida |
| Victor | Comunicados | Baixa | Publicar e ocultar no mural |
| João Cláudio | Sugestões | Média | Enviada pelo portal; resposta com situação |
| João Cláudio | Tarefas | Baixa | Situação manual; editável depois de arquivada |
| João Cláudio | Ocorrências | Baixa | Situação manual; editável depois de arquivada |
| João Cláudio | Perguntas frequentes | Baixa | Publicar e ocultar |

Resultado: Artur e Ricardo têm 2 altas; Luca e João Cláudio têm 1 média e 3 baixas;
Victor tem 4 baixas.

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
| Organização | Marina | A primeira conta vem da configuração; as demais são criadas por outra conta de organização | Visão geral, Calendário, Cadastros (com Contas de acesso), Atividades internas, página da oficina com abas e prévia do portal |
| Apoio | Beatriz | Conta criada pela organização, com senha provisória, ligada a um instrutor | Minhas próximas oficinas (as que ela conduz, com minicalendário e checklist), Calendário, Oficinas para consulta, abas da oficina, Atendimentos e Sugestões (somente consulta). Não altera os dados principais da oficina nem as contas |
| Comunidade | Lucas | Cria a própria conta no portal | Portal com as abas Oficinas, Comunicados, Perguntas frequentes e Minhas inscrições; Participar, menu da oficina (para inscritos), Avaliar (oficinas de que participou), Sugerir uma oficina e Falar com a organização |

- Sem login, o visitante consulta as oficinas, as vagas, os conteúdos publicados e as perguntas frequentes. Para participar, avaliar, sugerir ou falar com a organização, o portal pede para entrar ou criar a conta.
- A organização não se cadastra pelo site. Contas com senha provisória precisam trocá-la no primeiro acesso; até lá, só acessam o login e as consultas públicas.
- Conta desativada não entra (401 "Esta conta está desativada") e perde a sessão aberta na próxima requisição.
- Os envios de Lucas usam rotas `/api/public/...` com a conta da comunidade e seguem as mesmas validações das fichas criadas pela organização. Essas histórias complementam as funcionalidades existentes e não são contadas como funcionalidades novas.
- O arquivo `prototipo.html` é o registro da versão apresentada em 03/11 e não é mais atualizado. A aplicação atual é a aplicação Java.

## Cadastros e Acesso (Artur Antunes)

### Oficinas (`oficinas`)

Como organizadora, quero manter oficinas com data, local, instrutores, limite de participantes e o link da reunião das oficinas online, sem conflito de agenda, para planejar a programação.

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
| Link da reunião | Obrigatório para Online e Híbrida; opcional para Presencial. Endereço completo começando com `https://` (por exemplo, um Google Meet). Até 500 caracteres. |

**Persona:** Marina. **Onde fica:** menu Cadastros.

- O limite de participantes de uma oficina presencial ou híbrida não pode passar da capacidade do espaço (400).
- Conflito de agenda (409): duas oficinas ativas com horários sobrepostos não podem usar o mesmo espaço, o mesmo instrutor ou o mesmo equipamento reservado. Uma oficina termina no horário de início mais a duração; começar exatamente quando a outra termina é permitido. Oficinas online ocupam o instrutor, mas não ocupam espaço.
- A agenda também é conferida ao editar e ao restaurar uma oficina arquivada. Oficinas arquivadas não ocupam a agenda.
- O limite não pode ficar abaixo do número de participantes ativos (409).
- A oficina é **realizada** quando o horário de término passa. Ela aparece acinzentada nas telas de Marina e no portal até ser arquivada; o portal deixa de mostrar "Participar" e mostra "Avaliar" para quem participou.
- O link da reunião aparece só para quem está inscrito, no menu da oficina. A consulta pública das oficinas não envia o link.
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

**Pelo portal (Lucas):** Como aluno, quero criar minha conta no portal e entrar com ela para me inscrever nas oficinas, avaliar e acompanhar minhas inscrições.

- O cadastro pede nome, e-mail, telefone, profissão e senha (8 a 72 caracteres, com letras e números, diferente do e-mail). A conta é sempre da comunidade e já entra em seguida.
- Lucas troca a própria senha informando a atual. "Minhas inscrições" mostra suas inscrições, avaliações, atendimentos e sugestões, com a situação e as respostas da organização.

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

### Inscrições (`inscricoes`)

Como organizadora, quero consultar as inscrições de cada oficina e cancelar uma inscrição quando preciso, liberando a vaga.

| Campo | Regra |
|---|---|
| Nome | Obrigatório. 2 a 100 caracteres. Vem da conta. |
| E-mail | Obrigatório. Formato de e-mail. Vem da conta. |
| Telefone | Obrigatório. De 8 a 15 dígitos, com DDD; aceita espaços, parênteses, hífen e "+". Vem da conta. |
| Profissão | Obrigatório. 2 a 100 caracteres. Vem da conta. |
| Oficina | Obrigatório. Ficha ativa de Oficinas. |
| Situação | Definida pelo sistema; não aparece no formulário. Opções: Confirmada, Cancelada. |

**Persona:** Marina. **Onde fica:** aba Pessoas da oficina. Beatriz consulta, mas não cancela (403).

**Pelo portal (Lucas):** Como aluno, quero me inscrever em uma oficina com vaga pelo portal, com a minha conta, e cancelar a inscrição se não puder ir.

- Lucas clica em **Participar** no cartão da oficina e confirma. O botão só aparece em oficinas ativas, que ainda não aconteceram e têm vaga; sem vaga, aparece "Vagas esgotadas". Sem login, o portal pede para entrar ou criar a conta.
- A vaga é garantida na hora: a inscrição nasce **Confirmada** e cria o participante da oficina com os dados da conta (o servidor ignora outros valores enviados). Não há aprovação da organização.
- A mesma conta não tem duas inscrições confirmadas na mesma oficina (409). Sem vaga, a inscrição é recusada com 409 "Vagas esgotadas", e nada é gravado.
- Depois de inscrito, o cartão mostra "Inscrito" e o botão **Menu da oficina**. O menu é somente consulta e reúne data e horário, local, instrutores, link da reunião (online e híbrida), materiais, guias e leituras publicados, kits e recursos de acessibilidade. Depois que a oficina acontece, o menu mostra **Avaliar**.
- **Cancelar inscrição** fica no menu da oficina e em Minhas inscrições. Lucas cancela a própria inscrição; Marina cancela qualquer uma na aba Pessoas. Cancelar muda a situação para **Cancelada**, arquiva o participante criado pela inscrição e libera a vaga. Depois de cancelar, Lucas pode se inscrever de novo se houver vaga.
- Não é possível se inscrever nem cancelar quando a oficina já aconteceu (409). Também não há inscrição em oficina arquivada (409).
- A inscrição não é cadastrada, editada nem arquivada pela organização (409); a inscrição cancelada fica no histórico.
- Duas pessoas que clicam ao mesmo tempo na última vaga não ocupam a mesma vaga: o servidor confere e grava uma inscrição por vez (ver [fccpd.md](fccpd.md)).

O estado da ficha é sempre **ATIVO**; a situação indica se a inscrição está confirmada ou cancelada.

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
- O participante criado por uma inscrição só sai pela inscrição: arquivá-lo diretamente é recusado (409, "cancele a inscrição"), e ele não é restaurado depois do cancelamento. A oficina dele também não pode ser trocada.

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
