#!/bin/sh
# Re-exec under bash when invoked via /bin/sh (Android/Termux has no /usr/bin/env).
if [ -z "${BASH_VERSION:-}" ]; then
    exec bash "$0" "$@"
fi
# Gate: E2E on an authorized device/emulator. Runs configured mechanisms:
#   - Maestro flows under .maestro/flows (or MAESTRO_FLOW) when Maestro is installed;
#   - connected instrumentation tests (./gradlew connectedDebugAndroidTest) when
#     androidTest sources exist and the Gradle wrapper/JDK are available.
# Requires explicit --allow-device. Never starts emulators, installs packages or connects devices.
# Optional --a11y / --perf (or A11Y_GATE=1 / PERF_GATE=1) also runs those device gates.
set -u
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
. "$SCRIPT_DIR/lib/common.sh"

ALLOW=0
RUN_A11Y="${A11Y_GATE:-0}"
RUN_PERF="${PERF_GATE:-0}"
for arg in "$@"; do
    case "$arg" in
        --allow-device) ALLOW=1 ;;
        --a11y) RUN_A11Y=1 ;;
        --perf) RUN_PERF=1 ;;
        *) finish 1 "unknown option: $arg (usage: scripts/device-gate.sh --allow-device [--a11y] [--perf])" ;;
    esac
done
if [ "$ALLOW" -ne 1 ]; then
    finish 2 "device access requires explicit --allow-device flag (user approval) - not attempted"
fi

if ! have adb; then
    finish 2 "adb not found on PATH - cannot access a device/emulator"
fi
if ! adb devices 2>/dev/null | awk 'NR>1 && $2=="device" {found=1} END {exit !found}'; then
    finish 2 "no authorized adb device/emulator in 'device' state (check adb devices -l)"
fi

cd "$ROOT" || finish 1 "cannot cd to project root: $ROOT"

FAILED=0
PASSED=0
UNVERIFIED=0
DETAILS=()

record_rc() {
    # $1 label, $2 exit code
    case "$2" in
        0) PASSED=$((PASSED + 1)); DETAILS+=("$1: PASS") ;;
        1) FAILED=$((FAILED + 1)); DETAILS+=("$1: FAIL") ;;
        *) UNVERIFIED=$((UNVERIFIED + 1)); DETAILS+=("$1: NOT VERIFIED") ;;
    esac
}

# --- Maestro flows -----------------------------------------------------------
MAESTRO_BIN=""
if have maestro; then
    MAESTRO_BIN="$(command -v maestro)"
elif [ -x "$HOME/.maestro/bin/maestro" ]; then
    MAESTRO_BIN="$HOME/.maestro/bin/maestro"
fi

FLOW_TARGET=""
if [ -n "${MAESTRO_FLOW:-}" ]; then
    if [ ! -f "$ROOT/$MAESTRO_FLOW" ] && [ ! -f "$MAESTRO_FLOW" ]; then
        finish 1 "MAESTRO_FLOW file not found: $MAESTRO_FLOW"
    fi
    FLOW_TARGET="$MAESTRO_FLOW"
elif [ -d "$ROOT/.maestro/flows" ] && \
     find "$ROOT/.maestro/flows" -type f \( -name '*.yaml' -o -name '*.yml' \) -print -quit 2>/dev/null | grep -q .; then
    FLOW_TARGET=".maestro/flows"
fi

if [ -n "$FLOW_TARGET" ]; then
    if [ -z "$MAESTRO_BIN" ]; then
        log "NOT VERIFIED: Maestro flows are configured ($FLOW_TARGET) but the maestro CLI is not installed"
        UNVERIFIED=$((UNVERIFIED + 1)); DETAILS+=("Maestro flows: NOT VERIFIED (maestro CLI missing)")
    else
        log "+ $MAESTRO_BIN test $FLOW_TARGET"
        if have timeout; then
            timeout "${DEVICE_TIMEOUT_SECONDS:-900}" "$MAESTRO_BIN" test "$FLOW_TARGET"
            MRC=$?
        else
            "$MAESTRO_BIN" test "$FLOW_TARGET"
            MRC=$?
        fi
        if [ "$MRC" -eq 0 ]; then
            record_rc "Maestro flows ($FLOW_TARGET)" 0
        else
            record_rc "Maestro flows ($FLOW_TARGET)" 1
        fi
    fi
fi

# --- Connected instrumentation tests ----------------------------------------
# If the optional accessibility gate will run the same connected task, let it
# own that run instead of executing the identical Gradle task twice.
RUN_CONNECTED=1
if [ "$RUN_A11Y" = "1" ] && \
   [ "${A11Y_TASK:-connectedDebugAndroidTest}" = "${E2E_TASK:-connectedDebugAndroidTest}" ]; then
    RUN_CONNECTED=0
fi
if [ "$RUN_CONNECTED" -eq 1 ] && has_android_tests; then
    HAVE_GRADLE=1
    if [ -n "${GRADLE_CMD:-}" ]; then
        read -r -a _gradle_test <<< "$GRADLE_CMD"
        if ! command -v "${_gradle_test[0]}" >/dev/null 2>&1 && [ ! -x "${_gradle_test[0]}" ]; then
            HAVE_GRADLE=0
        fi
    elif [ ! -x "$ROOT/gradlew" ]; then
        HAVE_GRADLE=0
    fi
    if [ "$HAVE_GRADLE" -ne 1 ] || ! have java; then
        log "NOT VERIFIED: androidTest sources exist but Gradle wrapper/JDK is unavailable - cannot run connected tests"
        UNVERIFIED=$((UNVERIFIED + 1)); DETAILS+=("connected instrumentation: NOT VERIFIED (Gradle wrapper/JDK missing)")
    else
        setup_gradle
        E2E_TASK_VALUE="${E2E_TASK:-connectedDebugAndroidTest}"
        if run_gradle "$E2E_TASK_VALUE"; then
            record_rc "connected instrumentation ($E2E_TASK_VALUE)" 0
        else
            record_rc "connected instrumentation ($E2E_TASK_VALUE)" 1
        fi
    fi
fi

# --- Optional per-dimension device gates ------------------------------------
run_optional_gate() {
    _script="$1"
    _label="$2"
    log "+ bash $SCRIPT_DIR/$_script --allow-device"
    bash "$SCRIPT_DIR/$_script" --allow-device
    record_rc "$_label" "$?"
}
if [ "$RUN_A11Y" = "1" ]; then run_optional_gate "gate_a11y.sh" "accessibility gate"; fi
if [ "$RUN_PERF" = "1" ]; then run_optional_gate "gate_perf.sh" "performance gate"; fi

log "Device gate summary:"
for d in "${DETAILS[@]:-}"; do
    [ -n "$d" ] && log "  - $d"
done

if [ "$FAILED" -gt 0 ]; then
    finish 1 "$FAILED check(s) failed, $PASSED passed, $UNVERIFIED not verified on the connected device"
fi
if [ "$UNVERIFIED" -gt 0 ]; then
    finish 2 "$UNVERIFIED configured E2E check(s) could not run (NOT VERIFIED); $PASSED passed - see summary above"
fi
if [ "$PASSED" -eq 0 ]; then
    finish 2 "no E2E checks were configured/runnable (no Maestro flows and no androidTest sources with prerequisites)"
fi
finish 0 "$PASSED E2E/device check(s) passed on the connected device"
