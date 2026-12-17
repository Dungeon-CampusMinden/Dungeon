#!/usr/bin/env bash
# Builds the release text of one game and prints it to stdout.
# Usage: doc/release/render-notes.sh <Game> <tag> <ref>,
#   e.g. doc/release/render-notes.sh MorphCo morph-co-v1.0.4 "$GITHUB_SHA"
# Replaces the lines {{INSTALL_DE}} and {{INSTALL_EN}} in doc/release/<Game>.md with install.de.md
# and install.en.md, then {{GAME}} with the file name of the game, {{TAG}} (download links) with the
# tag and {{REF}} (screenshot links) with the commit or branch that holds doc/release/.
# Before the first release of a game there is no doc/release/<Game>/assets.png; the guide then
# leaves out that screenshot of the download list, and the colon before it becomes a full stop.
set -euo pipefail

dir="$(dirname "$0")"
game="$1"
tag="$2"
ref="$3"
assets=0
[ -f "$dir/$game/assets.png" ] && assets=1

awk -v dir="$dir" '
  /^\{\{INSTALL_DE\}\}$/ { while ((getline line < (dir "/install.de.md")) > 0) print line; next }
  /^\{\{INSTALL_EN\}\}$/ { while ((getline line < (dir "/install.en.md")) > 0) print line; next }
  { print }
' "$dir/$game.md" | sed -e "s/{{GAME}}/$game/g" -e "s/{{TAG}}/$tag/g" -e "s/{{REF}}/$ref/g" |
  awk -v assets="$assets" '
    { line[NR] = $0 }
    !assets && /\/assets\.png\)$/ {
      skip[NR] = 1
      for (j = NR - 1; j > 0 && line[j] == ""; j--) skip[j] = 1
      sub(/:$/, ".", line[j])
    }
    END { for (i = 1; i <= NR; i++) if (!skip[i]) print line[i] }
  '
