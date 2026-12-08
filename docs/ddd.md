# DDD: especificação do domínio

Este documento organiza o projeto nos quatro níveis do DDD pedidos no enunciado. Cada nível aponta para o artefato ou o código que o implementa e para os testes que o verificam.

| Nível | Pergunta que responde | Onde está |
|---|---|---|
| [Preliminar](#preliminar) | Qual é o problema e como as pessoas falam dele? | [dominio.md](dominio.md) |
| [Estratégico](#estrategico) | Como o problema se divide e como as partes se relacionam? | [oficina-campus.cml](../oficina-campus.cml) |
| [Tático](#tatico) | Quais são os agregados, valores, repositórios e serviços de cada parte? | módulos `dominio-*` e `aplicacao` |
| [Operacional](#operacional) | Como o modelo vira um sistema executável e testado? | `infraestrutura`, `apresentacao-*` e os testes |

<a id="preliminar"></a>
## 1. Nível preliminar

**Problema.** Uma instituição oferece oficinas acadêmicas e precisa montar a programação sem conflito de agenda, controlar as vagas e as inscrições e reunir o que cada oficina precisa (recursos, conteúdos, tarefas), além de ouvir a comunidade.

**Personas.**

| Persona | Perfil | Objetivo |
|---|---|---|
| Marina | Organização | Montar a programação, acompanhar inscrições, responder à comunidade |
| Beatriz | Apoio (instrutora) | Preparar recursos e conteúdos das próprias oficinas |
| Lucas | Comunidade | Encontrar oficinas com vaga, se inscrever, se preparar e avaliar |

**Linguagem onipresente.** O glossário completo está em [dominio.md](dominio.md). Os mesmos termos aparecem nas telas, nos cenários do Cucumber e no código (classes, métodos e mensagens de erro):

| Termo | No código |
|---|---|
| Oficina | `Oficina` |
| Inscrição, Participar, Cancelar inscrição | `Inscricao`, `InscricaoServico.inscrever` e `cancelar` |
| Vagas esgotadas | `FichaParticipanteServico.exigirVaga` |
| Oficina realizada | `Oficina.realizada` |
| Conflito de agenda | `Oficina.sobrepoe` e `OficinaServico` |
| Publicar, ocultar | `PoliticaCiclo.Conteudo` |
| Menu da oficina | `MinhasInscricoesControlador.menu` |

<a id="estrategico"></a>
## 2. Nível estratégico

### Subdomínios

| Subdomínio | Tipo | Por quê |
|---|---|---|
| Cadastros | **Principal** (*core*) | A programação sem conflito de agenda é o motivo de o sistema existir |
| Relacionamento | **Principal** (*core*) | Inscrição com vaga garantida e controle concorrente das vagas é a outra regra central |
| Recursos | Suporte | Necessário para a oficina acontecer, mas específico da instituição e mais simples |
| Conteúdo | Suporte | Publicação de preparação no portal |
| Operação | Suporte | Acompanhamento da execução e escuta da comunidade |
| Acesso | **Genérico** | Contas e login são um problema comum, resolvido com Spring Security |

### Contextos delimitados

Cada subdomínio é implementado por um contexto delimitado com o mesmo nome. Cada contexto tem o próprio módulo de domínio e o próprio pacote nas camadas de aplicação, infraestrutura e apresentação.

| Contexto | Módulo de domínio | Agregados |
|---|---|---|
| Cadastros | `dominio-cadastros` | Oficina, Instrutor, Espaço |
| Recursos | `dominio-recursos` | Equipamento, Instituição parceira, Kit de materiais, Recurso de acessibilidade |
| Relacionamento | `dominio-relacionamento` | Inscrição, Participante, Avaliação, Atendimento |
| Conteúdo | `dominio-conteudo` | Material de apoio, Guia de preparação, Leitura complementar, Comunicado |
| Operação | `dominio-operacao` | Tarefa, Ocorrência, Pergunta frequente, Sugestão de oficina |
| Acesso | `dominio-acesso` | Usuário (conta de acesso) |

### Mapa de contextos

```
                      ┌────────────────────┐
                      │     Cadastros      │  (U, Open Host Service)
                      └─────────┬──────────┘
        ┌──────────────┬────────┼─────────┬──────────────┐
        ▼              ▼        ▼         ▼              ▼
    Recursos   Relacionamento  Conteúdo  Operação      Acesso      (D, Conformist)
                      ▲                     ▲            │
                      └─────────────────────┴────────────┘
                         Acesso (U, OHS) fornece a conta
```

- **Cadastros → demais (U/D, Open Host Service / Conformist).** Cadastros fornece a identidade da oficina. Os outros contextos guardam só essa identidade (sem referência de objeto nem chave estrangeira entre agregados) e aceitam o modelo de Cadastros como ele é.
- **Cadastros publica uma porta, `RegraOficina`.** Recursos (equipamentos reservados) e Relacionamento (participantes) a implementam, para aprovar uma mudança de agenda ou de limite sem que Cadastros dependa deles.
- **Acesso → Relacionamento e Operação.** Inscrições, avaliações, atendimentos e sugestões guardam a identidade da conta da comunidade que agiu pelo portal.
- **Cadastros → Acesso.** Uma conta de apoio pode referenciar um instrutor.

O mesmo mapa, com os subdomínios classificados e a visão de cada contexto, está no [modelo CML](../oficina-campus.cml), validado no CI com o Context Mapper.

<a id="tatico"></a>
## 3. Nível tático

### Blocos de construção

| Bloco | No projeto |
|---|---|
| **Agregado e raiz** | Cada ficha é um agregado de uma entidade raiz, escrito como `record` imutável: `Oficina`, `Inscricao`, `FichaParticipante`... (21 no total) |
| **Entidade** | As raízes têm identidade (`Controle.id`) e ciclo de vida (`Estado`); duas fichas com os mesmos dados são diferentes |
| **Objeto de valor** | `Controle` (identidade, estado, versão e datas), `Estado`, `Alteracao`, e os valores validados por `Validacao` (e-mail, telefone, data e horário, link https, referência a outro agregado) |
| **Invariantes** | Conferidas no construtor de cada agregado: um objeto inválido não chega a existir. Ex.: oficina presencial sem espaço, nota fora de 1 a 5, inscrição com situação inválida |
| **Fábrica** | `Controle.novo(estado)` cria a identidade; métodos como `Inscricao.cancelada()`, `SugestaoOficina.responder(...)` criam a nova versão do agregado |
| **Repositório** | Uma interface por agregado no domínio (`OficinaRepositorio`, `InscricaoRepositorio`...), implementada na infraestrutura |
| **Serviço de domínio** | `PoliticaCiclo` (regras de estado) e a porta `RegraOficina` (regras entre contextos) |
| **Serviço de aplicação** | Um por agregado em `aplicacao/<contexto>`: confere as regras que olham outras fichas (agenda, vagas, vínculos) e coordena a gravação |
| **Evento** | `Alteracao`, publicado depois de cada gravação confirmada (padrão Observer, ver [padroes.md](padroes.md)) |
| **Referência entre agregados** | Só pela identidade (`VinculadoOficina`, `VinculadoOficinas`); a existência e o estado da oficina são conferidos na aplicação |

### Onde fica cada regra

| Regra | Onde | Por quê |
|---|---|---|
| Formato e limites dos campos | Construtor do agregado | Depende só do próprio agregado |
| Oficina presencial e híbrida precisam de espaço | `Oficina` | Depende só da oficina |
| Sobreposição de horários | `Oficina.sobrepoe` | Comparação entre duas oficinas, sem acesso ao banco |
| Conflito de espaço e de instrutor na agenda | `OficinaServico` | Precisa consultar as outras oficinas |
| Vagas da oficina | `FichaParticipanteServico` | Precisa contar os participantes ativos |
| Inscrição repetida e cancelamento | `InscricaoServico` | Precisa consultar outras inscrições e o participante |
| Equipamento reservado sem conflito | `ReservaEquipamentos` (implementa `RegraOficina`) | Regra de Recursos sobre a agenda de Cadastros |

### Testes do domínio

Cada agregado tem a própria classe de teste, com nomes que leem como as regras:

| Contexto | Testes |
|---|---|
| Compartilhado | `ValidacaoTest`, `PoliticaCicloTest` |
| Cadastros | `OficinaTest`, `EspacoTest`, `InstrutorTest` |
| Recursos | `FichaEquipamentoTest`, `InstituicaoParceiraTest`, `KitMateriaisTest`, `RecursoAcessibilidadeTest` |
| Relacionamento | `InscricaoTest`, `FichaParticipanteTest`, `AvaliacaoExperienciaTest`, `SolicitacaoAtendimentoTest` |
| Conteúdo | `MaterialApoioTest`, `GuiaPreparacaoTest`, `LeituraComplementarTest`, `ComunicadoTest` |
| Operação | `SugestaoOficinaTest`, `TarefaOrganizacaoTest`, `OcorrenciaOperacionalTest`, `PerguntaFrequenteTest` |
| Acesso | `UsuarioTest`, `PoliticaSenhaTest` |

Esses testes constroem os agregados diretamente, sem Spring e sem banco. Ficam em `dominio-<contexto>/src/test/java`.

<a id="operacional"></a>
## 4. Nível operacional

**Arquitetura limpa.** As dependências entre os módulos seguem uma única direção:

```
apresentacao-backend  ──►  infraestrutura  ──►  aplicacao  ──►  dominio-*  ──►  dominio-compartilhado
 (REST, segurança)          (JPA, Spring)        (casos de uso)  (agregados)
```

O domínio e a aplicação não importam Spring nem JPA. `scripts/verificar_estrutura.py` confere isso no CI.

**Portas e adaptadores.**

| Porta (domínio ou aplicação) | Adaptador (infraestrutura ou apresentação) |
|---|---|
| `OficinaRepositorio` e demais repositórios | `OficinaRepositorioJpa` e demais (JPA com H2 em arquivo), atrás do proxy `OficinaRepositorioEmCache` |
| `CodificadorSenha` | BCrypt do Spring Security |
| Serviços de aplicação | Controladores REST em `apresentacao-backend` (rotas em [api.md](api.md)) |

**Testes por camada.**

| Camada | Testes | Como rodar |
|---|---|---|
| Domínio | Um teste por agregado (acima) | `mvn verify` |
| Aplicação | `CasosDeUsoTest`, `ContasDeAcessoTest`, `PadroesDeProjetoTest` | `mvn verify` |
| Comportamento (BDD) | Cenários Cucumber em `apresentacao-backend/src/test/resources/features/`, um arquivo por funcionalidade | `mvn verify`, com relatório em `apresentacao-backend/target/cucumber.html` |
| API e concorrência | `ContratoHttpTest`, `ConcorrenciaHttpTest` | `mvn verify` |
| Interface | `scripts/test-ui.cjs` e `scripts/test-e2e.cjs` (navegador) | `npm test` e `npm run test:e2e` |

Detalhes de módulos e regras entre contextos estão em [arquitetura.md](arquitetura.md).
