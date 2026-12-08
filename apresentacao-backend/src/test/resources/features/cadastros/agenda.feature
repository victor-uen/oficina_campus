# language: pt
# Regras de agenda do contexto Cadastros, na linguagem do domínio.
@artur @cadastros
Funcionalidade: Programação sem conflito de agenda
  Como organizadora, quero que o sistema recuse oficinas que disputem o mesmo espaço ou o mesmo
  instrutor no mesmo horário, para planejar a programação sem conflitos.

  Contexto:
    Dado o espaço "Laboratório Criativo" para 30 pessoas
    E o espaço "Auditório" para 120 pessoas
    E o instrutor "Ana Ribeiro"
    E o instrutor "Carla Souza"
    E a oficina presencial "Introdução ao Java" no "Laboratório Criativo" com "Ana Ribeiro" em "2027-03-10T14:00" por 120 minutos

  Cenário: Duas oficinas não usam o mesmo espaço ao mesmo tempo
    Quando Marina agenda a oficina presencial "Dados na prática" no "Laboratório Criativo" com "Carla Souza" em "2027-03-10T15:00" por 60 minutos
    Então o sistema recusa com a mensagem "Conflito de agenda: o espaço Laboratório Criativo"

  Cenário: O mesmo instrutor não ministra duas oficinas ao mesmo tempo
    Quando Marina agenda a oficina presencial "Dados na prática" no "Auditório" com "Ana Ribeiro" em "2027-03-10T15:00" por 60 minutos
    Então o sistema recusa com a mensagem "Conflito de agenda: Ana Ribeiro"

  Cenário: Uma oficina pode começar quando a anterior termina
    Quando Marina agenda a oficina presencial "Dados na prática" no "Laboratório Criativo" com "Ana Ribeiro" em "2027-03-10T16:00" por 60 minutos
    Então a oficina é agendada

  Cenário: O limite de participantes não passa da capacidade do espaço
    Quando Marina agenda a oficina presencial "Oficina lotada" no "Laboratório Criativo" com "Carla Souza" para 31 participantes
    Então o sistema recusa com a mensagem "O limite de participantes (31) passa da capacidade do espaço (30)"

  Cenário: Oficinas online e híbridas precisam do link da reunião
    Quando Marina agenda a oficina online "Dados que contam histórias" com o link ""
    Então o sistema recusa com a mensagem "Link da reunião é obrigatório"
    Quando Marina agenda a oficina híbrida "Design no cotidiano" com o link "meet.google.com/abc"
    Então o sistema recusa com a mensagem "Link da reunião deve começar com https://"
    Quando Marina agenda a oficina online "Dados que contam histórias" com o link "https://meet.google.com/abc-defg-hij"
    Então a oficina é agendada
