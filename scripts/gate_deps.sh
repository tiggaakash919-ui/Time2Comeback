#!/bin/sh
# Re-exec under bash when invoked via /bin/sh (Android/Termux has no /usr/bin/env).
if [ -z "${BASH_VERSION:-}" ]; then
    exec bash "$0" "$@"
fi
# Gate: dependency policy + Gradle dependency verification metadata/resolution.
# Alias kept for scripting symmetry with other gates.
exec "$(dirname "$0")/check-dependencies.sh" "$@"
