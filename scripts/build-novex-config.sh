#!/usr/bin/env bash
set -euo pipefail

# Build NOVEX Config from upstream OneConfig without breaking addon compatibility.
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
UPSTREAM_URL="${NOVEX_ONECONFIG_REPOSITORY:-https://github.com/Polyfrost/OneConfig.git}"
UPSTREAM_REF="${NOVEX_ONECONFIG_REF:-v1}"
WORK_DIR="${NOVEX_ONECONFIG_WORK_DIR:-$ROOT/.work/oneconfig}"
OUTPUT_DIR="${NOVEX_CONFIG_OUTPUT_DIR:-$ROOT/dist/novex-config}"

command -v git >/dev/null || { echo "git is required" >&2; exit 1; }
command -v python3 >/dev/null || { echo "python3 is required" >&2; exit 1; }
command -v java >/dev/null || { echo "Java is required to build OneConfig" >&2; exit 1; }

mkdir -p "$(dirname "$WORK_DIR")" "$OUTPUT_DIR"
if [[ -d "$WORK_DIR/.git" ]]; then
  git -C "$WORK_DIR" fetch --depth 1 origin "$UPSTREAM_REF"
  git -C "$WORK_DIR" checkout --detach FETCH_HEAD
else
  git clone --depth 1 --branch "$UPSTREAM_REF" "$UPSTREAM_URL" "$WORK_DIR"
fi

META="$WORK_DIR/minecraft/src/main/resources/fabric.mod.json"
ICON="$WORK_DIR/minecraft/src/main/resources/oneconfig-icon.png"
NOVEX_ICON="$ROOT/branding/novex-mark.png"
[[ -f "$META" ]] || { echo "Upstream Fabric metadata not found: $META" >&2; exit 1; }
[[ -f "$NOVEX_ICON" ]] || { echo "NOVEX brand icon not found: $NOVEX_ICON" >&2; exit 1; }

# Change visible branding only. The OneConfig id/API aliases/packages are
# intentionally retained because existing addons depend on those identifiers.
python3 - "$META" <<'PY'
import json, pathlib, sys
path = pathlib.Path(sys.argv[1])
data = json.loads(path.read_text(encoding="utf-8"))
data["name"] = "NOVEX Config"
data["description"] = "NOVEX Config — manage compatible Minecraft mod settings in one place."
data["authors"] = ["X1R6"]
data["contact"] = {
    "sources": "https://github.com/divineiroinics/Novex_Client",
    "issues": "https://github.com/divineiroinics/Novex_Client/issues"
}
path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")
assert data["id"] == "oneconfig", "Compatibility mod id must remain oneconfig"
assert {"oneconfigv1", "oneconfigbootstrap"}.issubset(set(data.get("provides", []))), "OneConfig compatibility aliases must remain"
PY
cp "$NOVEX_ICON" "$ICON"

(
  cd "$WORK_DIR"
  chmod +x ./gradlew
  ./gradlew --no-daemon buildAndCollect
)

shopt -s nullglob
jars=("$WORK_DIR"/build/libs/*.jar)
(("${#jars[@]}" > 0)) || { echo "OneConfig build produced no distributable jars" >&2; exit 1; }
rm -f "$OUTPUT_DIR"/*.jar

# Give the deliverables NOVEX filenames; the internal mod id stays "oneconfig".
for jar in "${jars[@]}"; do
  filename="$(basename "$jar")"
  if [[ "$filename" == OneConfig-* ]]; then
    filename="NOVEX-Config-${filename#OneConfig-}"
  else
    filename="NOVEX-Config-$filename"
  fi
  cp "$jar" "$OUTPUT_DIR/$filename"
done

# Apply the NOVEX/X1R6 overlay to every distributable jar, including bundled UI modules.
python3 "$ROOT/scripts/rebrand-novex-config-jars.py" "$OUTPUT_DIR" "$NOVEX_ICON"

# Fail the build if any Fabric jar lost the expected public branding or API id.
python3 - "$OUTPUT_DIR" <<'PY'
import glob, json, pathlib, sys, zipfile
out = pathlib.Path(sys.argv[1])
jars = sorted(out.glob("*.jar"))
if not jars:
    raise SystemExit("No NOVEX Config jars were staged")
checked = 0
for jar in jars:
    with zipfile.ZipFile(jar) as archive:
        metadata = [name for name in archive.namelist() if name.endswith("fabric.mod.json")]
        if not metadata:
            continue
        data = json.loads(archive.read(metadata[0]))
        if data.get("name") != "NOVEX Config" or data.get("id") != "oneconfig":
            raise SystemExit(f"Branding/API identity validation failed: {jar.name}")
        if not {"oneconfigv1", "oneconfigbootstrap"}.issubset(set(data.get("provides", []))):
            raise SystemExit(f"Compatibility aliases missing: {jar.name}")
        checked += 1
if checked == 0:
    raise SystemExit("No Fabric metadata found in staged jars")
print(f"Validated NOVEX branding and OneConfig compatibility in {checked} jar(s)")
PY

printf 'Built %s NOVEX Config jar(s) into %s\n' "${#jars[@]}" "$OUTPUT_DIR"
