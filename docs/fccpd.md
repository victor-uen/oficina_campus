# FCCPD

O projeto também é utilizado em Fundamentos de Computação Concorrente, Paralela
e Distribuída. A primeira entrega tratou do cadastro de oficinas em uma única
máquina. A versão atual mantém esse recorte dentro de uma aplicação maior.

## Relação com a primeira entrega

| Parte | Primeira entrega | Versão atual |
|---|---|---|
| Servidor | `HttpServer` com pool de threads | Spring Boot com Tomcat |
| Persistência | JDBC e HSQLDB | JPA/Hibernate e H2 |
| Concorrência | `ReentrantReadWriteLock` e atualização SQL condicional | Transações JPA e `@Version` nas edições; `synchronized` nas vagas |
| Conflito | Versão antiga retorna 409 | Mesmo comportamento, nas rotas atuais |
| Demonstração automatizada | Vinte clientes disputando uma edição | Dois e vinte clientes disputando uma edição; vinte pessoas disputando cinco vagas |
| Execução | Uma JVM com banco em arquivo | Uma JVM com banco em arquivo |

O `ReentrantReadWriteLock` da primeira entrega não foi copiado: as edições são
controladas pela versão da ficha na transação do banco, e a disputa pelas vagas,
por métodos `synchronized` (explicado abaixo). Os arquivos HSQLDB da entrega antiga não são
compatíveis com o H2 e não devem ser copiados para `dados/`.

## Disputa pelas vagas (inscrições)

Quando Lucas clica em **Participar**, o servidor faz duas coisas: conta as vagas
ocupadas da oficina e, se ainda houver vaga, grava o participante. Se duas pessoas
clicarem ao mesmo tempo na última vaga, as duas requisições podem contar "19 de 20"
antes de qualquer uma gravar, e as duas seriam aceitas: a oficina ficaria com 21
participantes. É a condição de corrida clássica do tipo "verifica e depois age".

A solução escolhida é a mais simples do Java: os métodos que mudam participantes
são `synchronized`.

```java
// FichaParticipanteServico
@Override
public synchronized FichaParticipante criar(Function<Controle, FichaParticipante> fabrica) { return super.criar(fabrica); }
```

O Tomcat atende cada requisição em uma thread. Os serviços são objetos únicos
(*singletons* do Spring), então todas as threads usam o mesmo
`FichaParticipanteServico`. Com `synchronized`, só uma thread por vez executa
`criar`, `editar` ou `transitar`: ela confere as vagas e grava o participante; a
gravação é confirmada no banco antes de a próxima thread entrar. A segunda pessoa
então conta as vagas já com a primeira inscrição e recebe 409 "Vagas esgotadas".

`InscricaoServico.inscrever` e `cancelar` também são `synchronized`, para que a mesma
conta não fique com duas inscrições ao clicar duas vezes. A ordem dos bloqueios é
sempre a mesma (inscrição e depois participante), e o serviço de participantes nunca
chama o de inscrições, então não há *deadlock*.

| Momento | Pessoa A | Pessoa B |
|---|---|---|
| 1 | entra em `criar` (pega o bloqueio) | espera o bloqueio |
| 2 | conta 19 de 20 e grava o participante | espera |
| 3 | sai de `criar` (solta o bloqueio) | entra em `criar` |
| 4 | | conta 20 de 20: 409 "Vagas esgotadas" |

### Limites desta solução

- O bloqueio vale para **um único servidor** (uma JVM), que é como o sistema roda.
  Com dois servidores atendendo o mesmo banco, cada um teria o próprio bloqueio e a
  corrida voltaria. Nesse caso, a conferência teria de ir para o banco, por exemplo
  com um bloqueio da linha da oficina (`SELECT ... FOR UPDATE`) ou um contador de
  vagas com atualização condicional (`UPDATE ... SET ocupadas = ocupadas + 1 WHERE
  ocupadas < limite`).
- Todas as inscrições passam pelo mesmo bloqueio, mesmo em oficinas diferentes. Para
  o volume de uma instituição isso não pesa; com muitos acessos, o bloqueio poderia
  ser separado por oficina.
- Reduzir o limite da oficina (Marina) ao mesmo tempo em que alguém se inscreve não
  usa o mesmo bloqueio. A regra "o limite não fica abaixo dos participantes" é
  conferida ao salvar a oficina.

## Testes de concorrência

```sh
mvn -pl apresentacao-backend -am -Dtest=ConcorrenciaHttpTest test
```

`ConcorrenciaHttpTest` tem duas disputas. Nas duas, todos os clientes ficam prontos
antes de a largada ser liberada com `CountDownLatch`.

- **Edição da mesma oficina** (dois e vinte clientes): os clientes enviam títulos
  diferentes usando a mesma versão. O teste verifica uma edição aceita, as demais
  respostas 409, a versão incrementada uma vez e os dados da edição vencedora no banco.
- **Inscrições simultâneas**: vinte contas da comunidade clicam em Participar ao mesmo
  tempo numa oficina com cinco vagas. O teste verifica exatamente cinco respostas 201,
  quinze respostas 409 "Vagas esgotadas", cinco participantes e cinco inscrições
  gravadas. Sem o `synchronized`, esse teste às vezes termina com seis ou mais
  participantes, o que mostra a corrida acontecendo.

Isso permite requisições concorrentes sem perder silenciosamente uma alteração nem
passar do limite de vagas. A versão de cada ficha impede que duas edições da mesma
ficha sejam confirmadas. Outras regras que olham várias fichas, como duas contas
criadas ao mesmo tempo com o mesmo e-mail, não usam bloqueio: nesse caso, a
restrição de unicidade da coluna `email` no banco recusa a segunda gravação.

O login também lida com concorrência: cada requisição traz o cookie de sessão, e o
Spring Security guarda o contexto de segurança na sessão HTTP, isolado por cliente.
Os testes HTTP entram com as contas antes da largada, e cada thread usa a própria
sessão autenticada. Não há garantia de qual cliente vence. A aplicação não
implementa replicação, balanceamento ou execução em vários nós. O teste não mede
ganho de paralelismo.

## Demonstração manual

1. Execute a aplicação e crie uma oficina.
2. Abra a mesma ficha para edição em duas abas.
3. Salve na primeira e tente salvar na segunda sem recarregar.
4. Confira o aviso de conflito e recarregue a ficha.
5. Reinicie a aplicação e confira que a alteração aceita continua salva.
6. Crie uma oficina com limite 1. Entre com duas contas da comunidade em dois
   navegadores (ou uma janela anônima), deixe as duas na oficina e clique em
   Participar nas duas. Uma inscrição é confirmada e a outra recebe "Vagas esgotadas".

O [contrato Protobuf anterior](contratos/oficinas.proto) foi preservado como
material da proposta de comunicação da primeira entrega. O servidor atual usa
REST; as rotas e os campos em execução estão em [api.md](api.md).
