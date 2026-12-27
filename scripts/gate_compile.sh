#!/bin/sh
# Re-exec under bash when invoked via /bin/sh (Android/Termux has no /usr/bin/env).
if [ -z "${BASH_VERSION:-}" ]; then
    exec bash "$0" "$@"
fi
# Gate: compile the debug app variant with the project's Gradle wrapper.
set -u
. "$(dirname "$0")/lib/common.sh"

setup_gradle
if run_gradle "${COMPILE_TASK:-assembleDebug}"; then
    finish 0 "Gradle task '${COMPILE_TASK:-assembleDebug}' succeeded"
else
    finish 1 "Gradle task '${COMPILE_TASK:-assembleDebug}' failed - inspect the Gradle output above"
fi
