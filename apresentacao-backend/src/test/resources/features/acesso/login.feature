# language: pt
# Regras do contexto Acesso: quem entra e o que cada perfil pode fazer.
@artur @acesso
Funcionalidade: Login e permissões por perfil
  Como aluno, quero criar minha conta no portal para me inscrever nas oficinas, avaliar e falar com a organização; a organização e o apoio entram com as contas criadas pela organização.

  Cenário: Lucas cria a própria conta e já entra
    Quando crio a conta da comunidade de "Júlia Prado" com a senha "julia2026"
    Então a resposta deve ter código 201
    E a sessão deve ser do perfil "comunidade"
    Quando como "nova conta", consulto "/api/acesso/sessao"
    Então a resposta deve ter código 200
    E a sessão deve ser do perfil "comunidade"

  Cenário: Recusar senha fraca e e-mail repetido no cadastro
    Quando crio a conta da comunidade de "Pedro Alves" com a senha "curta"
    Então a resposta deve ter código 400
    Quando crio a conta da comunidade com o e-mail "lucas@example.com"
    Então a resposta deve ter código 409

  Cenário: Visitante consulta o portal, mas não entra na organização
    Quando sem entrar, consulto "/api/public/oficinas"
    Então a resposta deve ter código 200
    Quando sem entrar, consulto "/api/registros/oficinas"
    Então a resposta deve ter código 401

  Cenário: Beatriz consulta tudo e altera só as fichas de apoio
    Quando como "beatriz", consulto "oficinas"
    Então a resposta deve ter código 200
    Quando como "beatriz", cadastro uma ficha de "oficinas"
    Então a resposta deve ter código 403
    Quando como "beatriz", cadastro uma ficha de "tarefas"
    Então a resposta deve ter código 201
    Quando como "beatriz", consulto "usuarios"
    Então a resposta deve ter código 403

  Cenário: Lucas não acessa as telas da organização
    Quando como "lucas", consulto "oficinas"
    Então a resposta deve ter código 403
    Quando como "lucas", consulto "/api/historico"
    Então a resposta deve ter código 403

  Cenário: Marina não envia pelo portal da comunidade
    Quando como "marina", envio uma sugestão pelo portal
    Então a resposta deve ter código 403

  Cenário: Sair encerra a sessão
    Quando crio a conta da comunidade de "Rita Souza" com a senha "rita2026"
    E como "nova conta", saio
    Então a resposta deve ter código 204
    Quando como "nova conta", envio uma sugestão pelo portal
    Então a resposta deve ter código 401

  Cenário: Recusar alteração sem o token CSRF
    Quando como "marina", cadastro uma ficha de "instrutores" sem o token CSRF
    Então a resposta deve ter código 403
    E a mensagem deve começar com "A página ficou desatualizada"
