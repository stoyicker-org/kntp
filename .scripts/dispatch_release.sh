#!/bin/bash
set -euo pipefail

usage() {
  echo "Usage: $0 -v <version>" >&2
  exit 1
}

VERSION=""

if [ -n "$(git status --porcelain)" ]; then
  echo "Cannot tag from a dirty working tree"
  exit 1
fi

while getopts ":v:" opt; do
  case $opt in
  v)
    VERSION=$OPTARG
    ;;
  \?)
    echo "Invalid option: -$OPTARG" >&2
    exit 1
    ;;
  *)
    usage
    ;;
  esac
done

if ! [[ "$VERSION" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
  usage
fi

FILE_CHANGELOG="changelog/$VERSION"
if [ ! -f "$FILE_CHANGELOG" ]; then
  echo "Changelog file $FILE_CHANGELOG missing"
  exit 1
fi

git fetch origin main --tags
git merge-base --is-ancestor HEAD origin/main || {
  echo "Release commit must be on main" >&2
  exit 1
}
TAG="${VERSION}-dispatch"
git tag "$TAG" HEAD -m "Release dispatch for $VERSION"
git push origin "refs/tags/$TAG"
