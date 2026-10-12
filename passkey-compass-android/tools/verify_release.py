#!/usr/bin/env python3
"""Inspect built artifacts; this is build evidence, not release/security approval."""

import argparse
import hashlib
import json
import re
import struct
import subprocess
import sys
import zipfile
from pathlib import Path


class CheckFailure(Exception):
    pass


def require(condition, message):
    if not condition:
        raise CheckFailure(message)


def run(tool, *args):
    result = subprocess.run([str(tool), *map(str, args)], capture_output=True, text=True, timeout=60)
    require(result.returncode == 0, f"{tool.name} failed during artifact inspection")
    return result.stdout


def xml_tree(text):
    """Parse aapt2's decoded tree, retaining element structure and attributes."""
    root = None
    stack = []
    for line in text.splitlines():
        element = re.match(r"^(\s*)E: (\S+)", line)
        if element:
            indent = len(element[1])
            node = {"tag": element[2], "attrs": {}, "children": []}
            while stack and stack[-1][0] >= indent:
                stack.pop()
            if stack:
                stack[-1][1]["children"].append(node)
            else:
                require(root is None, "Decoded XML contains more than one root")
                root = node
            stack.append((indent, node))
        attribute = re.match(r"\s*A: ([^=]+)=(.*)", line)
        if attribute and stack:
            name = attribute[1].split("(", 1)[0].rsplit(":", 1)[-1]
            value = attribute[2].strip()
            quoted = re.match(r'"([^"]*)"', value)
            stack[-1][1]["attrs"][name] = quoted[1] if quoted else value
    require(root is not None, "aapt2 returned no XML root")
    return root


def native_alignment(archive):
    rows = []
    for name in sorted(archive.namelist()):
        if not name.endswith(".so") or "/lib/" not in "/" + name:
            continue
        data = archive.read(name)
        require(data[:4] == b"\x7fELF" and data[4] in (1, 2), f"Invalid ELF: {name}")
        require(data[5] in (1, 2), f"Invalid ELF byte order: {name}")
        endian = "<" if data[5] == 1 else ">"
        bits = 64 if data[4] == 2 else 32
        if bits == 64:
            offset = struct.unpack_from(endian + "Q", data, 32)[0]
            size, count = struct.unpack_from(endian + "HH", data, 54)
            header = endian + "IIQQQQQQ"
        else:
            offset = struct.unpack_from(endian + "I", data, 28)[0]
            size, count = struct.unpack_from(endian + "HH", data, 42)
            header = endian + "IIIIIIII"
        require(size >= struct.calcsize(header), f"Invalid ELF program header size: {name}")
        alignments = []
        for index in range(count):
            fields = struct.unpack_from(header, data, offset + size * index)
            if fields[0] != 1:  # PT_LOAD
                continue
            file_offset, address, alignment = (fields[2], fields[3], fields[7]) if bits == 64 else (fields[1], fields[2], fields[7])
            alignments.append(alignment)
            if bits == 64:
                require(alignment >= 16384 and alignment & (alignment - 1) == 0, f"64-bit ELF lacks 16KB alignment: {name}")
                require(file_offset % 16384 == address % 16384, f"64-bit ELF load offsets disagree: {name}")
        require(alignments, f"ELF contains no loadable segments: {name}")
        rows.append({"file": name, "bits": bits, "minimum_load_alignment": min(alignments)})
    return rows


def notices(archive, prefix, source_assets):
    files = ("privacy.txt", "geist-ofl.txt", "apache-2.0.txt", "protobuf-license.txt", "runtime-notices.txt", "runtime-dependencies.json")
    for name in files:
        require(prefix + name in archive.namelist(), f"Missing packaged asset: {name}")
        require(archive.read(prefix + name).strip(), f"Empty packaged asset: {name}")
        if name not in ("runtime-notices.txt", "runtime-dependencies.json"):
            require(archive.read(prefix + name) == (source_assets / name).read_bytes(), f"Packaged notice differs from source: {name}")
    inventory = json.loads(archive.read(prefix + "runtime-dependencies.json"))
    require(inventory["scope"] == "releaseRuntimeClasspath", "Incorrect inventory scope")
    components = inventory["components"]
    require(components, "Runtime dependency inventory is empty")
    require(all(row["licenses"] for row in components), "Missing license metadata: manual review needed")
    require(not any(row["group"].startswith("androidx.test") or "ui-test" in row["name"] or "ui-tooling-android" == row["name"] or row["name"].startswith("kotlinx-coroutines-test") for row in components), "Test/debug dependency in release inventory")
    protobuf = next(row for row in components if row["group"] == "com.google.protobuf" and row["name"] == "protobuf-java")
    require(protobuf["version"] == "4.33.6", "Protocol Buffers version changed: update its bundled license provenance")
    return len(components)


def verify_apk(apk, tools, source_assets):
    manifest = xml_tree(run(tools / "aapt2", "dump", "xmltree", "--file", "AndroidManifest.xml", apk))
    require(manifest["attrs"].get("package") == "com.passkeycompass", "Incorrect release application ID")
    require(manifest["tag"] == "manifest", "Invalid manifest root")
    application = next(node for node in manifest["children"] if node["tag"] == "application")
    attrs = application["attrs"]
    require(attrs.get("debuggable", "false") == "false", "Release is debuggable")
    require(attrs.get("testOnly", "false") == "false", "Release is test-only")
    require(attrs.get("allowBackup") == "false", "Android backup is enabled")
    require(attrs.get("usesCleartextTraffic") == "false", "Cleartext policy is not explicit")
    permissions = [node["attrs"]["name"] for node in manifest["children"] if node["tag"].startswith("uses-permission")]
    expected = {"android.permission.USE_BIOMETRIC", "android.permission.USE_FINGERPRINT", "com.passkeycompass.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"}
    require(set(permissions) <= expected, "Unexpected release permission; review the manifest change")
    components = [node for node in application["children"] if node["tag"] in ("activity", "activity-alias", "service", "receiver", "provider")]
    exported = []
    for node in components:
        name = node["attrs"].get("name", "")
        require(".test." not in name and ".debug" not in name, "Test/debug component in release manifest")
        if node["attrs"].get("exported") != "true":
            require(node["attrs"].get("exported") == "false", f"Component export is not explicit: {name}")
            continue
        exported.append(name)
        require(name == "com.passkeycompass.MainActivity" or (name == "androidx.profileinstaller.ProfileInstallReceiver" and node["attrs"].get("permission") == "android.permission.DUMP"), f"Unexpected exported component: {name}")
    launcher = next(node for node in components if node["attrs"].get("name") == "com.passkeycompass.MainActivity")
    require("screenOrientation" not in launcher["attrs"], "Orientation is still forced")
    require(launcher["attrs"].get("windowSoftInputMode") == "0x00000010", "IME adjustResize missing")
    resources = run(tools / "aapt2", "dump", "resources", apk)
    domains = {"file", "database", "sharedpref", "external", "root"}
    for attribute, root_tag, sections in (("dataExtractionRules", "data-extraction-rules", ("cloud-backup", "device-transfer")), ("fullBackupContent", "full-backup-content", (None,))):
        ref = attrs.get(attribute, "").removeprefix("@")
        require(re.fullmatch("0x[0-9a-f]+", ref), f"Missing packaged {attribute}")
        entry = re.search(r"resource " + re.escape(ref) + r" xml/\S+\n\s+\(\) \(file\) (\S+)", resources)
        require(entry is not None, f"Cannot locate packaged {attribute}")
        rules = xml_tree(run(tools / "aapt2", "dump", "xmltree", "--file", entry[1], apk))
        require(rules["tag"] == root_tag, "Incorrect packaged backup-rule root")
        for section in sections:
            candidates = [rules] if section is None else [node for node in rules["children"] if node["tag"] == section]
            require(len(candidates) == 1, "Missing or duplicate backup-rule section")
            exclusions = {(node["attrs"].get("domain"), node["attrs"].get("path")) for node in candidates[0]["children"] if node["tag"] == "exclude"}
            require(exclusions >= {(domain, ".") for domain in domains}, "Incomplete packaged backup exclusions")
            require(all(node["tag"] == "exclude" for node in candidates[0]["children"]), "Unexpected backup include/rule")
    run(tools / "zipalign", "-c", "-P", "16", "4", apk)
    signature = subprocess.run([str(tools / "apksigner"), "verify", str(apk)], capture_output=True, text=True, timeout=60)
    with zipfile.ZipFile(apk) as archive:
        count = notices(archive, "assets/", source_assets)
        libraries = native_alignment(archive)
    version_code = int(manifest["attrs"].get("versionCode", "0"), 0)
    version_name = manifest["attrs"].get("versionName")
    require(version_code > 0 and bool(version_name), "Release version metadata is missing")
    return {"version_code": version_code, "version_name": version_name, "permissions": permissions, "exported_components": exported, "runtime_components": count, "signature_verified": signature.returncode == 0, "native_libraries": libraries, "zip_alignment": "16KB native / 4-byte other uncompressed entries"}


def artifact_id(path):
    with path.open("rb") as stream:
        digest = hashlib.file_digest(stream, "sha256").hexdigest()
    return {"file": path.name, "bytes": path.stat().st_size, "sha256": digest}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--build-tools", type=Path, required=True)
    parser.add_argument("--apk", type=Path, default=Path("app/build/outputs/apk/release/app-release-unsigned.apk"))
    parser.add_argument("--bundle", type=Path)
    parser.add_argument("--report", type=Path, default=Path("app/build/reports/release-verification.json"))
    parser.add_argument("--require-signed", action="store_true", help="Require APK signature verification for publisher-built artifacts")
    args = parser.parse_args()
    source_assets = Path(__file__).resolve().parents[1] / "app/src/main/assets"
    require(args.report.parent.is_dir(), "Report parent does not exist; build the app first")
    # Do not leave stale successful evidence behind if verification subsequently fails.
    args.report.unlink(missing_ok=True)
    apk_result = verify_apk(args.apk, args.build_tools, source_assets)
    require(not args.require_signed or apk_result["signature_verified"], "Signed APK required; build with publisher signing environment")
    result = {"scope": "Local build/artifact checks; no runtime authentication, vulnerability scan or independent audit", "apk": artifact_id(args.apk) | apk_result}
    if args.bundle:
        with zipfile.ZipFile(args.bundle) as archive:
            require("BundleConfig.pb" in archive.namelist() and "base/manifest/AndroidManifest.xml" in archive.namelist(), "Invalid app-bundle structure")
            bundle_count = notices(archive, "base/assets/", source_assets)
            libraries = native_alignment(archive)
        result["bundle"] = artifact_id(args.bundle) | {"runtime_components": bundle_count, "native_libraries": libraries, "scope": "Bundle structure/assets/ELF only; validate delivery APKs with bundletool separately"}
    args.report.write_text(json.dumps(result, indent=2) + "\n", encoding="utf-8")
    print(f"PASS: release artifact checks; {apk_result['runtime_components']} runtime components; APK signature verified: {apk_result['signature_verified']}")
    print(f"Evidence: {args.report}")


if __name__ == "__main__":
    try:
        main()
    except (CheckFailure, OSError, ValueError, KeyError, StopIteration, struct.error, zipfile.BadZipFile, subprocess.TimeoutExpired) as error:
        print(f"FAIL: {error}", file=sys.stderr)
        sys.exit(1)
