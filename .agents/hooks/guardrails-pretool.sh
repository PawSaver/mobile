#!/usr/bin/env python3
import json
import os
import re
import subprocess
import sys

try:
    payload = json.load(sys.stdin)
except Exception:
    print(json.dumps({"decision": "allow"}))
    sys.exit(0)

tool_call = payload.get("toolCall") or {}
tool_name = str(tool_call.get("name", "")).lower()
args = tool_call.get("args") or {}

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
    out = {"decision": decision}
    if reason:
        out["reason"] = reason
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


if "command" in tool_name:
    cmd = str(args.get("CommandLine") or args.get("command") or "")
    for pat, msg in DANGEROUS_CMD_PATTERNS:
        if re.search(pat, cmd):
            emit("deny", msg)
    if re.search(r"\b(rm|unlink|truncate)\b", cmd):
        for p in PROTECTED_PARTS:
            if p in cmd:
                emit("deny", f"Deleting or truncating protected guardrail file ({p}) is forbidden.")
    if re.search(r"\bgit\s+push\b", cmd):
        repo_dir = str(payload.get("cwd") or "")
        if not repo_dir:
            ws = payload.get("workspacePaths") or []
            repo_dir = str(ws[0]) if ws else os.getcwd()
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

target_path = str(args.get("Path") or args.get("TargetFile") or args.get("path") or "").replace("\\", "/")
chunks = []
for key in ("Content", "Replacement", "content", "new_string"):
    if key in args and isinstance(args[key], str):
        chunks.append(args[key])
edits = args.get("Edits") or args.get("edits")
if isinstance(edits, list):
    for e in edits:
        if isinstance(e, dict):
            for key in ("Replacement", "replacement", "new_string"):
                if isinstance(e.get(key), str):
                    chunks.append(e[key])
combined_content = "\n".join(chunks)

if target_path:
    if target_path.endswith(".kt") and combined_content:
        if MULTILINE_COMMENT_PATTERN.search(combined_content) or has_consecutive_slash_comments(combined_content):
            emit("deny", COMMENT_REASON)
        if "/feature/" in target_path and "/ui/" in target_path:
            raw_match = RAW_MATERIAL_IMPORT_PATTERN.search(combined_content)
            if raw_match:
                emit(
                    "deny",
                    f"Raw Material3 '{raw_match.group(1)}' is forbidden in feature UI. Reuse :core:ui App* wrapper (see AGENTS.md).",
                )

    skip_scan = any(marker in target_path for marker in DOCS_OR_HOOKS_SKIP_CONTENT_SCAN)
    if not skip_scan and combined_content:
        for pat in SECRET_PATTERNS:
            if re.search(pat, combined_content):
                emit("deny", "Potential hardcoded secret detected. Use local.properties or environment config.")
        if SUPPRESS_PATTERN.search(combined_content) or INLINE_BYPASS_PATTERN.search(combined_content):
            emit("deny", "Adding guardrail suppression/bypass annotations is forbidden. Fix the underlying violation.")

    for p in PROTECTED_PARTS:
        if p in target_path:
            emit(
                "force_ask",
                f"Protected guardrail file ({p}). Confirm only if a maintainer explicitly requested modifying guardrails.",
            )

emit("allow")
