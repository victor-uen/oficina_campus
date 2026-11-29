# language: pt
# Regras do contexto Relacionamento.
@ricardo @relacionamento
Funcionalidade: Gerenciamento de atendimentos
  Como aluno, quero enviar pelo portal uma dúvida ou um problema e acompanhar a resposta da organização.

  Contexto:
    Dado o cadastro de "atendimentos" com dados válidos

  Cenário: Receber pelo portal da comunidade
    Quando envio a ficha pelo portal da comunidade
    Então a resposta deve ter código 201
    E o estado deve ser "ATIVO"
    E a situação deve ser "Aberto"
    E a ficha deve continuar disponível para consulta

  Cenário: A organização não cadastra nem edita o que Lucas escreveu
    Dado a quantidade de fichas antes da tentativa
    Quando crio a ficha
    Então a resposta deve ter código 409
    E nenhuma ficha deve ser adicionada
    Quando envio a ficha pelo portal da comunidade
    E altero um campo com informação válida
    Então a resposta deve ter código 409

  Cenário: A organização responde e Lucas acompanha em Minhas inscrições
    Quando envio a ficha pelo portal da comunidade
    E respondo com a situação "Respondido" e a resposta "Obrigada pelo contato, vamos analisar."
    Então a resposta deve ter código 200
    E a situação deve ser "Respondido"
    E a resposta da ficha deve ser "Obrigada pelo contato, vamos analisar."
    E Lucas deve ver a resposta em Minhas inscrições
    Quando respondo com a situação "Encerrado" e a resposta "Tudo certo por aqui."
    Então a situação deve ser "Encerrado"

  Cenário: Recusar resposta vazia ou com situação inválida
    Quando envio a ficha pelo portal da comunidade
    E respondo com a situação "Respondido" e a resposta ""
    Então a resposta deve ter código 400
    Quando respondo com a situação "Aberto" e a resposta "Resposta da organização."
    Então a resposta deve ter código 400

  Cenário: Arquivar e restaurar antes de responder
    Quando envio a ficha pelo portal da comunidade
    E solicito "arquivar"
    Então o estado deve ser "ARQUIVADO"
    Quando respondo com a situação "Respondido" e a resposta "Resposta da organização."
    Então a resposta deve ter código 409
    Quando solicito "restaurar"
    Então o estado deve ser "ATIVO"
    E a ficha deve continuar disponível para consulta

  Cenário: Beatriz consulta, mas não responde
    Quando envio a ficha pelo portal da comunidade
    E Beatriz tenta responder com a situação "Respondido"
    Então a resposta deve ter código 403
    E Beatriz consegue consultar a ficha

  Cenário: Exigir login para enviar
    Quando envio a ficha pelo portal sem entrar
    Então a resposta deve ter código 401

  Cenário: Rejeitar campos obrigatórios vazios sem persistir
    Dado a quantidade de fichas antes da tentativa
    Quando deixo um campo obrigatório vazio
    E envio a ficha pelo portal da comunidade
    Então a resposta deve ter código 400
    E nenhuma ficha deve ser adicionada
