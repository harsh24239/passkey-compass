# Passkey Compass — clean UI/UX reference

This folder is the extracted visual and interaction reference from the Figma Make export. It is
**not** the production password manager and contains no native Android implementation.

> [!NOTE]
> The catalog is intentionally static and safe for visual review. Its fixtures are synthetic and
> its controls do not implement vault, authentication, storage or backup behavior.

## Contents

- `index.html` — offline static catalog of 22 screen identifiers and 72 representative screen/state/dialog fixtures.
- `components.html` — static component sheet for buttons, fields, callouts, progress, toggles, recovery-key states, and related controls.
- `previews/` — individual screen/state HTML references. Every control is inert; no JavaScript is shipped in these pages.
- `components/` — presentational React/TSX component extracts. They preserve the visual markup and accept callbacks as presentation interfaces, but contain no application controller or security behavior.
- `screens/` — the 22 presentational screen extracts.
- `dialogs/` — extracted dialog presentation references. `save` and `open` use the shared picker presentation, so there are six presentation modules for seven prototype dialog types.
- `layout/` — the app-surface composition and fixed-action-area helper, with the decorative browser handset and moderator panel intentionally removed.
- `copy/` — screen descriptions, guidance, error copy, and source-derived presentation constants.
- `fixtures/` — synthetic display-only state used to render complete, empty, loading, error, and confirmation references.
- `design-tokens/` — source theme, extracted offline font CSS, compiled reference CSS, and the token inventory.
- `assets/branding/` — original logo raster.
- `assets/icons/` — selected Lucide SVGs used by the prototype and attribution/license files.
- `assets/fonts/` — Geist and Geist Mono variable fonts obtained from the public Google Fonts repository under the SIL Open Font License; these were not present in the original export.
- `references/screenshots/` — relevant Passkey Compass screenshots from `src/imports/`.
- `references/flowcharts/` — relevant Passkey Compass boards/flowcharts from `src/imports/`.
- `provenance/` — original-path mapping, SHA-256 hashes, source screen map, excluded unrelated assets, and font provenance.

## Explicit exclusions

The two unrelated BitePass files were excluded from this folder and remain in the archival copy:

- `Screenshot_2026-09-30_at_20.11.15.png`
- `Screenshot_2026-10-01_at_15.51.15.png`

The original export remains at the project root. An unchanged archive is at `../passkey-compass-figma-original/`. The separate runnable simulator is at `../passkey-compass-prototype-demo/`.

## Open the catalog

The catalog uses relative CSS, font, image, and HTML links and can be opened directly as `index.html`. A local static server is more reliable across browsers:

```sh
python3 -m http.server 8899
# open http://localhost:8899/passkey-compass-ui-reference/
```

No network request is needed by the catalog after the included font files are present. There is no
script tag, analytics, backend, file picker, browser storage, authentication, encryption or
production vault in this folder.

For an evaluator, open `index.html` first, then review `components.html`, the screen/state
fixtures and `copy/navigation.md`. The catalog is intentionally inert: visual similarity does
not imply that a control performs the corresponding native Android operation.

## Reference-only safety boundary

`fixtures/default-state.json` includes synthetic sample account values and a synthetic sample recovery phrase so that the UI states can be displayed. These values are not protected. Never replace them with real credentials or recovery material, and never copy this fixture/controller approach into the production application.

The extracted key display intentionally preserves the prototype's visual states, including copy-success and copy-failure messaging. Those are display references only. The production policy for recovery-key clipboard use remains a security approval decision.

## Study-mode gap

The current export contains a recovery companion and practice walkthrough but does not contain the requested baseline/refined wording study mode. This reference does not invent one. The missing study copy/state/controls must be supplied before that requirement can be preserved.

## Provenance and licenses

- Original assets are mapped in `provenance/asset-map.json` and `provenance/archive-manifest.json`.
- Fonts are from `google/fonts` Geist and GeistMono variable font files; see `assets/fonts/provenance.json` and `assets/fonts/OFL.txt`.
- Icons were generated from the installed `lucide-react` package version recorded in `assets/icons/inventory.json`; see `assets/icons/LICENSE.txt`.
- Review the logo's original ownership/provenance before redistribution in a production APK.

## Rebuild the static catalog

From the project root, after preserving the source archive:

```sh
node tools/extract-ui-reference.mjs
node tools/render-ui-reference.mjs
./node_modules/.bin/tsc --noEmit -p passkey-compass-ui-reference/tsconfig.json
```

The extraction scripts are tooling, not application code. They read the archived export and regenerate this folder's extracted files. Do not point them at a production vault or real credentials.
