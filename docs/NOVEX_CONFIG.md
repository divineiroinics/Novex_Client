# NOVEX Config build

NOVEX Config is built from the upstream OneConfig source so its existing API,
mod id, package names, mixin identifiers and compatibility aliases remain
available to mods that already integrate with OneConfig.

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
metadata and icon. It deliberately retains the `oneconfig` mod id and
`oneconfigv1` / `oneconfigbootstrap` compatibility aliases. Do not rename
those identifiers or relocate the `org.polyfrost.oneconfig` API packages:
existing addons may link against them.

Upstream license and copyright files are retained. The script does not remove
or rewrite source-file license notices.

## Integration status

This script produces the NOVEX-branded Config mod jars from source. It does not
publish them to the remote bundle catalog. To distribute them through NOVEX
Client, publish the matching jars in the NOVEX bundle service for each
Minecraft version/loader and validate the actual bundled addon versions in a
Minecraft launch. A successful source build alone is not a compatibility test.
