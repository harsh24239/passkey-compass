#!/usr/bin/env python3
"""Export a verified signed candidate and source identities; never signing credentials."""
import argparse
from datetime import datetime, timezone, timedelta
import hashlib
import json
from pathlib import Path
import re
import shutil
import tempfile
import zipfile

ROOT = Path(__file__).resolve().parents[1]


def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def verify_inputs(apk, bundle, report, advisory, *, version_code, version_name):
    if type(version_code) is not int or version_code <= 0 or not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9.+_-]{0,63}", version_name):
        raise ValueError("Invalid release version")
    if report.get("apk", {}).get("signature_verified") is not True:
        raise ValueError("Signed APK verification is required")
    if report["apk"].get("version_code") != version_code or report["apk"].get("version_name") != version_name:
        raise ValueError("The artifact does not match the requested release version")
    for name, path in (("apk", apk), ("bundle", bundle)):
        if report.get(name, {}).get("sha256") != digest(path):
            raise ValueError(f"{name} does not match its verified identity")
    if advisory.get("status") != "no-known-advisories" or advisory.get("findings") != []:
        raise ValueError("A complete clean advisory lookup is required")
    checked = datetime.fromisoformat(advisory["checked_at"])
    age = datetime.now(timezone.utc) - checked
    if not timedelta(0) <= age <= timedelta(hours=24):
        raise ValueError("Advisory lookup is stale or from the future")
    with zipfile.ZipFile(apk) as archive:
        inventory = archive.read("assets/runtime-dependencies.json")
    if hashlib.sha256(inventory).hexdigest() != advisory.get("inventory_sha256"):
        raise ValueError("Advisory lookup does not cover the packaged inventory")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--version-code", type=int, required=True)
    parser.add_argument("--version-name", required=True)
    parser.add_argument("--apk", type=Path, default=ROOT / "app/build/outputs/apk/release/app-release.apk")
    parser.add_argument("--bundle", type=Path, default=ROOT / "app/build/outputs/bundle/release/app-release.aab")
    parser.add_argument("--report", type=Path, default=ROOT / "app/build/reports/final-release-verification.json")
    parser.add_argument("--advisory", type=Path, default=ROOT / "app/build/reports/dependency-advisories.json")
    args = parser.parse_args()
    report = json.loads(args.report.read_text())
    advisory = json.loads(args.advisory.read_text())
    verify_inputs(args.apk, args.bundle, report, advisory, version_code=args.version_code, version_name=args.version_name)
    output = args.output.resolve()
    if output.exists() or not output.parent.is_dir():
        raise ValueError("Output must be a new directory under an existing parent")
    members = {
        f"PasskeyCompass-{args.version_name}.apk": args.apk,
        f"PasskeyCompass-{args.version_name}.aab": args.bundle,
        "release-verification.json": args.report,
        "dependency-advisories.json": args.advisory,
        "mapping.txt": ROOT / "app/build/outputs/mapping/release/mapping.txt",
        "SECURITY_EVIDENCE.md": ROOT.parent / "docs/SECURITY_EVIDENCE.md",
        "WORK_PROGRESS.md": ROOT.parent / "docs/WORK_PROGRESS.md",
        "RELEASE_HANDOFF.md": ROOT.parent / "docs/RELEASE_HANDOFF.md",
        "PUBLISHING_PACKAGE.md": ROOT.parent / "docs/PUBLISHING_PACKAGE.md",
        "privacy.txt": ROOT / "app/src/main/assets/privacy.txt",
    }
    for path in members.values():
        if not path.is_file() or path.is_symlink():
            raise ValueError("Required release evidence is missing or a symlink")
    sources = []
    for module in ("app", "core", "data", "domain"):
        sources.extend((ROOT / module / "src").rglob("*"))
        sources.append(ROOT / module / "build.gradle.kts")
    sources.extend((ROOT / "tools").glob("*.py"))
    sources.extend((ROOT / "gradle").rglob("*"))
    sources.extend(ROOT / name for name in ("gradlew", "gradlew.bat", "build.gradle.kts", "settings.gradle.kts", "gradle.properties"))
    source_hashes = {str(p.relative_to(ROOT)): digest(p) for p in sorted(set(sources)) if p.is_file() and not p.is_symlink()}
    manifest = {
        "created_at": datetime.now(timezone.utc).isoformat(),
        "scope": "Owner-signed installation candidate; runtime evidence and open release gates are in the included handoff and work-log snapshot",
        "version": args.version_name,
        "version_code": args.version_code,
        "files": {name: {"sha256": digest(path), "bytes": path.stat().st_size} for name, path in members.items()},
        "source_sha256": source_hashes,
    }
    # Build privately, then publish once; a missing check cannot leave a success-shaped folder.
    temporary = Path(tempfile.mkdtemp(prefix=".release-evidence-", dir=output.parent))
    try:
        for name, path in members.items():
            shutil.copyfile(path, temporary / name)
            if digest(temporary / name) != manifest["files"][name]["sha256"]:
                raise ValueError("Copied evidence changed during export; refusing publication")
        (temporary / "MANIFEST.json").write_text(json.dumps(manifest, indent=2) + "\n")
        temporary.rename(output)
    finally:
        if temporary.exists():
            shutil.rmtree(temporary)
    print(f"Exported verified candidate and {len(source_hashes)} source identities: {output}")


if __name__ == "__main__":
    main()
