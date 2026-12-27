#!/bin/sh
# Re-exec under bash when invoked via /bin/sh (Android/Termux has no /usr/bin/env).
if [ -z "${BASH_VERSION:-}" ]; then
    exec bash "$0" "$@"
fi
# Gate: run Android lint for the debug variant.
set -u
. "$(dirname "$0")/lib/common.sh"

setup_gradle
TASK="${LINT_TASK:-lintDebug}"
if run_gradle "$TASK"; then
    finish 0 "Gradle task '$TASK' succeeded"
else
    finish 1 "Gradle task '$TASK' failed - inspect the lint output above"
fi
