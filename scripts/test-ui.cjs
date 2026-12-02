// Testes das funções de apoio da interface (core.js) com os metadados de formularios/.
// As regras de negócio ficam no servidor e são testadas em Java (JUnit e Cucumber).
const {test}=require('node:test');const assert=require('node:assert/strict');const fs=require('node:fs');const path=require('node:path');const C=require('../apresentacao-frontend/src/main/resources/static/core.js');
const root=path.join(__dirname,'../apresentacao-backend/src/main/resources/formularios');
const modules=fs.readdirSync(root).filter(p=>p.endsWith('.json')).flatMap(p=>JSON.parse(fs.readFileSync(path.join(root,p))));
const mod=id=>modules.find(m=>m.id===id);
// Os exemplos indicam outras fichas como "@modulo:N"; aqui elas viram identidades fictícias.
const ref=v=>typeof v==='string'&&/^@\w+:\d+$/.test(v)?v.slice(1).replace(':','-'):v;
const resolve=seed=>Object.fromEntries(Object.entries(seed).map(([k,v])=>[k,Array.isArray(v)?v.map(ref):ref(v)]));
for(const m of modules){
 test(m.id+': exemplos respeitam o formato dos campos',()=>{for(const seed of m.seeds)assert.doesNotThrow(()=>C.validate(m,resolve(seed)));});
 test(m.id+': não aceitar campo obrigatório vazio',()=>{let f=m.fields.find(f=>f.required),data={...resolve(m.seeds[0]),[f.key]:null};assert.throws(()=>C.validate(m,data));});
 test(m.id+': não aceitar campo desconhecido',()=>{assert.throws(()=>C.validate(m,{...resolve(m.seeds[0]),inexistente:'x'}),/desconhecidos/);});
 test(m.id+': perfis, persona e lugar na interface',()=>{assert.ok(m.profiles.includes('organizacao'));assert.ok(['Marina','Beatriz'].includes(m.persona));assert.equal(m.community,!!m.communityStory);assert.ok(m.menu.every(p=>m.profiles.includes(p)));assert.ok(m.tab||m.menu.length,'a tela aparece no menu ou numa aba da oficina');if(m.tab)assert.ok(m.fields.some(f=>f.ref==='oficinas'),'aba da oficina exige vínculo');});
 for(const f of m.fields){test(m.id+'/'+f.key+': tipo incorreto',()=>{assert.throws(()=>C.validate(m,{...resolve(m.seeds[0]),[f.key]:{}}));});}
 test(m.id+': fichas arquivadas só são editadas na operação',()=>{assert.equal(C.canEdit(m,{estado:'ARQUIVADO'}),m.policy==='operacao'&&m.edit!==false);assert.equal(C.canEdit(m,{estado:'ATIVO'}),m.edit!==false);});
}
const oficinas=mod('oficinas');
const nova=(over={})=>({...resolve(oficinas.seeds[0]),...over});
test('oficinas: espaço obrigatório exceto online, data válida, limite e ao menos um instrutor',()=>{const base=nova();
 assert.throws(()=>C.validate(oficinas,{...base,espaco:'',modalidade:'Presencial'}),/exceto quando Modalidade for Online/);
 assert.doesNotThrow(()=>C.validate(oficinas,{...base,espaco:'',modalidade:'Online',link:'https://meet.google.com/abc-defg-hij'}));
 assert.throws(()=>C.validate(oficinas,{...base,data:'2026-02-31T10:00'}),/data e um horário válidos/);
 assert.throws(()=>C.validate(oficinas,{...base,limite:null}),/obrigatório/);
 assert.throws(()=>C.validate(oficinas,{...base,instrutores:[]}),/pelo menos 1/);
 assert.throws(()=>C.validate(oficinas,{...base,instrutores:['instrutores-0','instrutores-0']}),/repetir/);});
test('oficinas: link da reunião nas oficinas online e híbridas',()=>{
 assert.throws(()=>C.validate(oficinas,nova({modalidade:'Online',espaco:'',link:''})),/Link da reunião é obrigatório, exceto quando Modalidade for Presencial/);
 assert.throws(()=>C.validate(oficinas,nova({modalidade:'Híbrida',link:''})),/Link da reunião é obrigatório/);
 assert.throws(()=>C.validate(oficinas,nova({modalidade:'Online',espaco:'',link:'reunião amanhã'})),/URL/);
 assert.doesNotThrow(()=>C.validate(oficinas,nova({modalidade:'Presencial',link:''})),'presencial dispensa o link');});
test('inscrições: a situação é definida pelo sistema',()=>{const m=mod('inscricoes');
 const f=m.fields.find(x=>x.key==='situacao');assert.ok(f.readonly);assert.deepEqual(f.options,['Confirmada','Cancelada']);
 assert.equal(C.validate(m,{...resolve(m.seeds[0]),situacao:''}).situacao,'Confirmada');
 assert.deepEqual(m.actions,['cancelar']);assert.equal(m.create,false);assert.equal(m.archive,false);
 assert.throws(()=>C.validate(m,{...resolve(m.seeds[0]),telefone:'telefone'}),/dígitos/);});
test('agenda: oficina realizada e capacidade reduzida',()=>{const o={dados:nova()};
 assert.ok(C.realized(o,'2026-11-05T16:00'),'termina às 16h');assert.ok(!C.realized(o,'2026-11-05T15:59'));
 const records={espacos:[{id:'espacos-0',dados:{capacidade:30}}]};assert.ok(!C.overCapacity(o,records));
 records.espacos[0].dados.capacidade=10;assert.ok(C.overCapacity(o,records),'capacidade reduzida depois gera alerta');
 assert.ok(!C.overCapacity({dados:nova({modalidade:'Online',espaco:'',limite:500})},records),'online não ocupa espaço');});
test('vagas: participantes ativos da oficina',()=>{const records={participantes:[{estado:'ATIVO',dados:{oficina:'a'}},{estado:'ARQUIVADO',dados:{oficina:'a'}},{estado:'ATIVO',dados:{oficina:'b'}}]};
 assert.equal(C.occupied(records,'a'),1,'arquivar libera a vaga');});
