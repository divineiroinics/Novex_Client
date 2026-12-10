# NOVEX Config build

NOVEX Config is built from the upstream OneConfig source so existing addon
integrations continue to resolve its compatibility API.

## Build

Requirements: Git, Python 3, a supported JDK, and network access to the
upstream repository and its Gradle dependencies.

From the repository root:

```bash
bash scripts/build-novex-config.sh
```

Optional environment variables:

- `NOVEX_ONECONFIG_REPOSITORY`: upstream Git repository (defaults to the
  Polyfrost OneConfig repository).
- `NOVEX_ONECONFIG_REF`: source ref to build (defaults to `v1`).
- `NOVEX_ONECONFIG_WORK_DIR`: checkout location.
- `NOVEX_CONFIG_OUTPUT_DIR`: output directory (defaults to `dist/novex-config`).

The build overlay changes the Fabric display name, description, author/contact
metadata and icon, and emits `NOVEX-Config-*.jar` filenames. It deliberately
retains the internal `oneconfig` mod id, `oneconfigv1` /
`oneconfigbootstrap` aliases and `org.polyfrost.oneconfig` API packages.
Do not rename those compatibility identifiers: existing addons may link
against them.

Upstream license and copyright files are retained. The script does not remove
or rewrite source-file license notices. The build fails if the produced Fabric
jars do not contain the expected NOVEX name, OneConfig mod id and aliases.

## Build coverage

The successful CI artifact contained these upstream targets:

- Fabric: Minecraft 1.21.1, 1.21.11, 26.1, 26.2, 26.3 and 26.4.
- Ornithe: Minecraft 1.8.9.

These are the targets present in the upstream build at the selected ref, not a
claim of support for every Minecraft version, snapshot or loader.

## Integration status

CI has built the jars and their embedded Fabric metadata has been inspected.
The workflow does not publish them to the remote bundle catalog. NOVEX Client
fetches that catalog from the configured metadata service at
`/oneclient/bundles/metadata.json`. Publishing requires write access to that
service and a matching archive entry for each target. The bundled addon
versions must then be tested in an actual Minecraft launch. A successful
source build alone is not a compatibility test.
