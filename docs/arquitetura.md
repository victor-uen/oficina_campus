# Arquitetura

O sistema é um monólito modular: uma aplicação Java e um banco relacional.
A organização dos módulos usa o [SGB do professor](https://github.com/profsauloaraujo/sgb-2025-01)
como referência. Os nomes dos subdomínios correspondem ao nosso problema.

| Módulo | Responsabilidade |
|---|---|
| `pom.xml` | Reúne os módulos Maven |
| `pai` | Define versões e configuração de compilação |
| `dominio-compartilhado` | Identidade, versão, validações e contratos comuns |
| `dominio-cadastros` | Oficinas, instrutores e espaços |
| `dominio-recursos` | Equipamentos, instituições parceiras, kits e acessibilidade |
| `dominio-relacionamento` | Inscrições, participantes, avaliações e atendimentos |
| `dominio-conteudo` | Materiais, guias, leituras complementares e comunicados |
| `dominio-operacao` | Tarefas, ocorrências, sugestões e perguntas frequentes |
| `dominio-acesso` | Contas de acesso (papel, vínculo com instrutor) e regras da senha |
| `aplicacao` | Coordena os casos de uso |
| `infraestrutura` | Implementa repositórios com JPA e configura os serviços |
| `apresentacao-backend` | Recebe requisições REST e inicia o servidor |
| `apresentacao-frontend` | Interface HTML, CSS e JavaScript |

O frontend chama o backend pela mesma origem. O backend recebe um formulário,
constrói o agregado e chama o serviço de aplicação. O serviço depende de uma
interface de repositório, implementada na infraestrutura. O domínio e a aplicação
não importam Spring nem JPA.

## DDD

A especificação completa, nível a nível, está em [ddd.md](ddd.md). Resumo:

- Preliminar: problema, personas e vocabulário em [dominio.md](dominio.md).
- Estratégico: seis contextos no [modelo CML](../oficina-campus.cml); Cadastros fornece a oficina aos demais e Acesso fornece a identidade da conta a Relacionamento e Operação (*Open Host Service* / *Conformist*).
- Tático: agregados, valores e interfaces de repositório em `dominio-*`.
- Operacional: serviços, adaptadores JPA e controladores executam os casos de uso.

Cada ficha é um agregado com suas próprias validações. Os arquivos JSON de
`formularios/` descrevem as telas, a persona e os perfis em que cada tela aparece;
as regras de negócio também são verificadas nas classes do domínio.

## Vínculo entre contextos

Cadastros é o contexto fornecedor (*upstream*). Recursos, Relacionamento,
Operação e Conteúdo guardam apenas a identidade da oficina, sem referência de
objeto nem chave estrangeira entre agregados, como recomenda o DDD.

| Camada | Classe | Papel no vínculo |
|---|---|---|
| Domínio | `VinculadoOficina`, `VinculadoOficinas`, `Validacao.referencia` | O agregado expõe a identidade de uma ou de várias oficinas e valida seu formato |
| Aplicação | `ServicoVinculadoOficina` | Confere, ao criar ou trocar o vínculo, se a oficina existe e está ativa |
| Aplicação | `OficinaServico`, `ConferenciaVinculo` | A oficina confere da mesma forma o espaço e os instrutores, dentro de Cadastros |
| Aplicação | `ConferenciaOficinas` | Equipamentos e parceiras conferem as oficinas novas da lista e, no caso dos equipamentos, a sobreposição de horários |
| Aplicação | `ServicoCadastro.conferir` | Ponto de extensão chamado antes de gravar uma criação ou edição |
| Infraestrutura | coluna `oficina_id` | Guarda a identidade; os serviços de cada contexto recebem `OficinaRepositorio` |
| Apresentação | filtro `?oficina=` e campo `oficina` | Consulta por oficina e seleção da oficina nas telas |

Vínculo já existente continua válido se a oficina for arquivada depois, o que
preserva o histórico sem bloquear correções. Como não há exclusão definitiva,
nenhum vínculo aponta para uma oficina apagada.

## Agenda, vagas e oficinas realizadas

As regras que cruzam agregados ficam nos serviços de aplicação:

| Regra | Onde |
|---|---|
| Capacidade do espaço e conflito de espaço ou instrutor | `OficinaServico`, ao criar, editar e restaurar |
| Equipamento sem dois usos no mesmo horário | `FichaEquipamentoServico` (ao reservar) e `ReservaEquipamentos` (ao remarcar a oficina) |
| Limite da oficina não fica abaixo dos participantes | `LimiteParticipantes` |
| Vagas ao incluir ou restaurar participante, uma gravação por vez (`synchronized`) | `FichaParticipanteServico.exigirVaga` |
| Inscrição confirmada na hora, com vaga; cancelar libera a vaga | `InscricaoServico.inscrever` (cria o participante) e `cancelar` (arquiva o participante) |
| Participante de uma inscrição só sai pela inscrição | `FichaParticipanteServico.conferirTransicao` |
| Link da reunião obrigatório em oficinas online e híbridas | `OficinaServico.conferir`; o formato `https://` em `Oficina` |
| Avaliação só depois da oficina e, pelo portal, só de quem participou (uma por oficina) | `AvaliacaoExperienciaServico` |
| Uma inscrição confirmada por conta em cada oficina | `InscricaoServico.inscrever` |
| Resposta da organização a atendimentos e sugestões | `SolicitacaoAtendimentoServico.responder`, `SugestaoOficinaServico.responder` |
| E-mail único, papel, senha provisória e última conta de organização | `UsuarioServico` |

Cadastros não conhece os outros contextos. Ele publica a porta `RegraOficina`, e
Recursos e Relacionamento a implementam; a configuração entrega ao `OficinaServico`
as regras disponíveis (*Dependency Inversion*). Assim, Cadastros funciona sozinho e
ganha as regras de reserva e de participantes quando essas partes entram no sistema.

A data atual vem de um `Clock` (`RelogioConfiguracao`). A propriedade
`campus.agora` fixa a data em testes e demonstrações; `/api/meta` informa essa
data à interface, que acinzenta as oficinas realizadas.

## Login, perfis e portal da comunidade

O contexto Acesso tem o agregado `Usuario` (nome, e-mail, papel, instrutor, telefone,
profissão e a senha já codificada) e a `PoliticaSenha`. A aplicação (`UsuarioServico`)
depende da porta `CodificadorSenha`; a infraestrutura a implementa com o
`PasswordEncoder` do Spring Security (BCrypt). Assim, domínio e aplicação continuam
sem Spring, e a arquitetura limpa se mantém.

O Spring Security fica na apresentação (`apresentacao/acesso`):

| Classe | Papel |
|---|---|
| `SegurancaConfiguracao` | Sessão com cookie, CSRF com cookie `XSRF-TOKEN`, respostas 401/403 em JSON e as regras de cada rota |
| `Permissoes` | Quem consulta e quem altera cada tela de `/api/registros`, a partir dos perfis dos formulários |
| `ContaAtivaFiltro` | Encerra a sessão de conta desativada ou com outro papel e bloqueia quem ainda tem senha provisória |
| `AcessoControlador` | Entrar, sair, criar a conta da comunidade e trocar a senha |
| `UsuarioControlador` | Contas de acesso para a organização, com a senha provisória no cabeçalho `Senha-Provisoria` |
| `ContaAtual`, `MinhasInscricoesControlador` | Conta da sessão, o que Lucas fez pelo portal e o menu da oficina (só para inscritos, com o link da reunião) |
| `ContasIniciais` (infraestrutura) | Contas de exemplo ou a primeira conta de organização, ao iniciar |

A organização não se cadastra pelo site: a primeira conta vem da configuração e as
demais são criadas por ela. Lucas cria a própria conta no portal. As consultas do
portal (`/api/public/oficinas`, `vagas`, `conteudo` e `faq`) são abertas; a consulta
das oficinas (`ComunidadeCadastrosControlador`) envia o nome do local e dos
instrutores e nunca o link da reunião. Os envios exigem a conta da comunidade, e os
controladores `ComunidadeRelacionamentoControlador` e `ComunidadeOperacaoControlador`
usam os dados da conta (por exemplo, os contatos da inscrição) e reaproveitam as
validações de cada funcionalidade.

A interface (`app.js`) sempre conversa com o servidor: os metadados chegam por
`/api/meta`, e as regras de negócio são decididas no Java. O `core.js` só confere o
formato dos campos antes do envio, para a mensagem aparecer no formulário. O
arquivo `prototipo.html` é o registro da versão de 03/11, que rodava sem servidor, e
não é mais atualizado.

A interface organiza as telas em torno da oficina: o menu tem Cadastros e
Atividades internas, e as fichas que pertencem a uma oficina aparecem nas abas
Pessoas, Recursos, Preparação e Execução da página dela. Os metadados de cada
tela (`tab`, `menu`, `create`, `edit`, `archive`, `actions`) dizem onde ela aparece e
o que a organização pode fazer. Sugestões e atendimentos chegam só pelo portal: a
organização não cria nem edita o que Lucas escreveu, mas responde, arquiva e restaura.
As inscrições também chegam só pelo portal: a organização consulta e pode cancelar.

## Padrões

O projeto adota os seis padrões do enunciado. A explicação de cada um, com os papéis
e os testes, está em [padroes.md](padroes.md).

| Padrão | Classe | Uso |
|---|---|---|
| Strategy | `PoliticaCiclo` | Define edição e mudanças de estado conforme o contexto |
| Template Method | `ServicoCadastro`, `MutacaoCadastro` e `RepositorioJpa` | Fluxo fixo; cada contexto implementa só os ganchos (vínculos, agenda e vagas) |
| Decorator | `RepositorioObservavel` | Acrescenta notificações após a gravação |
| Observer | `Eventos`, `ObservadorAlteracao` e `Historico` | Distribui alterações aos observadores |
| Iterator | `Historico.Percurso` | Percorre o histórico sem expor a estrutura interna |
| Proxy | `RepositorioEmCache` | Guarda as oficinas em memória e só lê o banco depois de uma gravação |

Além deles, `RegraOficina` aplica a inversão de dependência: Recursos e Relacionamento
acrescentam regras à agenda da oficina sem que Cadastros dependa deles.

O histórico mantém até cem eventos da execução em memória. As fichas ficam no H2
em arquivo; cada conceito possui sua entidade JPA. A versão do registro é conferida
na aplicação e por `@Version` no banco. Duas edições da mesma versão não podem
ser confirmadas. As vagas são protegidas por `synchronized` nos serviços de
participantes e de inscrições. Os testes de [FCCPD](fccpd.md) exercitam as duas
disputas por HTTP.

O professor também demonstra Angular e Vaadin. Aqui foi mantido o frontend
HTML/CSS/JavaScript existente, servido pelo backend. Essa escolha preserva a
separação entre domínio, aplicação, infraestrutura e apresentação.
