#!/bin/sh
# Re-exec under bash when invoked via /bin/sh (Android/Termux has no /usr/bin/env).
if [ -z "${BASH_VERSION:-}" ]; then
    exec bash "$0" "$@"
fi
# Gate: UI screenshot regression via a configured Gradle task (Roborazzi/Paparazzi/Compose screenshot testing).
# Does not access a device. Without a configured plugin/task it reports NOT VERIFIED.
set -u
. "$(dirname "$0")/lib/common.sh"

setup_gradle

TASK="${UI_TASK:-}"
if [ -z "$TASK" ]; then
    TASKS_OUT="$(run_gradle tasks --all 2>&1)"
    TASKS_RC=$?
    if [ "$TASKS_RC" -ne 0 ]; then
        printf '%s\n' "$TASKS_OUT" | tail -25
        finish 1 "could not list Gradle tasks to detect a screenshot-test task"
    fi
    TASK="$(printf '%s\n' "$TASKS_OUT" | awk '
        $1 ~ /(^|:)verifyRoborazzi[A-Za-z0-9]*$/ { print $1; found=1; exit }
        $1 ~ /(^|:)verifyPaparazzi[A-Za-z0-9]*$/ { print $1; found=1; exit }
        $1 ~ /(^|:)validate[A-Za-z0-9]*ScreenshotTest$/ { print $1; found=1; exit }
        $1 ~ /(^|:)verify[A-Za-z0-9]*ScreenshotTest$/ { shot=$1 }
        END { if (!found && shot != "") print shot }
    ')"
    if [ -z "$TASK" ]; then
        finish 2 "no screenshot-regression Gradle task detected; configure one or set UI_TASK"
    fi
    log "Detected screenshot task: $TASK"
fi

if run_gradle "$TASK"; then
    finish 0 "Gradle task '$TASK' succeeded"
else
    finish 1 "Gradle task '$TASK' failed - inspect screenshot diff output above"
fi
