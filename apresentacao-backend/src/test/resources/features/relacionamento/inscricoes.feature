# language: pt
# Regras do contexto Relacionamento, na linguagem do domínio.
@ricardo @relacionamento
Funcionalidade: Inscrição nas oficinas
  Como aluno, quero me inscrever em uma oficina com vaga pelo portal, com a minha conta,
  e cancelar a inscrição se não puder ir.
  Como organizadora, quero consultar as inscrições de cada oficina e cancelar uma inscrição quando preciso.

  Contexto:
    Dado a oficina "Programação criativa" com 2 vagas

  Cenário: Lucas garante a vaga ao clicar em Participar
    Quando Lucas clica em Participar na oficina "Programação criativa"
    Então a inscrição de Lucas na oficina "Programação criativa" fica "Confirmada"
    E a oficina "Programação criativa" fica com 1 de 2 vagas ocupadas
    E Lucas aparece entre os participantes da oficina "Programação criativa"

  Cenário: Sem vaga, a inscrição é recusada
    Dado que Ana se inscreveu na oficina "Programação criativa"
    E que Bruno se inscreveu na oficina "Programação criativa"
    Quando Lucas clica em Participar na oficina "Programação criativa"
    Então Lucas vê a mensagem "Vagas esgotadas"
    E a oficina "Programação criativa" fica com 2 de 2 vagas ocupadas

  Cenário: A mesma pessoa não se inscreve duas vezes
    Dado que Lucas se inscreveu na oficina "Programação criativa"
    Quando Lucas clica em Participar na oficina "Programação criativa"
    Então Lucas vê a mensagem "Você já está inscrito"
    E a oficina "Programação criativa" fica com 1 de 2 vagas ocupadas

  Cenário: Cancelar libera a vaga, e a pessoa pode voltar se ainda houver vaga
    Dado que Ana se inscreveu na oficina "Programação criativa"
    E que Lucas se inscreveu na oficina "Programação criativa"
    Quando Lucas cancela a própria inscrição na oficina "Programação criativa"
    Então a inscrição de Lucas na oficina "Programação criativa" fica "Cancelada"
    E a oficina "Programação criativa" fica com 1 de 2 vagas ocupadas
    Quando Lucas clica em Participar na oficina "Programação criativa"
    Então a inscrição de Lucas na oficina "Programação criativa" fica "Confirmada"
    E a oficina "Programação criativa" fica com 2 de 2 vagas ocupadas

  Cenário: Marina cancela uma inscrição; Beatriz apenas consulta
    Dado que Lucas se inscreveu na oficina "Programação criativa"
    Quando Beatriz cancela a inscrição de Lucas na oficina "Programação criativa"
    Então Beatriz não tem permissão
    Quando Marina cancela a inscrição de Lucas na oficina "Programação criativa"
    Então a inscrição de Lucas na oficina "Programação criativa" fica "Cancelada"
    E a oficina "Programação criativa" fica com 0 de 2 vagas ocupadas

  Cenário: O participante que veio da inscrição só sai pela inscrição
    Dado que Lucas se inscreveu na oficina "Programação criativa"
    Quando Marina arquiva o participante Lucas da oficina "Programação criativa"
    Então Marina vê a mensagem "Este participante se inscreveu pelo portal"

  Cenário: O link da reunião aparece só no menu de quem está inscrito
    Dado a oficina online "Dados que contam histórias" com o link "https://meet.google.com/abc-defg-hij"
    Então o portal aberto não mostra o link da oficina "Dados que contam histórias"
    Quando Lucas abre o menu da oficina "Dados que contam histórias"
    Então o menu não abre
    Quando Lucas clica em Participar na oficina "Dados que contam histórias"
    E Lucas abre o menu da oficina "Dados que contam histórias"
    Então Lucas vê o link "https://meet.google.com/abc-defg-hij" no menu

  Cenário: Não há inscrição em oficina que já aconteceu
    Dado a oficina "Revisão de lógica", que já aconteceu
    Quando Lucas clica em Participar na oficina "Revisão de lógica"
    Então Lucas vê a mensagem "Esta oficina já aconteceu"

  Cenário: Para participar é preciso entrar com uma conta
    Quando um visitante sem conta clica em Participar na oficina "Programação criativa"
    Então o portal pede para entrar
