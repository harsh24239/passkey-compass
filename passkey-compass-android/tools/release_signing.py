#!/usr/bin/env python3
"""Owner-authorized macOS signing; private key outside source, password in Keychain.

Initialize once, then use build for every release with the same certificate.
Never print credential values or pass them in a child process's command line.
"""
import argparse
import os
from pathlib import Path
import platform
import re
import secrets
import subprocess

ROOT = Path(__file__).resolve().parents[1]
DIRECTORY = Path.home() / "Library/Application Support/Passkey Compass/signing"
STORE = DIRECTORY / "release.p12"
ALIAS = "passkeycompass"
SERVICE = "com.passkeycompass.release-signing"
ACCOUNT = "passkey-compass-release"


def keychain_password():
    result = subprocess.run(
        ["/usr/bin/security", "find-generic-password", "-s", SERVICE, "-a", ACCOUNT, "-w"],
        capture_output=True, text=True, timeout=120,
    )
    if result.returncode or not result.stdout.strip():
        raise RuntimeError("Signing password unavailable; unlock the login Keychain and approve access")
    return result.stdout.rstrip("\n")


def signing_environment(password):
    return {
        **os.environ,
        "PC_RELEASE_STORE_FILE": str(STORE),
        "PC_RELEASE_STORE_PASSWORD": password,
        "PC_RELEASE_KEY_ALIAS": ALIAS,
        "PC_RELEASE_KEY_PASSWORD": password,
    }


def initialize():
    existing = subprocess.run(
        ["/usr/bin/security", "find-generic-password", "-s", SERVICE, "-a", ACCOUNT],
        capture_output=True, timeout=120,
    )
    if STORE.exists() or STORE.is_symlink() or existing.returncode == 0:
        raise RuntimeError("Signing material already exists; refusing replacement. Use inspect or build")
    if existing.returncode != 44:  # errSecItemNotFound
        raise RuntimeError("Cannot establish an empty Keychain slot; unlock Keychain before initialization")
    if DIRECTORY.is_symlink():
        raise RuntimeError("Signing directory must not be a symlink")
    DIRECTORY.mkdir(parents=True, exist_ok=True, mode=0o700)
    DIRECTORY.chmod(0o700)
    password = secrets.token_urlsafe(48)
    # Interactive security input goes over a pipe, never argv or an on-disk password file.
    stored = subprocess.run(
        ["/usr/bin/security", "-i"],
        input=f"add-generic-password -a {ACCOUNT} -s {SERVICE} -w {password}\n",
        capture_output=True, text=True, timeout=120,
    )
    if stored.returncode or keychain_password() != password:
        raise RuntimeError("Keychain storage did not verify; no signing key was generated")
    env = signing_environment(password)
    result = subprocess.run(
        ["keytool", "-genkeypair", "-keystore", str(STORE), "-storetype", "PKCS12",
         "-alias", ALIAS, "-keyalg", "RSA", "-keysize", "4096", "-validity", "10000",
         "-dname", "CN=Passkey Compass", "-storepass:env", "PC_RELEASE_STORE_PASSWORD",
         "-keypass:env", "PC_RELEASE_KEY_PASSWORD", "-noprompt"],
        env=env, capture_output=True, text=True, timeout=120, umask=0o077,
    )
    if result.returncode or not STORE.is_file():
        raise RuntimeError("Key generation failed; the recovery password is retained in Keychain")
    STORE.chmod(0o600)
    print(f"Created protected keystore: {STORE}")
    print(f"Password stored in macOS Keychain service: {SERVICE}")
    inspect()


def inspect():
    if not STORE.is_file() or STORE.is_symlink():
        raise RuntimeError("Signing keystore is unavailable")
    result = subprocess.run(
        ["keytool", "-list", "-v", "-keystore", str(STORE), "-alias", ALIAS,
         "-storepass:env", "PC_RELEASE_STORE_PASSWORD"],
        env=signing_environment(keychain_password()), capture_output=True, text=True, timeout=120,
    )
    fingerprint = re.search(r"SHA256:\s*([A-Fa-f0-9:]{95})", result.stdout)
    if result.returncode or not fingerprint:
        raise RuntimeError("Keystore/certificate verification failed")
    print("Signing certificate SHA-256:", fingerprint.group(1).replace(":", "").lower())
    print("Keystore permissions:", oct(STORE.stat().st_mode & 0o777))


def build(code, name):
    if not STORE.is_file() or STORE.is_symlink():
        raise RuntimeError("Initialize or restore the protected signing keystore first")
    if code <= 0 or not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9.+_-]{0,63}", name):
        raise ValueError("Invalid release version")
    result = subprocess.run(
        [str(ROOT / "gradlew"), ":app:assembleRelease", ":app:bundleRelease",
         f"-PcompassVersionCode={code}", f"-PcompassVersionName={name}",
         "--max-workers=2", "--no-daemon", "--no-configuration-cache", "--console=plain"],
        cwd=ROOT, env=signing_environment(keychain_password()), timeout=900,
    )
    if result.returncode:
        raise RuntimeError("Signed build failed; inspect Gradle diagnostics")


def apks(output, mode):
    if not STORE.is_file() or STORE.is_symlink():
        raise RuntimeError("Signing keystore is unavailable")
    bundle = ROOT / "app/build/outputs/bundle/release/app-release.aab"
    if not bundle.is_file() or output.exists() or not output.parent.is_dir():
        raise RuntimeError("Bundle must exist; output must be new with an existing parent directory")
    password = keychain_password()
    result = subprocess.run(
        ["bundletool", "build-apks", f"--bundle={bundle}", f"--output={output}",
         f"--ks={STORE}", f"--ks-key-alias={ALIAS}", "--ks-pass=file:/dev/stdin", f"--mode={mode}"],
        input=password + "\n", capture_output=True, text=True, timeout=600,
    )
    if result.returncode:
        raise RuntimeError("Signed delivery generation failed: " + (result.stdout + result.stderr).replace(password, "<redacted>"))
    print(f"Generated owner-signed {mode} delivery set: {output}")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("action", choices=("initialize", "inspect", "build", "apks"))
    parser.add_argument("--version-code", type=int, default=4)
    parser.add_argument("--version-name", default="1.0.2")
    parser.add_argument("--output", type=Path)
    parser.add_argument("--mode", choices=("default", "universal"), default="default")
    args = parser.parse_args()
    if platform.system() != "Darwin":
        parser.error("This protected signing helper requires macOS Keychain")
    try:
        if args.action == "initialize":
            initialize()
        elif args.action == "inspect":
            inspect()
        elif args.action == "apks":
            if args.output is None:
                parser.error("apks requires --output")
            apks(args.output.resolve(), args.mode)
        else:
            build(args.version_code, args.version_name)
    except (RuntimeError, ValueError) as error:
        parser.exit(1, f"Signing stopped: {error}\n")
    except (OSError, subprocess.SubprocessError):
        # Subprocess exceptions can include argv/env details. Never render them here.
        parser.exit(1, "Signing command interrupted or unavailable; existing material is retained\n")


if __name__ == "__main__":
    main()
