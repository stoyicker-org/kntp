// swift-tools-version:5.9
// Modified by kntp contributors.
import PackageDescription

let package = Package(
  name: "KNTP",
  products: [.library(name: "KNTP", targets: ["KNTP"])],
  targets: [.binaryTarget(name: "KNTP", path: "KNTP.xcframework")]
)
