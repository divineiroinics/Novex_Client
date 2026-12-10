#!/usr/bin/env bash
set -euo pipefail

# Build NOVEX Config from the upstream OneConfig source while preserving its
# mod id, Java packages, API symbols, mixin/access-widener names and license files.
# Those compatibility identifiers are required by existing OneConfig addons.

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

# Rebrand only public metadata. Keep id=oneconfig and the provided API aliases
# intact so existing Polyfrost mods continue resolving their expected API.
python3 - "$META" <<'PY'
import json, pathlib, sys
path = pathlib.Path(sys.argv[1])
data = json.loads(path.read_text(encoding="utf-8"))
data["name"] = "NOVEX Config"
data["description"] = "NOVEX Config — manage compatible Minecraft mod settings in one place."
data["authors"] = ["XIRX"]
data["contact"] = {
    "sources": "https://github.com/divineiroinics/Novex_Client",
    "issues": "https://github.com/divineiroinics/Novex_Client/issues"
}
path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")
assert data["id"] == "oneconfig", "Compatibility mod id must remain oneconfig"
assert "oneconfigv1" in data.get("provides", []), "OneConfig API alias must remain"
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
cp "${jars[@]}" "$OUTPUT_DIR"/
printf 'Built %s NOVEX Config jar(s) into %s\n' "${#jars[@]}" "$OUTPUT_DIR"
