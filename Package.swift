// swift-tools-version:5.9
// Modified by kntp contributors.
import PackageDescription

let package = Package(
  name: "KNTP",
  platforms: [.iOS(.v16), .tvOS(.v16), .macOS(.v13)],
  products: [.library(name: "KNTP", targets: ["KNTP"])],
  targets: [
    .binaryTarget(name: "KNTPCore", path: "KNTPCore.xcframework"),
    .target(
      name: "KNTP",
      dependencies: ["KNTPCore"],
      linkerSettings: [.linkedFramework("Network"), .linkedFramework("CFNetwork")]
    ),
    .testTarget(name: "KNTPTests", dependencies: ["KNTP"])
  ]
)
