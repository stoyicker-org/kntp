# kntp compatibility policy

These are library targets. A sample app can require a newer runtime.

| Publication | Minimum runtime goal | Architectures |
| --- | --- | --- |
| JVM | Java 8 bytecode | Standard JVM |
| Android | API 21 | AAR, no bundled native libraries |
| Linux | Kotlin/Native with glibc | x86_64 and arm64 |
| iOS | 12 on device, 14 on Apple silicon simulator | arm64 devices, arm64 and x86_64 simulators |
| tvOS | 12 on device, 14 on Apple silicon simulator | arm64 devices and simulators |
| macOS | 11 | arm64 |

The minimums are release requirements. Passing compile checks alone does not
demonstrate runtime support. Test on the oldest available and latest runtimes
before claiming a new minimum. Keep Intel artifacts until their removal is
announced in release notes and shipped in a major release. Changing a minimum
OS or JVM requirement also requires a major release. Record a replacement or
last compatible release for consumers.

Check each native dependency's published variants before changing versions.
Build on Apple silicon for Apple platforms. A single XCFramework contains all
Apple slices and each Swift compiler imports the same archive.

## Kotlin 2.5 preview

This branch is for the next major version only. The compiler rejects the
Intel macOS and Intel tvOS simulator targets. Use the Kotlin 2.4.21 line for
those architectures. The Intel iOS simulator target remains enabled.
