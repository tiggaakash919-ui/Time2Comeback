#!/bin/sh
# Re-exec under bash when invoked via /bin/sh (Android/Termux has no /usr/bin/env).
if [ -z "${BASH_VERSION:-}" ]; then
    exec bash "$0" "$@"
fi
# Gate wrapper: repository secret scan. See secret-scan.sh.
set -u
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
exec "$SCRIPT_DIR/secret-scan.sh" "$@"
