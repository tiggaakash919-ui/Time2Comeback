#!/bin/sh
# Re-exec under bash when invoked via /bin/sh (Android/Termux has no /usr/bin/env).
if [ -z "${BASH_VERSION:-}" ]; then
    exec bash "$0" "$@"
fi
# Built-in secret scan over repository files (works without the Android toolchain).
# Prints only file:line and rule name; never prints the matching line or any secret value.
set -u
. "$(dirname "$0")/lib/common.sh"

if [ "${1:-}" = "--help" ] || [ "${1:-}" = "-h" ]; then
    log "usage: scripts/secret-scan.sh [scan-root-directory]"
    log "Scans the project root by default; exits 0 (PASS), 1 (FAIL) or 2 (NOT VERIFIED)."
    exit 0
fi
if [ "$#" -gt 1 ]; then
    finish 1 "usage: scripts/secret-scan.sh [scan-root-directory] (too many arguments)"
fi
if [ "$#" -eq 1 ]; then
    if [ ! -d "$1" ]; then
        finish 1 "scan root is not a directory: $1"
    fi
    SCAN_ROOT="$(cd "$1" && pwd)"
else
    SCAN_ROOT="$ROOT"
fi

if ! have python3; then
    finish 2 "python3 not found - built-in secret scanner cannot run"
fi

python3 - "$SCAN_ROOT" <<'PY'
import os, re, subprocess, sys

root = os.path.abspath(sys.argv[1])
skipped_dirs = {".git", "build", ".gradle", ".verify-logs", "node_modules", ".venv", ".kotlin", ".idea", "__pycache__", ".cxx", ".externalNativeBuild", "captures"}

rules = [
    ("private-key", re.compile(r"-----BEGIN (?:RSA |EC |DSA |OPENSSH |PGP |ENCRYPTED )?PRIVATE KEY-----")),
    ("aws-access-key-id", re.compile(r"\b(?:AKIA|ASIA)[0-9A-Z]{16}\b")),
    ("github-token", re.compile(r"\b(?:gh[pousr]_[A-Za-z0-9]{36,}|github_pat_[A-Za-z0-9_]{50,})\b")),
    ("slack-token", re.compile(r"\bxox[baprs]-[A-Za-z0-9-]{10,}\b")),
    ("google-api-key", re.compile(r"\bAIza[0-9A-Za-z_-]{35}\b")),
    ("stripe-secret-key", re.compile(r"\bsk_(?:live|test)_[0-9A-Za-z]{20,}\b")),
    ("generic-secret-assignment", re.compile(
        r"(?i)\b(?:password|passwd|secret|api[_-]?key|access[_-]?token|auth[_-]?token|private[_-]?key)"
        r"\s*[:=]\s*['\"]([^'\"\s]{12,})['\"]")),
    ("unquoted-secret-assignment", re.compile(
        r"(?i)\b(?:password|passwd|secret|api[_-]?key|access[_-]?token|auth[_-]?token|private[_-]?key)"
        r"\s*[:=]\s*([A-Za-z0-9_+/=-]{16,})\s*$")),
]
placeholder_words = ("example", "placeholder", "changeme", "your_", "your-", "dummy", "replace", "xxxx", "<", "{{", "...", "$", "sample", "test_")
sensitive_names = re.compile(r"(^|/)(\.env(\..+)?|.*\.(jks|keystore|p12)|(keystore|secrets)\.properties)$")
allow_names = {".env.example"}

def files_from_git():
    cp = subprocess.run(["git", "-C", root, "ls-files", "-z", "--cached", "--others", "--exclude-standard"],
                        capture_output=True)
    if cp.returncode != 0:
        return None
    return [os.path.join(root, f) for f in cp.stdout.decode("utf-8", "replace").split("\0") if f]

def files_from_walk():
    found = []
    for dirpath, dirnames, filenames in os.walk(root):
        dirnames[:] = [d for d in dirnames if d not in skipped_dirs]
        for name in filenames:
            found.append(os.path.join(dirpath, name))
    return found

git_files = files_from_git()
in_git = git_files is not None
# Union the git file list with a filesystem walk so ignored local secrets
# (for example .env or a keystore file listed in .gitignore) are still reported.
files = sorted(set((git_files or []) + files_from_walk()))

findings = []
tracked_problem_files = []
scanned = 0

def rel(path):
    return os.path.relpath(path, root)

for path in files:
    r = rel(path)
    base = os.path.basename(r)
    if not os.path.isfile(path):
        continue
    if sensitive_names.search(r) and base not in allow_names:
        tracked_problem_files.append(r)
    if any(part in skipped_dirs for part in r.split(os.sep)):
        continue
    try:
        st = os.stat(path)
    except OSError:
        continue
    if st.st_size > 1_500_000:
        continue
    try:
        with open(path, "rb") as fh:
            data = fh.read()
    except OSError:
        continue
    if b"\0" in data[:4096]:
        continue
    text = data.decode("utf-8", "replace")
    if not text:
        continue
    scanned += 1
    for lineno, line in enumerate(text.splitlines(), 1):
        if "secret-scan:allow" in line:
            continue
        for rule, rx in rules:
            m = rx.search(line)
            if not m:
                continue
            if rule in ("generic-secret-assignment", "unquoted-secret-assignment"):
                val = (m.group(1) or "").lower()
                if any(w in val for w in placeholder_words) or set(val) <= {"*", "x", "."}:
                    continue
            # Report only the location and rule; never echo the source line back,
            # because one line can contain more than one secret type.
            findings.append(f"{r}:{lineno} [{rule}] [redacted - line not displayed]")

for p in sorted(set(tracked_problem_files)):
    findings.append(f"{p}:0 [sensitive-file] secret-bearing file must not be present/tracked")

print(f"Secret scan root: {root} ({'git list + filesystem walk' if in_git else 'filesystem walk'})")
print(f"Files scanned: {scanned}")
if findings:
    for f in findings:
        print("FINDING " + f)
    print(f"RESULT: FAIL - {len(findings)} potential secret finding(s); remove values from files/history and report safely")
    sys.exit(1)
print("No secret patterns found.")
print("RESULT: PASS - built-in secret scan found no secret patterns")
PY
exit $?
