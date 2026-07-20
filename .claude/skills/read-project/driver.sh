#!/usr/bin/env bash
# driver.sh – list and output every file in the repository (excluding .git)
# Relative to the skill directory (which is inside the project root).

# Determine the repository root (parent directory of this script's .claude folder)
REPO_ROOT=$(git rev-parse --show-toplevel 2>/dev/null || echo ".")
cd "$REPO_ROOT"

# Find all regular files, exclude .git directory and other common VCS artifacts.
find . -type f \( -path "./.git/*" -o -path "./.claude/*" \) -prune -o -print0 | while IFS= read -r -d '' file; do
  echo "=== $file ==="
  # Use cat -n to show line numbers (optional)
  cat "$file"
  echo
done
