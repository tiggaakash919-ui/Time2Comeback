#!/bin/sh
""":"
exec python3 "$0" "$@"
"""
"""Validate the reusable Android multi-agent project template or a scaffolded project.

Checks:
- required template files exist and maintenance scripts are executable;
- shell scripts pass `bash -n` (if bash is available);
- every project skill has valid YAML-style frontmatter and name == folder name;
- template placeholders are limited to Time2Comeback and 2026-12-27;
- docs/adr files follow NNNN-slug.md with unique numbers;
- OpenCode, Codex (TOML) and Antigravity configs have the expected structure and ownership guards.

This validates configuration/structure only — it is not Android build, test, device or runtime
verification, and it does not prove that an agent runtime loaded a workspace-scoped config.
"""
import re
import shutil
import subprocess
import sys
from pathlib import Path

try:
    import tomllib
except ModuleNotFoundError:  # pragma: no cover - requires Python 3.11+
    print("ERROR: Python 3.11+ is required (tomllib missing)", file=sys.stderr)
    sys.exit(1)

ROOT = Path(__file__).resolve().parent.parent
EXPECTED_SKILLS = {
    "codebase-map",
    "design-system-rules",
    "project-architecture",
    "reuse-before-create",
    "task-handoff",
    "test-gate",
    "ui-qa-gate",
}
REQUIRED_FILES = [
    ".editorconfig",
    ".gitignore",
    "AGENTS.md",
    "README.md",
    "docs/SPEC.md",
    "docs/ARCHITECTURE.md",
    "docs/DESIGN.md",
    "docs/CODEBASE_MAP.md",
    "docs/STATE.md",
    "docs/WORKFLOW.md",
    "docs/QUALITY_GATES.md",
    "docs/adr/TEMPLATE.md",
    "docs/adr/0001-record-architecture-decisions.md",
    "docs/adr/0002-multi-agent-ownership-and-verification.md",
    "docs/adr/0003-native-stack-and-design-adaptations.md",
    "tasks/README.md",
    "tasks/TASK_TEMPLATE.md",
    "qa/README.md",
    "qa/QA_REPORT_TEMPLATE.md",
    ".agents/AGENTS.md",
    ".agents/rules/android-kotlin.md",
    ".agents/rules/compose-ui.md",
    ".agents/agents/qa/agent.md",
    ".opencode/agents/architect.md",
    ".codex/config.toml",
    ".codex/agents/android-developer.toml",
    ".maestro/README.md",
    ".maestro/flows/smoke.yaml.template",
]
REQUIRED_SCRIPTS = [
    "scripts/lib/common.sh",
    "scripts/check-tooling.sh",
    "scripts/validate-skills.py",
    "scripts/new-project.sh",
    "scripts/start-task.sh",
    "scripts/verify.sh",
    "scripts/quality-gate.sh",
    "scripts/device-gate.sh",
    "scripts/check-dependencies.sh",
    "scripts/secret-scan.sh",
    "scripts/gate_a11y.sh",
    "scripts/gate_compile.sh",
    "scripts/gate_deps.sh",
    "scripts/gate_e2e.sh",
    "scripts/gate_format.sh",
    "scripts/gate_lint.sh",
    "scripts/gate_perf.sh",
    "scripts/gate_secrets.sh",
    "scripts/gate_ui.sh",
    "scripts/gate_unit.sh",
]
ALLOWED_PLACEHOLDERS = {"PROJECT_NAME", "DATE"}
FM_RE = re.compile(r"\A---[ \t]*\r?\n(.*?)\r?\n---[ \t]*(?:\r?\n|\Z)", re.S)
KEY_RE = re.compile(r"^([A-Za-z_][A-Za-z0-9_-]*):\s*(.*)$")
ADR_RE = re.compile(r"^(\d{4})-[a-z0-9]+(?:-[a-z0-9]+)*\.md$")

errors: list[str] = []
notes: list[str] = []


def rel(path: Path) -> str:
    return str(path.relative_to(ROOT))


def parse_frontmatter(text: str) -> tuple[dict[str, object], str]:
    match = FM_RE.match(text)
    if not match:
        raise ValueError("missing YAML frontmatter delimited by ---")
    lines = match.group(1).splitlines()
    data: dict[str, object] = {}
    i = 0
    while i < len(lines):
        line = lines[i]
        if not line.strip() or line.lstrip().startswith("#"):
            i += 1
            continue
        if line[0] in " \t":
            # Nested YAML mappings/sequences are validated separately where required.
            i += 1
            continue
        m = KEY_RE.match(line)
        if not m:
            raise ValueError(f"invalid frontmatter line {i + 2}: {line!r}")
        key, value = m.group(1), m.group(2).strip()
        if value in {">", ">-", "|", "|-", ">+", "|+"}:
            block: list[str] = []
            i += 1
            while i < len(lines):
                nxt = lines[i]
                if nxt.strip() and not nxt.startswith((" ", "\t")):
                    break
                if nxt.strip():
                    block.append(nxt.strip())
                i += 1
            data[key] = ("\n" if value.startswith("|") else " ").join(block).strip()
            continue
        if value.startswith("[") and value.endswith("]"):
            inner = value[1:-1].strip()
            data[key] = [p.strip().strip("'\"") for p in inner.split(",")] if inner else []
        else:
            if len(value) >= 2 and value[0] == value[-1] and value[0] in "'\"":
                value = value[1:-1]
            data[key] = value
        i += 1
    return data, text[match.end():]


def require_snippets(path: Path, snippets: list[str]) -> None:
    if not path.is_file():
        return  # missing required files are reported separately
    text = path.read_text(encoding="utf-8")
    for snippet in snippets:
        if snippet not in text:
            errors.append(f"{rel(path)}: missing required content {snippet!r}")


def main() -> int:
    # 1. Required files and executable maintenance scripts.
    for name in REQUIRED_FILES:
        path = ROOT / name
        if not path.is_file():
            errors.append(f"missing required file: {name}")
        elif path.stat().st_size == 0:
            errors.append(f"required file is empty: {name}")
    for name in REQUIRED_SCRIPTS:
        path = ROOT / name
        if not path.is_file():
            errors.append(f"missing required script: {name}")
            continue
        if not path.read_bytes().startswith(b"#!"):
            errors.append(f"{name}: missing shebang line")
        if not (path.stat().st_mode & 0o111):
            errors.append(f"script is not executable: {name} (run chmod +x)")

    # 2. Shell syntax check with bash -n (no execution).
    bash = shutil.which("bash")
    checked_scripts = 0
    scripts_dir = ROOT / "scripts"
    if bash and scripts_dir.is_dir():
        for script in sorted(scripts_dir.rglob("*.sh")):
            checked_scripts += 1
            proc = subprocess.run([bash, "-n", str(script)], capture_output=True, text=True)
            if proc.returncode != 0:
                errors.append(f"{rel(script)}: bash -n failed: {proc.stderr.strip()[:200]}")
    elif not bash:
        notes.append("bash not found on PATH: shell syntax check skipped")

    # 3. Project skills: every folder valid, required set present, name == folder.
    skill_root = ROOT / ".agents" / "skills"
    found_skills: set[str] = set()
    seen_names: dict[str, str] = {}
    if skill_root.is_dir():
        for folder in sorted(p for p in skill_root.iterdir() if p.is_dir()):
            found_skills.add(folder.name)
            skill_file = folder / "SKILL.md"
            if not skill_file.is_file():
                errors.append(f"{rel(folder)}: missing SKILL.md")
                continue
            try:
                fm, body = parse_frontmatter(skill_file.read_text(encoding="utf-8"))
            except ValueError as exc:
                errors.append(f"{rel(skill_file)}: {exc}")
                continue
            name = str(fm.get("name", "")).strip()
            description = str(fm.get("description", "")).strip()
            if name != folder.name:
                errors.append(f"{rel(skill_file)}: name {name!r} != folder {folder.name!r}")
            if not re.fullmatch(r"[a-z0-9]+(?:-[a-z0-9]+)*", name):
                errors.append(f"{rel(skill_file)}: invalid skill name {name!r}")
            if name in seen_names:
                errors.append(f"{rel(skill_file)}: duplicate skill name {name!r} (also {seen_names[name]})")
            seen_names[name] = rel(skill_file)
            if len(description) < 40:
                errors.append(f"{rel(skill_file)}: description missing or too short")
            if len(description) > 1024:
                errors.append(f"{rel(skill_file)}: description exceeds 1024 characters")
            if not body.strip():
                errors.append(f"{rel(skill_file)}: SKILL.md body is empty")
            if skill_file.stat().st_size > 45 * 1024:
                errors.append(f"{rel(skill_file)}: exceeds 45 KiB ({skill_file.stat().st_size} bytes)")
    else:
        errors.append("missing .agents/skills directory")
    missing_skills = sorted(EXPECTED_SKILLS - found_skills)
    if missing_skills:
        errors.append(f"missing project skills: {', '.join(missing_skills)}")
    extra_skills = sorted(found_skills - EXPECTED_SKILLS)
    if extra_skills:
        notes.append(f"additional project skills present (allowed): {', '.join(extra_skills)}")

    # 4. Placeholders limited to the documented set in text files.
    unknown: list[str] = []
    for path in sorted(ROOT.rglob("*")):
        if not path.is_file():
            continue
        parts = path.relative_to(ROOT).parts
        if any(part in {".git", ".verify-logs", "__pycache__", "build", ".gradle"} for part in parts):
            continue
        if path.stat().st_size > 1_000_000:
            continue
        try:
            text = path.read_text(encoding="utf-8")
        except (UnicodeDecodeError, OSError):
            continue
        for token in re.findall(r"\{\{([A-Z0-9_]+)\}\}", text):
            if token not in ALLOWED_PLACEHOLDERS:
                unknown.append(f"{rel(path)}:{{{{{token}}}}}")
    for token in sorted(set(unknown)):
        errors.append(f"unknown placeholder {token}")

    # 5. ADR file naming and unique numbers.
    adr_dir = ROOT / "docs" / "adr"
    if adr_dir.is_dir():
        numbers: dict[str, str] = {}
        has_template = False
        for path in sorted(adr_dir.iterdir()):
            if path.is_dir():
                errors.append(f"{rel(path)}: directory not allowed inside docs/adr")
                continue
            if path.name == "TEMPLATE.md":
                has_template = True
                continue
            m = ADR_RE.match(path.name)
            if not m:
                errors.append(f"{rel(path)}: ADR filename must be NNNN-slug.md (or TEMPLATE.md)")
                continue
            if m.group(1) == "0000":
                errors.append(f"{rel(path)}: 0000 is reserved for TEMPLATE.md")
            if m.group(1) in numbers:
                errors.append(f"{rel(path)}: duplicate ADR number {m.group(1)} (also {numbers[m.group(1)]})")
            numbers[m.group(1)] = rel(path)
        if not has_template:
            errors.append("docs/adr/TEMPLATE.md is missing")
    else:
        errors.append("missing docs/adr directory")

    # 6. OpenCode architect config (frontmatter + ownership permission rules).
    architect = ROOT / ".opencode" / "agents" / "architect.md"
    if architect.is_file():
        architect_text = architect.read_text(encoding="utf-8")
        try:
            fm, _ = parse_frontmatter(architect_text)
            if not str(fm.get("description", "")).strip():
                errors.append(f"{rel(architect)}: missing description")
            if fm.get("mode") not in {"all", "primary", "subagent"}:
                errors.append(f"{rel(architect)}: mode must be all/primary/subagent")
        except ValueError as exc:
            errors.append(f"{rel(architect)}: {exc}")
        require_snippets(architect, [
            "- action: edit\n    resource: \"*\"\n    effect: deny",
            "- action: edit\n    resource: \"docs/*\"\n    effect: allow",
            "- action: edit\n    resource: \"tasks/*\"\n    effect: allow",
            "- action: edit\n    resource: \"qa/*\"\n    effect: deny",
            "- action: shell\n    resource: \"git merge*\"\n    effect: deny",
            "- action: shell\n    resource: \"git push*\"\n    effect: deny",
            "- action: shell\n    resource: \"git commit*\"\n    effect: deny",
        ])

    # 7. Codex project configs (TOML parsed).
    codex_config = ROOT / ".codex" / "config.toml"
    if codex_config.is_file():
        try:
            cfg = tomllib.loads(codex_config.read_text(encoding="utf-8"))
            if cfg.get("features", {}).get("omit_skill_descriptions") is not False:
                errors.append(f"{rel(codex_config)}: features.omit_skill_descriptions must be false")
            if cfg.get("agents", {}).get("enabled") is not True:
                errors.append(f"{rel(codex_config)}: agents.enabled must be true")
            if isinstance(cfg.get("mcp_servers"), dict) and cfg["mcp_servers"]:
                errors.append(f"{rel(codex_config)}: active mcp_servers require explicit user approval")
        except tomllib.TOMLDecodeError as exc:
            errors.append(f"{rel(codex_config)}: invalid TOML: {exc}")

    codex_agent = ROOT / ".codex" / "agents" / "android-developer.toml"
    if codex_agent.is_file():
        try:
            agent = tomllib.loads(codex_agent.read_text(encoding="utf-8"))
            if agent.get("name") != "android-developer":
                errors.append(f"{rel(codex_agent)}: name must be 'android-developer'")
            instructions = str(agent.get("developer_instructions", ""))
            if len(instructions) < 100:
                errors.append(f"{rel(codex_agent)}: developer_instructions missing or too short")
            lower = instructions.lower()
            if "never edit docs/**" not in lower:
                errors.append(f"{rel(codex_agent)}: must forbid editing docs/**")
            if "never merge" not in lower:
                errors.append(f"{rel(codex_agent)}: must forbid merging without approval")
            if "qa/**" not in instructions:
                errors.append(f"{rel(codex_agent)}: must state qa/** ownership")
        except tomllib.TOMLDecodeError as exc:
            errors.append(f"{rel(codex_agent)}: invalid TOML: {exc}")

    # 8. Antigravity project agent and workspace rules frontmatter.
    qa_agent = ROOT / ".agents" / "agents" / "qa" / "agent.md"
    if qa_agent.is_file():
        qa_text = qa_agent.read_text(encoding="utf-8")
        try:
            fm, body = parse_frontmatter(qa_text)
            if fm.get("name") != "project-qa":
                errors.append(f"{rel(qa_agent)}: name must be 'project-qa'")
            if not str(fm.get("description", "")).strip():
                errors.append(f"{rel(qa_agent)}: missing description")
            if fm.get("commandExecutionPolicy") != "sandbox":
                errors.append(f"{rel(qa_agent)}: commandExecutionPolicy must be 'sandbox'")
            if fm.get("mainAgent") != "true":
                errors.append(f"{rel(qa_agent)}: mainAgent must be true")
            for tool in ("read_file", "write_file", "edit_file", "run_command"):
                if f"- {tool}" not in qa_text:
                    errors.append(f"{rel(qa_agent)}: required tool '{tool}' is not listed")
            if "Never modify application source" not in body:
                errors.append(f"{rel(qa_agent)}: missing source-edit boundary")
        except ValueError as exc:
            errors.append(f"{rel(qa_agent)}: {exc}")

    rules_dir = ROOT / ".agents" / "rules"
    if rules_dir.is_dir():
        for rule in sorted(rules_dir.glob("*.md")):
            try:
                fm, _ = parse_frontmatter(rule.read_text(encoding="utf-8"))
                if fm.get("trigger") != "glob":
                    errors.append(f"{rel(rule)}: trigger must be 'glob'")
                if not str(fm.get("globs", "")).strip():
                    errors.append(f"{rel(rule)}: globs must be non-empty")
                if not str(fm.get("description", "")).strip():
                    errors.append(f"{rel(rule)}: description must be non-empty")
            except ValueError as exc:
                errors.append(f"{rel(rule)}: {exc}")

    # 9. Core documentation contract anchors (keeps handoffs/scripts consistent).
    require_snippets(ROOT / "AGENTS.md", [
        "qa/QA_REPORT_TASK-<NNN>.md",
        "awaiting-user-merge",
        "One owner per task",
        "rust-glass-android-adaptation",
    ])
    require_snippets(ROOT / "docs" / "QUALITY_GATES.md", [
        "scripts/quality-gate.sh",
        "scripts/device-gate.sh --allow-device",
        "NOT VERIFIED",
        "NOT INSPECTED",
    ])
    require_snippets(ROOT / ".agents" / "skills" / "task-handoff" / "SKILL.md", [
        "awaiting-user-merge",
        "qa/QA_REPORT_TASK-<NNN>.md",
        "scripts/start-task.sh TASK-<NNN> <slug> --worktree",
    ])
    require_snippets(ROOT / "docs" / "WORKFLOW.md", [
        "scripts/start-task.sh",
        "qa/QA_REPORT_TASK-<NNN>.md",
    ])

    # Report.
    print(f"Validation root: {ROOT}")
    print(f"Project skills validated: {len(found_skills & EXPECTED_SKILLS)}/{len(EXPECTED_SKILLS)} required; folders found: {len(found_skills)}")
    print(f"Required files checked: {len(REQUIRED_FILES)}; scripts checked: {len(REQUIRED_SCRIPTS)}; shell scripts bash -n: {checked_scripts}")
    print("Checks: required files/exec bits, skill frontmatter, placeholders, ADR naming, OpenCode/Codex/Antigravity configs, docs contract anchors")
    for note in notes:
        print(f"NOTE: {note}")
    if errors:
        print(f"FAIL: {len(errors)} validation error(s):")
        for err in errors:
            print(f"  ERROR: {err}")
        print("RESULT: FAIL - template validation errors listed above")
        return 1
    print("PASS: template skills, agent configs, required files and docs contract are structurally valid")
    print("RESULT: PASS - structural/config validation only (not Android or runtime verification)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
