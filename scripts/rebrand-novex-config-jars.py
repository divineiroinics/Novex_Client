#!/usr/bin/env python3
"""Apply NOVEX display branding to OneConfig distributable jars without changing compatibility IDs."""
from __future__ import annotations
import io, json, struct, sys, zipfile
from pathlib import Path

REPLACEMENTS = {
    "Polyfrost/OneConfig (polyfrost.org)": "NOVEX Config (X1R6)",
    "The Polyfrost team": "The X1R6 team",
    "Polyfrosted Dark": "NOVEX Frosted Dark",
    "Polyfrosted Light": "NOVEX Frosted Light",
    "Polyfrosted": "NOVEX Frosted",
    "Renamed to Polyfrosted": "Renamed to NOVEX Frosted",
    "Lead cosmetics designer, OneClient": "Lead cosmetics designer, NOVEX Client",
    "Contributions to OneConfig and Polyfrost mods": "Contributions to NOVEX Config and X1R6 mods",
    "assets/oneconfig/brand/by-polyfrost.svg": "assets/oneconfig/brand/by-x1r6.svg",
    "Polyfrost": "X1R6",
    "PolyPlus": "X1R6",
    "OneClient": "NOVEX Client",
    "One Client": "NOVEX Client",
}
def patch_class(data: bytes) -> bytes:
    if not data.startswith(b"\xca\xfe\xba\xbe"):
        return data
    count = struct.unpack(">H", data[8:10])[0]
    pos, index, out, changed = 10, 1, bytearray(data[:10]), False
    while index < count:
        start, tag = pos, data[pos]
        pos += 1
        if tag == 1:
            size = struct.unpack(">H", data[pos:pos+2])[0]
            pos += 2
            raw = data[pos:pos+size]
            pos += size
            try: value = raw.decode("utf-8")
            except UnicodeDecodeError: value = None
            # Rewrite visible text even when it is part of a longer label.
            # Preserve JVM package/API identifiers and upstream source URLs.
            if value is not None and "org/polyfrost/" not in value and "org.polyfrost" not in value and "://" not in value:
                replacement = value
                for old_text, new_text in (
                    ("OneClient", "NOVEX Client"),
                    ("One Client", "NOVEX Client"),
                    ("Polyfrosted Dark", "NOVEX Frosted Dark"),
                    ("Polyfrosted Light", "NOVEX Frosted Light"),
                    ("Polyfrosted", "NOVEX Frosted"),
                    ("Polyfrost", "X1R6"),
                    ("PolyPlus", "X1R6"),
                    ("XIRX", "X1R6"),
                ):
                    replacement = replacement.replace(old_text, new_text)
                encoded = replacement.encode("utf-8")
                if len(encoded) > 65535:
                    raise ValueError("Rebranded JVM string exceeds class-file limit")
                out += b"\x01" + struct.pack(">H", len(encoded)) + encoded
                changed = changed or replacement != value
            else:
                out += data[start:pos]
        elif tag in (3, 4): pos += 4; out += data[start:pos]
        elif tag in (5, 6): pos += 8; out += data[start:pos]; index += 1
        elif tag in (7, 8, 16, 19, 20): pos += 2; out += data[start:pos]
        elif tag in (9, 10, 11, 12, 17, 18): pos += 4; out += data[start:pos]
        elif tag == 15: pos += 3; out += data[start:pos]
        else: raise ValueError(f"Unknown JVM constant-pool tag: {tag}")
        index += 1
    out += data[pos:]
    return bytes(out) if changed else data

def rebrand_values(value):
    if isinstance(value, dict):
        return {k: rebrand_values(v) for k, v in value.items()}
    if isinstance(value, list):
        return [rebrand_values(v) for v in value]
    if isinstance(value, str):
        return (value.replace("OneClient", "NOVEX Client")
                     .replace("One Client", "NOVEX Client")
                     .replace("OneConfig", "NOVEX Config")
                     .replace("Polyfrosted", "NOVEX Frosted")
                     .replace("Polyfrost", "X1R6")
                     .replace("PolyPlus", "X1R6"))
    return value

def patch_archive(source: bytes, logo: bytes, root: bool = False) -> bytes:
    source_zip = zipfile.ZipFile(io.BytesIO(source))
    target = io.BytesIO()
    needs_brand_asset = False
    with zipfile.ZipFile(target, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as out:
        for info in source_zip.infolist():
            name = info.filename
            upper = name.upper()
            if upper.startswith("META-INF/") and upper.endswith((".SF", ".RSA", ".DSA", ".EC")):
                continue
            data = source_zip.read(name)
            if name.endswith(".jar"):
                data = patch_archive(data, logo, False)
            elif name.endswith(".class"):
                data = patch_class(data)
                if b"assets/oneconfig/brand/by-x1r6.svg" in data:
                    needs_brand_asset = True
            elif name.endswith("fabric.mod.json"):
                try:
                    meta = json.loads(data.decode("utf-8"))
                    if root:
                        meta["name"] = "NOVEX Config"
                        meta["description"] = "NOVEX Config — manage compatible Minecraft mod settings in one place."
                        meta["authors"] = ["X1R6"]
                        meta["contact"] = {
                            "homepage": "https://github.com/divineiroinics/Novex_Client",
                            "sources": "https://github.com/divineiroinics/Novex_Client",
                            "issues": "https://github.com/divineiroinics/Novex_Client/issues",
                        }
                    elif "authors" in meta:
                        meta["authors"] = ["X1R6"]
                    data = (json.dumps(meta, ensure_ascii=False, separators=(",", ":")) + "\n").encode()
                except (UnicodeDecodeError, json.JSONDecodeError):
                    pass
            elif name == "assets/oneconfig/lang/en_us.json":
                lang = rebrand_values(json.loads(data.decode("utf-8")))
                data = (json.dumps(lang, ensure_ascii=False, indent=2) + "\n").encode()
            elif name == "oneconfig-icon.png" and root:
                data = logo
            elif name == "META-INF/MANIFEST.MF":
                text = data.decode("utf-8", errors="replace")
                data = text.replace("Polyfrost", "X1R6").replace("PolyPlus", "X1R6").encode()
            out.writestr(info, data)
        if root or needs_brand_asset:
            import base64
            svg = (f'<svg xmlns="http://www.w3.org/2000/svg" width="256" height="256" viewBox="0 0 256 256">'
                   f'<image width="256" height="256" href="data:image/png;base64,{base64.b64encode(logo).decode()}"/></svg>').encode()
            out.writestr("assets/oneconfig/brand/by-x1r6.svg", svg)
    source_zip.close()
    return target.getvalue()

def main():
    if len(sys.argv) != 3:
        raise SystemExit("usage: rebrand-novex-config-jars.py OUTPUT_DIR NOVEX_ICON")
    output, icon = Path(sys.argv[1]), Path(sys.argv[2])
    logo = icon.read_bytes()
    if len(logo) < 100 or not logo.startswith(b"\x89PNG\r\n\x1a\n"):
        raise SystemExit("Canonical NOVEX icon is missing or invalid")
    jars = sorted(output.glob("*.jar"))
    if not jars: raise SystemExit("No NOVEX Config jars to rebrand")
    for jar in jars:
        patched = patch_archive(jar.read_bytes(), logo, True)
        jar.write_bytes(patched)
        with zipfile.ZipFile(jar) as check:
            bad = check.testzip()
            if bad: raise SystemExit(f"Invalid jar {jar.name}: {bad}")
            meta = json.loads(check.read("fabric.mod.json"))
            if meta.get("name") != "NOVEX Config" or meta.get("id") != "oneconfig":
                raise SystemExit(f"Branding/API identity check failed: {jar.name}")
            if not {"oneconfigv1", "oneconfigbootstrap"}.issubset(set(meta.get("provides", []))):
                raise SystemExit(f"OneConfig compatibility aliases missing: {jar.name}")
            if check.read("oneconfig-icon.png") != logo:
                raise SystemExit(f"NOVEX icon missing from {jar.name}")
        print(f"Rebranded and validated {jar.name}")
if __name__ == "__main__":
    main()
