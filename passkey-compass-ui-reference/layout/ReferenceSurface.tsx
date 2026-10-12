// App surface only: no decorative handset, device simulator, or moderator controller.
import { ArrowLeft, LockKeyhole, Plus, ArrowRight, Vault, FileKey2, KeyRound, Settings2, Smartphone, Check } from 'lucide-react';
import { Button, IconButton } from '../components';
import { screenRenderers } from '../screens';
import { dialogRenderers } from '../dialogs';
import separatePrimaryAction from './splitPrimaryAction';
import { noop, type ReferenceState } from '../fixtures/state';
import type { Screen } from '../models';

const titles: Record<Screen, string> = {
  welcome:'Passkey Compass',setup:'Passkey Compass',vault:'Passkey Compass',detail:'Account details',edit:'Your vault',locked:'Passkey Compass',recovery:'Recovery',backup:'Recovery kit',key:'Recovery kit','confirm-key':'Recovery kit','kit-done':'Recovery',practice:'Recovery help','practice-done':'Recovery help',restore:'Restore on a new phone','restore-key':'Restore on a new phone',checking:'Restore on a new phone',verified:'Restore on a new phone','restore-done':'Recovery',error:'Restore on a new phone',passkeys:'Passkeys',service:'Passkey guidance',settings:'Settings',
};

export default function ReferenceSurface({ state }: { state: ReferenceState }) {
  const { screen, overlay, toast } = state;
  const page = separatePrimaryAction(screenRenderers[screen]({state}));
  const sectionHeading = ['recovery','passkeys','settings'].includes(screen);
  const hasBack = !['welcome','vault','locked','recovery','passkeys','settings','checking'].includes(screen);
  const systemDialog = overlay === 'biometric' || overlay === 'save' || overlay === 'open';
  return (
    <div className="reference-surface relative flex h-[800px] w-[360px] flex-col overflow-hidden bg-background font-sans text-foreground">
      <div aria-hidden="true" className="h-9 shrink-0 bg-white" />
      <div className="flex h-14 min-h-14 shrink-0 items-center justify-between border-b border-border bg-white pr-2 pl-4">
        <div className="flex min-w-0 items-center gap-1">
          {hasBack && <IconButton icon={ArrowLeft} label="Go back" onClick={noop} />}
          {sectionHeading ? <h1 className="truncate text-[20px] font-semibold">{titles[screen]}</h1> : <span className={`${screen === 'restore' || screen === 'restore-key' ? 'text-[15px]' : 'text-[17px]'} truncate font-semibold`}>{titles[screen]}</span>}
        </div>
        {screen === 'vault' && <IconButton icon={LockKeyhole} label="Lock vault" onClick={noop} />}
      </div>
      <div className="min-h-0 flex-1 overflow-y-auto overscroll-contain [scrollbar-width:thin]">
        <div className="px-5 py-4">{page.content}</div>
      </div>
      {page.action && <div className="shrink-0 border-t border-border bg-white px-5 py-3">{page.action}</div>}
      {screen === 'vault' && <div className="shrink-0 border-t border-border bg-white px-5 py-3"><Button className="w-full" onClick={noop}><Plus size={19}/> Add account</Button></div>}
      {toast && <div role="status" className="shrink-0 border-t border-border bg-background px-4 py-3"><div className="flex items-start gap-2 rounded-xl border border-border bg-white p-3 text-[16px] leading-5"><Check size={18} className="shrink-0 text-primary"/>{toast}</div></div>}
      {screen === 'welcome' && <div className="shrink-0 border-t border-border bg-white px-5 py-3"><Button className="w-full" onClick={noop}>Continue <ArrowRight size={18}/></Button></div>}
      {['vault','recovery','passkeys','settings'].includes(screen) && <nav aria-label="Main navigation" className="flex min-h-[76px] shrink-0 items-center justify-around gap-1 border-t border-border bg-white px-2 py-2">{[
        {id:'vault',label:'Vault',icon:Vault},{id:'recovery',label:'Recovery',icon:FileKey2},{id:'passkeys',label:'Passkeys',icon:KeyRound},{id:'settings',label:'Settings',icon:Settings2},
      ].map(item=><button key={item.id} aria-current={screen===item.id?'page':undefined} className={`flex min-h-12 min-w-0 flex-1 flex-col items-center gap-1 rounded-2xl px-2 py-2 text-[11px] font-medium ${screen===item.id?'bg-secondary text-primary':'text-muted-foreground'}`}><item.icon size={21} strokeWidth={1.7}/>{item.label}</button>)}</nav>}
      <div aria-hidden="true" className="h-5 shrink-0 bg-white"/>
      {overlay && <div className="absolute inset-0 z-40 flex items-end justify-center bg-[#14271e]/35 p-4 pt-[max(64px,env(safe-area-inset-top))] pb-[max(24px,env(safe-area-inset-bottom))]">
        <section role="dialog" aria-modal="true" aria-labelledby="dialog-title" className={`max-h-full min-h-0 w-full overflow-y-auto rounded-[24px] bg-white p-5 shadow-xl ${systemDialog?'font-sans':'border border-border'}`}>
          {systemDialog && <p className="mb-4 flex items-center gap-1.5 text-[11px] font-medium tracking-[0.08em] text-[#697078] uppercase"><Smartphone size={14}/> Android system · simulated</p>}
          {dialogRenderers[overlay]({state})}
        </section>
      </div>}
    </div>
  );
}
