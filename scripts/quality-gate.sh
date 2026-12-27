#!/bin/sh
# Re-exec under bash when invoked via /bin/sh (Android/Termux has no /usr/bin/env).
if [ -z "${BASH_VERSION:-}" ]; then
    exec bash "$0" "$@"
fi
# Static quality & security gate: secret scan + dependency verification + project verification.
# Always runs the static checks even when the Android toolchain is absent; prints an honest summary.
# Never treats a missing tool or NOT VERIFIED result as PASS.
set -u
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
. "$SCRIPT_DIR/lib/common.sh"

RUN_DIR="$(make_run_log_dir)" || finish 1 "cannot create quality-gate log directory"
SUMMARY=""
FAILED=0
UNVERIFIED=0
MODE="default"

append_summary() {
    SUMMARY="${SUMMARY}$(printf '%-10s %-16s %s' "$1" "$2" "$3")"$'\n'
}

run_step() {
    _name="$1"
    _label="$2"
    shift 2
    _log="$RUN_DIR/${_name}.log"
    "$@" >"$_log" 2>&1
    _rc=$?
    cat "$_log"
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
    append_summary "$_name" "$_status" "${_log#"$ROOT"/}"
    case "$_rc" in
        0) ;;
        1) FAILED=1 ;;
        *) UNVERIFIED=1 ;;
    esac
}

run_step secrets "static" bash "$SCRIPT_DIR/secret-scan.sh"
run_step deps "static" bash "$SCRIPT_DIR/check-dependencies.sh"
run_step verify "gradle" env VERIFY_LOGS="$RUN_DIR/verify" bash "$SCRIPT_DIR/verify.sh"

{
    log ""
    log "Quality gate summary - logs: ${RUN_DIR#"$ROOT"/}"
    printf '%-10s %-16s %s\n' "gate" "result" "log"
    printf '%s' "$SUMMARY"
    log "Note: NOT VERIFIED / NOT CONFIGURED results are never passes; see each log for the exact command and reason."
} | tee "$RUN_DIR/summary.txt"

if [ "$FAILED" -ne 0 ]; then
    finish 1 "quality gate FAILED - fix the failing checks above"
fi
if [ "$UNVERIFIED" -ne 0 ]; then
    finish 2 "quality gate partially NOT VERIFIED - static checks are recorded, Android tooling/gates still need real verification"
fi
finish 0 "all executed quality gates passed"
