/** Testes do DOM em memória. Não substituem inspeção visual em navegador real. */
const fs=require('node:fs'),path=require('node:path'),assert=require('node:assert/strict');
const {JSDOM}=require('jsdom');
const root=path.join(__dirname,'..');
const html=fs.readFileSync(path.join(root,'apresentacao-frontend/src/main/resources/static/index.html'),'utf8').replace(/<script[^>]*src=[^>]+><\/script>/g,'');
const dom=new JSDOM(html,{url:'https://oficina-campus.test/',runScripts:'outside-only'}),w=dom.window;
w.fetch=async()=>{throw Error('Offline controlado no teste')};w.structuredClone=structuredClone;w.scrollTo=()=>{};w.Element.prototype.scrollIntoView=()=>{};
w.HTMLDialogElement.prototype.showModal=function(){this.setAttribute('open','')};w.HTMLDialogElement.prototype.close=function(){this.removeAttribute('open')};
const sleep=()=>new Promise(r=>setTimeout(r,10));
async function wait(check){for(let i=0;i<100;i++){if(check())return;await sleep()}throw Error('Estado esperado não apareceu');}
const click=selector=>{let el=w.document.querySelector(selector);assert.ok(el,selector);el.click()};
const fill=(name,value)=>{w.document.querySelector('[name="'+name+'"]').value=value};
const submit=()=>w.document.querySelector('#record-form').dispatchEvent(new w.Event('submit',{bubbles:true,cancelable:true}));
async function route(id){w.location.hash=id;await wait(()=>(['dominio','mapa','roteiro'].includes(id)?w.document.querySelector('.presentationtabs a.active')?.getAttribute('href'):w.document.querySelector('.navlink.active')?.getAttribute('href'))==='#'+id);}
(async()=>{
 for(const file of ['catalogo.js','core.js','app.js'])w.eval(fs.readFileSync(path.join(root,'apresentacao-frontend/src/main/resources/static',file),'utf8'));
 await wait(()=>w.document.querySelector('.hero'));
 assert.ok(w.document.body.textContent.includes('Boas ideias'));
 for(const m of w.CAMPUS_MODULES){await route(m.id);assert.ok(w.document.querySelector('h1').textContent.includes(m.title));click('[data-action="create"]');assert.ok(w.document.querySelector('#record-form'));click('[data-action="close"]');}
 console.log('PASS: navegação e formulário de todos os módulos.');
 await route('oficinas');click('[data-action="create"]');fill('titulo','Oficina de teste DOM');fill('apresentacao','Apresentação com dados fictícios para validar a interface.');fill('modalidade','Online');fill('duracao','0');submit();await wait(()=>w.document.querySelector('.form-error'));assert.match(w.document.querySelector('.form-error').textContent,/inteiro/);fill('duracao','120');submit();await wait(()=>!w.document.querySelector('#drawer').open);assert.ok(w.document.body.textContent.includes('Oficina de teste DOM'));
 let row=JSON.parse(w.localStorage.getItem('oficina-campus-v1-'+w.CAMPUS_EDITION)).oficinas.find(r=>r.dados.titulo==='Oficina de teste DOM');
 click('[data-action="detail"][data-id="'+row.id+'"]');click('[data-action="edit"][data-id="'+row.id+'"]');fill('titulo','<img src=x onerror=alert(1)>');submit();await wait(()=>!w.document.querySelector('#drawer').open);assert.equal(w.document.querySelectorAll('img[src="x"]').length,0);
 click('[data-action="detail"][data-id="'+row.id+'"]');click('[data-action="arquivar"]');click('#accept-confirm');await wait(()=>!w.document.querySelector('#confirm').open);click('[data-action="detail"][data-id="'+row.id+'"]');assert.equal(w.document.querySelector('[data-action="edit"][data-id="'+row.id+'"]'),null);click('[data-action="restaurar"]');click('#accept-confirm');await wait(()=>!w.document.querySelector('#confirm').open);
 console.log('PASS: criar, validar, editar, escapar HTML, arquivar e restaurar oficina.');
 if(w.CAMPUS_MODULES.some(m=>m.id==='materiais')){
  await route('materiais');let material=JSON.parse(w.localStorage.getItem('oficina-campus-v1-'+w.CAMPUS_EDITION)).materiais[0];click('[data-action="detail"][data-id="'+material.id+'"]');click('[data-action="publicar"]');click('#accept-confirm');await wait(()=>!w.document.querySelector('#confirm').open);await route('portal');assert.ok(w.document.querySelector('.portalitem'));console.log('PASS: publicação manual aparece no portal.');
 }
 await route('mapa');assert.equal(w.document.querySelectorAll('button.storycard').length,w.CAMPUS_MODULES.length*3);await route('dominio');assert.equal(w.document.querySelectorAll('.persona').length,3);await route('roteiro');assert.ok(w.document.querySelectorAll('.timeline-row').length>=3);
 console.log('PASS: mapa, personas e roteiro.');
 dom.window.close();
})().catch(e=>{console.error(e);dom.window.close();process.exitCode=1});
