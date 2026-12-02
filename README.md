# Oficina Campus

Trabalho das disciplinas de Requisitos de Software e Fundamentos de Computação
Concorrente, Paralela e Distribuída (FCCPD). O sistema apoia a organização de
oficinas acadêmicas: agenda sem conflitos, controle de vagas, inscrições,
recursos, preparação e execução.

A oficina é o centro do sistema. Instrutores e espaços vêm antes dela; pessoas,
recursos, preparação e execução pertencem a ela e aparecem nas abas da página da
oficina. Cada pessoa entra com a própria conta, e o papel da conta define as telas:

| Papel | Persona | Como ganha acesso | O que vê |
|---|---|---|---|
| Organização | Marina, administradora | Primeira conta criada na configuração; as demais, por outra conta de organização | Visão geral, Calendário, Cadastros (com Contas de acesso), Atividades internas, páginas das oficinas e prévia do portal |
| Apoio | Beatriz, professora | Conta criada pela organização, com senha provisória e ligada a um instrutor | Minhas próximas oficinas com checklist, Calendário, Oficinas (consulta), abas da oficina, Inscrições, Atendimentos e Sugestões (somente consulta) |
| Comunidade | Lucas, aluno | Cria a própria conta no portal | Portal com Oficinas (vagas, Participar, Avaliar), menu da oficina para inscritos, Comunicados, Perguntas frequentes, Sugerir uma oficina, Falar com a organização e Minhas inscrições |

Sem login, o visitante consulta o portal; para participar de uma oficina, avaliar,
sugerir ou falar com a organização, ele entra ou cria a conta da comunidade.
O login usa o Spring Security (sessão com cookie, senhas com BCrypt e proteção CSRF),
e o servidor confere a permissão de cada rota.

## Equipe

| Integrante | Parte |
|---|---|
| Artur Antunes | Cadastros: oficinas, instrutores, espaços e calendário; Acesso: login e contas de acesso |
| Luca | Recursos: equipamentos com reserva, instituições parceiras, kits e acessibilidade |
| Ricardo | Relacionamento: inscrições (com controle de vagas concorrente), participantes, avaliações e atendimentos (com resposta da organização) |
| Victor | Conteúdo: materiais de apoio, guias, leituras complementares e comunicados |
| João Cláudio | Operação: tarefas, ocorrências, sugestões (com resposta da organização) e perguntas frequentes |

## Executar

É preciso ter JDK 17 ou superior e Maven 3.6.3 ou superior.

```sh
mvn verify
java -jar apresentacao-backend/target/oficina-campus.jar
```

Abra http://127.0.0.1:8080. Os dados são salvos em `dados/` com H2.
Execute os comandos a partir da raiz do projeto.

### Contas de exemplo

Para uso local e para a apresentação, `application.properties` liga
`campus.acesso.contas-de-exemplo=true`, que cria estas contas na primeira execução:

| Papel | E-mail | Senha |
|---|---|---|
| Organização (Marina) | marina@example.com | marina123 |
| Apoio (Beatriz) | beatriz@example.com | beatriz123 |
| Comunidade (Lucas) | lucas@example.com | lucas123 |

Em uso real, desligue as contas de exemplo e informe a primeira conta de organização,
que troca a senha no primeiro acesso:

```sh
java -jar apresentacao-backend/target/oficina-campus.jar --campus.acesso.contas-de-exemplo=false --campus.acesso.admin.email=organizacao@instituicao.edu.br --campus.acesso.admin.senha=TroqueEsta123
```

No Windows, `scripts/executar.bat` compila e inicia a aplicação.
Em Linux/macOS, use `bash scripts/executar.sh`.
O arquivo [prototipo.html](prototipo.html) é o registro da versão apresentada em
03/11: uma demonstração sem servidor, sem login e com o seletor "Ver como". Ele não é
mais atualizado; a versão atual do sistema é a aplicação Java acima.

## Organização

A estrutura segue o [exemplo do professor](https://github.com/profsauloaraujo/sgb-2025-01):
`pai`, `dominio-compartilhado`, módulos `dominio-*`, `aplicacao`, `infraestrutura`,
`apresentacao-backend` e `apresentacao-frontend`. O modelo do Context Mapper
fica em [oficina-campus.cml](oficina-campus.cml).

| Material | Conteúdo |
|---|---|
| [Domínio](docs/dominio.md) | Problema, personas, vocabulário e organização das telas |
| [Requisitos](docs/requisitos.md) | Histórias, campos e regras das vinte funcionalidades, do calendário e do login |
| [Mapa de histórias](docs/mapa-historias.md) | Atividades, incrementos e dependências |
| [Arquitetura](docs/arquitetura.md) | Módulos, DDD, regras entre contextos e padrões utilizados |
| [API](docs/api.md) | Rotas e exemplos de requisições |
| [FCCPD](docs/fccpd.md) | Concorrência e relação com a primeira entrega |
| [Desenvolvimento e apoio de IA](docs/interacoes/desenvolvimento.md) | Relato do processo e das ferramentas utilizadas |

## Testes

`mvn verify` executa os testes Java e os cenários Cucumber. Para os testes de
interface, instale Node 22+ e execute:

```sh
npm ci
npm test
npx playwright install chromium
npm run test:e2e
```

O teste de navegador entra como Marina e salva fichas pelas telas, cria a conta do
Lucas no portal, participa de uma oficina online (com o link da reunião no menu da
oficina), cancela e se inscreve de novo, confere a aba Pessoas como Beatriz e Marina,
responde a um atendimento e a uma sugestão e verifica os dados depois de reiniciar a
aplicação, usando um banco temporário. Os relatórios ficam em `target/` nos módulos correspondentes.
A validação opcional dos modelos usa Python 3.10+: `python scripts/verificar_cml.py`.

O grupo trabalha na branch `main`. Antes de enviar uma alteração, atualize com
`git pull --ff-only`, revise os arquivos e execute os testes da parte alterada.
