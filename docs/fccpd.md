# FCCPD

O projeto também é utilizado em Fundamentos de Computação Concorrente, Paralela
e Distribuída. A primeira entrega tratou do cadastro de oficinas em uma única
máquina. A versão atual mantém esse recorte dentro de uma aplicação maior.

## Relação com a primeira entrega

| Parte | Primeira entrega | Versão atual |
|---|---|---|
| Servidor | `HttpServer` com pool de threads | Spring Boot com Tomcat |
| Persistência | JDBC e HSQLDB | JPA/Hibernate e H2 |
| Concorrência | `ReentrantReadWriteLock` e atualização SQL condicional | Transações JPA e `@Version` |
| Conflito | Versão antiga retorna 409 | Mesmo comportamento, nas rotas atuais |
| Demonstração automatizada | Vinte clientes disputando uma edição | Teste com dois e vinte clientes HTTP |
| Execução | Uma JVM com banco em arquivo | Uma JVM com banco em arquivo |

O lock do protótipo antigo não foi copiado: a persistência atual controla o
conflito na transação do banco. Os arquivos HSQLDB da entrega antiga não são
compatíveis com o H2 e não devem ser copiados para `dados/`.

## Teste de concorrência

```sh
mvn -pl apresentacao-backend -am -Dtest=ConcorrenciaHttpTest test
```

`ConcorrenciaHttpTest` cria uma oficina e prepara todos os clientes antes de
liberar a largada com `CountDownLatch`. Os clientes enviam títulos diferentes
usando a mesma versão. O teste verifica uma edição aceita, as demais respostas
409, a versão incrementada uma vez e os dados da edição vencedora no banco.

Isso permite requisições concorrentes sem perder silenciosamente uma alteração.
As regras de agenda e de vagas são conferidas pelo serviço antes de gravar. A versão de cada ficha impede que duas edições da mesma oficina sejam
confirmadas; a aplicação, porém, não usa bloqueio entre fichas diferentes, então
duas criações simultâneas em fichas distintas podem passar pela conferência ao
mesmo tempo. O mesmo vale para as regras novas que olham várias fichas: duas
manifestações de interesse da mesma conta enviadas no mesmo instante, ou duas contas
criadas ao mesmo tempo com o mesmo e-mail. No caso das contas, a restrição de unicidade
da coluna `email` no banco recusa a segunda gravação. Esse limite é aceitável para o uso local desta versão.

O login também lida com concorrência: cada requisição traz o cookie de sessão, e o
Spring Security guarda o contexto de segurança na sessão HTTP, isolado por cliente.
Os testes HTTP (inclusive o de concorrência) entram com a conta da Marina antes das
requisições, e cada thread usa a mesma sessão autenticada.
Não há garantia de qual cliente vence. A aplicação não implementa replicação,
balanceamento ou execução em vários nós. O teste não mede ganho de paralelismo.

## Demonstração manual

1. Execute a aplicação e crie uma oficina.
2. Abra a mesma ficha para edição em duas abas.
3. Salve na primeira e tente salvar na segunda sem recarregar.
4. Confira o aviso de conflito e recarregue a ficha.
5. Reinicie a aplicação e confira que a alteração aceita continua salva.

O [contrato Protobuf anterior](contratos/oficinas.proto) foi preservado como
material da proposta de comunicação da primeira entrega. O servidor atual usa
REST; as rotas e os campos em execução estão em [api.md](api.md).
