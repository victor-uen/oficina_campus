# language: pt
# Regras do contexto Relacionamento.
@ricardo @relacionamento
Funcionalidade: Inscrição nas oficinas
  Como aluno, quero me inscrever em uma oficina com vaga pelo portal, com a minha conta, e cancelar a inscrição se não puder ir.

  Contexto:
    Dado o cadastro de "inscricoes" com dados válidos

  Cenário: Inscrever-se pelo portal garante a vaga na hora
    Quando envio a ficha pelo portal da comunidade
    Então a resposta deve ter código 201
    E a situação deve ser "Confirmada"
    E a oficina deve ter 1 participantes
    E as vagas ocupadas da oficina devem ser 1
    E a ficha deve continuar disponível para consulta

  Cenário: A organização não cadastra, não edita e não arquiva inscrições
    Dado a quantidade de fichas antes da tentativa
    Quando crio a ficha
    Então a resposta deve ter código 409
    E nenhuma ficha deve ser adicionada
    Quando envio a ficha pelo portal da comunidade
    E altero um campo com informação válida
    Então a resposta deve ter código 409
    Quando solicito "arquivar"
    Então a resposta deve ter código 409

  Cenário: Os contatos vêm da conta da comunidade
    Quando envio como Lucas a inscrição com outro nome e outro e-mail
    Então a resposta deve ter código 201
    E os contatos da ficha devem ser os da conta de Lucas

  Cenário: A mesma conta não se inscreve duas vezes na mesma oficina
    Quando envio a ficha pelo portal da comunidade
    Então a resposta deve ter código 201
    Quando envio a ficha pelo portal da comunidade
    Então a resposta deve ter código 409
    E a mensagem deve começar com "Você já está inscrito"

  Cenário: Cancelar pelo portal libera a vaga e permite se inscrever de novo
    Quando envio a ficha pelo portal da comunidade
    E a pessoa cancela a própria inscrição pelo portal
    Então a resposta deve ter código 200
    E a situação deve ser "Cancelada"
    E as vagas ocupadas da oficina devem ser 0
    Quando a pessoa cancela a própria inscrição pelo portal
    Então a resposta deve ter código 409
    Quando envio a ficha pelo portal da comunidade
    Então a resposta deve ter código 201
    E as vagas ocupadas da oficina devem ser 1

  Cenário: A organização cancela a inscrição; Beatriz apenas consulta
    Quando envio a ficha pelo portal da comunidade
    E Beatriz tenta cancelar a inscrição
    Então a resposta deve ter código 403
    E Beatriz consegue consultar a ficha
    Quando solicito "cancelar"
    Então a resposta deve ter código 200
    E a situação deve ser "Cancelada"
    E as vagas ocupadas da oficina devem ser 0

  Cenário: Lucas não cancela a inscrição de outra pessoa
    Quando envio a ficha pelo portal da comunidade
    E Lucas tenta cancelar a inscrição
    Então a resposta deve ter código 404

  Cenário: O participante da inscrição só sai pela inscrição
    Quando envio a ficha pelo portal da comunidade
    E arquivo o participante criado pela inscrição
    Então a resposta deve ter código 409
    E a mensagem deve começar com "Este participante se inscreveu pelo portal"

  Cenário: O menu da oficina é só para quem está inscrito
    Quando a pessoa consulta o menu da oficina
    Então a resposta deve ter código 404
    Quando envio a ficha pelo portal da comunidade
    E a pessoa consulta o menu da oficina
    Então a resposta deve ter código 200
    E o menu deve trazer a oficina e a inscrição

  Cenário: Exigir login para se inscrever
    Quando envio a ficha pelo portal sem entrar
    Então a resposta deve ter código 401

  Cenário: Não há inscrição em oficina lotada
    Dado que a oficina escolhida já está lotada
    Quando envio a ficha pelo portal da comunidade
    Então a resposta deve ter código 409
    E a mensagem deve começar com "Vagas esgotadas"

  Cenário: Não há inscrição em oficina que já aconteceu
    Dado que a oficina escolhida já aconteceu
    Quando envio a ficha pelo portal da comunidade
    Então a resposta deve ter código 409

  Cenário: Exigir a oficina da inscrição
    Dado a quantidade de fichas antes da tentativa
    Quando deixo a oficina em branco
    E envio a ficha pelo portal da comunidade
    Então a resposta deve ter código 400
    E nenhuma ficha deve ser adicionada

  Cenário: Não há inscrição em oficina arquivada
    Dado que a oficina escolhida está arquivada
    Quando envio a ficha pelo portal da comunidade
    Então a resposta deve ter código 409
