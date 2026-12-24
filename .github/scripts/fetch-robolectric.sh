#!/usr/bin/env bash
# Puts Robolectric's Android jar in the local Maven repository, retrying when a server is busy.
set -euo pipefail

version="$1"
name="android-all-instrumented"
path="org/robolectric/$name/$version"
target="$HOME/.m2/repository/$path"
mirrors=(
  "https://maven-central.storage-download.googleapis.com/maven2"
  "https://repo.maven.apache.org/maven2"
)

mkdir -p "$target"
for file in "$name-$version.pom" "$name-$version.jar"; do
  [[ -s "$target/$file" ]] && continue
  for mirror in "${mirrors[@]}"; do
    if curl --fail --location --silent --show-error --retry 5 --retry-all-errors \
      --output "$target/$file.part" "$mirror/$path/$file"; then
      mv "$target/$file.part" "$target/$file"
      break
    fi
  done
  [[ -s "$target/$file" ]] || { echo "Could not download $file" >&2; exit 1; }
done
