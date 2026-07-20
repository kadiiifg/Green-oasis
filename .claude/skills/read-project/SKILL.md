---
name: read-project
description: Read all files in the current project (list and display contents).
---
# Read Project Skill

## Overview
This skill lists every file in the repository (excluding version‑control metadata) and outputs each file's content. It is useful for a future agent that wants a quick snapshot of the whole code‑base.

## Usage
Run the skill with no arguments:

```
/read-project
```

The driver script will:

1. Recursively find all files under the repository root (skipping `.git`).
2. For each file, print a header line `=== <relative‑path> ===`.
3. Output the file's content.

## Prerequisites
The driver is a Bash script; the environment already provides `bash`, `find`, and `cat`. No extra dependencies are required.

## Driver
The script is located at `driver.sh` inside this skill directory.
