const {test}=require('node:test');const assert=require('node:assert/strict');const fs=require('node:fs');const path=require('node:path');const C=require('../apresentacao-frontend/src/main/resources/static/core.js');
const root=path.join(__dirname,'../apresentacao-backend/src/main/resources/formularios');
const modules=fs.readdirSync(root).filter(p=>p.endsWith('.json')).flatMap(p=>JSON.parse(fs.readFileSync(path.join(root,p))));
for(const m of modules){
 test(m.id+': exemplos respeitam o contrato',()=>{for(const seed of m.seeds)assert.doesNotThrow(()=>C.validate(m,seed));});
 test(m.id+': preservar dados e política de restauração',()=>{let r={estado:C.initial(m)};r.estado=C.transition(m,r,'arquivar');assert.equal(r.estado,'ARQUIVADO');assert.equal(C.canEdit(m,r),m.policy==='operacao');r.estado=C.transition(m,r,'restaurar');assert.equal(r.estado,C.initial(m));});
 test(m.id+': não aceitar campo obrigatório vazio',()=>{let f=m.fields.find(f=>f.required),data={...m.seeds[0],[f.key]:null};assert.throws(()=>C.validate(m,data));});
 for(const f of m.fields){test(m.id+'/'+f.key+': tipo incorreto',()=>{assert.throws(()=>C.validate(m,{...m.seeds[0],[f.key]:{}}));});}
 if(m.policy==='conteudo')test(m.id+': publicação explícita',()=>{let r={estado:C.initial(m)};assert.equal(r.estado,'OCULTO');r.estado=C.transition(m,r,'publicar');assert.equal(r.estado,'VISIVEL');assert.throws(()=>C.transition(m,r,'publicar'));r.estado=C.transition(m,r,'arquivar');r.estado=C.transition(m,r,'restaurar');assert.equal(r.estado,'OCULTO');});
}
