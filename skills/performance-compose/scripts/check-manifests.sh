#!/usr/bin/env bash
# Validate plugin/extension manifests (Claude Code, Codex, Gemini CLI) and skills layout.
# Usage: ./scripts/check-manifests.sh   (bash + python3 stdlib only)
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."

python3 - <<'PY'
import json, os, re, sys

NAME = "performance-compose-skills"
SCHEMA = "https://agent-plugins.org/schemas/1.0.0/plugin.schema.json"
errors = []
warnings = []

def err(msg):
    errors.append(msg)

def warn(msg):
    warnings.append(msg)

def load(path):
    """Load a manifest; return a dict, or None after recording an error."""
    if not os.path.isfile(path):
        err(f"{path}: file is missing")
        return None
    try:
        with open(path, encoding="utf-8") as f:
            data = json.load(f)
    except ValueError as e:
        err(f"{path}: invalid JSON ({e})")
        return None
    if not isinstance(data, dict):
        err(f"{path}: expected a JSON object")
        return None
    return data

def plugin_entries(path, manifest):
    """Return the marketplace `plugins` list (non-empty, objects only) or None."""
    entries = manifest.get("plugins")
    if not isinstance(entries, list) or not entries:
        err(f"{path}: 'plugins' must be a non-empty list")
        return None
    if not all(isinstance(e, dict) for e in entries):
        err(f"{path}: every 'plugins' entry must be a JSON object")
        return None
    return entries

def find_entry(path, entries):
    entry = next((e for e in entries if e.get("name") == NAME), None)
    if entry is None:
        err(f"{path}: no plugin entry named {NAME!r}")
    return entry

CLAUDE_PLUGIN = ".claude-plugin/plugin.json"
CLAUDE_MARKET = ".claude-plugin/marketplace.json"
CODEX_MARKET = ".agents/plugins/marketplace.json"

claude = load(CLAUDE_PLUGIN)
market = load(CLAUDE_MARKET)
codex = load("plugin.json")
gemini = load("gemini-extension.json")
agents = load(CODEX_MARKET)

market_entry = None
if market is not None:
    entries = plugin_entries(CLAUDE_MARKET, market)
    if entries is not None:
        market_entry = find_entry(CLAUDE_MARKET, entries)

agents_entry = None
if agents is not None:
    entries = plugin_entries(CODEX_MARKET, agents)
    if entries is not None:
        agents_entry = find_entry(CODEX_MARKET, entries)

versions = {}
def ver(label, v):
    if v is None:
        err(f"{label}: version is missing")
    elif not isinstance(v, str) or not v.strip():
        err(f"{label}: version must be a non-empty string")
    else:
        versions[label] = v

if claude is not None: ver(f"{CLAUDE_PLUGIN} version", claude.get("version"))
if market is not None: ver(f"{CLAUDE_MARKET} version", market.get("version"))
if market_entry is not None: ver(f"{CLAUDE_MARKET} plugins[{market['plugins'].index(market_entry)}].version", market_entry.get("version"))
if codex is not None: ver("plugin.json version", codex.get("version"))
if gemini is not None: ver("gemini-extension.json version", gemini.get("version"))
if len(set(versions.values())) > 1:
    err("version mismatch: " + ", ".join(f"{k}={v}" for k, v in versions.items()))

names = {}
if claude is not None: names[CLAUDE_PLUGIN] = claude.get("name")
if market is not None: names[CLAUDE_MARKET] = market.get("name")
if codex is not None: names["plugin.json"] = codex.get("name")
if gemini is not None: names["gemini-extension.json"] = gemini.get("name")
if agents is not None: names[CODEX_MARKET] = agents.get("name")
for k, v in names.items():
    if v != NAME:
        err(f"{k}: name is {v!r}, expected {NAME!r}")

descriptions = {}
for label, m in ((CLAUDE_PLUGIN, claude), ("plugin.json", codex), ("gemini-extension.json", gemini)):
    if m is None:
        continue
    d = m.get("description")
    if not isinstance(d, str) or not d.strip():
        err(f"{label}: description is missing or not a non-empty string")
    else:
        descriptions[label] = d
if len(set(descriptions.values())) > 1:
    # Advisory only: platform-specific wording is allowed, but drift is worth a look.
    warn("description mismatch: " + ", ".join(descriptions))

if codex:
    if codex.get("$schema") != SCHEMA:
        err(f"plugin.json: $schema must be {SCHEMA}")
    if "skills" in codex:
        err("plugin.json: must not define 'skills' (portable packages discover root skills/)")

if agents_entry is not None:
    entry = agents_entry
    src = entry.get("source")
    src = src if isinstance(src, dict) else {}
    if src.get("path") != "./":
        err(f"{CODEX_MARKET}: source.path is {src.get('path')!r}, expected './'")
    pol = entry.get("policy")
    pol = pol if isinstance(pol, dict) else {}
    for key in ("installation", "authentication"):
        if not pol.get(key):
            err(f"{CODEX_MARKET}: policy.{key} is missing")
    if not entry.get("category"):
        err(f"{CODEX_MARKET}: category is missing")

if gemini is not None:
    ctx = gemini.get("contextFileName")
    if ctx != "AGENTS.md":
        err(f"gemini-extension.json: contextFileName is {ctx!r}, expected 'AGENTS.md'")
    elif not os.path.isfile(ctx):
        err(f"gemini-extension.json: contextFileName {ctx!r} does not exist")

if not os.path.isdir("skills"):
    err("skills/: directory is missing")
else:
    for d in sorted(os.listdir("skills")):
        skill_dir = os.path.join("skills", d)
        if d == "_shared" or not os.path.isdir(skill_dir):
            continue
        sk = os.path.join(skill_dir, "SKILL.md")
        if not os.path.isfile(sk):
            err(f"{sk}: file is missing")
            continue
        with open(sk, encoding="utf-8") as f:
            text = f.read()
        m = re.match(r"---\s*\n(.*?)\n---", text, re.S)
        n = re.search(r"^name:\s*(\S+)\s*$", m.group(1), re.M) if m else None
        if not n:
            err(f"{sk}: frontmatter 'name' is missing")
        elif n.group(1).strip("\"'") != d:
            err(f"{sk}: frontmatter name {n.group(1)!r} does not match directory {d!r}")

if not errors and not versions:
    err("no versions found")
for w in warnings:
    print(f"check-manifests: warning: {w}", file=sys.stderr)
if errors:
    print("check-manifests: FAILED", file=sys.stderr)
    for e in errors:
        print(f"  - {e}", file=sys.stderr)
    sys.exit(1)
print("check-manifests: OK (version " + next(iter(versions.values())) + ")")
PY
