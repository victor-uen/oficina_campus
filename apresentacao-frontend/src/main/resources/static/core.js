(function(root){
'use strict';
/* Funções de apoio da interface. Elas conferem o formato dos campos antes do envio, para a mensagem
 * aparecer no formulário; as regras de negócio (agenda, vagas, inscrições) são decididas pelo servidor. */
const fail=(message,status=400)=>{const e=new Error(message);e.status=status;throw e;};
const TEL=/^[0-9()+\- ]+$/;
function validate(m,data){
 const result={};
 if(!data||Object.keys(data).some(k=>!m.fields.some(f=>f.key===k)))fail('O cadastro contém campos desconhecidos.');
 for(const f of m.fields){let v=data[f.key];if(typeof v==='string')v=v.trim();
  if(f.kind==='ref'&&f.multiple){if(v===undefined||v===null)v=[];if(!Array.isArray(v)||v.some(x=>typeof x!=='string'||!/^[A-Za-z0-9_-]+$/.test(x.trim())))fail(`${f.label} deve indicar registros existentes.`);v=v.map(x=>x.trim());if(v.length<(f.required?Math.max(1,f.min):0))fail(`${f.label}: escolha pelo menos ${Math.max(1,f.min)}.`);if(new Set(v).size!==v.length)fail(`${f.label} não pode repetir o mesmo registro.`);result[f.key]=v;continue;}
  if(v===undefined||v===null||v===''){if(f.required)fail(`${f.label} é obrigatório.`);if(f.requiredUnless){const [campo,valor]=f.requiredUnless.split('=');const outro=m.fields.find(x=>x.key===campo);if(String(data[campo]??'').trim()!==valor)fail(`${f.label} é obrigatório, exceto quando ${outro?outro.label:campo} for ${valor}.`);}result[f.key]=f.kind==='number'?null:f.readonly&&f.kind==='select'?f.options[0]:'';continue;}
  if(f.kind==='number'){if(typeof v!=='number'||!Number.isInteger(v)||v<f.min||v>f.max)fail(`${f.label} deve ser um inteiro de ${f.min} a ${f.max}.`);}
  else if(f.kind==='list'){if(!Array.isArray(v)||!v.length||v.some(x=>typeof x!=='string'||!x.trim()||x.trim().length>f.max))fail(`${f.label}: inclua pelo menos um componente válido, com até ${f.max} caracteres.`);v=v.map(x=>x.trim());}
  else {if(typeof v!=='string')fail(`${f.label} deve ser texto.`);if(v.length<f.min||(f.max>0&&v.length>f.max))fail(`${f.label} deve ter ${f.min} a ${f.max} caracteres.`);
   if(f.kind==='select'&&!f.options.includes(v))fail(`${f.label} possui uma opção inválida.`);
   if(f.kind==='singleline'&&/[\r\n]/.test(v))fail(`${f.label} deve ocupar uma única linha.`);
   if(f.kind==='email'&&!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v))fail(`${f.label} deve ter formato de e-mail.`);
   if(f.kind==='tel'){const n=(v.match(/\d/g)||[]).length;if(!TEL.test(v)||n<8||n>15)fail(`${f.label} deve ter de 8 a 15 dígitos, com DDD. Ex.: (81) 99999-0000.`);}
   if(f.kind==='ref'&&!/^[A-Za-z0-9_-]+$/.test(v))fail(`${f.label} deve indicar uma ficha existente.`);
   if(f.kind==='datetime'){const ok=/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}$/.test(v)&&(()=>{const d=new Date(v+':00Z');return !isNaN(d)&&d.toISOString().slice(0,16)===v;})();if(!ok)fail(`${f.label} deve ser uma data e um horário válidos (AAAA-MM-DDTHH:MM).`);}
   if(f.kind==='url'){try{let u=new URL(v);if(!['http:','https:'].includes(u.protocol)||!u.hostname)throw Error();}catch{fail(`${f.label} deve ser uma URL HTTP ou HTTPS com host.`);}}
  }result[f.key]=v;
 }return result;
}
/* ---------- Agenda, vagas e oficinas realizadas ---------- */
const minutes=s=>Date.parse(s+':00Z')/60000;
/** Início e fim (em minutos) de uma oficina. */
function span(o){const d=o.dados||o,s=minutes(d.data);return [s,s+Number(d.duracao||0)];}
/** Uma oficina já aconteceu quando o horário de término passou. "agora" no formato AAAA-MM-DDTHH:MM. */
function realized(o,agora){return span(o)[1]<=minutes(agora);}
const usesSpace=d=>d.modalidade!=='Online'&&!!d.espaco;
const list=(records,id)=>(records&&records[id])||[];
const find=(records,mod,id)=>list(records,mod).find(r=>r.id===id);
/** Vagas ocupadas: participantes ativos da oficina. */
function occupied(records,oficina){return list(records,'participantes').filter(p=>p.estado==='ATIVO'&&p.dados.oficina===oficina).length;}
/** Oficina acima da capacidade atual do espaço (a capacidade pode ter sido reduzida depois). */
function overCapacity(o,records){const d=o.dados;if(!usesSpace(d))return false;const e=find(records,'espacos',d.espaco);return !!(e&&e.dados.capacidade!=null&&d.limite>e.dados.capacidade);}
/** Fichas arquivadas não são editadas, exceto as de operação (tarefas e ocorrências). */
function canEdit(m,r){return m.edit!==false&&(m.policy==='operacao'||r.estado!=='ARQUIVADO');}
const Core={validate,occupied,overCapacity,realized,span,canEdit,fail};
if(typeof module!=='undefined'&&module.exports)module.exports=Core;else root.CampusCore=Core;
})(typeof window!=='undefined'?window:globalThis);
