# kntp compatibility policy

These are library targets. A sample app can require a newer runtime.

| Publication | Minimum runtime goal | Architectures |
| --- | --- | --- |
| JVM | Java 8 bytecode | Standard JVM |
| Android | API 21 | AAR, no bundled native libraries |
| Linux | Kotlin/Native with glibc | x86_64 and arm64 |
| iOS | 12 on device, 14 on Apple silicon simulator | arm64 devices, arm64 and x86_64 simulators |
| tvOS | 12 on device, 14 on Apple silicon simulator | arm64 devices, arm64 and x86_64 simulators |
| macOS | 11 | arm64 and x86_64 |

The minimums are release requirements. Passing compile checks alone does not
demonstrate runtime support. Test on the oldest available and latest runtimes
before claiming a new minimum. Keep Intel artifacts until their removal is
announced in release notes and shipped in a major release. Changing a minimum
OS or JVM requirement also requires a major release. Record a replacement or
last compatible release for consumers.

Check each native dependency's published variants before changing versions.
Build on Apple silicon for Apple platforms. A single XCFramework contains all
Apple slices and each Swift compiler imports the same archive.

## SwiftPM

The single `KNTP` product uses Swift `Duration` and requires iOS 16, tvOS 16
or macOS 13. The Apple minimums in the table apply to Kotlin/Native and
the underlying framework. CI checks the binary deployment metadata against
those minimums and compiles the Swift API at the SwiftPM minimums.
