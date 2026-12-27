#!/bin/sh
# Re-exec under bash when invoked via /bin/sh (Android/Termux has no /usr/bin/env).
if [ -z "${BASH_VERSION:-}" ]; then
    exec bash "$0" "$@"
fi
# Shared helpers for project gate scripts.
# Exit codes: 0 = PASS (or check executed without failure), 1 = FAIL, 2 = NOT VERIFIED / NOT CONFIGURED.

set -u

ROOT="${PROJECT_ROOT:-$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)}"
GRADLE=()

log() { printf '%s\n' "$*"; }

finish_status() {
    _code="$1"
    _status="$2"
    shift 2
    log "RESULT: ${_status} - $*"
    exit "$_code"
}

finish() {
    _code="$1"
    shift
    case "$_code" in
        0) _status="PASS" ;;
        1) _status="FAIL" ;;
        *) _code=2; _status="NOT VERIFIED" ;;
    esac
    finish_status "$_code" "$_status" "$@"
}

have() { command -v "$1" >/dev/null 2>&1; }

require_python() {
    have python3 || finish 2 "python3 not found on PATH"
}

setup_gradle() {
    if [ -n "${GRADLE_CMD:-}" ]; then
        read -r -a GRADLE <<< "$GRADLE_CMD"
        local first="${GRADLE[0]}"
        if ! command -v "$first" >/dev/null 2>&1 && [ ! -x "$first" ]; then
            finish 2 "GRADLE_CMD executable not found: $first"
        fi
    else
        GRADLE=("$ROOT/gradlew")
        if [ ! -f "$ROOT/gradlew" ]; then
            finish 2 "./gradlew not found at project root - scaffold a real Gradle Android project first"
        fi
        if [ ! -x "$ROOT/gradlew" ]; then
            finish 2 "./gradlew is not executable - run chmod +x gradlew or regenerate the wrapper"
        fi
    fi
    if ! have java; then
        finish 2 "java not found on PATH - a JDK is required to run Gradle"
    fi
    cd "$ROOT" || finish 1 "cannot cd to project root: $ROOT"
}

run_gradle() {
    log "+ ${GRADLE[*]} $*"
    if have timeout; then
        timeout "${VERIFY_TIMEOUT_SECONDS:-1800}" "${GRADLE[@]}" "$@"
    else
        "${GRADLE[@]}" "$@"
    fi
}

has_unit_tests() {
    find "$ROOT" \( -name build -o -name .git -o -name .gradle -o -name .verify-logs \) -prune -o \
        -type f \( -name '*.kt' -o -name '*.java' \) -path '*/src/test/*' -print -quit 2>/dev/null | grep -q .
}

has_android_tests() {
    find "$ROOT" \( -name build -o -name .git -o -name .gradle -o -name .verify-logs \) -prune -o \
        -type f \( -name '*.kt' -o -name '*.java' \) -path '*/src/androidTest/*' -print -quit 2>/dev/null | grep -q .
}

# Create an ignored, per-run directory for raw gate logs and echo its path.
make_run_log_dir() {
    _base="${VERIFY_LOGS:-$ROOT/.verify-logs}"
    case "$_base" in
        /*) ;;
        *) _base="$ROOT/$_base" ;;
    esac
    _run="$_base/run-$(date +%Y%m%d-%H%M%S)-$$"
    mkdir -p "$_run" || return 1
    printf '%s\n' "$_run"
}

first_device() {
    adb devices 2>/dev/null | awk 'NR>1 && $2=="device" {print $1; exit}'
}

require_device() {
    if ! have adb; then
        finish 2 "adb not found on PATH - cannot access a device/emulator"
    fi
    _dev="$(first_device)"
    if [ -z "$_dev" ]; then
        finish 2 "no authorized adb device/emulator in 'device' state (check adb devices -l)"
    fi
    log "Using adb device: $_dev"
}

require_allow_device() {
    if [ "${1:-}" != "--allow-device" ]; then
        finish 2 "device access requires explicit --allow-device flag (user approval) - not attempted"
    fi
}
