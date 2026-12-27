#!/usr/bin/env python3
import json
import os
import re
import subprocess
import sys

try:
    payload = json.load(sys.stdin)
except Exception:
    print("{}")
    sys.exit(0)

tool_name = str(payload.get("tool_name", ""))
tool_input = payload.get("tool_input") or {}

PROTECTED_PARTS = [
    "config/detekt/",
    "gradle/guardrails.gradle.kts",
    ".githooks/",
    ".agents/",
    ".claude/",
    ".cursor/",
    ".github/copilot-instructions.md",
    "AGENTS.md",
    "CLAUDE.md",
    "GEMINI.md",
    "ArchitectureGuardrailsTest.kt",
]

DOCS_OR_HOOKS_SKIP_CONTENT_SCAN = [
    "gradle/guardrails.gradle.kts",
    "guardrails-pretool.sh",
    "guardrails-stop.sh",
    "ArchitectureGuardrailsTest.kt",
    "AGENTS.md",
    "CLAUDE.md",
    "GEMINI.md",
    ".cursor/",
    ".github/copilot-instructions.md",
    ".githooks/",
]

DANGEROUS_CMD_PATTERNS = [
    (r"--no-verify\b", "Git hook bypass (--no-verify) is forbidden by PawSaver guardrails."),
    (r"\bgit\s+push\b.*(\s-f\b|--force\b|--force-with-lease\b)", "Force pushing is forbidden by PawSaver guardrails."),
    (r"\bgit\s+reset\s+--hard\b", "Destructive git reset --hard is forbidden by PawSaver guardrails."),
    (r"\bdetektBaseline\b", "Creating or modifying a Detekt baseline via AI agent is forbidden."),
    (r"spotless:off", "Disabling Spotless formatting is forbidden."),
]

SECRET_PATTERNS = [
    r"sk_live_[A-Za-z0-9]{16,}",
    r"sk_test_[A-Za-z0-9]{16,}",
    r"AIza[0-9A-Za-z_-]{30,}",
    r"ghp_[A-Za-z0-9]{20,}",
    r"github_pat_[A-Za-z0-9_]{20,}",
    r"AKIA[0-9A-Z]{16}",
    r"-----BEGIN [A-Z ]*PRIVATE KEY-----",
]

FORBIDDEN_SUPPRESS_RULES = (
    "MagicNumber|ComplexCondition|CyclomaticComplexMethod|LongMethod|"
    "LongParameterList|TooManyFunctions|ForbiddenImport|ForbiddenMethodCall|"
    "WildcardImport|SwallowedException|TooGenericExceptionCaught|"
    "GlobalCoroutineUsage|MaxLineLength|ktlint|all"
)
SUPPRESS_PATTERN = re.compile(
    rf'@(?:file:)?Suppress(?:Warnings)?\([^)]*"[^"]*\b(?:{FORBIDDEN_SUPPRESS_RULES})\b[^"]*"[^)]*\)'
)
INLINE_BYPASS_PATTERN = re.compile(
    r"(//\s*detekt:|//\s*ktlint-disable|//\s*spotless:off|/\*\s*ktlint-disable)"
)
MULTILINE_COMMENT_PATTERN = re.compile(r"/\*[\s\S]*?\n[\s\S]*?\*/")
RAW_MATERIAL_IMPORT_PATTERN = re.compile(
    r"^import\s+androidx\.compose\.material3\.(Button|OutlinedButton|TextButton|OutlinedTextField|TextField|AlertDialog|Scaffold)\s*$",
    re.MULTILINE,
)
COMMENT_REASON = (
    "Multi-line comment blocks are forbidden. Write self-documenting code with no comments, "
    "or at most a single one-line // comment."
)


def emit(decision: str, reason: str = "") -> None:
    out = {
        "hookSpecificOutput": {
            "hookEventName": "PreToolUse",
            "permissionDecision": decision,
        }
    }
    if reason:
        out["hookSpecificOutput"]["permissionDecisionReason"] = reason
    print(json.dumps(out))
    sys.exit(0)


def has_consecutive_slash_comments(text: str) -> bool:
    streak = 0
    for line in text.splitlines():
        if line.strip().startswith("//"):
            streak += 1
            if streak >= 2:
                return True
        else:
            streak = 0
    return False


if tool_name == "Bash":
    cmd = str(tool_input.get("command") or "")
    for pat, msg in DANGEROUS_CMD_PATTERNS:
        if re.search(pat, cmd):
            emit("deny", msg)
    if re.search(r"\b(rm|unlink|truncate)\b", cmd):
        for p in PROTECTED_PARTS:
            if p in cmd:
                emit("deny", f"Deleting or truncating protected guardrail file ({p}) is forbidden.")
    if re.search(r"\bgit\s+push\b", cmd):
        repo_dir = os.environ.get("CLAUDE_PROJECT_DIR") or os.getcwd()
        if os.path.exists(os.path.join(repo_dir, "gradlew")):
            try:
                res = subprocess.run(
                    [
                        "./gradlew",
                        "spotlessCheck",
                        "detekt",
                        "verifyModuleDependencies",
                        "verifyGuardrailHygiene",
                        "--quiet",
                    ],
                    cwd=repo_dir,
                    capture_output=True,
                    text=True,
                    timeout=80,
                )
                if res.returncode != 0:
                    emit(
                        "deny",
                        "Push blocked: linter/guardrails failed. Run ./gradlew guardrailsCheck before pushing.",
                    )
            except Exception as exc:
                emit("deny", f"Push blocked: failed to run linter check ({exc}).")
    emit("allow")

if tool_name in ("Edit", "Write", "MultiEdit"):
    target_path = str(tool_input.get("file_path") or "").replace("\\", "/")
    chunks = []
    for key in ("content", "new_string"):
        if isinstance(tool_input.get(key), str):
            chunks.append(tool_input[key])
    edits = tool_input.get("edits")
    if isinstance(edits, list):
        for e in edits:
            if isinstance(e, dict) and isinstance(e.get("new_string"), str):
                chunks.append(e["new_string"])
    combined = "\n".join(chunks)

    if target_path:
        if target_path.endswith(".kt") and combined:
            if MULTILINE_COMMENT_PATTERN.search(combined) or has_consecutive_slash_comments(combined):
                emit("deny", COMMENT_REASON)
            if "/feature/" in target_path and "/ui/" in target_path:
                raw_match = RAW_MATERIAL_IMPORT_PATTERN.search(combined)
                if raw_match:
                    emit(
                        "deny",
                        f"Raw Material3 '{raw_match.group(1)}' is forbidden in feature UI. Reuse :core:ui App* wrapper (see AGENTS.md).",
                    )
        skip_scan = any(marker in target_path for marker in DOCS_OR_HOOKS_SKIP_CONTENT_SCAN)
        if not skip_scan and combined:
            for pat in SECRET_PATTERNS:
                if re.search(pat, combined):
                    emit("deny", "Potential hardcoded secret detected. Use local.properties or environment config.")
            if SUPPRESS_PATTERN.search(combined) or INLINE_BYPASS_PATTERN.search(combined):
                emit("deny", "Adding guardrail suppression/bypass annotations is forbidden. Fix the violation.")
        for p in PROTECTED_PARTS:
            if p in target_path:
                emit(
                    "ask",
                    f"Protected guardrail file ({p}). Confirm only if a maintainer explicitly requested this change.",
                )

emit("allow")
