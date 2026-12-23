#!/usr/bin/env sh
# Writes <dir>/expected.txt: what Rome 2.1.2 (with jsoup for text) reads from each file in
# <dir>/corpus, for fixtures/ and, when there, fixtures/local/.
set -eu
here=$(cd "$(dirname "$0")/.." && pwd)
for dir in "$here/fixtures" "$here/fixtures/local"; do
  [ -d "$dir/corpus" ] || continue
  ctx=$(mktemp -d)
  cp "$here/tools/rome/Main.java" "$here/tools/rome/Dockerfile" "$ctx/"
  cp -r "$dir/corpus" "$ctx/corpus"
  docker build -q -t blood-feed-rome-tool "$ctx" >/dev/null
  rm -rf "$ctx"
  docker run --rm blood-feed-rome-tool 2>/dev/null > "$dir/expected.txt"
  echo "$dir: $(wc -l < "$dir/expected.txt") lines"
done
