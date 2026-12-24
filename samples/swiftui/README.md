# KNTP for iOS

The SwiftUI app imports the local SwiftPM product `KNTP`. It runs on iOS 16
or later. On an Apple silicon Mac, prepare the binary from the repository root
before opening Xcode. Repeat after changing Kotlin code.

```sh
./gradlew -PswiftPackage -Pversion=1.0.0 :kntp:assembleKNTPCoreReleaseXCFramework
ditto kntp/build/XCFrameworks/release/KNTPCore.xcframework KNTPCore.xcframework
open samples/swiftui/Clock.xcodeproj
```

Run the Clock scheme on an iPhone simulator. Compare both UTC clocks and
their offset. Blocking sample internet access pauses SNTP, the only network
traffic the app initiates. The clock keeps using its last estimate. Allowing
access resumes polling only if synchronization is enabled.
