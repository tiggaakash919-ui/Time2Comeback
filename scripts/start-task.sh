#!/bin/sh
# Re-exec under bash when invoked via /bin/sh (Android/Termux has no /usr/bin/env).
if [ -z "${BASH_VERSION:-}" ]; then
    exec bash "$0" "$@"
fi
# Start a task from a clean working tree:
#   scripts/start-task.sh TASK-<NNN> <slug> [--worktree]
# Requires tasks/TASK-<NNN>-<slug>.md to exist and the repository to have a commit.
# Creates task/TASK-<NNN>-<slug> (and ../worktrees/TASK-<NNN>-<slug> with --worktree).
# Never commits, pushes, stashes, discards or merges anything.
set -u
. "$(dirname "$0")/lib/common.sh"

usage() {
    log "usage: scripts/start-task.sh TASK-<NNN> <slug> [--worktree]"
    log "example: scripts/start-task.sh TASK-012 glass-player --worktree"
}

if [ "${1:-}" = "--help" ] || [ "${1:-}" = "-h" ]; then usage; exit 0; fi
if [ "$#" -lt 2 ]; then usage; finish 1 "missing task id or slug"; fi

TASK_ID="$1"
SLUG="$2"
shift 2
WORKTREE=0
for arg in "$@"; do
    case "$arg" in
        --worktree) WORKTREE=1 ;;
        -h|--help) usage; exit 0 ;;
        *) usage; finish 1 "unknown argument: $arg" ;;
    esac
done

if ! have git; then finish 2 "git not found on PATH"; fi
if ! git -C "$ROOT" rev-parse --is-inside-work-tree >/dev/null 2>&1; then
    finish 1 "$ROOT is not a git repository - initialize and make an initial commit first"
fi
if ! git -C "$ROOT" rev-parse --verify -q HEAD >/dev/null 2>&1; then
    finish 1 "repository has no commits yet - commit the approved baseline before starting a task"
fi

if [ -n "$(git -C "$ROOT" status --porcelain --untracked-files=normal)" ]; then
    git -C "$ROOT" status --short >&2
    finish 1 "working tree is not clean - commit or hand off your changes; this helper never stashes or discards them"
fi

if ! printf '%s\n' "$TASK_ID" | grep -Eq '^TASK-[0-9]{3,4}$'; then
    usage; finish 1 "task id must look like TASK-012 or TASK-0123 (TASK-<NNN>)"
fi
if ! printf '%s\n' "$SLUG" | grep -Eq '^[a-z0-9]+(-[a-z0-9]+)*$'; then
    finish 1 "slug must be lowercase kebab-case (e.g., glass-player)"
fi

FULL="$TASK_ID-$SLUG"
BRANCH="task/$FULL"
TASK_FILE="$ROOT/tasks/$FULL.md"
if [ ! -f "$TASK_FILE" ]; then
    finish 1 "task file not found: tasks/$FULL.md - create it from tasks/TASK_TEMPLATE.md so it is committed and approved first"
fi
if git -C "$ROOT" show-ref --verify --quiet "refs/heads/$BRANCH"; then
    finish 1 "branch already exists: $BRANCH - do not reuse a task branch; inspect it or choose the next task id"
fi

if [ "$WORKTREE" -eq 1 ]; then
    WT_DIR="$(dirname "$ROOT")/worktrees/$FULL"
    if [ -e "$WT_DIR" ]; then
        finish 1 "worktree path already exists: $WT_DIR"
    fi
    mkdir -p "$(dirname "$WT_DIR")" || finish 1 "cannot create worktrees directory"
    if git -C "$ROOT" worktree add -b "$BRANCH" "$WT_DIR" HEAD; then
        finish 0 "created branch $BRANCH and worktree $WT_DIR. Work only inside that worktree; agents never merge."
    fi
    finish 1 "git worktree add failed for $BRANCH"
fi

if git -C "$ROOT" switch -c "$BRANCH" HEAD; then
    finish 0 "created and switched to branch $BRANCH. Agents never merge or push this branch without approval."
fi
finish 1 "git switch -c failed for $BRANCH"
