#!/bin/sh
# Re-exec under bash when invoked via /bin/sh (Android/Termux has no /usr/bin/env).
if [ -z "${BASH_VERSION:-}" ]; then
    exec bash "$0" "$@"
fi
# Gate: run JVM unit tests. Reports NOT VERIFIED when no unit test sources exist.
set -u
. "$(dirname "$0")/lib/common.sh"

setup_gradle
if ! has_unit_tests; then
    finish 2 "no unit test sources found under */src/test (Gradle task would be NO-SOURCE, not proof)"
fi

TASK="${UNIT_TEST_TASK:-testDebugUnitTest}"
if run_gradle "$TASK"; then
    finish 0 "Gradle task '$TASK' succeeded"
else
    finish 1 "Gradle task '$TASK' failed - inspect the test report above"
fi
