#!/usr/bin/env bash
set -euo pipefail
file=.github/rulesets/main.json
endpoint=repos/stoyicker/kntp/rulesets
name=$(jq -r .name "$file")
id=$(gh api --paginate "$endpoint?includes_parents=false" |
  jq -r --arg name "$name" '.[] | select(.name == $name) | .id')
if [[ -n $id ]]; then
  gh api -X PUT "$endpoint/$id" --input "$file"
else
  gh api -X POST "$endpoint" --input "$file"
fi
