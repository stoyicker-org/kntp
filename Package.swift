// swift-tools-version:5.9
// Modified for kntp from TIDAL NetworkTime.
import PackageDescription

let package = Package(
  name: "KNTP",
  products: [.library(name: "KNTP", targets: ["KNTP"])],
  targets: [.binaryTarget(name: "KNTP", path: "KNTP.xcframework")]
)
