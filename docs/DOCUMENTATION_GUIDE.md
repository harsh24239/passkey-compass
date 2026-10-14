# Passkey Compass documentation guide

This guide defines how the repository's Markdown should be maintained for GitHub review and
academic evaluation. It covers documentation quality only; it does not change the Android
security model or replace the engineering records in [`WORK_PROGRESS.md`](WORK_PROGRESS.md).

> [!NOTE]
> Historical reports retain their original execution evidence, including failed attempts and
> superseded checkpoints. Improve their wording and formatting without rewriting history as a
> current result.

## Documentation map

- [`../README.md`](../README.md) — public repository entry point and project scope.
- [`COLLEGE_PROJECT_HANDOFF.md`](COLLEGE_PROJECT_HANDOFF.md) — professor-facing build and demo guide.
- [`EVALUATION_SUBMISSION.md`](EVALUATION_SUBMISSION.md) — GitHub and APK delivery procedure.
- [`RELEASE_HANDOFF.md`](RELEASE_HANDOFF.md) — signed artifact identity and verified scope.
- [`PROJECT_CONTEXT.md`](PROJECT_CONTEXT.md) — current architecture and continuation map.
- [`WORK_PROGRESS.md`](WORK_PROGRESS.md) — dated execution history and resume actions.
- [`SECURITY_EVIDENCE.md`](SECURITY_EVIDENCE.md) — security boundaries, evidence and limitations.
- [`architecture/`](architecture/) — accepted architecture decision records.
- [`../passkey-compass-android/README.md`](../passkey-compass-android/README.md) — native build and
  verification instructions.
- [`../passkey-compass-ui-reference/README.md`](../passkey-compass-ui-reference/README.md) — static
  visual reference and fixture safety boundary.
- [`../passkey-compass-prototype-demo/README.md`](../passkey-compass-prototype-demo/README.md) —
  isolated fake-data browser demonstration.

## Writing standards

Use plain, precise language that a reviewer can verify without knowing the project history.

- State the scope before the detail: current, historical, proposed, blocked or external.
- Prefer concrete nouns and active voice: “The verifier checks the packaged APK,” not “The APK is
  checked.”
- Distinguish implementation, compilation, JVM tests, instrumentation packaging and device
  execution. A successful build is not a successful device journey.
- Use exact version numbers, dates, commands, artifact names and result counts when evidence is
  available.
- Mark claims with their limits. Use “for the recorded API 35 scope” instead of “works on
  Android.”
- Never invent publisher identity, support URLs, security certifications, study results,
  credentials, recovery keys or device coverage.
- Keep secrets out of prose, examples, logs and code blocks. Use placeholders such as
  `<test-device>` and `<synthetic-test-pin>`.
- Explain what a prototype does not do when its screens could be mistaken for production security.
- Use sentence-case headings, one H1 per file, short paragraphs and fenced code blocks with a
  language identifier where applicable.
- Prefer relative repository links. Use descriptive link text instead of raw URLs except when the
  URL itself is the value being documented.

## Status vocabulary

Use the repository's established terms consistently:

- **In progress** — work is actively being performed.
- **Implemented — verification pending** — code or documentation exists, but required checks have
  not passed.
- **Completed** — the stated scope has passed its required checks.
- **Blocked** — progress depends on an external device, owner input, publisher decision or other
  unavailable prerequisite.
- **Historical** — accurate for an earlier checkpoint and not a current status claim.

“Completed” never means “ready for public release” unless the document explicitly lists all release
gates and evidence supporting that conclusion.

## Local tooling

The repository recommends these VS Code extensions:

- [`DavidAnson.vscode-markdownlint`](https://marketplace.visualstudio.com/items?itemName=DavidAnson.vscode-markdownlint)
  for inline Markdown lint diagnostics.
- [`yzhang.markdown-all-in-one`](https://marketplace.visualstudio.com/items?itemName=yzhang.markdown-all-in-one)
  for heading navigation and table-of-contents assistance.

The CLI is pinned as a development dependency and uses the repository configuration:

```sh
pnpm install --frozen-lockfile
pnpm lint:md
```

The configured scope includes project Markdown and excludes dependency documentation, generated
build output and local release snapshots. Those excluded files are generated or historical
delivery material and are not edited as part of a source-documentation review.

## Review checklist

Before publishing a documentation change:

- [ ] The title and opening paragraph identify the document's purpose and scope.
- [ ] Current claims match the latest verified checkpoint.
- [ ] Historical claims have a date or an explicit historical label.
- [ ] Commands use repository-relative paths or clearly identify the working directory.
- [ ] Links resolve to files or headings that exist in this repository.
- [ ] Code fences, lists and callouts render correctly on GitHub.
- [ ] No passwords, recovery keys, private device identifiers or signing secrets are present.
- [ ] `pnpm lint:md` passes, and the final diff contains only intended documentation/tooling changes.
