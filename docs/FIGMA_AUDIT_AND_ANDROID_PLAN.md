# Passkey Compass — Figma export audit and proposed Android architecture

> [!NOTE]
> Historical pre-implementation audit. Its blocked/missing lists describe the
> original export, not today's Android source. Current status is maintained in
> the latest verified checkpoint in `PROJECT_CONTEXT.md`.

**Status:** Historical analysis for approval; not a production implementation or security
certification.

## Contents

- [Executive assessment](#executive-assessment)
- [Preservation and extraction scope](#3-preserve--material-to-keep)
- [Prototype architecture and limitations](#9-current-prototype-architecture)
- [Proposed Android and security architecture](#11-proposed-production-android-architecture)
- [Backup and recovery design](#14-backup-architecture)
- [Migration plan and approval gates](#18-migration-plan-and-approval-gates)
- [Testing strategy](#20-testing-strategy-and-checks-performed)
- [Approval requested](#approval-requested)

Inspected source: the archived Figma prototype export preserved in
`passkey-compass-figma-original/`.

No prototype source, asset, dependency manifest, or configuration was edited. Nothing was deleted, renamed, or moved. No Android application was created. The clean extraction described below has now been performed in separate folders; see `docs/UI_EXTRACTION_COMPLETION.md`. This report is a new documentation file. Temporary inspection images and web-build output were written under `/tmp`, not into application source.

The folder-renaming instruction ends at “change the names of the folder to”. The intended names are missing; renaming is blocked pending clarification.

## Executive assessment

This is a useful **UI/UX reference**, not a security foundation. The local-unlock versus cross-phone-recovery distinction is already strong in its copy and navigation. Preserve that concept, the soft-green visual language, and the existing error/confirmation patterns. Rebuild all security-sensitive behavior natively.

Key findings:

- One 4,359-line file, `src/app/App.tsx`, holds almost the entire application: 22 screen identifiers, seven overlay types, components, teaching copy, sample data, and simulated operations.
- No app-source use of `localStorage`, `sessionStorage`, IndexedDB, a backend SDK, or a real database was found. State is held in React memory and resets on reload.
- A simulated backup contains plaintext account objects **and the demo recovery key**. Hiding the key after confirmation does not erase it from state.
- Authentication, backup saving, backup selection, cryptographic verification, and external service opening are simulated. Clipboard writes, however, are real browser operations.
- Password generation and recovery-key generation are deterministic demo algorithms, not cryptographically secure generation.
- All 17 files in `src/imports/` are unreferenced by application source. Fifteen are relevant historical UI/flow references; two belong to the unrelated BitePass project.
- No bundled fonts exist. Geist and Geist Mono are requested from Google Fonts at runtime.
- A moderator/recovery companion and two-phone simulator exist. A baseline/refined wording switch and its two copy sets were **not found in current source**.
- Auto-lock, real persistent storage, genuine encrypted backups, and crash-safe restore are absent.
- TypeScript checking and a Vite build passed. These results establish buildability, not security or complete functional correctness.

---

## 1. Scope and complete project analysis

The export is a React 19 / React Router 7 / Vite 8 / Tailwind 4 TypeScript application for Figma Make. It has no Kotlin, Gradle project, Android manifest, native module, server application, database schema, or encryption implementation.

The application mounts through `src/main.tsx`, imports global CSS, and reaches `src/app/App.tsx` through the one-line `src/App.tsx` re-export. The two `App.tsx` paths are **not duplicate implementations**.

Inspection covered:

- All 47 non-dependency files present during inventory, including managed metadata and OS clutter.
- Application source, styles, build configuration, helper scripts, dependency declarations, and lockfile dependency resolution.
- Image dimensions and SHA-256 comparisons for all 18 raster assets; a contact sheet and targeted full-image inspection of screenshots and flowcharts.
- All screen switch branches, overlay branches, state definitions, navigation guards, simulated backup/restore actions, and reusable components.
- Searches for persistence/network/cryptographic APIs, study variants, and auto-lock behavior.

Dependency internals in `node_modules/` were not individually audited. Image inspection is not a
transcription of every tiny label in the large diagrams. At the time of this inspection, the
source was a workspace snapshot without Git history, so the report was not a comparison against
version history.

## 2. Folder/file inventory

Counts below describe the inspected export before adding this report. `node_modules/` internals are excluded.

```text
Passkey Compass Prototype (Copy)/
├── src/
│   ├── main.tsx                         React mount and CSS import
│   ├── App.tsx                          Re-export of ./app/App
│   ├── app/
│   │   └── App.tsx                      All screens/components/demo behavior
│   ├── index.css                        Three CSS imports
│   ├── styles/
│   │   ├── fonts.css                    Remote Google Fonts import
│   │   └── theme.css                    Tokens, base styles, animation
│   ├── assets/
│   │   └── logo.png                     Only directly imported image asset
│   ├── imports/                         17 screenshots/boards; see section 8
│   ├── vite-env.d.ts                    Vite TypeScript declarations
│   └── .DS_Store                        macOS metadata
├── index.html                          Vite shell with Figma template slots
├── package.json                        Scripts and dependencies
├── pnpm-lock.yaml                      Resolved dependency graph
├── tsconfig.json                       Strict TypeScript, @ alias
├── vite.config.ts                      React/Tailwind + inline Figma plugins
├── .mise.toml                          Declares Node 22 and pnpm 10.34.3
├── .gitignore                          Web/Figma-generated exclusion rules
├── .gitattributes                      Broad generated Git LFS rules
├── AGENTS.md                           Scaffold/development instructions
├── CLAUDE.md                           Reference to AGENTS.md
├── .figma/make/
│   ├── analyze-routes                  Figma CLI route inspection wrapper
│   ├── dev                             pnpm dev wrapper
│   ├── format                          pnpm format wrapper
│   ├── langserver                      vtsls launcher via pnpm dlx
│   ├── install                         pnpm install wrapper
│   ├── deploy                          Build + Figma deployment wrapper
│   ├── deploy-preview                  Development-mode preview deployment
│   ├── dev.json                         Figma restart/install watch rules
│   └── site.json                        Description and indexing settings
├── __agent__/
│   └── plan.json                        Harness-managed task state, not app data
├── .DS_Store                           macOS metadata
└── node_modules/                        Installed dependency tree, ~134 MiB
```

Other inventory facts:

- `src/` is approximately 6.5 MiB; imported reference images account for approximately 4.5 MiB.
- `src/app/App.tsx` is 157,419 bytes. `vite.config.ts` is 361 lines.
- No project README, product specification, security design, license/attribution bundle, tests, CI workflow, component stories, or standalone screen files were found.
- No `.git/`, checked-in `dist/`, Android project, `.fig` design document, local font files, SVG asset files, or actual `.pcbak` backup files were found.
- Installed runtime packages: React 19.2.4, React DOM 19.2.4, React Router 7.18.4, Lucide React 1.49.0.
- Installed build/type tooling: Vite 8.0.5, TypeScript 5.9.3, Tailwind 4.2.2, its Vite plugin, React Vite plugin 6.0.1, oxfmt 0.2.0, and Node/React type packages.

## 3. Preserve — material to keep

### Preserve unchanged in an original-export archive

- All original source, assets, styles, configuration, helper scripts, and lockfile. Keep provenance before cleanup; do not destroy the only source reference.
- The runnable prototype's behavior as a research/demo reference, clearly separated from production.
- `AGENTS.md` and `CLAUDE.md` as original-export documentation, not instructions for the future Android architecture.

### Preserve in the clean UI/UX reference

- `src/app/App.tsx`: screen layouts, text, state examples, interaction intentions, and component appearance. Extract presentational pieces; **do not copy the entire implementation as production logic**.
- `src/styles/theme.css`: visual tokens, typography defaults, focus styling, and motion intentions.
- `src/styles/fonts.css`: font-family and weight requirements; replace remote loading in the extracted/native reference after licensing review.
- `src/assets/logo.png`: original branding source. Preserve the original even if a derivative is later prepared for Android.
- The 15 Passkey Compass reference images listed in section 8: screenshots and flow diagrams belong in reference documentation, not in the production APK.
- Outline-icon names, stroke weights, sizing, and Lucide attribution/license information to be collected.
- All important empty, validation, loading, failed authentication, failed save, blocked recovery, replacement, and cancellation states.
- The sample walkthrough and moderator copy as research material. Any native learning flow must be isolated from real vault data.

### Keep only in the runnable demo/reference environment

- `src/main.tsx`, `src/App.tsx`, `src/index.css`, `src/vite-env.d.ts`, `index.html`, `package.json`, `pnpm-lock.yaml`, `tsconfig.json`, and a simplified `vite.config.ts` if a web reference remains runnable.
- Explicitly fake fixtures needed to show filled/empty/error screen states.
- React, React DOM, React Router, Lucide React, and the existing build/style tools if that demo is retained. All four declared runtime dependencies are used; there is no evidence that a declared runtime package can simply be removed without adaptation.

## 4. Exclude — proposed exclusions, not deletions performed

“REMOVE” means **exclude from the clean UI reference and Android deliverable**, while retaining the original archive unless deletion is separately approved.

- `node_modules/`: installed output; reproducible from the lockfile. Do not copy into design references or Android sources.
- `.DS_Store` and `src/.DS_Store`: OS metadata.
- `__agent__/`: harness state; not application source or product documentation.
- `.figma/make/`: Figma preview/deployment/route/language-server tooling, unnecessary for native Android.
- Figma-specific parts of `vite.config.ts`: site injection, error-overlay replay, React refresh fallback, story-rendering endpoint, Figma hosting/base-path configuration.
- Figma template/comment slots in `index.html`, if making an independent web reference.
- `src/imports/Screenshot_2026-09-30_at_20.11.15.png`: **Campus Canteen — BitePass** UI, not Passkey Compass.
- `src/imports/Screenshot_2026-10-01_at_15.51.15.png`: **BitePass — Order & Pickup Protocol Flow**, not Passkey Compass.
- From the production implementation: deterministic generators; plaintext `Account`/`DemoBackup` simulations; `makeDemoKey`; `keyMatches`; in-memory fake backup catalog; synthetic bad-file list; forced first-attempt failures; timed fake verification; original/new phone switcher; moderator frame; fake Android status/gesture bars; fake provider-opening dialog; demo-only account population.
- From the Android dependency graph: all npm/browser/Figma packages. Their role ends with the web reference.

**No localStorage/browser database removal is needed in the current app source: none was found.** There are also no separate mock server or fake database files to delete. The relevant simulations are embedded inside `src/app/App.tsx`.

Do not remove `.figma/make/site.json` in isolation while leaving the current Vite configuration unchanged: the configuration imports it and would break.

## 5. Review and modify — work requiring deliberate handling

- **`src/app/App.tsx`:** separate screen presentation, common controls, reference fixtures, and demo controller only in a new reference copy. Preserve the original. Splitting this monolith is not a mechanical deletion task because layout, copy, navigation, and state are interwoven.
- **Historical references:** current source and older screenshots differ. Use current source as the working visual baseline; keep older variants labeled historical. Do not merge conflicting flows silently.
- **Baseline/refined study mode:** absent from current source. Request the original wording sets/export before claiming preservation. The companion panel is not an A/B wording study implementation.
- **Logo:** the 1009 × 1558 raster includes presentation/background space and is cropped by CSS in `AppLogo`. Prepare approved launcher/adaptive/monochrome icon derivatives without changing the mark; request vector master and provenance if available.
- **Fonts:** bundle licensed Geist/Geist Mono files for Android, or obtain approval for substitution. System-font fallback is not visual equivalence. No font binaries or license texts are currently supplied.
- **Icons:** preserve Lucide silhouettes where practical through vetted vectors and attribution. Replacing every icon with an unrelated set would change the design unnecessarily.
- **Tokens:** extract inline warning/error/system-dialog colors as well as `theme.css` variables. `--radius: 12px` alone does not describe every actual radius.
- **OS-owned prompts:** simulated biometric/file pickers must become genuine BiometricPrompt/SAF UI. Exact custom styling cannot be preserved for trusted system surfaces; surrounding explanatory screens can match the prototype.
- **Recovery copy:** change `PasskeyCompass-kit-N.pcbak` to the requested suggested filename `PasskeyCompass-backup.pcbak`. Separate “Update backup” from “Replace recovery key”; the current demo generates a new kit/key for each completed cycle.
- **Key exposure:** replace “review key before confirming”/copy-key behavior as necessary to honor the approved one-time display and clipboard policy. Hidden is not forgotten.
- **New-phone entry:** add an obvious restore-existing-backup entry on first run. Real restore cannot depend on creating a demo kit in this same process or using a phone switcher.
- **Settings:** add approved auto-lock policy and platform failure handling; no such policy exists today.
- **Privacy metadata:** `site.json` calls the app secure, but this export is only a demo. Make any retained demo description explicit. Optional analytics/custom-script support exists in Vite tooling, but **no analytics ID or custom scripts are configured** in the supplied site settings.
- **Toolchain and LFS:** retain original `.mise.toml`/lockfile for reproducibility; review broad `.gitattributes` rather than transplanting it into Android. Git LFS is not configured as a working repository here.
- **Licensing/provenance:** verify asset rights, icon/font licenses, dependency notices, and any browser/profile content in screenshots before publishing reference material.

### Proposed clean extraction, after approval

The approved extraction uses the following folders; the original project root remains in place and the source archive is unchanged.

```text
passkey-compass-ui-reference/
├── README.md                    What is reference vs demo vs absent
├── screens/                     Presentational screen references/state catalog
├── components/                  Reusable UI-only examples
├── design-tokens/               Colors, typography, spacing, radii, motion
├── assets/
│   ├── branding/                Original logo + approved derivatives
│   ├── icons/                   Selected vectors + attribution
│   └── fonts/                   Licensed local font files, once obtained
├── copy/                        Screen/error/help wording
├── references/
│   ├── screenshots/             Relevant supplied references + new captures
│   └── flowcharts/              Relevant supplied boards
├── fixtures/                    Minimal fake-only visual examples
└── provenance/                  Original-path mapping, hashes, licenses

passkey-compass-prototype-demo/   Separate optional runnable simulator
passkey-compass-figma-original/   Unmodified archival copy
```

The clean reference contains no fake backend/security implementation. If an interactive research demo is retained, its controller belongs in the separate demo folder. Do not port sample user accounts into production initialization.

## 6. Screens and states identified

All line references in this and subsequent sections refer to the inspected `src/app/App.tsx` unless a different file is named.

The `Screen` union at line 57 contains 22 values:

1. `welcome` — line 2130: first run; “Your passwords. Your phone.” Explains local unlock versus recovery, no account/sync/reset. The exact heading “What this app can and cannot do” is not present, but the concept is.
2. `setup` — 2181: fingerprint/face or phone screen lock; also reused after restore and for changing unlock.
3. `vault` — 2283: account list, count, search, empty vault, no search matches, Add, Lock.
4. `locked` — 2385: unlock current phone, with recovery distinction.
5. `detail` — 2415: username, masked/revealed password, copy, notes, user-reported passkey/recovery status, edit/delete.
6. `edit` — 2508: shared Add/Edit form, required-site/password errors, optional notes, generator entry.
7. `recovery` — 2595: recovery hub/readiness, new kit, unfinished kit, restore, optional sample learning.
8. `backup` — 2709: save-file step and checklist.
9. `key` — 2766: recovery-key presentation and warning.
10. `confirm-key` — 2802: full-key confirmation, mismatch state, review-before-confirming action.
11. `kit-done` — 2866: completion and stale-snapshot warning.
12. `practice` — 2898: three substeps, choose sample file → enter sample key → review sample accounts.
13. `practice-done` — 3022: practice completion; explicitly not proof of the user's own backup.
14. `restore` — 3041: new-phone import start, no saved backup, missing file.
15. `restore-key` — 3087: selected snapshot, key input, no selection, missing key.
16. `checking` — 3158: simulated loading/verification.
17. `verified` — 3169: account preview and existing-vault warning.
18. `restore-done` — 3216: restore success and new-phone unlock setup.
19. `error` — 3246: wrong key, damaged/invalid file, unsupported version, missing file, missing key.
20. `passkeys` — 3307: provider guidance overview.
21. `service` — 3354: Google/GitHub instructions and self-reported checklist.
22. `settings` — 3428: change unlock method, manual lock, demo disclaimer.
Add versus Edit are two visible variants of one identifier; the password generator is an overlay. Counting visible product screens and counting route-state identifiers are different. Use **22 identifiers** in migration tracking.

Seven overlays (`Overlay`, line 104):

- `biometric`: simulated authentication, failure, retry, cancel.
- `save`: location selection, mandatory first failure, retry, cancel.
- `open`: backup selection, empty location, supplied practice file, unusable-file examples.
- `delete`: explicit account deletion.
- `replace`: explicit restore/replacement confirmation.
- `generator`: length slider 8–32, letters/numbers/symbols, all-options-disabled state, regenerate, use.
- `external`: simulated provider settings link.

Four readiness states (line 183): no kit, backup needs updating, kit ready, kit unfinished.

Five restore error categories (line 77 / 862): wrong key, damaged file, unsupported version, missing file, missing key. A distinct modified-file category, partial-write failure, storage-full restore, and interrupted/crash-recovery state are not implemented.

The user's requested product screen families are represented **except baseline/refined study mode**, which needs its source material. Password generator is present as a dialog, not a dedicated page.

## 7. Components and interaction patterns identified

Reusable UI definitions:

- `Button` (202): primary, outline, ghost; disabled state; minimum 48px web height.
- `IconButton` (232): labeled 48px icon target.
- `Tile` (252): rounded icon surface, normal/large.
- `Badge` (269): pill status label.
- `Note` (276): informational, warning, and error callouts; alert role for errors.
- `Heading` (308): eyebrow, title, description.
- `Progress` (342): labeled step progression.
- `CheckRow` (369): completed/pending/next checklist row.
- `Field` (398): label, value, input, trailing control, linked validation error.
- `Toggle` (448): switch semantics and state.
- `AppLogo` (605): cropped raster brand presentation.
- `RecoveryKeyWords` (618): ordered phrase presentation and actual clipboard copy.
- `KeyEntry` (715): phrase input, word count, error/help association.
- `PhoneSwitcher` (764): original/new simulated phone, research-only.
- `GuidePanel` (1254): seven-page recovery companion including live next-action help, research/reference-only unless separately adapted.

Other important patterns are inline, not separate files: account rows; search field/clear action; password visibility/copy controls; notes input; provider checklist; segmented unlock selection; recovery cards; modal shell; navigation bar; toolbar; anchored primary action; toast/status messages; empty states; loading spinner; restore preview; and confirmation dialogs.

`separatePrimaryAction` (481) traverses React children to pull the first primary button into the fixed action area. Preserve the **layout intent**, not this runtime tree-inspection approach; Compose screens should have explicit content/action slots.

Accessibility work already present includes field labels, many icon labels, radio/switch semantics, modal focus cycling/Escape, heading focus, status announcements, and reduced-motion handling on animated screen entry/spinner. This is useful intent, not evidence that Android TalkBack, contrast, keyboard, and large-text requirements are satisfied.

## 8. Assets, fonts, and design tokens

### Runtime asset

- `src/assets/logo.png`: 1009 × 1558 RGBA PNG; 1,880,251 bytes (~1.79 MiB). Only directly imported raster asset. It includes a forest-green rounded lock/compass mark with substantial surrounding image space.

### Relevant imported flow references — retain outside production resources

- `My_First_Board.jpg` — 1609 × 2485: high-level Passkey Compass journey.
- `My_First_Board__3_.jpg` — 1172 × 1918: similar high-level journey in another export/layout.
- `My_First_Board__1_.jpg` — 2552 × 1567: action/error/cancel/restore decision flow.
- `Vault_Recovery_Flowchart.jpg` — 8673 × 5649: detailed overview of vault, setup, recovery, practice, providers, and settings.
- `Vault_Recovery_Flowchart__1_.jpg` — 8244 × 5943: alternate detailed flow layout.

All paths above are under `src/imports/`. Similar names do not imply identical content; none of the 18 raster files had matching SHA-256 hashes.

### Relevant imported UI references — retain as historical references

Under `src/imports/`:

- `Screenshot_2026-09-30_at_20.12.26.png` — 1312 × 1480: first-run UI.
- `Screenshot_2026-09-30_at_20.12.34.png` — 2880 × 1800: unlock setup in Figma/browser context.
- `Screenshot_2026-10-01_at_13.20.41.png` — 604 × 320: earlier numbered recovery-word presentation.
- `Screenshot_2026-10-01_at_13.23.13.png` — 788 × 1070: older sample-vault practice step.
- `Screenshot_2026-10-01_at_13.23.37.png` — 840 × 1040: older practice file/key save step.
- `Screenshot_2026-10-01_at_17.31.19.png` — 632 × 338: earlier simulated biometric controls.
- `image.png` — 702 × 892: prototype/vault preview.
- `image-1.png` — 589 × 637: recovery hub variant.
- `image-2.png` — 475 × 691: recovery hub variant.
- `image-3.png` — 549 × 436: file-save error/picker reference.

### Unrelated references — exclude from clean Passkey Compass material

- `src/imports/Screenshot_2026-09-30_at_20.11.15.png` — 2880 × 1800: BitePass canteen UI.
- `src/imports/Screenshot_2026-10-01_at_15.51.15.png` — 388 × 912: BitePass order/pickup flow.

### Icons

Lucide React imports supply the outline icons; there is no local icon font or SVG directory. Examples include Compass, Vault, FileKey2, Fingerprint, KeyRound, LockKeyhole, ShieldCheck, FileDown, Folder, Search, Copy, Eye/EyeOff, Trash2, Settings2, Smartphone, Cloud, HardDrive, Monitor, and navigation arrows. Provider representations include a literal “G” and generic code/key icons, not a complete set of official provider logo assets.

### Typography

`src/styles/fonts.css` imports Geist weights 400/450/500/550/600/650/700 and Geist Mono 400/500 from Google Fonts. No local TTF/OTF/WOFF files exist.

- Body/input text: predominantly 16px.
- Supporting text: commonly 12–15px; navigation labels 11px.
- Main headings: 26–28px; section/header headings 20px; dialogs 22–23px.
- Passwords and keys: mono, typically 16–17px.

Native typography should map to scalable `sp`, not lock users to CSS pixel dimensions. Validate visual weights with the actual bundled fonts.

### Colors and geometry

From `src/styles/theme.css`:

- Background `#f8faf8`; outer demo background `#eef2ee`.
- Foreground `#24352c`.
- Card/primary-on color `#ffffff`.
- Primary forest green `#30664a`; inline hover variant `#28583e`.
- Secondary `#eaf0ed`.
- Muted text `#65736a`; secondary-surface adjustment `#5e6c63`.
- Border `#e2e4e3`; input border `#d2d6d4`.
- Error surface/text/border `#fbf0ee` / `#953f35` / `#e4c8c5`; field error border `#b45a4e`.
- Warning surface/text/border `#faf5e8` / `#76591e` / `#e6d9b8`.

Actual radii: 8px buttons/inputs, 12px cards, 16px secondary panels, 24px dialogs, pill badges. The 35px/46px phone-frame radii are presentation chrome, not native screen shapes.

Spacing uses Tailwind's small grid, commonly 8/12/16/20px with some 10/14px variations. Main content is 20px horizontal and 16px vertical. Buttons/icon targets are generally 48px; account rows have a 76px minimum. App bar is 56px; bottom nav minimum 76px.

Prototype viewport is **360 × 800**, inside a **384 × 824** scaled decorative handset. Preserve content spacing and hierarchy, not a globally scaled fixed-size phone. Native controls need minimum 48dp interactive bounds, insets/IME handling, scrolling, and large-text support.

## 9. Current prototype architecture

```text
index.html
  → src/main.tsx + src/index.css
    → src/App.tsx (re-export)
      → src/app/App.tsx
        → wildcard React Router route
          → Prototype
            → URL screen/phone/dialog/step state
            → React account/settings/backup/form/tutorial state
            → screen switch + overlay conditions
            → shared components + companion + handset frame
```

- `createBrowserRouter` uses one wildcard route (4354); query parameters identify screen, phone, dialog, and practice step. This is not one route module per screen.
- A mount effect clears query state; browser history implements much of back/dialog behavior (1492–1537, 1699–1716).
- Two React account arrays simulate separate original/new phones (1540–1545). Four original sample accounts and two separate practice accounts are declared near the top of the file.
- `deviceSettings` contains Boolean lock/configuration flags and selected method, not real authentication state (1551).
- `savedBackups` and `drafts` store snapshots, recovery phrases, and progress in memory (1583).
- Kit readiness is a JSON comparison between the latest confirmed snapshot and current accounts (1672), not a durable revision history or verification of a file stored elsewhere.
- Initial authentication/save attempts are deliberately failed using in-memory sets, then allowed (1605–1606, 3772–3798, 4025–4032).
- “Checking” transitions after 900ms (1792–1796), after a plaintext phrase comparison.
- Restore copies snapshot objects into the new-phone array and resets passkey/checklist status (4143–4161). A replacement confirmation is present, but there is no database transaction, persistence, or recovery from partial failure.
- No real file is selected/written. Cloud/computer/USB destinations are labels. External service links are displayed but not opened.
- Clipboard writes for passwords and demo phrases are real (638, 1801). Do not enter real secrets into this prototype.

## 10. Problems with the prototype architecture

These are **production migration blockers**, not claims that a clearly labeled demonstration was intended to be secure.

1. **Recovery secret co-located with simulated data.** `DemoBackup.key` at 91 and assignment at 4043 store the raw phrase beside account objects. Never serialize this structure into a real backup.
2. **One-time presentation is only visual.** Confirmation at 2838–2845 updates flags while retaining `draft.key` and `backup.key`. The key remains accessible to process state after it disappears from the page.
3. **Predictable key/password generation.** `makeDemoKey` at 153 uses a small fixed word bank and counter-derived seed; `generated` at 2093 uses character indices and a counter. Neither may enter native production code.
4. **No cryptographic authentication boundary.** A button eventually changes state; locking does not destroy credentials, close a database, or revoke key access.
5. **No backup integrity/format implementation.** Filename suffix and synthetic error fixtures are not file validation. The 900ms timer is not verification.
6. **Secrets spread through UI state.** Accounts, forms, drafts, and clipboard use immutable JavaScript strings with no secure lifetime management. Kotlin/Compose also require explicit lifetime discipline; changing language alone does not solve this.
7. **All concerns in one file.** Presentation, policy, navigation, fake persistence, tests-by-demo, and teaching text are tightly coupled. A direct port would preserve inappropriate trust boundaries.
8. **Volatile state presented as saved progress.** Reload erases all data, kits, and device configuration. Useful for research; incompatible with password storage.
9. **UI replacement is not crash-safe restore.** A confirmation exists, but a real multi-file/database/key transition requires independent failure-safe design.
10. **Incomplete production flows.** Auto-lock, biometric unavailability/invalidation, storage failures, interrupted export/import, partial writes, secure first-run restore, and migration compatibility are missing.
11. **Study requirement has missing source.** No baseline/refined variant state or corresponding copy sets were found. Historical screenshots should not be represented as a complete study implementation.
12. **Privacy/build adaptation needed.** Remote fonts make network requests. Optional injection/analytics machinery is inappropriate in the native vault. The supplied configuration does not currently enable analytics.
13. **No automated test suite or security evidence.** Build/type success cannot establish isolation, recovery reliability, or resistance to data loss.

## 11. Proposed production Android architecture

**Native Kotlin + Jetpack Compose + AndroidX + Navigation + ViewModel/StateFlow + use cases/repository boundaries. No WebView wrapper or JavaScript vault.**

Use a small set of real Gradle modules initially rather than making every conceptual folder a separate module:

- `app`: activity, navigation host, lifecycle integration, dependency composition, manifest/resources, UI feature packages.
- `domain`: platform-independent vault/recovery/authentication contracts and use cases.
- `data`: repository implementations, Room/SQLCipher, logical backup serialization and migrations.
- `core`: tightly scoped common types plus crypto, Android security, and document I/O adapters; split crypto/security into stronger module boundaries when justified.

Dependency direction: UI → domain contracts; data → domain and core; app composes implementations. Composables must not call database/Keystore/SAF directly. Domain must not import Compose, Room, or Android UI classes.

A lifecycle-bound vault session owns unlocked resources. UI navigation cannot authorize access; every sensitive use case needs an active authorized session. Screens receive only the minimum data needed. Prefer list projections without password/notes, and explicit requests for detail/reveal/copy.

Provisional **minSdk 30 (Android 11)** simplifies strong-biometric/device-credential cryptographic authentication; this is a product compatibility decision, not an approved requirement. Target the supported/current Play-required SDK at implementation/release time and test modern edge-to-edge behavior. Select and pin compatible library versions after approval, not from unverified version guesses.

No accounts, server endpoints, analytics SDKs, ads, remote crash payloads, automatic vault sync, or app `INTERNET` permission. Genuine SAF providers and a user-opened browser can still use their own network connections.

Passkeys remain **guidance and user-reported status**, not stored cryptographic passkeys or a Credential Manager provider. Android Autofill integration is a separate potential scope decision; it is not present in this export or silently included in this plan.

## 12. Proposed security architecture and threat model

### Security assumptions

- Supported Android device with functioning Keystore, secure device lock, and maintained platform security.
- User trusts the installed app/build and accepted device authentication credentials.
- Recovery key is generated by the app, recorded accurately, and stored separately from backup files.
- Backup destinations and selected input files are not trusted with plaintext or assumed reliable.
- An authorized/unlocked app necessarily handles plaintext passwords and unwrapped working keys temporarily.

### Controls

- Require device secure lock before creating a production vault.
- Use Android Keystore authentication-bound key operations with real BiometricPrompt/CryptoObject integration. Do not treat a callback/Boolean alone as decryption authorization.
- Accept strong biometrics; weak face unlock is not automatically sufficient. Device-credential fallback is explicitly part of the requested product and its exposure must be explained.
- Consider StrongBox for the wrapping key; use a reviewed TEE fallback where unavailable. Inspect actual key security level; do not silently downgrade to software-only protection without an approved support policy.
- Manual lock closes the database, cancels secret operations, clears UI/session state, drops key material, and clears the app's current sensitive clip best-effort. Add conservative auto-lock on background/screen-off/inactivity; handle system picker/authentication transitions without persisting secrets.
- Use monotonic time and lifecycle/session checks, not only a timer that may pause in background. Secrets remain inaccessible after process recreation until authorization.
- Apply `FLAG_SECURE` and appropriate Compose dialog secure flags; protect task previews and sensitive windows.
- Keep passwords, recovery entry, decrypted records, and keys out of logs, analytics, exception messages, notifications, nav arguments, `SavedStateHandle`, `rememberSaveable`, bundles, and screenshots.
- Disable learning/suggestions/autofill where appropriate for secret-entry fields. Preserve accessible labels and intentional reveal actions rather than globally disabling accessibility.
- Restrict exported activities/providers/services and URI grants. Use SAF rather than broad storage permissions.
- Keep vault/key/staging files in private credential-protected no-backup storage. Explicitly disable Android backup and exclude sensitive data from both cloud backup and device transfer, including legacy rules and Android 12+ data-extraction rules. Test OEM behavior; `allowBackup=false` alone is insufficient assurance.
- Inspect merged release manifest and dependencies; development controls/fixtures must not ship.

### Clipboard and memory

Password copy is user-initiated, uses Android sensitive-clip flags, and schedules best-effort clearing only if the clip is still the app's copied value/token. Do not clear a newer clip. OS versions/background restrictions affect clearing. Other apps/keyboards may already have read it; clearing cannot recall that exposure.

Recommended recovery-key policy: **no copy-to-clipboard button in production by default**; encourage an offline separately stored copy. Retaining that convenience requires explicit UX/security approval and a clear clipboard-sync warning.

Use mutable buffers and short scopes for cryptographic keys where APIs allow; zero them best-effort. Managed runtimes, UI text and native database layers may create copies. Do not promise guaranteed RAM erasure or that a `securememory` package makes immutable strings secure.

## 13. Encryption and key-management architecture

This is a **key hierarchy proposal**, not a final backup-format specification or audited protocol.

### Distinct keys and purposes

- `K_device`: non-exportable, authentication-bound Android Keystore wrapping key. AES-256-GCM with provider-generated IVs is the proposed device-envelope mechanism.
- `K_vault`: independently random 256-bit local SQLCipher database key, wrapped under `K_device` at rest.
- `K_backup`: independently random 256-bit backup key for one recovery epoch, also protected by the device envelope. An epoch identifies a recovery-key generation; it is not a user account.
- `R`: randomly generated user-held recovery secret, represented in a checksummed human-readable encoding.
- `KEK_recovery`: derived from `R` using a reviewed HKDF-SHA-256 implementation, public random salt, and domain-separated app/vault/epoch context. This is not retained after the setup/restore operation.
- `C_recovery`: authenticated encryption of `K_backup` under `KEK_recovery`, with version/epoch/context bound as associated data. This encrypted capsule is retained and copied into each portable backup for that epoch.

```text
THIS PHONE
Biometric/device credential
  → authorized K_device operation
    → unwrap K_vault + K_backup
      → open local encrypted database / create encrypted backup

NEW PHONE
User-held R + backup's public salt/context
  → derive KEK_recovery
    → authenticate/decrypt C_recovery
      → recover K_backup
        → authenticate/decrypt portable snapshot
          → create new K_device and K_vault for this device
```

**The backup contains the encrypted backup-key capsule, never the recovery secret.** A wrapped backup key is not a stored recovery key. Neither `R` nor `KEK_recovery` is persisted, even as a recoverable encrypted copy. The device does retain its own ability to read the vault and make backups, as required for normal use.

This resolves repeat backups: an authenticated existing phone can use its protected `K_backup` and unchanged capsule without remembering or redisplaying `R`. Copying identical capsule ciphertext is not nonce reuse in a new encryption operation. Fresh backup encryption requires fresh stream state/nonces every time.

### Recovery-key length — approval decision

Do not copy the demo's 32-word deterministic bank.

To preserve the existing **12-word UX**, one candidate is 128 bits of CSPRNG entropy encoded using the standardized BIP-39 entropy/checksum word encoding, through a maintained, reviewed codec. Use only its reversible entropy encoding, not a wallet seed, wallet derivation, or optional wallet passphrase. Decode to the original random bytes and use the app-specific KDF above. The format must explicitly record the encoding/version; the checksum detects some typing errors but does not authenticate anything. This offers at most 128-bit recovery-secret strength, regardless of the database cipher's 256-bit key size.

An alternative is **256-bit random recovery material**, requiring 24 words under that encoding or a longer checksummed character code. This improves the secret's entropy but changes the prototype copy and layout. Select the entropy/encoding in security review and approve the UX before implementation. Users must not choose their own words. If user-chosen passphrases are ever added, the design needs a reviewed password KDF such as Argon2id and new resource-limit/threat analysis; HKDF is not password hardening.

### One-time key ceremony

1. Generate a pending epoch/key/capsule using the CSPRNG.
2. Present `R` in one explicitly designated setup session, with capture protections and no persistence in saved UI state.
3. On leaving the display, discard the app-generated recovery secret and derived KEK best-effort. Do not allow later retrieval from a settings screen.
4. Confirm the user's separately saved copy by re-deriving the KEK and authenticating the capsule; compare/validate against the pending backup context. Do not keep the original plaintext key merely to compare strings.
5. Activate the epoch only after successful confirmation and verified export status; clear re-entered secret material.

“One shown session” is not a guarantee that pixels render only once; recomposition and rotation must be specified. If the process dies before confirmation, require re-entry from the user's copy or explicitly start a new key ceremony. Never reconstruct the phrase from stored state. If an incomplete encrypted file was already exported, label its setup incomplete and explain that it may be unusable without the recorded key. Preserve any previously active recovery epoch during interrupted rotation.

### Invalidation and rotation

- Secure-lock removal/reset, enrollment changes under some policies, reinstall, or Keystore failure can make the local envelope unusable. Never silently create an empty replacement vault or claim old keys are recoverable.
- Recovery restores the last exported snapshot; newer unexported edits may be lost. This proposal does not give `R` a separate retained local envelope for recovering unsaved changes.
- Changing local unlock policy requires authorized, crash-safe rewrapping/key-policy migration, not just editing a preference.
- Replacing a lost/compromised recovery key while the original vault remains accessible creates a **new `K_backup` and new recovery epoch**, not merely a new wrapping of the old backup key.
- Old backup/key pairs remain valid for old snapshots. They cannot be revoked on storage outside the app's control. Reusing the old backup key after recovery-key compromise would also endanger future exports.

## 14. Backup architecture

### Candidate primitives and format

Use established authenticated encryption. One candidate for portable backups is libsodium XChaCha20-Poly1305 for the recovery capsule and `secretstream_xchacha20poly1305` for snapshot data, with a maintained Android binding. Its native dependency/binding, API behavior, build reproducibility, and maintenance must pass review before adoption. Do not write a custom cipher or ad hoc streaming construction. A reviewed alternative library can be selected at the same approval gate.

Requirements for the separately reviewed version-1 container:

- Magic identifier, container version, cryptographic suite, encoding/KDF identifiers, bounded header length, salt, vault/epoch IDs, capsule, stream header, and explicit bounded payload frames.
- Authenticate canonical header bytes and relevant frame/context information as associated data; untrusted metadata cannot silently alter the algorithm or record interpretation.
- Keep account names, usernames, notes, passwords, and preferably record counts/timestamps inside the encrypted payload, not a plaintext convenience header.
- Allowlist versions/suites; never dynamically load algorithms or accept arbitrarily costly KDF parameters from a file.
- Limit total bytes, frame size, record count, field sizes, nesting, and processing time. Reject overflows, duplicate IDs, malformed encoding, unsupported schemas, and unexpected trailing data. No arbitrary-object deserialization or file-supplied paths.
- Fresh library-generated stream header/state per export; fresh nonce per newly encrypted capsule. Require verified final marker and exact EOF; early valid chunks are not proof of a complete backup.
- Export a transactionally consistent **logical snapshot**, not an unsafe copy of a live database while its WAL may contain unsaved pages. Never include device Keystore keys, raw recovery keys, biometrics, or passkey private keys.

### Storage Access Framework

- Suggest `PasskeyCompass-backup.pcbak` using `ACTION_CREATE_DOCUMENT`; Android/provider may suffix a duplicate filename. The extension is a convention, not a validity/security check.
- Only ciphertext reaches the selected document provider. If staging is needed, stage encrypted output in app-private no-backup storage.
- USB, computer-connected storage, Drive, OneDrive, and other providers are user options **when available**. A computer is not guaranteed to appear as an Android document provider; the user may copy the exported file later.
- No Drive/OneDrive SDK, cloud account, sync scheduler, or server-side vault is added. A cloud-backed provider may upload ciphertext under its own account and policies.
- Handle picker cancel, write/close failure, revoked grants, disconnected media, low storage, and interrupted exports. Prefer new files over in-place overwrite of the only good backup. A failed provider cleanup may leave a partial encrypted artifact; do not mark it usable.
- Successful provider close does not prove off-device durability or that a cloud upload finished. Readback verification where supported and a real backup-test flow improve confidence but cannot prove future availability.

Track vault revision versus last successfully exported revision, active recovery epoch, confirmation state, and last tested-backup metadata. “Ready” means specific completed actions, not knowledge that the key and file remain available elsewhere. Tutorial completion must not mark a real kit verified.

## 15. Recovery architecture

Production restore should follow this fail-closed sequence:

1. Select a document through SAF, including on first run before any local vault exists.
2. Treat display name, MIME type, URI provider, lengths, and content as untrusted. Validate bounded framing/version without allocating from unchecked sizes.
3. Request the user's recovery key. Validate its encoding/checksum without implying that a valid checksum proves the key is correct.
4. Derive `KEK_recovery` and authenticate/decrypt the selected capsule.
5. Authenticate/decrypt the **entire** snapshot; validate final tag/EOF and its schema/record constraints before preview/activation. Integrity verification and decryption are coupled by authenticated encryption, not a separate fake key-check API.
6. Keep any intermediate records in bounded memory or an encrypted private staging store with a temporary key. Never put a plaintext JSON dump or temporary SQLite database on disk.
7. Display authenticated restore metadata and a privacy-conscious account summary. No existing vault changes yet.
8. If a vault exists, default to keeping it. Offer explicit replacement only, with counts and a clear “not merged” warning; require appropriate local reauthentication for destructive replacement. Offer an opportunity to preserve the old vault with its own backup. Do not silently create merge semantics.
9. On confirmation, establish new-device unlock and create fresh device-bound wrapping and local database keys. Populate a new encrypted vault generation. If a temporary preview key was needed, keep it distinct from the finalized local key.
10. Validate the staged database, then activate the complete new database/key generation with a crash-recoverable commit protocol. Only report success after durable completion. Clear recovery input and temporary working material.

For an existing vault, preserve the old database/key generation until activation is safely committed. A Room transaction alone cannot atomically cover file moves, active-generation metadata, and Keystore changes. Use an explicit generation/commit record protocol with recovery after interruption, and inject failures at each boundary. On cancellation/failure, retain the old active vault and clean staging best-effort.

After restore, the new device may retain recovered `K_backup` under its fresh device envelope and the capsule for future exports. It must not retain `R`. Offer a new recovery epoch if compromise is suspected. User-reported provider status may be restored as historical metadata, but show it as needing recheck; neither passkeys nor biometric enrollments are transferred.

### Error behavior

- **Wrong key / failed capsule authentication:** explain “The key may not match, or the file may be damaged.” AEAD failure cannot always distinguish a wrong key from tampering.
- **Damaged/modified/truncated payload:** stop; do not show unauthenticated accounts or perform partial restoration.
- **Unsupported version:** explain the compatibility limitation; never guess or silently downgrade.
- **Invalid file:** reject safely regardless of filename extension.
- **Missing key/file:** state that both are required; if the original phone remains unlockable, a new kit can be made there. No reset email or company recovery.
- **Existing vault:** explicit separate replacement confirmation; cancel preserves it.
- **Storage/key/database/process failure:** no false success; old vault remains active or a documented recovery state resumes safely.

Keep the optional **sample walkthrough** clearly separate from **testing the user's actual backup**. If the latter is added, run the real authentication/parser pipeline in an isolated non-activating mode and never replace the active vault.

## 16. Database architecture

Recommended direction: **Room over the current supported `sqlcipher-android` integration** with a random database key wrapped by Keystore. Room provides mapping/transactions/migrations; Room alone is not encryption.

SQLCipher's documented design encrypts pages with AES-256-CBC **plus per-page HMAC authentication**, not unauthenticated CBC and not AES-GCM. Do not mislabel its primitive. Main database and journal/WAL data pages are encrypted; verify memory-only temporary-store configuration because other transient files are not automatically protected. Filenames, file sizes, access timing, and some structure remain observable.

Suggested logical records inside the encrypted database:

- `VaultEntry`: random ID, title/site/app, username, password, notes, created/updated times.
- `SignInGuidanceStatus`: entry/provider link, user-reported passkey/recovery/password-kept status, last reviewed time; never passkey secret material.
- `VaultMetadata`: logical schema version, vault ID, monotonically increasing change revision.
- `RecoveryMetadata`: active epoch, setup-confirmation status, last exported revision, last successful export/test metadata. No plaintext or encrypted-retrievable recovery key column.

Store the wrapped local key envelope and minimal versioned activation metadata in private no-backup storage outside the encrypted database so opening it does not require a circular dependency. Keep unrelated preferences in DataStore only if genuinely non-sensitive; backup paths/provider identifiers may themselves be sensitive metadata and need deliberate treatment.

Use parameterized DAO operations, durable migrations, and no destructive migration fallback. Query only non-secret list fields for search/list screens; do not materialize every password/notes field simply to show account titles. Search remains inside the unlocked local database, never an external index/service.

Alternative: ordinary Room with field-level AEAD. This requires comprehensive coverage, context binding, and careful metadata/search/index design. It may leak titles, identifiers, counts, relationships, or indexes if coverage is incomplete; per-field tags do not authenticate whole-database deletion/replay. It is not recommended as a casual shortcut around SQLCipher review.

Account deletion removes active records but cannot erase older user-held backups. Flash wear leveling, journals, process memory, and external copies prevent a universal secure-erasure promise. Full-database encryption also does not prove the database is the newest valid version or prevent all rollback attacks.

## 17. Proposed Android project structure

This is a **proposal only**. `<approved.package>` is intentionally not an invented final application ID.

```text
passkey-compass-android/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── app/
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/<approved.package>/
│       │   │   ├── application/          Composition root, app lifecycle
│       │   │   ├── navigation/           Routes and authorized destinations
│       │   │   └── ui/
│       │   │       ├── onboarding/
│       │   │       ├── authentication/
│       │   │       ├── vault/            List, detail, editor, generator
│       │   │       ├── recovery/         Kit, readiness, import, errors
│       │   │       ├── passkeys/         Guidance, not passkey storage
│       │   │       ├── settings/
│       │   │       ├── components/
│       │   │       └── theme/            Figma-derived tokens and typography
│       │   └── res/
│       │       ├── drawable/
│       │       ├── mipmap-*/
│       │       ├── font/
│       │       ├── values/              Strings and resources
│       │       └── xml/                 Backup/transfer exclusion rules
│       ├── test/
│       └── androidTest/
├── core/src/main/.../
│   ├── crypto/                          Reviewed library wrappers, formats
│   ├── security/
│   │   ├── keystore/
│   │   ├── biometric/
│   │   ├── session/                     Lock and authorization lifetime
│   │   ├── clipboard/
│   │   └── sensitivebuffers/            Best-effort handling, not guarantees
│   ├── storage/                         SAF and private-file abstractions
│   └── common/                          IDs, clocks, typed failures
├── domain/src/main/.../
│   ├── vault/
│   ├── recovery/
│   ├── authentication/
│   └── passwordgenerator/
├── data/src/main/.../
│   ├── database/                        Room/SQLCipher/DAOs/migrations
│   ├── repository/
│   ├── backup/                          Parser/export/import/activation
│   └── models/                          Persistence/format mapping
├── docs/
│   ├── threat-model.md
│   ├── key-lifecycle.md
│   ├── backup-format-v1.md
│   ├── architecture-decisions/
│   └── security-test-plan.md
└── test-fixtures/                       Synthetic, non-secret test material
```

Unify security code under `core/security` rather than creating competing top-level `security/` and `core/security/` owners. Packages shown are not necessarily separate Gradle modules. Each actual module would also have its own build and test configuration.

## 18. Migration plan and approval gates

### Gate A — approve inspection and preservation scope

- Confirm exact folder names and whether rename means the current root, a new extraction folder, or both.
- Approve archival copy, the UI-only reference, and a separate optional research demo.
- Confirm exclusion of the two BitePass assets and generated/OS/tooling material from the clean copy.
- Supply missing baseline/refined wording material and available logo/font master assets/licenses.

### Phase 1 — preserve and extract, without production code

- Record original-path/hash mapping and retain the unmodified export.
- Capture each current screen, overlay, and important variant with fake data; include empty/error/loading states and original/new-phone research context.
- Extract tokens, copy, icon inventory, and presentational components; isolate minimal visual fixtures from simulated security behavior.
- Verify the clean reference against the original visually and document intentional differences.
- Do not create Android modules yet if only extraction has been approved.

### Gate B — approve product/security design

- Approve OS/device support, authentication/fallback/invalidation policies, and no-network baseline.
- Choose recovery-key entropy/encoding and once-shown/clipboard behavior.
- Approve repeat-backup and recovery-epoch rotation semantics.
- Approve database/crypto dependencies, versioned backup specification, bounded parser, and crash-safe activation design after qualified security review.
- Confirm replace-only restore versus future merge, sample practice versus actual-backup test, and release inclusion/exclusion of study mode.

### Phase 2 — native visual foundation, only after architecture approval

Build Compose theme/components/navigation and fake-only previews against captured references. Use real dp/sp/insets/TalkBack semantics. Reproduce existing design rather than adopting a different default Material palette or dynamic color without approval.

### Phase 3 — security foundation and local vault

Implement reviewed key generation/wrapping, real system authentication, locked session lifecycle, encrypted database, migrations, CRUD/search, secure random password generation, copy/reveal policy, and auto-lock. Test these boundaries before trusting backup behavior.

### Phase 4 — recovery setup, backup, and restore

Implement the reviewed format and real SAF, complete key-display ceremony, robust progress/error states, parser fuzzing, encrypted staging, crash-safe replacement, and physical-device restore verification. Preserve the current “unlock is not recovery” explanations.

### Phase 5 — guidance, accessibility, and release hardening

Port provider guidance with intentional verified official links; keep statuses self-reported. Finish accessibility and multi-device visual validation. Separate study/demo artifacts from release. Complete independent security assessment and remediation before production rollout.

### Gate C — release readiness

Require evidence for recovery/data-loss tests, cryptographic review, dependency/native-library review, MASVS/MASTG mapping, release signing, merged-manifest permissions, current Play policies/target SDK, 16 KiB native-page compatibility, privacy policy/Data safety declarations, and an operational vulnerability-response/update process. A passing build is not this gate.

## 19. Security risks and limitations

### Highest-priority risks to resolve

- Data loss when users fail to preserve both file and key, preserve an old snapshot, or store both only on the lost phone.
- Apparent one-time key UI that secretly retains the raw secret or serializes it during process state saving.
- Authentication implemented as navigation state rather than cryptographically bound access.
- Nonce/state misuse, format ambiguity, unbounded parsing, or acceptance of a truncated snapshot.
- Destructive restore/rotation that commits keys and database inconsistently under crash or storage failure.
- Leakage through Android backup/device transfer, keyboard learning, clipboard, screenshots, logs, crash reports, native temporary files, or dependency behavior.
- “Readiness” wording that claims off-device availability or currentness the app cannot prove.
- Fake study/testing shortcuts accidentally present in release code.

### Inherent limitations to disclose

- Anyone able to authenticate using an accepted device credential may open the local vault. The app does not distinguish the owner from another person who knows the phone PIN.
- Both backup and recovery key together permit offline recovery. Separation reduces co-theft risk; it does not make the two items magical independent online factors.
- A recovery key alone cannot recreate absent vault data. A backup alone must resist decryption, but offline guessing is possible in principle; use sufficient random entropy.
- No company reset/support recovery exists. Keystore loss, uninstall, or phone loss without a usable kit may permanently lose data.
- A compromised/rooted OS, malicious keyboard/accessibility service, or hooked unlocked process may capture plaintext or use authorized keys. Hardware protection is not protection from every live-device attack.
- `FLAG_SECURE` cannot prevent external cameras or all compromised-device capture. Clipboard clearing and memory wiping are best-effort.
- No remote revocation of old backups, recovery keys, or lost phones. New recovery epochs protect future exports only when backup keys also rotate.
- An offline app cannot reliably determine that a supplied valid backup is the newest. Authenticated encryption proves authenticity under a key, not freshness.
- User-selected providers may store ciphertext in cloud systems, retain old versions, expose metadata, lose availability, or require credentials that are themselves only in the lost vault. Warn about this circular recovery dependency.
- SQLCipher/AEAD do not by themselves establish MASVS compliance, secure UX, supply-chain integrity, operational readiness, or audit certification.

## 20. Testing strategy and checks performed

### Actual checks in this inspection

- File inventory, image metadata/hash comparison, source/asset/configuration review: completed.
- Source searches for browser persistence/backend calls/cryptography/study mode/auto-lock: completed; findings above are scoped to supplied source, not transitive dependency behavior.
- `./node_modules/.bin/tsc --noEmit`: **passed, exit 0**.
- `./node_modules/.bin/vite build --outDir /tmp/passkey-compass-inspection-build`: **passed**. Output included app JS/CSS, HTML, robots metadata, and the logo. Output was deliberately outside the source folder.
- Build warnings: Node `module.register()` deprecation; expected Vite notice that an external output directory is not automatically emptied. No build repair was performed.
- Installed tool versions used were Node **26.5.0** and pnpm **11.18.0**, not the `.mise.toml` declarations (Node 22 / pnpm 10.34.3). Build success here does not verify the declared-toolchain combination.
- No automated test scripts/files or browser test runner were present. No dependencies were installed, no Figma deployment commands were executed, and no extra server was started.

### Not performed / not claimed

- No interactive browser walkthrough, pixel-perfect rendered comparison, device/emulator execution, Android build, real crypto tests, penetration test, dependency vulnerability audit, or complete font/icon license audit.
- No security compliance or release-readiness claim.

### Required test layers for the future app

#### Unit and property tests

- CRUD validation, search, deletion, repository authorization, stale-backup revisions, navigation/session boundaries.
- Password generator uses CSPRNG APIs and unbiased character selection; test empty option selection, length limits, distribution logic, and policy behavior. Statistical output tests alone do not prove randomness.
- Known-answer/interoperability vectors for primitives/encoding/KDF wrappers; key-purpose separation and context binding; wrong key/epoch/vault context rejected.
- Key-display lifecycle: no later redisplay, no persistence after confirmation, cancellation/process death handling, pending versus active epoch, rotation rollback.

#### Backup parser and recovery tests

- Round-trip all fields including empty/Unicode/large-but-allowed values and explicitly versioned migrations.
- Wrong recovery key, malformed words/checksum, capsule substitution, byte flips, header modification, unsupported version/suite, invalid file, empty input, truncated stream, reordered/duplicated frames, missing final tag, appended junk, excessive lengths/counts, duplicate IDs, overflow, and slow/untrusted providers.
- Fuzz untrusted framing and plaintext schema parsers within strict CPU/memory budgets.
- Backup-only and key-only inputs must not recover vault data. Files must never contain raw recovery secrets, local Keystore material, or plaintext account data.
- Same vault exported repeatedly uses independent fresh encryption state while remaining recoverable under the intended epoch.
- Rotation invalidates old recovery material for new-epoch exports without pretending to revoke old copies.

#### Database and fault-injection tests

- Migrations never silently destroy vaults; inspect DB/WAL/journal/temp files with known synthetic secrets for plaintext leakage.
- Kill/cancel at every setup/export/import/activation boundary; inject low storage, close/fsync failure, URI revocation, disconnected media, and Keystore errors.
- Existing vault remains unchanged on all unsuccessful restores; activation never mixes old keys with a new database.
- Concurrent edit/export yields one consistent snapshot; locked sessions cannot continue reading/writing after revocation.

#### Platform and device tests

- Strong biometrics, credential fallback, absent hardware/enrollment, lockout/cancel, enrollment changes, secure-lock changes, key invalidation, reboot, reinstall, process death, rotation, multi-window, inactivity/background/screen-off.
- Actual supported devices/Android versions, TEE/StrongBox combinations, and software-only policy handling; emulator tests do not prove hardware-backed behavior.
- SAF local/USB/cloud providers, non-seekable streams, unavailable provider, duplicate name, provider delays, and readback limits.
- Verify Android cloud-backup and device-transfer exclusions across supported OS/OEM combinations.

#### UI, accessibility and privacy tests

- Compose screenshot tests against approved references; 360dp baseline, smaller/larger devices, tablets/foldables as supported, IME and system insets.
- TalkBack, focus/reading order, 48dp touch targets, large text/display scaling, contrast, reduced motion, RTL if supported, visible errors and cancellation.
- Secret masking/reveal policy, secure dialogs/task previews, clipboard race/timeout behavior, keyboard settings, no secret saved-state/nav arguments/logs.
- Release manifest/dependency inspection and controlled traffic capture verify no app vault transmission; distinguish provider/browser traffic triggered by user actions.

#### Release verification

- Native dependencies/builds and 16 KiB page compatibility, reproducible pinned builds, SBOM/license notices, vulnerability scanning, signing/release configuration, no debug/demo shortcuts.
- Trace requirements to applicable OWASP MASVS controls and MASTG tests. Commission independent security review and fix findings; do not substitute this architecture document for assessment.

---

## References informing the proposed design

These are design references, not evidence that the unimplemented app complies with them.

- [Android Keystore and authentication-bound keys](https://developer.android.com/privacy-and-security/keystore)
- [Android biometric authentication](https://developer.android.com/identity/sign-in/biometric-auth)
- [AndroidX BiometricPrompt source/API notes](https://raw.githubusercontent.com/androidx/androidx/androidx-main/biometric/biometric/src/main/java/androidx/biometric/BiometricPrompt.java), including credential-backed cryptographic auth on Android 11+
- [Android Storage Access Framework](https://developer.android.com/training/data-storage/shared/documents-files)
- [Android backup and extraction rules](https://developer.android.com/identity/data/autobackup)
- [Android sensitive clipboard guidance](https://developer.android.com/privacy-and-security/risks/secure-clipboard-handling)
- [Android secure-window limitations](https://developer.android.com/security/fraud-prevention/activities)
- [Compose saved-state behavior](https://developer.android.com/develop/ui/compose/state-saving)
- [SQLCipher security design](https://www.zetetic.net/sqlcipher/design/), including WAL/journal/temp-file caveats
- [Current SQLCipher Android integration](https://github.com/sqlcipher/sqlcipher-android)
- [libsodium authenticated streams](https://doc.libsodium.org/doc/secret-key_cryptography/secretstream)
- [libsodium XChaCha20-Poly1305](https://libsodium.gitbook.io/doc/secret-key_cryptography/aead/chacha20-poly1305/xchacha20-poly1305_construction.md)
- [libsodium HKDF](https://libsodium.gitbook.io/doc/key_derivation/hkdf)
- [BIP-39 entropy/mnemonic encoding specification and caveats](https://github.com/bitcoin/bips/blob/master/bip-0039.mediawiki)
- [OWASP MASVS](https://mas.owasp.org/MASVS/)
- [OWASP MASTG](https://mas.owasp.org/MASTG/)
- [OWASP cryptographic biometric binding](https://raw.githubusercontent.com/OWASP/mastg/master/best-practices/MASTG-BEST-0036.md)
- [OWASP sensitive-data backup exclusions](https://raw.githubusercontent.com/OWASP/mastg/master/best-practices/MASTG-BEST-0004.md)

## Approval requested

1. What exact folder name(s) did you intend, and which existing/new folders should receive them?
2. May the next step create the clean UI reference and separate demo/archive **without deleting the original**?
3. Can you provide the missing baseline/refined study wording/export and any original logo/font assets/licenses?
4. Do you approve the native architectural direction, subject to the explicit security-design gates above?
5. Should recovery preserve the 12-word / 128-bit random-secret UX, or move to a longer 256-bit representation? Confirm the no-recovery-key-clipboard recommendation.
6. Is Android 11+ acceptable as the provisional minimum, with strong biometric/device-credential support and reviewed hardware-key fallback policy?

**Historical conclusion:** extraction was complete, and production implementation was blocked
until the native architecture and security design were approved. The native application now
exists in `passkey-compass-android/`; consult [`PROJECT_CONTEXT.md`](PROJECT_CONTEXT.md) and
[`WORK_PROGRESS.md`](WORK_PROGRESS.md) for current implementation and verification status.
