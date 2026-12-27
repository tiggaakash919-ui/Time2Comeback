#!/bin/sh
# Re-exec under bash when invoked via /bin/sh (Android/Termux has no /usr/bin/env).
if [ -z "${BASH_VERSION:-}" ]; then
    exec bash "$0" "$@"
fi
# Read-only tooling inventory. Lists what is actually installed on PATH.
# This is NOT a quality gate and never marks anything PASS: missing tools are listed as MISSING.
# Exit code 0 means only that the inventory completed.
set -u
. "$(dirname "$0")/lib/common.sh"

log "Tooling inventory (read-only) — $ROOT"
log "$(date '+%Y-%m-%d %H:%M:%S %Z' 2>/dev/null || date)"
log ""
printf '%-14s %-8s %-52s %s\n' "COMMAND" "STATE" "PATH" "VERSION / NOTE"
printf '%-14s %-8s %-52s %s\n' "-------" "-----" "----" "--------------"

MISSING=()

probe() {
    _cmd="$1"
    shift
    if have "$_cmd"; then
        _path="$(command -v "$_cmd")"
        _ver="-"
        if [ "$#" -gt 0 ]; then
            if have timeout; then
                _out="$(timeout 6 "$_cmd" "$@" 2>&1 || true)"
            else
                _out="$("$_cmd" "$@" 2>&1 || true)"
            fi
            _ver="$(printf '%s\n' "$_out" | awk '
                { sub(/^[ \t]+/, "") }
                NF && $0 !~ /^(ERROR|WARNING|INFO|DEBUG):/ { print; exit }
            ' | cut -c1-100)"
            [ -n "$_ver" ] || _ver="-"
        fi
        printf '%-14s %-8s %-52s %s\n' "$_cmd" "FOUND" "$_path" "$_ver"
    else
        printf '%-14s %-8s %-52s %s\n' "$_cmd" "MISSING" "-" "not on PATH"
        MISSING+=("$_cmd")
    fi
}

log "[agents]"
probe opencode --version
probe codex --version
probe agy --version
log "[version-control / runtime]"
probe git --version
probe gh --version
probe python3 --version
probe node --version
probe npm --version
probe rg --version
probe timeout --version
log "[Android build toolchain]"
probe java -version
probe javac -version
probe gradle --version
probe kotlinc -version
probe adb version
probe sdkmanager --version
probe emulator
probe aapt2
log "[device QA / E2E / Rust references]"
probe maestro --version
probe cargo --version
probe rustc --version

log "[project wrapper]"
if [ -f "$ROOT/gradlew" ] && [ -x "$ROOT/gradlew" ]; then
    printf '%-14s %-8s %-52s %s\n' "./gradlew" "FOUND" "$ROOT/gradlew" "Gradle wrapper present and executable"
    GRADLEW_STATE="present"
elif [ -f "$ROOT/gradlew" ]; then
    printf '%-14s %-8s %-52s %s\n' "./gradlew" "INVALID" "$ROOT/gradlew" "present but not executable"
    GRADLEW_STATE="not-executable"
else
    printf '%-14s %-8s %-52s %s\n' "./gradlew" "MISSING" "-" "no Gradle wrapper in project root"
    GRADLEW_STATE="missing"
fi

log "[environment variables]"
for var in ANDROID_HOME ANDROID_SDK_ROOT JAVA_HOME GRADLE_USER_HOME; do
    _val="$(printenv "$var" 2>/dev/null || true)"
    if [ -n "$_val" ]; then
        printf '%-18s SET      %s\n' "$var" "$_val"
    else
        printf '%-18s UNSET\n' "$var"
    fi
done

log ""
log "Missing commands: ${MISSING[*]:-none}"
if [ "$GRADLEW_STATE" = "present" ]; then
    log "Gradle wrapper: present and executable"
else
    log "Gradle wrapper: $GRADLEW_STATE"
fi
if [ -n "${JAVA_HOME:-}" ] || have java; then
    log "JDK: found (java on PATH or JAVA_HOME set)"
else
    log "JDK: MISSING (java not on PATH, JAVA_HOME unset)"
fi
if [ -n "${ANDROID_HOME:-}${ANDROID_SDK_ROOT:-}" ]; then
    log "Android SDK env: set (ANDROID_HOME/ANDROID_SDK_ROOT)"
else
    log "Android SDK env: UNSET (ANDROID_HOME and ANDROID_SDK_ROOT)"
fi
log ""
log "Inventory only — this is not a verification result. Run scripts/quality-gate.sh for real gates"
log "and scripts/device-gate.sh --allow-device (with approval/device) for E2E."
log "RESULT: INVENTORY COMPLETE - informational listing; no checks were passed or failed"
exit 0
