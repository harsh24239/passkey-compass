// One-time/repeatable UI extraction tooling. Never production vault code.
// Reads the archived export. Writes only the explicitly named UI-reference folder.
import fs from 'node:fs';
import path from 'node:path';
import { createRequire } from 'node:module';
import { fileURLToPath } from 'node:url';
import crypto from 'node:crypto';
import ts from 'typescript';
import React from 'react';
import { renderToStaticMarkup } from 'react-dom/server';
import * as icons from 'lucide-react';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const out = path.join(root, 'passkey-compass-ui-reference');
const archive = path.join(root, 'passkey-compass-figma-original');
const sourcePath = path.join(archive, 'src/app/App.tsx');
const source = fs.readFileSync(sourcePath, 'utf8');
const ast = ts.createSourceFile('App.tsx', source, ts.ScriptTarget.Latest, true, ts.ScriptKind.TSX);
const printer = ts.createPrinter({ newLine: ts.NewLineKind.LineFeed });
const sha = data => crypto.createHash('sha256').update(data).digest('hex');
const write = (name, text) => {
  const dest = path.join(out, name);
  fs.mkdirSync(path.dirname(dest), { recursive: true });
  fs.writeFileSync(dest, text);
};
const nodes = [];
function walk(node) { nodes.push(node); ts.forEachChild(node, walk); }
walk(ast);
const declaration = name => nodes.find(n => (ts.isVariableDeclaration(n) || ts.isFunctionDeclaration(n) || ts.isTypeAliasDeclaration(n)) && n.name?.getText(ast) === name);
const expression = name => declaration(name).initializer;
const fn = name => declaration(name).getText(ast);
const constText = name => `export const ${declaration(name).getText(ast)};\n`;
const typeText = name => `export ${declaration(name).getText(ast)}\n`;
const iconNames = ast.statements.find(n => ts.isImportDeclaration(n) && n.moduleSpecifier.text === 'lucide-react').importClause.namedBindings.elements.filter(n => !n.isTypeOnly).map(n => n.name.text);
const iconImport = `import { ${iconNames.join(', ')}, type LucideIcon } from 'lucide-react';\n`;
const componentNames = ['Button','IconButton','Tile','Badge','Note','Heading','Progress','CheckRow','Field','Toggle','AppLogo','RecoveryKeyWords','KeyEntry'];
const componentImport = `import { ${componentNames.join(', ')} } from '../components';\n`;
const head = '// Extracted visual reference. Fake display fixtures only; not production behavior.\n';
const noop = 'const noop = () => {};\n';

// Remove all application event-handler bodies. Component callbacks remain inert;
// native fields are read-only in the static catalog. No controller is copied.
function presentation(node) {
  const result = ts.transform(node, [context => {
    const visit = n => {
      if (ts.isJsxAttribute(n) && /^on[A-Z]/.test(n.name.getText(ast))) {
        return ts.factory.updateJsxAttribute(n, n.name, ts.factory.createJsxExpression(undefined, ts.factory.createIdentifier('noop')));
      }
      if (ts.isJsxAttribute(n) && n.name.getText(ast) === 'ref') return undefined;
      return ts.visitEachChild(n, visit, context);
    };
    return n => ts.visitNode(n, visit);
  }]);
  const text = printer.printNode(ts.EmitHint.Unspecified, result.transformed[0], ast);
  result.dispose();
  return text;
}

for (const name of componentNames) {
  let body = fn(name);
  let prefix = head + iconImport + "import type { ReactNode } from 'react';\n";
  if (name === 'Button') prefix += `const ${declaration('buttonBase').getText(ast)};\n`;
  if (name === 'Progress') prefix += declaration('ProgressProps').getText(ast) + '\n';
  if (name === 'CheckRow') prefix += "import Badge from './Badge';\n";
  if (name === 'AppLogo') prefix += "import logoUrl from '../assets/branding/logo.png';\n";
  if (name === 'RecoveryKeyWords') {
    const start = body.indexOf('  const [copyState');
    const end = body.indexOf('  return (', start);
    body = body.slice(0, start) + '  const copyKey = onCopy;\n' + body.slice(end);
    body = body.replace('  sample = false,', '  sample = false,\n  copyState = "idle",\n  onCopy = () => {},');
    body = body.replace('  sample?: boolean', '  sample?: boolean\n  copyState?: "idle" | "copied" | "failed"\n  onCopy?: () => void');
  }
  write(`components/${name}.tsx`, prefix + body.replace(`function ${name}`, `export default function ${name}`) + '\n');
}
write('components/index.ts', componentNames.map(name => `export { default as ${name} } from './${name}';`).join('\n')+'\n');
write('models.ts', head + ['Screen','Account','Device','Overlay','RecoveryError'].map(typeText).join('\n') + `
export type BackupSummary = {
  id: number; name: string; accounts: Account[]; location: string;
  createdAt: string; sourceDevice: Device; confirmed: boolean;
};
export type KitSummary = { id: number; backup: BackupSummary | null; viewed: boolean; sourceDevice: Device };
`);
write('copy/presentation.tsx', head + iconImport + "import type { Screen, Overlay, RecoveryError } from '../models';\n" + declaration('BackupLocation').getText(ast) + '\n' + ['accountIcons','backupLocations','readinessStates','screenInfo','dialogInfo','errorInfo','guideInsights','dialogInsights','practicePrompts'].map(constText).join('\n'));

// Fake account values are retained solely so filled states have visual evidence.
const accountCode = ts.transpileModule(`const ${declaration('initialAccounts').getText(ast)}; const ${declaration('demoWordBank').getText(ast)}; ${fn('makeDemoKey')} const ${declaration('practiceAccounts').getText(ast)}; return {initialAccounts,practiceAccounts,key:makeDemoKey(1),practiceKey:makeDemoKey(9001)};`, { compilerOptions: { target: ts.ScriptTarget.ES2022 } }).outputText;
const fake = new Function(accountCode)();
const backup = {id:1,name:'PasskeyCompass-kit-1.pcbak',accounts:fake.initialAccounts,location:'Computer',createdAt:'1 Oct 2026, 12:00',sourceDevice:'original',confirmed:true};
const defaults = {
  screen:'welcome',overlay:null,device:'original',accounts:fake.initialAccounts,newPhoneAccounts:[],selected:fake.initialAccounts[0],form:fake.initialAccounts[0],isNew:false,query:'',revealed:false,
  unlockMethod:'fingerprint',pendingUnlockMethod:'fingerprint',deviceSettings:{original:{configured:true},new:{configured:false}},
  fileSaved:false,keySaved:false,currentDraft:{id:1,backup:null,viewed:false,sourceDevice:'original'},latestKit:null,lastBackup:null,readiness:0,
  words:fake.key,practiceKey:fake.practiceKey,practiceAccounts:fake.practiceAccounts,confirmValue:'',keyError:'',restoreValue:'',errorType:'wrong',
  practiceStep:0,practiceCompleted:false,practiceKeyValue:'',practiceKeyError:'',practiceRestored:false,savedBackups:[backup],selectedBackup:backup,verifiedBackupId:1,
  service:'Google account',serviceChecks:{'Google account':[true,true,false],GitHub:[false,false,false]},formError:'',
  promptMethod:'fingerprint',authenticationFailed:false,pickerLocation:'Computer',savePurpose:'backup',openLocation:'Computer',availableBackups:[backup],pickerBackupId:1,
  saveError:'',length:16,letters:true,numbers:true,symbols:true,charset:'reference-options-selected',generated:'fY4-demo-8X!pQ2#z',toast:''
};
write('fixtures/default-state.json', JSON.stringify(defaults,null,2)+'\n');
write('fixtures/state.ts', head + `import values from './default-state.json';
import type { Account, BackupSummary, KitSummary, Screen, Device, Overlay, RecoveryError } from '../models';
export type ReferenceState = Omit<typeof values, 'screen'|'overlay'|'device'|'selected'|'currentDraft'|'latestKit'|'lastBackup'|'errorType'|'selectedBackup'|'savedBackups'|'availableBackups'|'serviceChecks'> & {
 screen: Screen; overlay: Overlay; device: Device; selected: Account | null;
 currentDraft: KitSummary | null; latestKit: BackupSummary | null; lastBackup: string | null;
 errorType: RecoveryError; selectedBackup: BackupSummary | null;
 savedBackups: BackupSummary[]; availableBackups: BackupSummary[];
 serviceChecks: Record<string, boolean[]>;
};
export const defaultState = values as ReferenceState;
export const noop = () => {};
`);
const bindings = `const { ${Object.keys(defaults).join(', ')} } = state;\n`;
const common = head + iconImport + componentImport + "import { accountIcons, backupLocations, readinessStates, errorInfo } from '../copy/presentation';\nimport type { ReferenceState } from '../fixtures/state';\nimport { noop } from '../fixtures/state';\n";
write('components/SampleRows.tsx', head + iconImport + "import Tile from './Tile';\nimport type { ReferenceState } from '../fixtures/state';\n" + `export default function SampleRows({ state }: {state: ReferenceState}) { const {practiceAccounts,practiceStep} = state; return ${presentation(expression('sampleRows'))}; }\n`);
const screenSwitch = nodes.find(n => ts.isSwitchStatement(n) && n.expression.getText(ast) === 'screen');
const screenMap = [];
for (const clause of screenSwitch.caseBlock.clauses.filter(ts.isCaseClause)) {
  const id = clause.expression.text;
  const name = id.split('-').map(s => s[0].toUpperCase()+s.slice(1)).join('')+'Screen';
  const assignment = clause.statements.find(n => ts.isExpressionStatement(n) && ts.isBinaryExpression(n.expression) && n.expression.left.getText(ast) === 'body').expression;
  const content = presentation(assignment.right);
  write(`screens/${name}.tsx`, common + "import SampleRows from '../components/SampleRows';\n" + `export default function ${name}({state}: {state: ReferenceState}) {\n${bindings}const sampleRows = <SampleRows state={state} />;\nreturn ${content};\n}\n`);
  screenMap.push({id,name,sourceLine:ast.getLineAndCharacterOfPosition(clause.getStart(ast)).line+1});
}
write('screens/index.ts', screenMap.map(({id,name})=>`import ${name} from './${name}';`).join('\n')+'\nexport const screenRenderers = {\n'+screenMap.map(({id,name})=>`  '${id}': ${name},`).join('\n')+'\n};\n');

const overlayConditions = ['biometric','picker','delete','replace','generator','external'];
for (const id of overlayConditions) {
  const cond = id === 'picker' ? 'picker' : `overlay === "${id}"`;
  const match = nodes.find(n=>ts.isBinaryExpression(n) && n.operatorToken.kind===ts.SyntaxKind.AmpersandAmpersandToken && n.left.getText(ast)===cond && ts.isParenthesizedExpression(n.right));
  if (!match) throw new Error(`Missing overlay ${id}`);
  const name = id[0].toUpperCase()+id.slice(1)+'Dialog';
  const unusable = declaration('unusableDemoFiles').initializer.getText(ast);
  const extras = `const PromptIcon = promptMethod === 'pin' ? Smartphone : Fingerprint;\nconst practiceFileLocation = 'Computer';\nconst unusableDemoFiles = ${unusable};\n`;
  write(`dialogs/${name}.tsx`,common+`export default function ${name}({state}: {state: ReferenceState}) {\n${bindings}${extras}return ${presentation(match.right)};\n}\n`);
}
write('dialogs/index.ts',overlayConditions.map(id=>`import ${id[0].toUpperCase()+id.slice(1)}Dialog from './${id[0].toUpperCase()+id.slice(1)}Dialog';`).join('\n')+`\nexport const dialogRenderers = {biometric:BiometricDialog,save:PickerDialog,open:PickerDialog,delete:DeleteDialog,replace:ReplaceDialog,generator:GeneratorDialog,external:ExternalDialog};\n`);
write('layout/splitPrimaryAction.tsx',head+"import { Children, Fragment, cloneElement, isValidElement, type ReactNode } from 'react';\nimport Button from '../components/Button';\n"+fn('separatePrimaryAction').replace('function separatePrimaryAction','export default function separatePrimaryAction')+'\n');

// Copy only approved reference images; excluded assets remain in the archive.
const assetMap = [];
const excluded = new Set(['Screenshot_2026-09-30_at_20.11.15.png','Screenshot_2026-10-01_at_15.51.15.png']);
function copyAsset(original, target) {
  const bytes=fs.readFileSync(path.join(archive, original));
  write(target, bytes); assetMap.push({originalPath:original,referencePath:target,bytes:bytes.length,sha256:sha(bytes)});
}
copyAsset('src/assets/logo.png','assets/branding/logo.png');
for(const name of fs.readdirSync(path.join(archive,'src/imports')).sort()) {
  if(excluded.has(name))continue;
  const group=name.endsWith('.jpg')?'flowcharts':'screenshots';
  copyAsset(`src/imports/${name}`,`references/${group}/${name}`);
}
copyAsset('src/styles/theme.css','design-tokens/theme.css');
write('provenance/asset-map.json',JSON.stringify({assets:assetMap,excludedReferences:[...excluded].map(name=>({originalPath:`src/imports/${name}`,reason:'Unrelated BitePass project; retained only in original/archive.'}))},null,2)+'\n');
for(const name of iconNames) {
  const svg = renderToStaticMarkup(React.createElement(icons[name],{size:24,strokeWidth:1.7,'aria-hidden':true}));
  write(`assets/icons/${name}.svg`,svg+'\n');
}
write('assets/icons/LICENSE.txt',fs.readFileSync(path.join(root,'node_modules/lucide-react/LICENSE')));
write('assets/icons/inventory.json',JSON.stringify({package:'lucide-react',version:'1.49.0',strokeWidth:1.7,notes:'Original UI also uses 1.5/1.6 and per-control sizes. SVG currentColor is preserved.',icons:iconNames},null,2)+'\n');
write('provenance/screen-map.json',JSON.stringify({source:'src/app/App.tsx',sha256:sha(source),screens:screenMap,dialogs:['biometric','save','open','delete','replace','generator','external'],missing:['baseline/refined wording study mode']},null,2)+'\n');
write('tsconfig.json',JSON.stringify({compilerOptions:{target:'ES2022',module:'ESNext',moduleResolution:'bundler',jsx:'react-jsx',strict:true,skipLibCheck:true,noEmit:true,resolveJsonModule:true,esModuleInterop:true,lib:['ES2022','DOM']},include:['**/*.ts','**/*.tsx']},null,2)+'\n');
write('assets.d.ts','declare module "*.png" { const url: string; export default url; }\n');
console.log(`Extracted ${screenMap.length} screens, ${overlayConditions.length} dialog presentations (7 types), ${componentNames.length} controls and ${iconNames.length} SVG icons.`);
