# Passkey Compass — GitHub and professor submission guide

This is the short handoff for academic evaluation. The native Android application is the
production project in `passkey-compass-android/`. The root React/Figma files and the retained
reference folders are included as design history and preview material.

> [!NOTE]
> Use the signed 1.0.2 APK for classroom evaluation. Keep the complete source tree as the single
> source of truth, and use a separate delivery folder only for the APK and professor-facing files.

**Recommended arrangement:** Keep one source of truth in GitHub and use a separate local delivery
folder only for the APK and the few documents a professor needs. Do not duplicate the whole
project or maintain two copies of the source; duplicates can drift and accidentally retain old
builds or local settings.

## Professor delivery contents

1. **GitHub repository:** the complete source tree at this workspace root.
2. **Installable APK:** upload
   `releases/PasskeyCompass-1.0.2/PasskeyCompass-1.0.2.apk` as a GitHub Release asset.
3. **Quick-start guide:** [`COLLEGE_PROJECT_HANDOFF.md`](COLLEGE_PROJECT_HANDOFF.md).
4. **Verification summary:** [`RELEASE_HANDOFF.md`](RELEASE_HANDOFF.md).

The APK is directly installable on Android 11/API 30 or newer. The AAB is included in the
local release folder for future Play preparation, but the APK is the appropriate file for a
professor to install during evaluation.

## Recommended GitHub repository structure

```text
passkey-compass/
├── README.md                         # workspace entry point
├── passkey-compass-android/          # native Kotlin/Compose app
├── docs/
│   ├── COLLEGE_PROJECT_HANDOFF.md    # classroom build/demo instructions
│   ├── EVALUATION_SUBMISSION.md      # this file
│   ├── RELEASE_HANDOFF.md            # signed artifact and verification scope
│   ├── PUBLISHING_PACKAGE.md         # prepared listing/support copy
│   └── ...                           # architecture and progress evidence
├── src/                              # retained Figma Make preview
├── passkey-compass-ui-reference/    # UI/reference material
├── passkey-compass-figma-original/   # archived original export
└── passkey-compass-prototype-demo/   # isolated demo prototype
```

Do not move `passkey-compass-android/`, `docs/`, or the reference folders. Their current paths
are documented and used by the Android build and workspace tooling.

## Safe upload procedure

This workspace is already tracked in Git. Before publishing, review the remote, branch, staged
file list and ignore rules. Do not upload local build output, signing material or personal data.
From the workspace root:

```sh
git remote -v
git status --short
git add --all
git status --short
git diff --cached --stat
git commit -m "docs: prepare Passkey Compass for evaluation"
```

If you are working from a fresh source export instead of this repository, create a new Git
repository only after reviewing the source tree and confirming that the ignore rules cover local
artifacts. Choose public or private visibility according to your professor's instructions. Verify
the destination before the first push.

Create a GitHub Release after the source push and attach the APK:

```sh
gh release create v1.0.2 \
  "releases/PasskeyCompass-1.0.2/PasskeyCompass-1.0.2.apk" \
  --title "Passkey Compass 1.0.2" \
  --notes "Owner-signed academic evaluation build. See the repository documentation for the verified scope and known limitations."
```

If you do not use `gh`, create the release in the GitHub web interface and upload the same
APK path manually.

## Files intentionally excluded from Git history

- `node_modules/`, `dist/`, Android `build/`, `.gradle/`, `.kotlin/`, reports and emulator data.
- `passkey-compass-android/local.properties`, which contains this Mac's SDK path.
- Keystores, `.jks` files, `.keystore` files, `.p12` files and signing password material.
- `releases/` artifacts. The release folder is retained locally and its APK is uploaded as a
  GitHub Release asset rather than committed to the source repository.
- `.DS_Store`, Python caches and temporary agent files.
- `.cursor/`, `.figma/`, `AGENTS.md` and `CLAUDE.md`; these are workspace/editor instructions,
  not application source. They remain locally available for development but are excluded from
  the public evaluation repository.

The signing keystore and credential are outside this workspace and must remain outside GitHub.
Never upload them, a recovery key, a real password, a real backup file or a personal vault.

## Professor quick start

1. Download `PasskeyCompass-1.0.2.apk` from the GitHub Release.
2. Install it on an Android 11/API 30 or newer disposable device or emulator.
3. Open the app and complete the Android screen-lock setup.
4. Use synthetic data only: create an account, generate a password, search, reveal/copy,
   lock/unlock, open Recovery, try the sample walkthrough and inspect Settings.
5. For source review, open `passkey-compass-android/` in Android Studio or follow
   `COLLEGE_PROJECT_HANDOFF.md`.

Do not enter real passwords or recovery keys during evaluation. The APK is a signed academic
release candidate; the repository documents remaining external publication/security-review gates
without claiming that a Play Store submission or independent audit has occurred.

## Local professor-delivery folder

The recommended small staging folder is named:

```text
PasskeyCompass-Professor-Submission-1.0.2/
├── README.md
├── PasskeyCompass-1.0.2.apk
├── COLLEGE_PROJECT_HANDOFF.md
├── EVALUATION_SUBMISSION.md
├── RELEASE_HANDOFF.md
├── MANIFEST.json
└── release-verification.json
```

It is separate from the GitHub source repository. Send the APK and README to your professor,
or upload the APK as a GitHub Release asset and send the repository URL. Do not put the AAB,
38 MB minification mapping, full historical progress log or signing material in this small
professor package unless specifically requested. The complete engineering evidence remains in
the source repository documentation and the local `releases/PasskeyCompass-1.0.2/` snapshot.
