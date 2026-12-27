#!/bin/sh
# Re-exec under bash when invoked via /bin/sh (Android/Termux has no /usr/bin/env).
if [ -z "${BASH_VERSION:-}" ]; then
    exec bash "$0" "$@"
fi
# Gate: formatting/static analysis through a configured Gradle task
# (FORMAT_TASK, or a detected ktlintCheck / spotlessCheck / detekt task).
# Exit: 0 = task passed, 1 = task failed, 2 = NOT VERIFIED (no tooling) or NOT CONFIGURED (no task).
set -u
. "$(dirname "$0")/lib/common.sh"

setup_gradle

TASK="${FORMAT_TASK:-}"
if [ -z "$TASK" ]; then
    TASKS_OUT="$(run_gradle tasks --all 2>&1)"
    TASKS_RC=$?
    if [ "$TASKS_RC" -ne 0 ]; then
        printf '%s\n' "$TASKS_OUT" | tail -30
        finish 1 "could not list Gradle tasks to detect a format/static task (tasks --all failed)"
    fi
    TASK="$(printf '%s\n' "$TASKS_OUT" | awk '
        $1 ~ /(^|:)ktlintCheck$/ { print $1; found=1; exit }
        $1 ~ /(^|:)spotlessCheck$/ { if (spotless == "") spotless=$1 }
        $1 ~ /(^|:)detekt$/ { if (detekt == "") detekt=$1 }
        END {
            if (!found) {
                if (spotless != "") print spotless
                else if (detekt != "") print detekt
            }
        }
    ')"
    if [ -z "$TASK" ]; then
        finish_status 2 "NOT CONFIGURED" "no ktlintCheck/spotlessCheck/detekt Gradle task detected; configure formatting/static analysis or set FORMAT_TASK"
    fi
    log "Detected format/static task: $TASK"
fi

if run_gradle "$TASK"; then
    finish 0 "Gradle task '$TASK' succeeded"
else
    finish 1 "Gradle task '$TASK' failed - inspect the output above"
fi
