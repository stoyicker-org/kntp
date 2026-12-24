#!/usr/bin/env bash
set -euo pipefail
[[ "$VERSION" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]
cp -R kntp/build/XCFrameworks/release/KNTPCore.xcframework .
cp LICENSE NOTICE KNTPCore.xcframework/
python3 .scripts/github/check-apple.py
swift test
# Build against the local package before pinning the release URL.
xcodebuild -project samples/swiftui/Clock.xcodeproj -scheme Clock \
  -destination "generic/platform=iOS Simulator" CODE_SIGNING_ALLOWED=NO build
ditto -c -k --keepParent KNTPCore.xcframework KNTPCore.xcframework.zip
CHECKSUM=$(swift package compute-checksum KNTPCore.xcframework.zip)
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
url = f'https://github.com/{os.environ["GITHUB_REPOSITORY"]}/releases/download/{version}/KNTPCore.xcframework.zip'
local = 'path: "KNTPCore.xcframework"'
if text.count(local) != 1:
    raise ValueError("Expected one local SwiftPM target")
manifest.write_text(text.replace(local, f'url: "{url}", checksum: "{checksum}"'))
PY
swift package dump-package >/dev/null
