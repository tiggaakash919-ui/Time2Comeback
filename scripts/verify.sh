#!/bin/sh
# Re-exec under bash when invoked via /bin/sh (Android/Termux has no /usr/bin/env).
if [ -z "${BASH_VERSION:-}" ]; then
    exec bash "$0" "$@"
fi
# Project verification: compile, unit tests, lint and format/static-analysis.
# Uses only real commands; missing prerequisites are reported NOT VERIFIED (exit 2).
# Raw logs go to .verify-logs/run-<timestamp>-<pid>/ (git-ignored).
set -u
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
. "$SCRIPT_DIR/lib/common.sh"

RUN_DIR="$(make_run_log_dir)" || finish 1 "cannot create verification log directory"
SUMMARY=""
FAILED=0
UNVERIFIED=0
FORMAT_MISSING=0
MODE="default"

append_summary() {
    SUMMARY="${SUMMARY}$(printf '%-10s %-14s %-16s %s' "$1" "$2" "$3" "$4")"$'\n'
}

# Run a gate/command, tee its output to a log, and extract its RESULT status.
run_capture() {
    _name="$1"
    _label="$2"
    shift 2
    _log="$RUN_DIR/${_name}.log"
    "$@" 2>&1 | tee "$_log"
    _rc=${PIPESTATUS[0]}
    _line="$(grep '^RESULT: ' "$_log" 2>/dev/null | tail -1 || true)"
    _status=""
    if [ -n "$_line" ]; then
        _status="${_line#RESULT: }"
        _status="${_status%% - *}"
    fi
    if [ -z "$_status" ]; then
        case "$_rc" in
            0) _status="PASS" ;;
            1) _status="FAIL" ;;
            *) _status="NOT VERIFIED" ;;
        esac
    fi
    _rel="${_log#"$ROOT"/}"
    append_summary "$_name" "$_label" "$_status" "$_rel"
    LAST_RC="$_rc"
    LAST_STATUS="$_status"
    case "$_rc" in
        0) ;;
        1) FAILED=1 ;;
        *)
            if [ "$_name" = "format" ] && [ "$_status" = "NOT CONFIGURED" ]; then
                if [ "${VERIFY_REQUIRE_FORMAT:-0}" = "1" ]; then
                    FAILED=1
                else
                    FORMAT_MISSING=1
                fi
            else
                UNVERIFIED=1
            fi
            ;;
    esac
}

if [ -n "${GRADLE_TASKS:-}" ]; then
    # Explicit override: run exactly the listed Gradle tasks (format auto-detection is skipped).
    MODE="custom"
    read -r -a CUSTOM_TASKS <<< "$GRADLE_TASKS"
    if [ "${#CUSTOM_TASKS[@]}" -eq 0 ]; then
        finish 1 "GRADLE_TASKS was set but contained no tasks"
    fi
    _i=0
    for _task in "${CUSTOM_TASKS[@]}"; do
        _i=$((_i + 1))
        run_capture "task${_i}" "$_task" bash -c '
            . "$1"; shift
            setup_gradle
            if run_gradle "$@"; then finish 0 "Gradle task(s) $* succeeded"; else finish 1 "Gradle task(s) $* failed"; fi
        ' _ "$SCRIPT_DIR/lib/common.sh" "$_task"
    done
else
    run_capture compile "${COMPILE_TASK:-assembleDebug}" bash "$SCRIPT_DIR/gate_compile.sh"
    run_capture unit "${UNIT_TEST_TASK:-testDebugUnitTest}" bash "$SCRIPT_DIR/gate_unit.sh"
    run_capture lint "${LINT_TASK:-lintDebug}" bash "$SCRIPT_DIR/gate_lint.sh"
    run_capture format "${FORMAT_TASK:-auto}" bash "$SCRIPT_DIR/gate_format.sh"
fi

{
    log ""
    log "Verification summary${MODE:+ ($MODE mode)} - logs: ${RUN_DIR#"$ROOT"/}"
    printf '%-10s %-30s %-16s %s\n' "gate" "task/command" "result" "log"
    printf '%s' "$SUMMARY"
} | tee "$RUN_DIR/summary.txt"

if [ "$FAILED" -ne 0 ]; then
    if [ "${VERIFY_REQUIRE_FORMAT:-0}" = "1" ] && grep -q '^format .*NOT CONFIGURED' "$RUN_DIR/summary.txt" 2>/dev/null; then
        finish 1 "required formatting/static-analysis task is NOT CONFIGURED (VERIFY_REQUIRE_FORMAT=1) - set FORMAT_TASK or configure ktlint/spotless/detekt"
    fi
    finish 1 "one or more verification gates FAILED - see summary/logs above"
fi
if [ "$UNVERIFIED" -ne 0 ]; then
    finish 2 "one or more verification gates are NOT VERIFIED - see summary/logs above"
fi
if [ "$FORMAT_MISSING" -ne 0 ]; then
    finish_status 2 "NOT CONFIGURED" "compile/unit/lint passed; formatting/static-analysis is NOT CONFIGURED (review finding; set FORMAT_TASK or configure ktlint/spotless/detekt)"
fi
finish 0 "all configured verification gates passed"
