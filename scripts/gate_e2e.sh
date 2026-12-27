#!/bin/sh
# Re-exec under bash when invoked via /bin/sh (Android/Termux has no /usr/bin/env).
if [ -z "${BASH_VERSION:-}" ]; then
    exec bash "$0" "$@"
fi
# Compatibility alias: the E2E/device gate lives in device-gate.sh.
exec "$(dirname "$0")/device-gate.sh" "$@"
