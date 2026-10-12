// Offline static catalog renderer. No JavaScript is shipped to the catalog pages.
import fs from 'node:fs';
import path from 'node:path';
import { createRequire } from 'node:module';
import { fileURLToPath } from 'node:url';
import ts from 'typescript';
import React from 'react';
import { renderToStaticMarkup } from 'react-dom/server';

const root=path.resolve(path.dirname(fileURLToPath(import.meta.url)),'..');
const ref=path.join(root,'passkey-compass-ui-reference');
const require=createRequire(import.meta.url);
const cache=new Map();
function load(file) {
  if(!path.extname(file))file=['.tsx','.ts','/index.ts'].map(s=>file+s).find(fs.existsSync)??file;
  if(cache.has(file))return cache.get(file).exports;
  if(file.endsWith('.png'))return '../assets/branding/logo.png';
  if(file.endsWith('.json'))return JSON.parse(fs.readFileSync(file,'utf8'));
  const module={exports:{}};cache.set(file,module);
  const js=ts.transpileModule(fs.readFileSync(file,'utf8'),{compilerOptions:{module:ts.ModuleKind.CommonJS,target:ts.ScriptTarget.ES2022,jsx:ts.JsxEmit.ReactJSX,esModuleInterop:true}}).outputText;
  new Function('require','module','exports',js)(id=>id.startsWith('.')?load(path.resolve(path.dirname(file),id)):require(id),module,module.exports);
  return module.exports;
}
const {defaultState}=load(path.join(ref,'fixtures/state.ts'));
const {screenInfo,guideInsights,dialogInsights}=load(path.join(ref,'copy/presentation.tsx'));
const {default:Surface}=load(path.join(ref,'layout/ReferenceSurface.tsx'));
const ui=load(path.join(ref,'components/index.ts'));
const h=React.createElement;
const write=(name,content)=>{const p=path.join(ref,name);fs.mkdirSync(path.dirname(p),{recursive:true});fs.writeFileSync(p,content)};
const escape=s=>String(s).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const backup=defaultState.selectedBackup;
const draft={id:1,backup,viewed:true,sourceDevice:'original'};
const ready={fileSaved:true,keySaved:true,currentDraft:draft,latestKit:backup,lastBackup:backup.createdAt,readiness:2};
const variants=[];
function add(id,label,screen,patch={},note='') {variants.push({id,label,screen,patch,note});}
for(const [screen,[label]] of Object.entries(screenInfo)) {
  const patch={};
  if(['key','confirm-key'].includes(screen))Object.assign(patch,{currentDraft:{...draft,backup:{...backup,confirmed:false}},fileSaved:true,words:defaultState.words});
  if(screen==='kit-done')Object.assign(patch,ready);
  if(screen==='restore-done')Object.assign(patch,{newPhoneAccounts:defaultState.accounts,device:'new'});
  if(['restore','restore-key','checking','verified','error'].includes(screen))Object.assign(patch,{device:'new'});
  add(screen,label,screen,patch);
}
add('setup-screen-lock','Set up unlock — phone screen lock','setup',{pendingUnlockMethod:'pin'});
add('setup-new-phone','Set up unlock — restored phone','setup',{device:'new'});
add('vault-empty','Vault — empty','vault',{accounts:[]});
add('vault-no-results','Vault — no search matches','vault',{query:'NoMatchingSite'});
add('vault-search','Vault — filtered search','vault',{query:'GitHub'});
add('vault-toast','Vault — confirmation status','vault',{toast:'Demo account saved.'});
add('detail-revealed','Account detail — revealed sample password','detail',{revealed:true});
add('detail-no-notes','Account detail — no notes','detail',{selected:{...defaultState.selected,notes:''}});
add('add-account','Add account — empty form','edit',{isNew:true,form:{id:5,site:'',username:'',password:'',notes:'',passkey:false,checked:false}});
add('edit-errors','Add account — required-field errors','edit',{isNew:true,form:{id:5,site:'',username:'',password:'',notes:'',passkey:false,checked:false},formError:'required'});
add('locked-screen-lock','Locked — phone screen lock','locked',{unlockMethod:'pin'});
add('recovery-ready','Readiness — kit ready','recovery',ready);
add('recovery-stale','Readiness — backup needs updating','recovery',{...ready,readiness:1,accounts:defaultState.accounts.slice(0,3)});
add('recovery-unfinished','Readiness — unfinished kit','recovery',{currentDraft:{...draft,backup:{...backup,confirmed:false}},fileSaved:true,readiness:3});
add('recovery-practice-complete','Readiness — tutorial complete, kit unchanged','recovery',{practiceCompleted:true});
add('backup-saved','Backup — file saved, key pending','backup',{fileSaved:true,currentDraft:{...draft,backup:{...backup,confirmed:false}}});
add('key-hidden','Key — hidden after confirmation','key',ready);
add('confirm-key-error','Key confirmation — mismatch','confirm-key',{currentDraft:draft,fileSaved:true,confirmValue:'incomplete sample words',keyError:'The complete key does not match. Check all 12 words and their order.'});
add('kit-stale','Completed kit — stale snapshot warning','kit-done',{...ready,readiness:1});
add('practice-key','Practice — enter sample key','practice',{practiceStep:1});
add('practice-key-error','Practice — wrong sample key','practice',{practiceStep:1,practiceKeyValue:'incorrect sample words',practiceKeyError:'Key doesn’t match. Check all 12 words and their order.'});
add('practice-review','Practice — sample accounts restored','practice',{practiceStep:2,practiceRestored:true});
add('restore-no-backup','Restore — no demo backups available','restore',{device:'new',savedBackups:[]});
add('restore-no-file','Restore — no file selected','restore-key',{device:'new',selectedBackup:null});
add('restore-key-entered','Restore — complete sample key entered','restore-key',{device:'new',restoreValue:defaultState.words.join(' ')});
add('verified-existing','Restore preview — existing vault warning','verified',{device:'new',newPhoneAccounts:defaultState.accounts.slice(0,2)});
add('restore-done-configured','Restore complete — unlock already configured','restore-done',{device:'new',newPhoneAccounts:defaultState.accounts,deviceSettings:{original:{configured:true},new:{configured:true}}});
for(const errorType of ['damaged','version','missing-file','missing-key'])add(`error-${errorType}`,`Restore error — ${errorType}`,'error',{device:'new',errorType});
add('service-github','Passkey guidance — GitHub','service',{service:'GitHub'});
add('service-complete','Passkey checklist — self-reported complete','service',{serviceChecks:{...defaultState.serviceChecks,'Google account':[true,true,true]}});
add('settings-screen-lock','Settings — phone screen lock','settings',{unlockMethod:'pin'});
add('dialog-biometric','Dialog — biometric prompt','locked',{overlay:'biometric'});
add('dialog-biometric-error','Dialog — authentication failed','locked',{overlay:'biometric',authenticationFailed:true});
add('dialog-credential','Dialog — device credential prompt','locked',{overlay:'biometric',promptMethod:'pin'});
add('dialog-save','Dialog — save location','backup',{overlay:'save'});
add('dialog-save-unselected','Dialog — choose destination first','backup',{overlay:'save',pickerLocation:''});
add('dialog-save-error','Dialog — save failed','backup',{overlay:'save',saveError:'Couldn’t save the file. Try again or choose another location.'});
add('dialog-open','Dialog — open backup','restore',{overlay:'open',savePurpose:'restore',device:'new'});
add('dialog-open-empty','Dialog — no backups at location','restore',{overlay:'open',savePurpose:'restore',availableBackups:[],pickerBackupId:0,pickerLocation:'USB drive',openLocation:'USB drive',device:'new'});
add('dialog-open-practice','Dialog — choose sample backup','practice',{overlay:'open',savePurpose:'practice'});
add('dialog-delete','Dialog — delete account','detail',{overlay:'delete'});
add('dialog-replace','Dialog — restore to empty phone','verified',{overlay:'replace',device:'new'});
add('dialog-replace-existing','Dialog — replace existing vault','verified',{overlay:'replace',device:'new',newPhoneAccounts:defaultState.accounts.slice(0,2)});
add('dialog-generator','Dialog — password generator','edit',{overlay:'generator'});
add('dialog-generator-empty','Dialog — generator options disabled','edit',{overlay:'generator',letters:false,numbers:false,symbols:false,charset:'',generated:''});
add('dialog-external-google','Dialog — provider link guidance','service',{overlay:'external'});
add('dialog-external-github','Dialog — GitHub link guidance','service',{overlay:'external',service:'GitHub'});
write('fixtures/variants.json',JSON.stringify(variants,null,2)+'\n');

const fontCss=`@font-face{font-family:Geist;src:url('../assets/fonts/Geist-Variable.ttf') format('truetype');font-weight:100 900;font-style:normal;font-display:swap;}\n@font-face{font-family:'Geist Mono';src:url('../assets/fonts/GeistMono-Variable.ttf') format('truetype');font-weight:100 900;font-style:normal;font-display:swap;}\n`;
write('design-tokens/fonts.css',fontCss);
const catalogCss=`
.catalog {max-width:1100px;margin:0 auto;padding:32px 24px;font-family:Geist,system-ui,sans-serif;}
.catalog h1{font-size:28px;font-weight:650;line-height:1.2;margin-bottom:12px;}
.catalog h2{font-size:20px;font-weight:600;margin:28px 0 12px;}
.catalog p{max-width:760px;line-height:1.6;margin:8px 0;}
.catalog a{color:#30664a;text-decoration:underline;text-underline-offset:3px;}
.catalog nav{display:flex;gap:20px;flex-wrap:wrap;margin:20px 0;}
.catalog-list{columns:3 250px;column-gap:32px;list-style:none;padding:0;}
.catalog-list li{break-inside:avoid;padding:9px 0;border-bottom:1px solid #d2d6d4;}
.catalog-kicker{font-size:12px;text-transform:uppercase;letter-spacing:.08em;color:#65736a;font-weight:600;}
.preview-layout{display:flex;align-items:flex-start;gap:40px;flex-wrap:wrap;margin-top:24px;}
.preview-description{max-width:380px;flex:1;min-width:260px;}
.reference-surface{flex:none;outline:1px solid #d2d6d4;}
.reference-surface details>summary{cursor:pointer;}
.component-grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(300px,1fr));gap:24px;}
.component-example{border-top:1px solid #d2d6d4;padding-top:16px;}
@media(max-width:430px){.catalog{padding:20px 12px}.reference-surface{width:min(360px,calc(100vw - 24px))}}
`;
const twReq=createRequire(require.resolve('@tailwindcss/vite'));
const {compile}=twReq('@tailwindcss/node');
const {Scanner}=twReq('@tailwindcss/oxide');
const scanner=new Scanner({});
const tsxFiles=[];
function files(dir){for(const entry of fs.readdirSync(dir,{withFileTypes:true})){const p=path.join(dir,entry.name);if(entry.isDirectory())files(p);else if(/\.tsx?$/.test(p))tsxFiles.push(p);}}
files(ref);
const candidates=scanner.scanFiles(tsxFiles.map(file=>({content:fs.readFileSync(file,'utf8'),extension:path.extname(file).slice(1)})));
const compiled=await compile('@import "tailwindcss" source(none);\n'+fs.readFileSync(path.join(ref,'design-tokens/theme.css'),'utf8'),{base:root,onDependency:()=>{}});
write('design-tokens/reference.css',fontCss+compiled.build(candidates)+catalogCss);
const csp="default-src 'none'; img-src 'self' data:; style-src 'self' 'unsafe-inline'; font-src 'self'; script-src 'none'; connect-src 'none'; base-uri 'none'; form-action 'none'";
function document(title,content,depth=1){const prefix=depth?'../':'';return `<!doctype html><html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><meta http-equiv="Content-Security-Policy" content="${csp}"><title>${escape(title)} · Passkey Compass UI reference</title><link rel="stylesheet" href="${prefix}design-tokens/reference.css"></head><body><main class="catalog">${content}</main></body></html>\n`;}
function staticMarkup(element){return renderToStaticMarkup(element).replace(/<(button|input|textarea|select)(?=[\s>])/g,'<$1 inert=""');}
for(const variant of variants){
  const state={...structuredClone(defaultState),...variant.patch,screen:variant.screen};
  let surface=staticMarkup(h(Surface,{state}));
  // Readiness/error-fixture disclosures are opened only for these reference variants.
  if(variant.id.startsWith('recovery-')||variant.id==='dialog-open')surface=surface.replace(/<details(?=[\s>])/g,'<details open');
  const insight=state.overlay?dialogInsights[state.overlay]:guideInsights[state.screen];
  const content=`<p class="catalog-kicker">Static UI reference · synthetic data only</p><h1>${escape(variant.label)}</h1><nav><a href="../index.html">All screens and states</a><a href="../components.html">Components</a></nav><div class="preview-layout">${surface}<aside class="preview-description"><h2>Preserved design</h2><p>${escape(screenInfo[variant.screen][1])}</p><h2>${escape(insight[1])}</h2><p>${escape(insight[2])}</p><h2>Reference, not an application</h2><p>Buttons and fields are intentionally inert. Scroll the screen or open a disclosure to inspect its content. No authentication, generation, copying, saving, or restore occurs.</p><p>System prompts shown here are visual references only. The native app must use genuine Android system UI.</p><p>Blank top/bottom inset areas replace simulated status and gesture bars. The app's colors, spacing, content and controls remain the source reference.</p><p>Source screen: <code>${escape(variant.screen)}</code>. Fixture: <code>${escape(variant.id)}</code>.</p></aside></div>`;
  write(`previews/${variant.id}.html`,document(variant.label,content));
}
const groups=[['Core screen references',variants.slice(0,Object.keys(screenInfo).length)],['Empty, error and alternate states',variants.filter((v,i)=>i>=Object.keys(screenInfo).length&&!v.id.startsWith('dialog-'))],['Dialogs and interaction states',variants.filter(v=>v.id.startsWith('dialog-'))]];
write('index.html',document('Screen catalog',`<p class="catalog-kicker">Preserved from the Figma export</p><h1>Passkey Compass · UI reference</h1><p>The original light, soft-green UI, separated from prototype security simulations. ${Object.keys(screenInfo).length} screen identifiers, seven dialog types, ${variants.length} inspectable screen/state examples.</p><p><strong>Not a password manager. No production security code.</strong> This catalog is static HTML/CSS, works offline, and ships no JavaScript. Open a reference below; use the separate prototype demo only for simulated interaction.</p><nav><a href="components.html">Component examples</a><a href="README.md">Folder guide</a><a href="design-tokens/tokens.json">Design tokens</a><a href="copy/navigation.md">Navigation map</a></nav><p>Study-mode gap: baseline/refined wording was not supplied in current source. No missing version has been invented.</p>${groups.map(([title,items])=>`<h2>${title}</h2><ul class="catalog-list">${items.map(v=>`<li><a href="previews/${v.id}.html">${escape(v.label)}</a></li>`).join('')}</ul>`).join('')}`,0));
const noop=()=>{};
const examples=[
 ['Buttons',h(React.Fragment,null,h(ui.Button,{onClick:noop},'Primary action'),h(ui.Button,{onClick:noop,kind:'outline',className:'mt-3'},'Outline action'),h(ui.Button,{onClick:noop,kind:'ghost',className:'mt-3'},'Ghost action'),h(ui.Button,{disabled:true,className:'mt-3'},'Disabled action'))],
 ['Typography',h(ui.Heading,{eyebrow:'Recovery kit',title:'Your passwords. Your phone.'},'Unlock this phone. Recover with your backup file and key.')],
 ['Callouts',h(React.Fragment,null,h(ui.Note,{title:'Information'},'Keep the file and key separately.'),h(ui.Note,{warning:true,title:'Warning'},'Your backup is an older snapshot.'),h(ui.Note,{error:true,title:'Unable to open backup'},'No accounts have changed.'))],
 ['Fields',h(React.Fragment,null,h(ui.Field,{label:'Username',value:'demo.user@example.com',onChange:noop}),h(ui.Field,{label:'Password',value:'',onChange:noop,error:'Add or generate a fake password.',type:'password'}))],
 ['Progress and checklist',h(React.Fragment,null,h(ui.Progress,{labels:['Save file','Save key','Confirm'],step:1}),h(ui.CheckRow,{done:true},'Backup file'),h(ui.CheckRow,{done:false,next:true},'Separate recovery key'),h(ui.Badge,null,'User-reported'))],
 ['Switches',h(React.Fragment,null,h(ui.Toggle,{label:'Letters',checked:true,onChange:noop}),h(ui.Toggle,{label:'Symbols',checked:false,onChange:noop}))],
 ['Key — default',h(ui.RecoveryKeyWords,{words:defaultState.words,fileName:backup.name})],
 ['Key — copied state',h(ui.RecoveryKeyWords,{words:defaultState.words,copyState:'copied'})],
 ['Key — copy failure state',h(ui.RecoveryKeyWords,{words:defaultState.words,copyState:'failed'})],
 ['Key entry',h(ui.KeyEntry,{label:'Enter your 12-word recovery key',value:'incomplete sample words',onChange:noop,error:'Check all 12 words and their order.'})],
];
write('components.html',document('Components',`<p class="catalog-kicker">Presentational components · no side effects</p><h1>Buttons, fields, states and recovery controls</h1><nav><a href="index.html">All screen references</a></nav><p>These are extracted visual controls, not production validation, authentication or cryptography. The two additional copy-state examples are externally supplied display states.</p><div class="component-grid">${examples.map(([title,element])=>`<section class="component-example"><h2>${escape(title)}</h2>${staticMarkup(element)}</section>`).join('')}</div>`,0));
write('copy/screen-guide.json',JSON.stringify(Object.fromEntries(Object.entries(screenInfo).map(([screen,[title,description]])=>[screen,{title,description,insightTitle:guideInsights[screen][1],insight:guideInsights[screen][2]}])),null,2)+'\n');
console.log(`Rendered ${variants.length} static screen/state pages plus catalog and component sheet. No runtime scripts; local font files.`);
