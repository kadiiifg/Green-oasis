#!/usr/bin/env bash
# driver.sh – clean build artifacts from the repository
# This script is invoked by the `/clean-project` skill.

set -euo pipefail

# Determine repository root (fallback to current dir if not a git repo)
if command -v git >/dev/null 2>&1; then
  REPO_ROOT=$(git rev-parse --show-toplevel 2>/dev/null || echo ".")
else
  REPO_ROOT="."
fi

cd "$REPO_ROOT"

echo "Cleaning project at: $REPO_ROOT"

# 1️⃣ Run Maven clean in every module (if Maven is available)
if command -v mvn >/dev/null 2>&1; then
  echo "Running 'mvn clean' in each module..."
  # Find every pom.xml and execute mvn clean in its directory
  find . -type f -name pom.xml -print0 | while IFS= read -r -d '' pom; do
    MOD_DIR=$(dirname "$pom")
    echo "Cleaning Maven module: $MOD_DIR"
    (cd "$MOD_DIR" && mvn clean -q)
  done
else
  echo "Maven not found – skipping 'mvn clean' step."
fi

# 2️⃣ Delete any leftover 'target' directories (fallback)
echo "Removing residual 'target' directories..."
find . -type d -name target -prune -exec rm -rf {} +

# 3️⃣ Optionally delete other common build directories (e.g., out, build)
# Uncomment the following lines if your project generates such folders.
# echo "Removing 'out' directories..."
# find . -type d -name out -prune -exec rm -rf {} +
# echo "Removing 'build' directories..."
# find . -type d -name build -prune -exec rm -rf {} +

echo "✅ Project clean completed."
