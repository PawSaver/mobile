#!/usr/bin/env python3
import json
import subprocess
import sys

try:
    payload = json.load(sys.stdin)
except Exception:
    print("{}")
    sys.exit(0)

if payload.get("continuationActive") is True:
    print("{}")
    sys.exit(0)

if payload.get("terminationReason") != "NO_TOOL_CALL":
    print("{}")
    sys.exit(0)

cwd = payload.get("cwd") or ""
if not cwd:
    print("{}")
    sys.exit(0)

try:
    status = subprocess.run(
        ["git", "-C", cwd, "status", "--porcelain"],
        capture_output=True,
        text=True,
        timeout=10,
    )
    if status.returncode != 0:
        print("{}")
        sys.exit(0)
except Exception:
    print("{}")
    sys.exit(0)

relevant = any(
    line.strip().endswith((".kt", ".kts", "strings.xml"))
    for line in status.stdout.splitlines()
)
if not relevant:
    print("{}")
    sys.exit(0)

try:
    check = subprocess.run(
        ["./gradlew", "verifyModuleDependencies", "verifyGuardrailHygiene", "--quiet"],
        cwd=cwd,
        capture_output=True,
        text=True,
        timeout=50,
    )
except Exception:
    print("{}")
    sys.exit(0)

if check.returncode != 0:
    output = (check.stderr or check.stdout or "").strip()
    if len(output) > 1200:
        output = output[-1200:]
    print(json.dumps({
        "decision": "continue",
        "reason": (
            "PawSaver guardrail checks failed on your edits. "
            "Fix all violations and run ./gradlew guardrailsCheck before finishing:\n"
            + output
        ),
    }))
    sys.exit(0)

print("{}")
