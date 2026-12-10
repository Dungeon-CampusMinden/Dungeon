#!/usr/bin/env bash
# Builds the release text of one game and prints it to stdout.
# Usage: doc/release/render-notes.sh <Game> <tag>, e.g. doc/release/render-notes.sh MorphCo morph-co-v1.0.4
# Replaces the lines {{INSTALL_DE}} and {{INSTALL_EN}} in doc/release/<Game>.md with install.de.md
# and install.en.md, then {{GAME}} with the file name of the game and {{TAG}} with the tag.
set -euo pipefail

dir="$(dirname "$0")"
game="$1"
tag="$2"

awk -v dir="$dir" '
  /^\{\{INSTALL_DE\}\}$/ { while ((getline line < (dir "/install.de.md")) > 0) print line; next }
  /^\{\{INSTALL_EN\}\}$/ { while ((getline line < (dir "/install.en.md")) > 0) print line; next }
  { print }
' "$dir/$game.md" | sed -e "s/{{GAME}}/$game/g" -e "s/{{TAG}}/$tag/g"
