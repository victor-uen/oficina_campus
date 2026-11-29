/** Testes do DOM em memória (protótipo, sem servidor). Não substituem inspeção visual em navegador real.
 * Funciona com qualquer recorte do projeto: cada fluxo só roda quando as telas dele existem. */
const fs=require('node:fs'),path=require('node:path'),assert=require('node:assert/strict');
const {JSDOM}=require('jsdom');
const root=path.join(__dirname,'..');
const html=fs.readFileSync(path.join(root,'apresentacao-frontend/src/main/resources/static/index.html'),'utf8').replace(/<script[^>]*src=[^>]+><\/script>/g,'');
const dom=new JSDOM(html,{url:'https://oficina-campus.test/',runScripts:'outside-only'}),w=dom.window;
w.fetch=async()=>{throw Error('Offline controlado no teste')};w.structuredClone=structuredClone;w.scrollTo=()=>{};w.Element.prototype.scrollIntoView=()=>{};w.CAMPUS_AGORA='2026-10-20T12:00';
w.HTMLDialogElement.prototype.showModal=function(){this.setAttribute('open','')};w.HTMLDialogElement.prototype.close=function(){this.removeAttribute('open')};
const sleep=()=>new Promise(r=>setTimeout(r,10));
async function wait(check,what='Estado esperado'){for(let i=0;i<100;i++){if(check())return;await sleep()}throw Error(what+' não apareceu');}
const $=s=>w.document.querySelector(s),$$=s=>[...w.document.querySelectorAll(s)];
const click=selector=>{let el=$(selector);assert.ok(el,selector);el.click()};
const fill=(name,value)=>{const el=$('#drawer [name="'+name+'"]');assert.ok(el,name);el.value=value};
const submit=(id='record-form')=>$('#'+id).dispatchEvent(new w.Event('submit',{bubbles:true,cancelable:true}));
const closed=()=>wait(()=>!$('#drawer').open&&!$('#confirm').open,'Fechamento');
const confirm=async()=>{click('#accept-confirm');await wait(()=>!$('#confirm').open,'Confirmação');};
const store=()=>JSON.parse(w.localStorage.getItem('oficina-campus-v3-'+w.CAMPUS_EDITION));
async function route(hash){w.location.hash=hash;await wait(()=>w.location.hash==='#'+hash&&$('#conteudo')&&!$('#conteudo').textContent.includes('Preparando'));await sleep();}
(async()=>{
 for(const file of ['catalogo.js','core.js','app.js'])w.eval(fs.readFileSync(path.join(root,'apresentacao-frontend/src/main/resources/static',file),'utf8'));
 await wait(()=>$('.hero'));
 const has=id=>w.CAMPUS_MODULES.some(m=>m.id===id);
 assert.ok(w.document.body.textContent.includes('Boas ideias'));
 // Telas do menu: navegação e formulário
 const menu=$$('.sidebar .navlink').map(a=>a.getAttribute('href').slice(1));
 for(const m of w.CAMPUS_MODULES.filter(m=>m.menu.includes('organizacao'))){assert.ok(menu.includes(m.id),'menu: '+m.id);await route(m.id);assert.ok($('h1').textContent.includes(m.title));if(m.create===false){assert.ok(!$('[data-action="create"]'),m.id+' é somente consulta');continue;}click('[data-action="create"]');assert.ok($('#record-form'));click('[data-action="close"]');}
 for(const m of w.CAMPUS_MODULES.filter(m=>m.tab&&!m.menu.length))assert.ok(!menu.includes(m.id),m.id+' fica dentro da oficina');
 console.log('PASS: menu de Cadastros e Atividades internas, com formulário em cada tela.');

 // Oficina: criar, validar, conflito de agenda, capacidade, escapar HTML, arquivar e restaurar
 await route('oficinas');click('[data-action="create"]');
 const nova=(titulo,data,extra={})=>{fill('titulo',titulo);fill('apresentacao','Apresentação com dados fictícios para validar a interface.');fill('modalidade',extra.modalidade||'Presencial');fill('duracao',String(extra.duracao??120));fill('limite',String(extra.limite||10));fill('data',data);fill('espaco',extra.espaco??'demo-espacos-0');$$('#drawer [name="instrutores"]').forEach(c=>c.checked=c.value===(extra.instrutor||'demo-instrutores-1'));};
 nova('Oficina de teste DOM','2026-11-05T15:00',{duracao:0});submit();await wait(()=>$('.form-error'));assert.match($('.form-error').textContent,/inteiro/);
 fill('duracao','60');submit();await wait(()=>/Conflito de agenda: o espaço/.test($('.form-error')?.textContent||''),'Conflito de espaço');
 fill('espaco','demo-espacos-1');$$('#drawer [name="instrutores"]').forEach(c=>c.checked=c.value==='demo-instrutores-0');submit();await wait(()=>/Ana Ribeiro já ministra/.test($('.form-error').textContent),'Conflito de instrutor');
 $$('#drawer [name="instrutores"]').forEach(c=>c.checked=c.value==='demo-instrutores-1');fill('limite','21');submit();await wait(()=>/capacidade do espaço \(20\)/.test($('.form-error').textContent),'Capacidade');
 fill('limite','2');fill('data','2026-12-01T10:00');submit();await closed();
 let row=store().oficinas.find(r=>r.dados.titulo==='Oficina de teste DOM');assert.ok(row);
 await route('oficina/'+row.id);assert.ok($('h1').textContent.includes('Oficina de teste DOM'));assert.ok($('.tabs'));
 click('[data-action="edit"][data-module="oficinas"]');fill('titulo','<img src=x onerror=alert(1)>');submit();await closed();assert.equal($$('img[src="x"]').length,0);
 click('[data-action="arquivar"][data-module="oficinas"]');await confirm();assert.ok($('.oficinahead.past'),'arquivada fica acinzentada');click('[data-action="restaurar"][data-module="oficinas"]');await confirm();
 assert.equal(store().oficinas.find(r=>r.id===row.id).estado,'ATIVO');
 console.log('PASS: oficina com validação, conflito de espaço e instrutor, capacidade, HTML escapado, arquivar e restaurar.');

 // Calendário: clique na oficina abre a página dela; oficina realizada fica acinzentada
 await route('calendario');assert.ok($('.calendar'));assert.match($('.calhead h2').textContent,/Novembro de 2026/);
 click('.calevent[data-id="demo-oficinas-0"]');await wait(()=>w.location.hash==='#oficina/demo-oficinas-0'&&$('h1')?.textContent.includes('Introdução'),'Página da oficina');
 await route('calendario');click('[data-action="month"][data-delta="-1"]');click('[data-action="month"][data-delta="-1"]');assert.ok($('.calevent.past[data-id="demo-oficinas-3"]'),'setembro mostra a oficina realizada');
 await route('oficinas');assert.ok($('.card.past'),'oficina realizada acinzentada na lista');
 console.log('PASS: calendário interativo e oficina realizada acinzentada.');

 // Abas da oficina
 if(has('kits')){
  await route('oficina/demo-oficinas-0/recursos');assert.ok($('#sec-kits'));click('[data-action="createin"][data-module="kits"]');assert.ok($('#drawer input[type="hidden"][name="oficina"]'),'oficina já escolhida');
  fill('nome','Kit DOM');$('#drawer [name="componente"]').value='Cartolina';submit();await closed();assert.equal(store().kits.find(r=>r.dados.nome==='Kit DOM').dados.oficina,'demo-oficinas-0');
  // Reservar o notebook (reservado para a oficina 2) numa oficina do mesmo horário é recusado.
  await route('oficinas');click('[data-action="create"]');nova('Oficina simultânea','2026-11-19T10:00',{espaco:'demo-espacos-0',instrutor:'demo-instrutores-1',duracao:60});$$('#drawer [name="instrutores"]').forEach(c=>c.checked=false);
  submit();await wait(()=>$('.form-error'));const instrs=store().instrutores;assert.ok(instrs.length>=2);
  // cria um instrutor livre para a oficina simultânea
  click('[data-action="close"]');await route('instrutores');click('[data-action="create"]');fill('nome','Carla Dias');fill('apresentacao','Instrutora de teste.');fill('especialidade','Design');submit();await closed();
  const carla=store().instrutores.find(r=>r.dados.nome==='Carla Dias').id;
  await route('oficinas');click('[data-action="create"]');nova('Oficina simultânea','2026-11-19T10:00',{espaco:'demo-espacos-0',instrutor:carla,duracao:60});submit();await closed();
  const sim=store().oficinas.find(r=>r.dados.titulo==='Oficina simultânea');
  await route('oficina/'+sim.id+'/recursos');click('[data-action="reserve"][data-module="equipamentos"]');$('#f-escolha').value='demo-equipamentos-1';submit('reserve-form');await wait(()=>/Conflito de agenda/.test($('.form-error')?.textContent||''),'Conflito de equipamento');
  $('#f-escolha').value='demo-equipamentos-0';submit('reserve-form');await closed();assert.ok(store().equipamentos[0].dados.oficinas.includes(sim.id));
  click('[data-action="unreserve"][data-module="equipamentos"]');await confirm();assert.ok(!store().equipamentos[0].dados.oficinas.includes(sim.id));
  console.log('PASS: aba Recursos com kit, reserva de equipamento e conflito de horário.');
 }
 if(has('participantes')){
  // Lucas manifesta interesse; a mensagem fala do e-mail; Beatriz aceita e o interesse vira participante.
  click('[data-action="profile"][data-profile="comunidade"]');await wait(()=>$('.sitehead'));
  assert.ok($('.portalcourse.past'),'oficina realizada acinzentada no portal');
  assert.ok($('.portalcourse.past [data-action="community"][data-module="avaliacoes"]'),'avaliar só na realizada');
  assert.equal($$('.portalcourse:not(.past) [data-module="avaliacoes"]').length,0);
  click(`[data-action="community"][data-module="interesses"][data-oficina="${row.id}"]`);
  assert.deepEqual($$('#drawer input:not([type=hidden]),#drawer select').map(e=>e.name),['nome','email','telefone','profissao']);
  fill('nome','Lucas Pereira');fill('email','lucas@example.com');fill('telefone','12');submit();await wait(()=>/Telefone/.test($('.form-error')?.textContent||''));
  fill('telefone','(81) 97777-0000');fill('profissao','Estudante');submit();await wait(()=>$('.confirmation'));
  assert.match($('.confirmation').textContent,/receberá mais informações no e-mail lucas@example.com/);click('[data-action="close"]');
  click('[data-action="profile"][data-profile="apoio"]');await wait(()=>$('.checklist'));
  const nav=$$('.navlink').map(a=>a.getAttribute('href'));assert.ok(nav.includes('#calendario')&&nav.includes('#oficinas'));assert.ok(!nav.includes('#instrutores')&&!nav.includes('#dominio')&&!nav.includes('#faq'));
  await route('oficina/'+row.id+'/pessoas');assert.ok(!$('[data-action="edit"][data-module="oficinas"]'),'Beatriz não edita os dados da oficina');
  click('[data-action="aceitar"][data-module="interesses"]');await confirm();
  assert.equal(store().interesses.find(r=>r.dados.email==='lucas@example.com').dados.situacao,'Aceita');
  assert.ok(store().participantes.some(p=>p.dados.email==='lucas@example.com'&&p.dados.oficina===row.id));
  click('[data-action="createin"][data-module="participantes"]');fill('nome','Rita Alves');fill('email','rita@example.com');fill('telefone','(81) 96666-0000');fill('profissao','Analista');submit();await closed();
  assert.ok($('#sec-participantes button[disabled]').textContent.includes('Vagas esgotadas'),'limite 2 atingido');
  click('[data-action="profile"][data-profile="comunidade"]');await wait(()=>$('.sitehead'));
  assert.ok($(`.portalcourse .soldout`)?.textContent.includes('Vagas esgotadas'));
  console.log('PASS: interesse pelo portal com aviso de e-mail, aceite vira participante e vagas esgotadas.');
  click('[data-action="profile"][data-profile="organizacao"]');await wait(()=>$('.hero'));
 }
 if(has('materiais')){
  await route('oficina/demo-oficinas-0/preparacao');assert.ok($('#sec-leituras'));
  click('[data-action="createin"][data-module="leituras"]');fill('titulo','Introdução à lógica');fill('autor','Autor Fictício');fill('tipo','Capítulo');fill('obrigatoriedade','Opcional');fill('ordem','2');submit();await closed();
  const leitura=store().leituras.find(r=>r.dados.titulo==='Introdução à lógica');assert.equal(leitura.estado,'OCULTO');
  click(`[data-action="detail"][data-id="${leitura.id}"]`);click('#drawer [data-action="publicar"]');await confirm();
  await route('portal');assert.ok($('.previewline'));assert.ok(w.document.body.textContent.includes('Introdução à lógica'),'leitura publicada no cartão da oficina');
  console.log('PASS: aba Preparação com leitura complementar publicada no portal.');
 }
 for(const id of ['atendimentos','sugestoes'].filter(has)){
  // Lucas envia pelo portal. Quando a tela tem a ação "responder", Marina responde e arquiva; senão, apenas consulta. Beatriz sempre só consulta.
  const responde=(w.CAMPUS_MODULES.find(m=>m.id===id).actions||[]).includes('responder');
  click('[data-action="profile"][data-profile="comunidade"]');await wait(()=>$('.sitehead'));
  click(`.sitenav [data-action="community"][data-module="${id}"]`);
  if(id==='atendimentos'){fill('assunto','Certificado da oficina');fill('descricao','A oficina emite certificado de participação?');fill('categoria','Dúvida');}
  else{fill('titulo','Introdução ao Arduino');fill('descricao','Montar o primeiro circuito com sensores.');fill('justificativa','Muitos alunos pediram eletrônica.');fill('publico','Iniciantes');}
  submit();await closed();const novo=store()[id][0];assert.equal(novo.estado,'ATIVO');
  click('[data-action="profile"][data-profile="apoio"]');await wait(()=>$('.supportgrid'));await route(id);
  assert.ok(!$('[data-action="create"]'));click(`[data-action="detail"][data-id="${novo.id}"]`);
  assert.ok(!$('#drawer [data-action="edit"]')&&!$('#drawer [data-action="arquivar"]')&&!$('#drawer [data-action="responder"]'),id+': Beatriz só consulta');click('[data-action="close"]');
  click('[data-action="profile"][data-profile="organizacao"]');await wait(()=>$('.hero'));await route(id);
  assert.ok(!$('[data-action="create"]'));click(`[data-action="detail"][data-id="${novo.id}"]`);assert.ok(!$('#drawer [data-action="edit"]'),id+': o texto de Lucas não é editado');
  if(!responde){assert.ok(!$('#drawer [data-action="arquivar"]')&&!$('#drawer [data-action="responder"]'),id+': somente consulta');click('[data-action="close"]');continue;}
  click('#drawer [data-action="responder"]');await wait(()=>$('#respond-form'));
  const situacao=id==='atendimentos'?'Respondido':'Aprovada';$('#f-situacao').value=situacao;$('#f-resposta').value='';submit('respond-form');await wait(()=>/Resposta deve ter/.test($('.form-error')?.textContent||''),'Resposta vazia');
  $('#f-resposta').value='Obrigada! Vamos tratar disso.';submit('respond-form');await closed();
  const respondido=store()[id].find(r=>r.id===novo.id);assert.equal(respondido.dados.situacao,situacao);assert.equal(respondido.dados.resposta,'Obrigada! Vamos tratar disso.');
  click(`[data-action="detail"][data-id="${novo.id}"]`);click('#drawer [data-action="arquivar"]');await confirm();assert.equal(store()[id].find(r=>r.id===novo.id).estado,'ARQUIVADO');
 }
 if(has('atendimentos'))console.log('PASS: atendimento e sugestão enviados pelo portal; Marina responde quando a tela permite; Beatriz apenas consulta.');
 if(has('usuarios')){
  // Contas de acesso no protótipo: cadastro, e-mail único e desativação (sem senhas na demonstração).
  await route('usuarios');click('[data-action="create"]');fill('nome','Joana Reis');fill('email','joana.reis@example.com');fill('papel','Comunidade');submit();
  await wait(()=>/criadas pelo próprio aluno/.test($('.form-error')?.textContent||''),'Conta da comunidade');
  fill('papel','Apoio');submit();await wait(()=>$('.confirmation'),'Conta salva');assert.match($('.confirmation').textContent,/Na demonstração não há senhas/);click('#drawer [data-action="close"]');await closed();
  click('[data-action="create"]');fill('nome','Outra Joana');fill('email','JOANA.REIS@example.com');fill('papel','Apoio');submit();await wait(()=>/Já existe uma conta/.test($('.form-error')?.textContent||''),'E-mail repetido');click('[data-action="close"]');
  const conta=store().usuarios.find(r=>r.dados.email==='joana.reis@example.com');click(`[data-action="detail"][data-id="${conta.id}"]`);assert.match($('#drawer [data-action="arquivar"]').textContent,/Desativar/);click('#drawer [data-action="arquivar"]');await confirm();
  assert.equal(store().usuarios.find(r=>r.id===conta.id).estado,'ARQUIVADO');
  click('[data-action="profile"][data-profile="apoio"]');await wait(()=>$('.supportgrid'));assert.ok(!$('.sidebar [href="#usuarios"]'),'Beatriz não vê as contas');
  click('[data-action="profile"][data-profile="organizacao"]');await wait(()=>$('.hero'));
  console.log('PASS: contas de acesso com e-mail único e desativação; Beatriz não vê as contas.');
 }
 click('[data-action="profile"][data-profile="organizacao"]');await wait(()=>$('.hero'));
 if(has('faq')||has('comunicados')){
  click('[data-action="profile"][data-profile="comunidade"]');await wait(()=>$('.sitehead'));
  if(has('comunicados')){click('[data-action="portaltab"][data-tab="comunicados"]');await wait(()=>$('.portalitem'));}
  if(has('faq')){click('[data-action="portaltab"][data-tab="faq"]');await wait(()=>$('.faqitem'));}
  click('[data-action="profile"][data-profile="organizacao"]');await wait(()=>$('.hero'));
  console.log('PASS: abas Comunicados e Perguntas frequentes do portal.');
 }
 await route('mapa');assert.equal($$('button.storycard').length,w.CAMPUS_MODULES.length*3);await route('dominio');assert.equal($$('.persona').length,3);await route('roteiro');assert.ok($$('.timeline-row').length>=3);
 console.log('PASS: mapa, personas e roteiro.');
 dom.window.close();
})().catch(e=>{console.error(e);dom.window.close();process.exitCode=1});
