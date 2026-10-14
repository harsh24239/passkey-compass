# Passkey Compass UI extraction — completion record

> [!NOTE]
> Historical extraction checkpoint. Native development subsequently started; use the latest
> verified checkpoint in [`PROJECT_CONTEXT.md`](PROJECT_CONTEXT.md) for current status.

The approved extraction step is complete. Production Android implementation has since started in
[`passkey-compass-android/`](../passkey-compass-android/).

This record documents the design-preservation deliverable, not the security status of the native
application. Use [`PROJECT_CONTEXT.md`](PROJECT_CONTEXT.md) for the current implementation map and
[`WORK_PROGRESS.md`](WORK_PROGRESS.md) for dated verification history.

## Extracted folders

```text
passkey-compass-figma-original/       Unchanged archive of the supplied export source/config/assets
passkey-compass-ui-reference/         Clean, static UI/UX reference and presentational extracts
passkey-compass-prototype-demo/       Separate runnable browser prototype simulator
```

The original project root remains untouched except for documentation and extraction tooling. No original source, asset, configuration, or demo behavior was deleted or renamed.

## Clean reference contents

- 22 extracted screen presentation modules.
- Seven prototype dialog types represented by six dialog presentation modules because save/open share a picker module.
- 13 reusable visual components, including controls, callouts, headings, progress, fields, toggles, account tiles, and key display/input.
- 72 static screen/state/dialog fixture pages, plus a catalog and component sheet.
- Offline Geist and Geist Mono variable font files with OFL license/provenance.
- Original logo, 35 Lucide SVG icons, icon license/inventory.
- Relevant Passkey Compass screenshots and flowcharts.
- Design tokens, screen copy/guidance, navigation map, and source/hash provenance.
- No JavaScript, network calls, browser storage, authentication, encryption, file handling, or production vault behavior in the static catalog.

Synthetic sample values remain only in clearly labeled fixtures so filled/error/key states can be inspected. They are not protected and must never be replaced with real credentials.

## Deliberate exclusions

- Unrelated BitePass screenshots were excluded from the clean reference.
- Figma deployment helpers, Figma site metadata, OS metadata, installed dependencies, harness state, and the decorative moderator/browser-phone frame were excluded from the clean reference.
- The runnable demo keeps its prototype controller and fake flows, but is isolated under `passkey-compass-prototype-demo/` and has a strong fake-only warning.

## Verification record

- `node tools/extract-ui-reference.mjs` — passed; 22 screens, 6 dialog modules / 7 types, 13 controls, and 35 icons extracted.
- `node tools/render-ui-reference.mjs` — passed; 72 static pages rendered.
- `./node_modules/.bin/tsc --noEmit -p passkey-compass-ui-reference/tsconfig.json` — passed.
- Source hashes of `src/app/App.tsx`, theme/fonts, and logo match the archival copy.
- Prototype demo worker reported `tsc --noEmit` passed and Vite build passed using the parent toolchain, with output outside the project.
- Static HTTP link check: passed; all 74 generated HTML pages and local asset/style/font links resolved.
- Headless Chrome smoke check: passed for the catalog and welcome preview; a 1200×1000 screenshot was generated outside the project and visually inspected.
- No interactive prototype browser walkthrough was performed. No Android build/security test was performed.

## Historical gaps at extraction time

- Native Kotlin/Compose application.
- Android Keystore, BiometricPrompt, Room/SQLCipher, SAF, encrypted backup format, and crash-safe restore.
- Baseline/refined wording study mode; its source copy/export was not present.
- Final logo/font licensing and product security review.
- Exact folder names were chosen as `passkey-compass-figma-original`, `passkey-compass-ui-reference`, and `passkey-compass-prototype-demo` because the requested rename sentence did not include names.
