// swift-tools-version:5.9
// Modified for kntp from TIDAL NetworkTime.
// The swift-tools-version declares the minimum version of Swift required to build this package.

import Foundation
import PackageDescription

#if swift(>=5.10)
  let xcodeBuildVersion = "15.4"
#elseif swift(>=5.9)
  let xcodeBuildVersion = "15.1"
#else
  fatalError("This version of Swift is unsupported (too old).")
#endif

let package = Package(
  name: "KNTP",
  products: [
    .library(
      name: "KNTP",
      targets: ["KNTP"]
    ),
  ],
  targets: [
    .binaryTarget(
      name: "KNTP",
      path: "KNTP-xcodebuild-" + xcodeBuildVersion + ".xcframework"
    ),
  ]
)

extension Target.Dependency {
  static let kntp = byName(name: "KNTP")
}
