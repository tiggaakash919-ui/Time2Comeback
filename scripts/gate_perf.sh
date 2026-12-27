#!/bin/sh
# Re-exec under bash when invoked via /bin/sh (Android/Termux has no /usr/bin/env).
if [ -z "${BASH_VERSION:-}" ]; then
    exec bash "$0" "$@"
fi
# Gate: performance verification through a detected Macrobenchmark connected task.
# Requires --allow-device, JDK, an authorized device/emulator and a benchmark module.
set -u
. "$(dirname "$0")/lib/common.sh"

require_allow_device "${1:-}"
setup_gradle
require_device

if [ -n "${PERF_TASK:-}" ]; then
    TASK="$PERF_TASK"
else
    TASKS_OUT="$(run_gradle tasks --all 2>&1)"
    TASKS_RC=$?
    if [ "$TASKS_RC" -ne 0 ]; then
        printf '%s\n' "$TASKS_OUT" | tail -25
        finish 1 "could not list Gradle tasks to detect a Macrobenchmark connected task"
    fi
    TASK="$(printf '%s\n' "$TASKS_OUT" | awk '
        $1 ~ /(^|:)connectedBenchmarkAndroidTest$/ { print $1; found=1; exit }
        $1 ~ /(^|:)connectedCheck$/ && $1 ~ /benchmark/ { bench=$1 }
        END { if (!found && bench != "") print bench }
    ')"
    if [ -z "$TASK" ]; then
        finish 2 "no Macrobenchmark connected task detected; add a benchmark module or set PERF_TASK"
    fi
    log "Detected benchmark task: $TASK"
fi

if run_gradle "$TASK"; then
    finish 0 "Gradle task '$TASK' succeeded on device - record measurements with device/build context"
else
    finish 1 "Gradle task '$TASK' failed - inspect benchmark output above"
fi
