#!/bin/sh
# Re-exec under bash when invoked via /bin/sh (Android/Termux has no /usr/bin/env).
if [ -z "${BASH_VERSION:-}" ]; then
    exec bash "$0" "$@"
fi
# Gate: connected instrumentation tests on an authorized device/emulator as an
# accessibility-related verification signal. Pass --allow-device to opt in.
# A green instrumentation run is NOT proof of rendered accessibility; Antigravity QA
# must still inspect the rendered UI and record PASS/FAIL/NOT INSPECTED.
set -u
. "$(dirname "$0")/lib/common.sh"

require_allow_device "${1:-}"
setup_gradle
require_device

if ! has_android_tests; then
    finish 2 "no androidTest sources found (no connected instrumentation checks to run)"
fi

TASK="${A11Y_TASK:-connectedDebugAndroidTest}"
if run_gradle "$TASK"; then
    finish 0 "Gradle task '$TASK' succeeded on device; rendered accessibility still needs QA evidence"
else
    finish 1 "Gradle task '$TASK' failed - inspect connected test output above"
fi
