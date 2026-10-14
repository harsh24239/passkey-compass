# Passkey Compass — prototype demo

An isolated, runnable web copy of the original interactive Figma prototype. It preserves the
original screens, styling, assets, navigation, guided walkthrough and simulated flows. This
folder is separate from the clean UI reference and the production Android application; it neither
imports their source nor supplies a production security implementation.

> [!CAUTION]
> This is a visual prototype, not a password manager. Use fake data only.

## Fake data only

**Never enter real passwords, recovery keys, account details, or other sensitive information. Do not use this demo to protect or recover anything.**

- The sample passwords are hard-coded. Generated passwords and recovery keys are **deterministic**,
  not cryptographically random or suitable for real use.
- Account passwords, recovery keys, and simulated backups are raw JavaScript values held **unencrypted in browser memory**. The UI's lock and biometric prompts do not secure those values.
- Clipboard actions are **real**: copying a password or recovery key writes to the system clipboard if the browser permits it. Reloading does not clear that clipboard; overwrite it yourself after testing.
- There is **no actual security, authentication, passkey creation, encryption, secure storage, cloud integration, or file handling**. Save/open/download/backup/restore screens are simulations; they do not create, read, or recover real files. USB, computer, and cloud destinations are labels, not connected storage.
- App state is in memory and **resets on reload**. There is no persistent vault, localStorage, IndexedDB, backend, or durable backup. The URL may retain navigation parameters, but it does not preserve the session's data.
- This is **not fully offline**: the unchanged `src/styles/fonts.css` requests Geist and Geist Mono
  from Google Fonts at runtime (`fonts.googleapis.com`, with font assets typically served by
  `fonts.gstatic.com`). Offline use can fall back to system fonts and differ visually. Figma
  analytics and custom-script injection have been removed, but the font request remains.

## Run locally

The copied `.mise.toml` specifies **Node.js 22** and **pnpm 10.34.3**. Use those versions (with a Node 22 patch supported by Vite 8) for normal development. No dependencies or `node_modules` are bundled with this folder.

From this folder:

```sh
pnpm install --frozen-lockfile
pnpm dev
```

Open [http://localhost:8444/](http://localhost:8444/). Both dev and preview bind to localhost on port 8444 with strict
port checking, avoiding the original project's port 8443. They do not inherit the parent
project's `PORT` or Figma host settings. Stop one before starting the other, or explicitly choose
a different port, for example `pnpm dev --port 8445`.

### Build and checks

```sh
pnpm typecheck       # TypeScript only; emits no files
pnpm build           # Production web bundle in dist/
pnpm check           # Typecheck, then production build
pnpm preview         # Serve the already-built dist/ on localhost:8444
```

`pnpm format` retains the original formatter command. It is not a prerequisite for running this
byte-preserved source snapshot. There is no automated behavioral test suite in this copy;
typecheck and build are not security or usability certification.

To validate this checkout using an already-installed parent toolchain **without installing, copying, or symlinking dependencies**, run from this folder:

```sh
../node_modules/.bin/tsc --noEmit
../node_modules/.bin/vite build --configLoader runner --outDir "$(mktemp -d /tmp/passkey-compass-demo-check-XXXXXX)"
```

The runner config loader avoids creating a bundled configuration cache in the parent's `node_modules`. This validation shortcut relies on normal ancestor dependency resolution; the standalone setup above installs this demo's own dependencies instead.

## What was deliberately changed

All copied runtime source files are **byte-for-byte unchanged**, including `src/app/App.tsx`, the
`src/App.tsx` re-export, `src/main.tsx`, CSS/theme/font files, type declarations, and
`src/assets/logo.png`. No native app or production security code was added. Deliberate
packaging/configuration-only differences are:

- The package is named `passkey-compass-prototype-demo`; `typecheck` and `check` scripts were added. Dependency declarations and versions are unchanged, and the original `pnpm-lock.yaml`, `tsconfig.json`, and `.mise.toml` were copied unchanged. The package rename does not change the lockfile's dependency importer.
- Vite keeps only the React and Tailwind plugins and the `@` alias to this folder's `src`. All `.figma` site imports and plugins are gone, including site metadata/robots/favicon/social/bypass-link injection, analytics/custom-script helpers, error-overlay replay, React Refresh boundary fallback, and the Figma story-kit route.
- Figma public-URL/environment wiring, special development-mode build settings, and `.figma` watcher exclusions were removed. Standard Vite base path (`/`), production minification, source-map defaults, and HMR now apply. If deploying elsewhere, configure the base and an SPA fallback as appropriate for the retained browser router.
- The HTML shell is plain English-language HTML with the title **Passkey Compass — Prototype Demo**, a root element, and the module entrypoint. It has no Figma slots or injected scripts.
- The local-only server defaults changed to port 8444; dependencies, build outputs, caches, and `.DS_Store` are ignored by this folder's `.gitignore`.
- Only runtime `src` was copied. Unused `src/imports` design/reference images, `.DS_Store`, `.figma`, parent tooling caches, and `node_modules` were omitted. This README was added.

## Scope and manual walkthrough

Try the existing guided walkthrough, fake account editing and password generator, simulated
backup/recovery-key confirmation, recovery practice, and the original/new-phone recovery flows.
Reload to start over with the original sample state. To preserve behavior, no on-screen copy or
prototype controls were modified.

**A dedicated study mode is not implemented.** The existing guide and practice flows remain, but this copy adds no participant/session management, task runner, research event logging, study results export, or study-specific reset controls. Any future study tooling belongs in an explicit follow-up rather than being implied by this demo.
