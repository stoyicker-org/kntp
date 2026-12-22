// swift-tools-version:5.9
// Modified by kntp contributors.
import PackageDescription

let package = Package(
  name: "KNTP",
  platforms: [.iOS(.v12), .tvOS(.v12), .macOS(.v11)],
  products: [
    .library(name: "KNTP", targets: ["KNTP"]),
    .library(name: "KNTPMilliseconds", targets: ["KNTPMilliseconds"])
  ],
  targets: [
    .binaryTarget(name: "KNTPCore", path: "KNTPCore.xcframework"),
    .target(
      name: "KNTPMilliseconds",
      dependencies: ["KNTPCore"],
      linkerSettings: [.linkedFramework("Network"), .linkedFramework("CFNetwork")]
    ),
    .target(name: "KNTP", dependencies: ["KNTPMilliseconds"]),
    .testTarget(name: "KNTPMillisecondsTests", dependencies: ["KNTPMilliseconds"]),
    .testTarget(name: "KNTPTests", dependencies: ["KNTP"])
  ]
)
