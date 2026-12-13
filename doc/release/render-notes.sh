#!/usr/bin/env bash
# Builds the release text of one game and prints it to stdout.
# Usage: doc/release/render-notes.sh <Game> <tag> <ref>,
#   e.g. doc/release/render-notes.sh MorphCo morph-co-v1.0.4 "$GITHUB_SHA"
# Replaces the lines {{INSTALL_DE}} and {{INSTALL_EN}} in doc/release/<Game>.md with install.de.md
# and install.en.md, then {{GAME}} with the file name of the game, {{TAG}} (download links) with the
# tag and {{REF}} (screenshot links) with the commit or branch that holds doc/release/.
# Drops screenshot lines whose file is missing under doc/release/ (e.g. assets.png before the first
# release of a game); a colon that introduced the screenshot becomes a full stop.
set -euo pipefail

dir="$(dirname "$0")"
game="$1"
tag="$2"
ref="$3"

awk -v dir="$dir" '
  /^\{\{INSTALL_DE\}\}$/ { while ((getline line < (dir "/install.de.md")) > 0) print line; next }
  /^\{\{INSTALL_EN\}\}$/ { while ((getline line < (dir "/install.en.md")) > 0) print line; next }
  { print }
' "$dir/$game.md" | sed -e "s/{{GAME}}/$game/g" -e "s/{{TAG}}/$tag/g" -e "s/{{REF}}/$ref/g" |
  awk -v dir="$dir" '
    function missing(text,    at, file, probe) {
      if (text !~ /^!\[.*\]\(.*\.png\)$/ || (at = index(text, "/doc/release/")) == 0) return 0
      file = dir "/" substr(text, at + 13, length(text) - at - 13)
      probe = (getline tmp < file)
      close(file)
      return probe < 0
    }
    { line[NR] = $0 }
    END {
      for (i = 1; i <= NR; i++) {
        if (!missing(line[i])) continue
        skip[i] = 1
        if (line[i + 1] == "") skip[i + 1] = 1
        for (j = i - 1; j > 0 && line[j] == ""; j--) {}
        if (j > 0) sub(/:$/, ".", line[j])
      }
      for (i = 1; i <= NR; i++) if (!skip[i]) print line[i]
    }
  '
