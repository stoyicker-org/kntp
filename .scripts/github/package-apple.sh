#!/usr/bin/env bash
set -euo pipefail
[[ "$VERSION" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]
cp -R kntp/build/XCFrameworks/release/KNTP.xcframework .
cp LICENSE NOTICE KNTP.xcframework/
python3 .scripts/github/check-apple.py
ditto -c -k --keepParent KNTP.xcframework KNTP.xcframework.zip
CHECKSUM=$(swift package compute-checksum KNTP.xcframework.zip)
export CHECKSUM
python3 - <<'PY'
from pathlib import Path
import os
import re

manifest = Path("Package.swift")
text = manifest.read_text()
version = os.environ["VERSION"]
checksum = os.environ["CHECKSUM"]
if not re.fullmatch("[0-9a-f]{64}", checksum):
    raise ValueError("Invalid checksum")
url = f'https://github.com/{os.environ["GITHUB_REPOSITORY"]}/releases/download/{version}/KNTP.xcframework.zip'
local = 'path: "KNTP.xcframework"'
if text.count(local) != 1:
    raise ValueError("Expected one local SwiftPM target")
manifest.write_text(text.replace(local, f'url: "{url}", checksum: "{checksum}"'))
PY
swift package dump-package >/dev/null
