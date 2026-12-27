#!/bin/sh
# Re-exec under bash when invoked via /bin/sh (Android/Termux has no /usr/bin/env).
if [ -z "${BASH_VERSION:-}" ]; then
    exec bash "$0" "$@"
fi
# Gate: dependency policy + Gradle dependency verification metadata/resolution.
# - gradle/libs.versions.toml must exist and contain no dynamic versions (+, SNAPSHOT, latest.*, ranges).
# - gradle/verification-metadata.xml must exist, be non-empty and look like Gradle verification metadata.
# - ./gradlew dependencies (or DEPS_TASK) must pass under Gradle dependency verification.
# Exit: 0 = pass, 1 = fail, 2 = NOT VERIFIED (no Gradle project/catalog/metadata/tooling yet).
set -u
. "$(dirname "$0")/lib/common.sh"

CATALOG="$ROOT/gradle/libs.versions.toml"
if [ ! -f "$CATALOG" ]; then
    finish 2 "gradle/libs.versions.toml not found - no Gradle version catalog to verify yet"
fi
require_python

PY_OUT="$(python3 - "$CATALOG" <<'PY'
import re, sys
path = sys.argv[1]
dynamic = []
for i, raw in enumerate(open(path, encoding="utf-8", errors="replace"), 1):
    stripped = raw.strip()
    if not stripped or stripped.startswith("#") or stripped.startswith("["):
        continue
    if "=" not in stripped:
        continue
    rhs = stripped.split("=", 1)[1]
    # Inspect every quoted string assigned in this entry (plain or rich versions).
    vals = re.findall(r'"([^"]*)"', rhs) + re.findall(r"'([^']*)'", rhs)
    for val in vals:
        is_dynamic = (
            "+" in val
            or "SNAPSHOT" in val.upper()
            or re.search(r"latest\.(release|integration|milestone)", val, re.I) is not None
            or (len(val) >= 3 and val[0] in "[(]" and val[-1] in "] )[" and "," in val)
        )
        if is_dynamic:
            dynamic.append(f"{i}:{stripped}")
            break
if dynamic:
    print("DYNAMIC")
    for d in dynamic:
        print("  " + d)
else:
    print("PINNED")
PY
)"
PY_RC=$?
if [ "$PY_RC" -ne 0 ]; then
    finish 1 "failed to parse $CATALOG"
fi
if [ "${PY_OUT%%$'\n'*}" = "DYNAMIC" ]; then
    log "$PY_OUT"
    finish 1 "dynamic dependency versions found in libs.versions.toml (pin exact versions)"
fi

METADATA="$ROOT/gradle/verification-metadata.xml"
if [ ! -s "$METADATA" ]; then
    finish 2 "gradle/verification-metadata.xml missing or empty - generate and review Gradle dependency verification metadata"
fi
if ! grep -q '<verification-metadata' "$METADATA" 2>/dev/null; then
    finish 1 "gradle/verification-metadata.xml does not contain <verification-metadata> - regenerate real metadata"
fi

setup_gradle
TASK="${DEPS_TASK:-dependencies}"
if run_gradle "$TASK"; then
    finish 0 "versions pinned, verification metadata present, and Gradle task '$TASK' succeeded"
else
    finish 1 "Gradle task '$TASK' failed under dependency verification"
fi
