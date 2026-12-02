# API local

Base: `http://127.0.0.1:8080/api`. JSON em UTF-8. A interface web é servida pelo mesmo processo.

## Login e permissões

O login usa o Spring Security com sessão (cookie `JSESSIONID`). Toda requisição que altera algo (`POST`, `PUT`) precisa do token CSRF: o servidor envia o cookie `XSRF-TOKEN` e o cliente devolve o mesmo valor no cabeçalho `X-XSRF-TOKEN`. A interface faz isso sozinha.

| Método e caminho | Resultado |
|---|---|
| `GET /acesso/sessao` | Quem está conectado: `autenticado`, `nome`, `email`, `papel`, `perfil` (`organizacao`, `apoio` ou `comunidade`), `instrutor` e `trocarSenha` |
| `POST /acesso/entrar` | `{"email": "...", "senha": "..."}`; 200 com a sessão, 401 com senha errada ou conta desativada |
| `POST /acesso/cadastro` | Lucas cria a conta da comunidade (`nome`, `email`, `telefone`, `profissao`, `senha`) e já entra; 201 |
| `POST /acesso/senha` | `{"atual": "...", "nova": "..."}`; troca a própria senha |
| `POST /acesso/sair` | Encerra a sessão; 204 |

| Quem | Pode |
|---|---|
| Sem login | `GET /meta`, `GET /public/oficinas`, `/public/vagas`, `/public/conteudo` e `/public/faq` |
| Comunidade (Lucas) | Os envios do portal (`POST /public/...`) e `GET /public/minhas` |
| Apoio (Beatriz) | Consultar `/registros` (menos `usuarios`) e alterar as fichas do perfil Apoio dentro das oficinas; não altera oficinas, atendimentos, sugestões nem contas |
| Organização (Marina) | Todas as rotas de `/registros` e `GET /historico` |

Sem login, as rotas protegidas retornam 401; sem permissão, 403. Uma conta com senha provisória só acessa `/acesso` e as consultas públicas até trocar a senha (403 "Troque a senha provisória..."). Uma conta desativada perde a sessão na próxima requisição.

| Método e caminho | Resultado |
|---|---|
| `GET /meta` | Definições das telas e de seus campos, e a data atual do servidor (`agora`) |
| `GET /registros/{modulo}` | Lista com `items`, `total`, `offset` e `limite` |
| `GET /registros/{modulo}/{id}` | Uma ficha com dados, estado, versão e datas |
| `POST /registros/{modulo}` | Cria uma ficha; retorna 201 e cabeçalho Location |
| `PUT /registros/{modulo}/{id}` | Substitui os dados da ficha, exigindo a versão atual |
| `POST /registros/{modulo}/{id}/arquivar` | Arquiva sem excluir os dados |
| `POST /registros/{modulo}/{id}/restaurar` | Restaura conforme a política do módulo |
| `POST /registros/inscricoes/{id}/cancelar` | Cancela a inscrição (só a organização) e libera a vaga |
| `POST /registros/atendimentos/{id}/responder` | `{"dados": {..., "situacao": "Respondido", "resposta": "..."}, "versao": 0}`; situação `Respondido` ou `Encerrado` |
| `POST /registros/sugestoes/{id}/responder` | Igual, com situação `Em análise`, `Aprovada` ou `Não aprovada` |
| `POST /registros/usuarios` | Cria uma conta de organização ou de apoio; a senha provisória vem no cabeçalho `Senha-Provisoria` (uma única vez) |
| `POST /registros/usuarios/{id}/redefinir` | Gera nova senha provisória, também no cabeçalho `Senha-Provisoria` |
| `GET /historico` | Até 100 alterações desta execução, em memória |

Conteúdos (materiais, guias, leituras, comunicados e perguntas frequentes) também aceitam as ações `publicar` e `ocultar`.

Inscrições não são criadas, editadas nem arquivadas pelas rotas da organização: `POST`, `PUT` e `arquivar` em `/registros/inscricoes` retornam 409. Em `/registros/sugestoes` e `/registros/atendimentos`, a organização não cria nem edita o que Lucas escreveu (`POST` e `PUT` retornam 409): ela responde, arquiva e restaura.

Em `/registros/usuarios`, arquivar desativa a conta e restaurar reativa. A própria conta não pode ser desativada, sempre resta uma conta de organização ativa e contas da comunidade não são criadas por essa rota (400).

## Portal da comunidade

Rotas usadas pelo perfil de Lucas. As consultas são abertas; os envios exigem a conta da comunidade e seguem as mesmas validações das rotas da organização.

| Método e caminho | Resultado |
|---|---|
| `GET /public/oficinas` | Somente oficinas ativas, com o nome do local (`local`) e dos instrutores (`nomesInstrutores`); sem o link da reunião |
| `GET /public/vagas` | Vagas ocupadas por oficina (participantes ativos), como `{"id-da-oficina": 3}` |
| `POST /public/inscricoes` | Inscreve a conta na oficina com os contatos da conta; se houver vaga, a inscrição já nasce `Confirmada` e cria o participante. Retorna 201; sem vaga ou repetida, 409 |
| `POST /public/inscricoes/{id}/cancelar` | Cancela a inscrição da própria conta e libera a vaga; inscrição de outra conta, 404 |
| `POST /public/avaliacoes` | Avalia uma oficina realizada de que a conta participou (uma vez por oficina); retorna 201 |
| `POST /public/sugestoes` | Sugere uma oficina; começa `Recebida`. Retorna 201 |
| `POST /public/atendimentos` | Envia uma dúvida ou um problema; começa `Aberto`. Retorna 201 |
| `GET /public/minhas` | Minhas inscrições: `inscricoes`, `participacoes` (oficinas), `avaliacoes`, `atendimentos` e `sugestoes` da conta, com as respostas da organização |
| `GET /public/minhas/oficinas/{id}` | Menu da oficina, só para quem tem inscrição confirmada (senão, 404): `inscricao`, `oficina` (com `link`), `preparacao` (materiais, guias e leituras publicados) e `recursos` (kits e acessibilidade) |
| `GET /public/conteudo` | Materiais, guias, leituras e comunicados publicados (visíveis) |
| `GET /public/faq` | Perguntas frequentes publicadas |

As demais funcionalidades não têm rota pública.

## Exemplo: criar oficina

```http
POST /api/registros/oficinas
Content-Type: application/json

{
  "dados": {
    "titulo": "Introdução à lógica de programação",
    "apresentacao": "Uma oficina prática de primeiros passos.",
    "modalidade": "Presencial",
    "duracao": 120,
    "limite": 20,
    "data": "2026-11-05T14:00",
    "espaco": "a91c...",
    "instrutores": ["5be2...", "c0d4..."]
  }
}
```

`espaco` e `instrutores` recebem os `id` de registros ativos de Espaços e Instrutores; o espaço pode ficar vazio só em oficinas online. `link` é obrigatório em oficinas online e híbridas e precisa começar com `https://` (400). O `limite` de oficinas presenciais e híbridas não pode passar da capacidade do espaço (400). Uma oficina ativa no mesmo horário com o mesmo espaço, o mesmo instrutor ou o mesmo equipamento reservado retorna 409 com a mensagem "Conflito de agenda: ...".

## Exemplo: inscrever-se pelo portal

```http
POST /api/public/inscricoes
Content-Type: application/json

{
  "dados": {
    "oficina": "7f3c2d1e-..."
  }
}
```

Nome, e-mail, telefone e profissão vêm da conta conectada, mesmo que o corpo traga outros valores. A inscrição nasce `Confirmada` e ocupa a vaga na hora. Oficina arquivada, já realizada ou sem vagas retorna 409 (sem vaga, a mensagem começa com "Vagas esgotadas").

## Exemplo: reservar um equipamento

Equipamentos e instituições parceiras guardam a lista `oficinas`. Para reservar, edite o equipamento acrescentando a oficina:

```http
PUT /api/registros/equipamentos/9d1e...
Content-Type: application/json

{
  "dados": {
    "nome": "Projetor portátil",
    "tipo": "Audiovisual",
    "instrucoes": "Conectar o cabo HDMI antes de ligar.",
    "oficinas": ["7f3c...", "b812..."]
  },
  "versao": 2
}
```

Duas oficinas ativas da lista em horários sobrepostos retornam 409.

O campo `oficina` das fichas ligadas recebe o `id` de uma oficina ativa. Oficina inexistente retorna 400; oficina arquivada retorna 409, a menos que a ficha já estivesse ligada a ela.

Para editar, envie o mesmo objeto `dados` com todos os campos e acrescente `"versao"`, usando a versão recebida na última consulta. Para uma ação, envie apenas `{"versao": 0}`. A versão aumenta em cada mudança; uma versão antiga retorna 409.

## Consulta e erros

Exemplo de filtro: `/registros/oficinas?q=logica&estado=ATIVO&offset=0&limite=20`. O parâmetro `oficina={id}` lista as fichas daquela oficina, inclusive equipamentos e parceiras que a incluem: `/registros/kits?oficina=7f3c...`. A pesquisa ignora maiúsculas e minúsculas, mas preserva a distinção entre caracteres acentuados. `limite` deve ser de 1 a 100; o cliente deve percorrer as páginas quando houver mais registros.

- 400: campos, formato, oficina inexistente, limite acima da capacidade, link da reunião ausente ou sem `https://`, ou paginação inválida.
- 404: módulo, registro ou ação inexistente.
- 401: sem login (ou sessão encerrada); 403: perfil sem permissão, token CSRF ausente ou senha provisória ainda não trocada.
- 409: tela somente de consulta, versão antiga, transição incompatível, vínculo novo com oficina arquivada, conflito de agenda, vagas esgotadas, avaliação antes da oficina ou de quem não participou, inscrição repetida ou já cancelada, participante de inscrição arquivado diretamente, e-mail de conta repetido.

Os erros de negócio retornam uma propriedade `mensagem`. Não existe exclusão definitiva pela API. As regras particulares estão em [requisitos.md](requisitos.md) e nos testes Cucumber.

As rotas são implementadas por controladores e formulários tipados por conceito. Metadados visuais em `/api/meta` não validam o domínio. Números devem ser inteiros JSON; textos numéricos e decimais não são convertidos silenciosamente. Em testes e demonstrações, a propriedade `campus.agora=AAAA-MM-DDTHH:MM` fixa a data usada para saber se uma oficina já aconteceu.
