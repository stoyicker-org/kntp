#!/bin/bash
# Modified by kntp contributors.
set -e

XCODEBUILD_VERSIONS=("15.1" "15.4")

for XCODEBUILD_VERSION in "${XCODEBUILD_VERSIONS[@]}"
do
  sudo xcode-select -s /Applications/Xcode_"$XCODEBUILD_VERSION".app
  ./gradlew kntp:clean kntp:assembleKNTPReleaseXCFramework
  mv kntp/build/XCFrameworks/release/KNTP.xcframework KNTP-xcodebuild-"$XCODEBUILD_VERSION".xcframework
  git add -A -f
  git commit -m "XCFramework generation for version $TAG (xcodebuild $XCODEBUILD_VERSION)"
done
