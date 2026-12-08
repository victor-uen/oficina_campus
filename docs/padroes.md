# Padrões de projeto

O enunciado pede 4 ou mais destes padrões: Iterator, Decorator, Observer, Proxy, Strategy e Template Method. O projeto adota os **seis**. Cada classe envolvida diz, no comentário do código, qual padrão segue e qual papel cumpre.

Os testes de todos os padrões estão em [`PadroesDeProjetoTest`](../aplicacao/src/test/java/br/edu/oficinacampus/aplicacao/compartilhada/PadroesDeProjetoTest.java), com um grupo por padrão. Para rodar só esses testes:

```sh
mvn -pl aplicacao -am -Dtest=PadroesDeProjetoTest test
```

| Padrão | Classes | Problema que resolve |
|---|---|---|
| [Strategy](#strategy) | `PoliticaCiclo` e as estratégias `Padrao`, `Operacao` e `Conteudo` | Cada tipo de ficha tem um ciclo de vida diferente (ativa e arquivada; oculta e visível), mas o fluxo dos serviços é o mesmo |
| [Template Method](#template-method) | `ServicoCadastro`, `MutacaoCadastro` e `RepositorioJpa` | Todos os casos de uso seguem a mesma sequência; só as regras de cada contexto mudam |
| [Decorator](#decorator) | `RepositorioObservavel` | Avisar sobre cada gravação sem mexer nos 21 adaptadores JPA |
| [Observer](#observer) | `Eventos`, `ObservadorAlteracao` e `Historico` | Quem grava não precisa conhecer quem quer saber das alterações |
| [Iterator](#iterator) | `Historico` e `Historico.Percurso` | Percorrer o histórico sem expor a estrutura interna e sem travar novas gravações |
| [Proxy](#proxy) | `RepositorioEmCache` e `OficinaRepositorioEmCache` | As oficinas são consultadas o tempo todo; evitar ler o banco a cada consulta |

Os seis padrões ficam nas camadas de aplicação e de infraestrutura (e a Strategy no domínio compartilhado). As regras de negócio dos agregados não dependem deles.

## Strategy

**Problema.** As fichas comuns ficam ativas ou arquivadas e não são editadas depois de arquivadas. Tarefas e ocorrências continuam editáveis depois de arquivadas. Conteúdos começam ocultos e podem ser publicados. Sem a Strategy, o `ServicoCadastro` teria um `if` por tipo de ficha.

**Papéis.**

| Papel | Classe |
|---|---|
| Estratégia | `PoliticaCiclo` (interface em `dominio-compartilhado`) |
| Estratégias concretas | `PoliticaCiclo.Padrao`, `PoliticaCiclo.Operacao` e `PoliticaCiclo.Conteudo` |
| Contexto | `ServicoCadastro`, que recebe a estratégia no construtor |

```java
// Cada serviço escolhe a sua estratégia; o fluxo de ServicoCadastro não muda.
super(repositorio, eventos, "materiais", new PoliticaCiclo.Conteudo());
```

**Testes.** `PadroesDeProjetoTest.Strategy` e `PoliticaCicloTest`.

## Template Method

**Problema.** Criar, editar e mudar o estado de qualquer ficha seguem a mesma ordem: conferir a versão, buscar, aplicar a mudança, conferir as regras e gravar. Só as regras mudam de um contexto para outro (agenda da oficina, vagas, vínculos).

**Papéis.**

| Papel | Classe |
|---|---|
| Classe abstrata com o método-modelo | `MutacaoCadastro.executar` (`final`): confere a versão, busca, chama `transformar` e grava |
| Classe abstrata com os fluxos | `ServicoCadastro.criar`, `editar` e `transitar` |
| Passos variáveis (ganchos) | `transformar`, `conferir` e `conferirTransicao` |
| Classes concretas | `OficinaServico` (agenda), `FichaParticipanteServico` (vagas), `InscricaoServico` e os demais serviços |

O adaptador JPA também segue o padrão: `RepositorioJpa` tem `buscar`, `listar` e `salvar` fixos, e cada adaptador concreto implementa só `dominio` e `preencher` (o mapeamento entre a tabela e o agregado).

**Testes.** `PadroesDeProjetoTest.TemplateMethod` e `CasosDeUsoTest`.

## Decorator

**Problema.** Cada gravação precisa gerar um aviso de alteração. Colocar isso em cada adaptador JPA repetiria o código 21 vezes e misturaria persistência com notificação.

**Papéis.**

| Papel | Classe |
|---|---|
| Componente | `Repositorio<T>` (porta do domínio) |
| Componente concreto | cada `...RepositorioJpa` |
| Decorador concreto | `RepositorioObservavel<T>`: mesma interface, repassa as chamadas e, depois de gravar com sucesso, publica a alteração |

`ServicoCadastro` aplica a decoração no construtor: `new RepositorioObservavel<>(repositorio, eventos, funcionalidade)`. Se a gravação falha, nada é publicado.

**Testes.** `PadroesDeProjetoTest.Decorator`.

## Observer

**Problema.** As alterações interessam a outras partes do sistema (hoje, o histórico da execução em `/api/historico`). Quem grava não deve depender delas.

**Papéis.**

| Papel | Classe |
|---|---|
| Sujeito | `Eventos`: guarda os observadores e avisa todos em `publicar` |
| Observador | `ObservadorAlteracao` (interface com `notificar`) |
| Observador concreto | `Historico` |
| Quem dispara | `RepositorioObservavel`, depois de cada gravação |

A inscrição acontece em `EventosConfiguracao`: `eventos.observar(historico)`. Um novo observador (por exemplo, envio de e-mail) entraria sem mudar nenhum serviço.

**Testes.** `PadroesDeProjetoTest.Observer`.

## Iterator

**Problema.** O histórico é guardado em uma `ArrayDeque` limitada a 100 itens e recebe alterações de várias requisições ao mesmo tempo. Quem lê não deve conhecer essa estrutura nem ser afetado por gravações durante a leitura.

**Papéis.**

| Papel | Classe |
|---|---|
| Agregado iterável | `Historico` (implementa `Iterable<Alteracao>`) |
| Iterador | `java.util.Iterator<Alteracao>` |
| Iterador concreto | `Historico.Percurso`: guarda a posição e devolve do mais recente para o mais antigo |

O percurso trabalha sobre uma cópia tirada no início, então uma alteração nova não interfere no percurso em andamento. O próprio `Historico.listar()` usa o iterador (`for (Alteracao a : this)`).

**Testes.** `PadroesDeProjetoTest.Iterator`.

## Proxy

**Problema.** As oficinas são lidas a todo momento: no portal, no calendário, na conferência de agenda de cada oficina, de equipamentos e de vagas. Cada leitura iria ao banco.

**Papéis.**

| Papel | Classe |
|---|---|
| Sujeito | `OficinaRepositorio` (porta do domínio) |
| Sujeito real | `OficinaRepositorioJpa` |
| Proxy | `RepositorioEmCache<T>` (genérico, na aplicação) e `OficinaRepositorioEmCache` (para as oficinas, na infraestrutura) |

O proxy tem a mesma interface do real e controla **quando** o real é chamado: a primeira consulta lê do banco e guarda a lista em memória; as seguintes respondem da memória. Toda gravação vai ao banco e descarta a cópia. Os métodos são `synchronized`, para que uma leitura nunca guarde uma cópia antiga depois de uma gravação. Os serviços recebem o proxy por injeção (`@Primary` em `CadastrosConfiguracao`) sem saber que ele existe.

**Diferença para o Decorator.** O Decorator acrescenta um comportamento (publicar o evento). O Proxy não acrescenta nada visível: só decide se a chamada chega ao objeto real.

**Limite.** A cópia vale para um único servidor, como o restante do controle de concorrência (ver [fccpd.md](fccpd.md)).

**Testes.** `PadroesDeProjetoTest.Proxy`. Os testes de integração e o teste de navegador usam o proxy em todas as consultas de oficinas.
