#!/bin/sh
# Re-exec under bash when invoked via /bin/sh (Android/Termux has no /usr/bin/env).
if [ -z "${BASH_VERSION:-}" ]; then
    exec bash "$0" "$@"
fi
# Create a fresh project directory from this template without overwriting anything.
#   scripts/new-project.sh <target-dir>
# Copies the template (excluding .git/.verify-logs/build output), replaces
# Time2Comeback and 2026-12-27 in text files, initializes git on branch main and,
# when git user.name/user.email are configured, creates the initial baseline commit.
# Never pushes, merges, installs packages or modifies the template directory.
set -u
. "$(dirname "$0")/lib/common.sh"

if [ "${1:-}" = "--help" ] || [ "${1:-}" = "-h" ]; then
    log "usage: scripts/new-project.sh <target-dir>"
    log "example: scripts/new-project.sh ~/projects/my-new-app"
    exit 0
fi
if [ "$#" -ne 1 ] || [ -z "${1:-}" ]; then
    finish 1 "usage: scripts/new-project.sh <target-dir>"
fi

TARGET_IN="$1"
NAME="$(basename "$TARGET_IN")"
case "$NAME" in
    ""|"."|".."|"/") finish 1 "invalid target directory name: $TARGET_IN" ;;
esac
if [ -e "$TARGET_IN" ]; then
    finish 1 "target already exists: $TARGET_IN - refusing to overwrite (choose a new path or inspect it first)"
fi
if ! have python3; then finish 2 "python3 not found on PATH - cannot render template placeholders"; fi
if ! have git; then finish 2 "git not found on PATH - cannot initialize the new repository"; fi

TEMPLATE_ROOT="$(cd "$(dirname "$0")/.." && pwd -P)"
PARENT="$(dirname "$TARGET_IN")"
# Refuse a target inside the template before creating any parent directories.
TARGET_PRE="$(python3 -c 'import os, sys; print(os.path.realpath(sys.argv[1]))' "$TARGET_IN")" \
    || finish 1 "cannot resolve target path: $TARGET_IN"
case "$TARGET_PRE" in
    "$TEMPLATE_ROOT"|"$TEMPLATE_ROOT"/*)
        finish 1 "target must not be the template directory or inside it: $TARGET_PRE"
        ;;
esac
mkdir -p "$PARENT" || finish 1 "cannot create parent directory: $PARENT"
PARENT_REAL="$(cd "$PARENT" && pwd -P)" || finish 1 "cannot resolve parent directory: $PARENT"
TARGET="$PARENT_REAL/$NAME"
case "$TARGET" in
    "$TEMPLATE_ROOT"|"$TEMPLATE_ROOT"/*)
        finish 1 "target must not be the template directory or inside it: $TARGET"
        ;;
esac
if [ -e "$TARGET" ]; then
    finish 1 "target already exists: $TARGET - refusing to overwrite"
fi

log "Creating $TARGET from $TEMPLATE_ROOT"
if ! python3 - "$TEMPLATE_ROOT" "$TARGET" "$NAME" <<'PY'
import datetime
import re
import shutil
import sys
from pathlib import Path

src = Path(sys.argv[1])
dst = Path(sys.argv[2])
name = sys.argv[3]
date = datetime.date.today().isoformat()
SKIP_NAMES = {".git", ".verify-logs", ".gradle", "build", ".kotlin", ".idea", "local.properties", "captures", "__pycache__"}
TEXT_NAMES = {".gitignore", ".gitattributes", ".editorconfig"}
TEXT_SUFFIXES = {".md", ".txt", ".toml", ".json", ".yaml", ".yml", ".template", ".example", ".sh", ".py"}

def ignore(dirpath, names):
    return [n for n in names if n in SKIP_NAMES]

shutil.copytree(src, dst, ignore=ignore, symlinks=True)

changed = 0
unresolved = []
for path in sorted(dst.rglob("*")):
    if path.is_symlink() or not path.is_file():
        continue
    if path.name not in TEXT_NAMES and path.suffix not in TEXT_SUFFIXES:
        continue
    try:
        text = path.read_text(encoding="utf-8")
    except (UnicodeDecodeError, OSError):
        continue
    updated = text.replace("Time2Comeback", name).replace("2026-12-27", date)
    if updated != text:
        path.write_text(updated, encoding="utf-8")
        changed += 1
    for match in sorted(set(re.findall(r"\{\{[A-Z0-9_]+\}\}", updated))):
        unresolved.append(f"{path.relative_to(dst)}:{match}")

print(f"Copied template files; replaced placeholders in {changed} file(s).")
if unresolved:
    print("WARNING unresolved placeholders remain:")
    for item in unresolved[:20]:
        print("  " + item)
PY
then
    finish 1 "template copy failed; inspect $TARGET and remove it only if it is your failed attempt"
fi

if ! git -C "$TARGET" init -q -b main; then
    finish 1 "template files copied to $TARGET but git init failed"
fi
if ! git -C "$TARGET" add -A; then
    finish 1 "files copied and git initialized at $TARGET but git add failed"
fi

COMMIT="not created"
COMMIT_NOTE=""
if git -C "$TARGET" config user.name >/dev/null 2>&1 && git -C "$TARGET" config user.email >/dev/null 2>&1; then
    if git -C "$TARGET" commit -q -m "chore: initialize Android multi-agent project"; then
        COMMIT="$(git -C "$TARGET" rev-parse --short HEAD)"
    else
        COMMIT_NOTE="initial commit failed; files are staged - inspect and commit manually"
    fi
else
    COMMIT_NOTE="git user.name/user.email not configured; files are staged - set identity and commit the baseline manually"
fi

log ""
log "Created project: $TARGET"
log "Git repository:  initialized on branch main; initial commit: $COMMIT"
if [ -n "$COMMIT_NOTE" ]; then log "WARNING: $COMMIT_NOTE"; fi
log "Rendered placeholders: Time2Comeback -> $NAME, 2026-12-27 -> today's date"
log "Next steps:"
log "  1. cd $TARGET && scripts/validate-skills.py && scripts/check-tooling.sh"
log "  2. Fill docs/SPEC.md, docs/ARCHITECTURE.md, docs/DESIGN.md, docs/CODEBASE_MAP.md with verified content."
log "  3. Add the real Gradle wrapper/build when approved, then run scripts/quality-gate.sh and record real results."
finish 0 "project scaffold created without overwriting any existing path"
