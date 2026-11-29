# language: pt
# Regras do contexto Acesso.
@artur @acesso
Funcionalidade: Gerenciamento de contas de acesso
  Como organizadora, quero criar as contas da equipe com uma senha provisória e desativá-las quando a pessoa sair, para controlar quem entra no sistema.

  Contexto:
    Dado o cadastro de "usuarios" com dados válidos

  Cenário: Criar a conta da equipe com senha provisória
    Quando crio a ficha
    Então a resposta deve ter código 201
    E o estado deve ser "ATIVO"
    E a resposta deve trazer uma senha provisória
    E a ficha deve continuar disponível para consulta

  Cenário: Trocar a senha provisória no primeiro acesso
    Quando crio a ficha
    E entro com o e-mail da conta e a senha provisória
    Então a resposta deve ter código 200
    E a sessão deve ser do perfil "apoio"
    E a sessão deve exigir a troca de senha
    Quando como a conta, consulto "oficinas"
    Então a resposta deve ter código 403
    E a mensagem deve começar com "Troque a senha provisória"
    Quando como a conta, troco a senha para "Apoio2026x"
    Então a resposta deve ter código 200
    Quando como a conta, consulto "oficinas"
    Então a resposta deve ter código 200

  Cenário: Recusar senha errada
    Quando crio a ficha
    E entro com o e-mail da conta e a senha "senhaErrada1"
    Então a resposta deve ter código 401
    E a mensagem deve começar com "E-mail ou senha incorretos"

  Cenário: Desativar encerra a sessão e reativar devolve o acesso
    Quando crio a ficha
    E entro com o e-mail da conta e a senha provisória
    E como a conta, troco a senha para "Apoio2026x"
    E recarrego a ficha
    E solicito "arquivar"
    Então o estado deve ser "ARQUIVADO"
    Quando como a conta, consulto "oficinas"
    Então a resposta deve ter código 401
    Quando entro com o e-mail da conta e a senha "Apoio2026x"
    Então a resposta deve ter código 401
    E a mensagem deve começar com "Esta conta está desativada"
    Quando solicito "restaurar"
    E entro com o e-mail da conta e a senha "Apoio2026x"
    Então a resposta deve ter código 200

  Cenário: Redefinir a senha gera nova senha provisória
    Quando crio a ficha
    E solicito "redefinir"
    Então a resposta deve ter código 200
    E a resposta deve trazer uma nova senha provisória
    Quando entro com o e-mail da conta e a senha anterior
    Então a resposta deve ter código 401
    Quando entro com o e-mail da conta e a senha provisória
    Então a resposta deve ter código 200

  Cenário: Editar a conta sem mudar a senha
    Quando crio a ficha
    E altero um campo com informação válida
    Então a resposta deve ter código 200
    E os dados da ficha devem ser preservados
    Quando entro com o e-mail da conta e a senha provisória
    Então a resposta deve ter código 200

  Cenário: Não repetir o e-mail entre contas
    Quando crio a ficha
    E crio a ficha
    Então a resposta deve ter código 409
    E a mensagem deve começar com "Já existe uma conta com este e-mail"

  Cenário: Contas da comunidade são criadas pelo próprio aluno
    Quando informo o campo "papel" com "Comunidade"
    E informo o campo "instrutor" com ""
    E crio a ficha
    Então a resposta deve ter código 400

  Cenário: Somente contas de apoio são ligadas a um instrutor
    Quando informo o campo "papel" com "Organização"
    E crio a ficha
    Então a resposta deve ter código 400

  Cenário: Marina não desativa a própria conta
    Quando Marina tenta desativar a própria conta
    Então a resposta deve ter código 409

  Cenário: Rejeitar campos obrigatórios vazios sem persistir
    Dado a quantidade de fichas antes da tentativa
    Quando deixo um campo obrigatório vazio
    E crio a ficha
    Então a resposta deve ter código 400
    E nenhuma ficha deve ser adicionada

  Cenário: Recusar e-mail sem formato
    Quando informo o campo "email" com "conta-sem-arroba"
    E crio a ficha
    Então a resposta deve ter código 400
