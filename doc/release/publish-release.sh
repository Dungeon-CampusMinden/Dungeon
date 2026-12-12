#!/usr/bin/env bash
# Publishes the freshly built files of one game as a GitHub release. Called by the deploy job of
# .github/workflows/build<Game>.yml from the folder that holds the downloaded artifacts.
# Usage: doc/release/publish-release.sh <Game> <tag prefix> <title>,
#   e.g. doc/release/publish-release.sh MorphCo morph-co-v1.0. "Morph & Co. KG: ..."
# Environment: MODE (new or update), RELEASE_TAG (optional, update only), GITHUB_SHA,
# GITHUB_RUN_NUMBER and GITHUB_STEP_SUMMARY (set by GitHub Actions). In both modes the screenshots in
# the text link to GITHUB_SHA, since an older tag may not contain doc/release/.
#
# new:    creates a draft release <tag prefix><run number> at GITHUB_SHA with the text from
#         render-notes.sh.
# update: replaces files and text of the release RELEASE_TAG, or of the newest release of the game
#         (by creation date, drafts included) if RELEASE_TAG is empty. Tag and source code archive
#         keep pointing at the old commit, the version number stays the same, and the files go
#         straight into the release even if it is already published.
set -euo pipefail

dir="$(dirname "$0")"
game="$1"
prefix="$2"
title="$3"
notes="$(mktemp)"

case "$MODE" in
  new)
    tag="$prefix$GITHUB_RUN_NUMBER"
    "$dir/render-notes.sh" "$game" "$tag" "$GITHUB_SHA" > "$notes"
    gh release create "$tag" *.jar *.zip *.tar.gz \
      --target "$GITHUB_SHA" \
      --title "$title" \
      --notes-file "$notes" \
      --draft=true \
      --prerelease=false
    ;;
  update)
    pattern="^${prefix//./\\.}[0-9]+$"
    tags="$(gh release list --limit 1000 --json tagName,createdAt \
      | jq -r --arg p "$pattern" 'map(select(.tagName | test($p))) | sort_by(.createdAt) | reverse | .[].tagName')"
    if [[ -z "${RELEASE_TAG:-}" ]]; then
      tag="$(head -n 1 <<< "$tags")"
      if [[ -z "$tag" ]]; then
        echo "No release of $game found (tag pattern $pattern)." >&2
        exit 1
      fi
    elif grep -qxF "$RELEASE_TAG" <<< "$tags"; then
      tag="$RELEASE_TAG"
    else
      echo "No release of $game with tag $RELEASE_TAG (tag pattern $pattern)." >&2
      exit 1
    fi
    "$dir/render-notes.sh" "$game" "$tag" "$GITHUB_SHA" > "$notes"
    cat >> "$notes" << EOF

---

_Die Dateien dieses Releases wurden am $(date -u +%Y-%m-%d) aus Commit ${GITHUB_SHA:0:7} neu gebaut. Das Quellcode-Archiv entspricht weiter dem Stand des Tags \`$tag\`._

_The files of this release were rebuilt on $(date -u +%Y-%m-%d) from commit ${GITHUB_SHA:0:7}. The source code archive still matches the tag \`$tag\`._
EOF
    gh release upload "$tag" *.jar *.zip *.tar.gz --clobber
    gh release edit "$tag" --notes-file "$notes"
    ;;
  *)
    echo "Unknown mode $MODE, expected new or update." >&2
    exit 1
    ;;
esac

url="$(gh release view "$tag" --json url --jq .url)"
echo "Mode \`$MODE\`, tag \`$tag\`: $url" >> "$GITHUB_STEP_SUMMARY"
