# networktime

A Kotlin multiplatform implementation of an SNTP client.

## Importing

<details open>
<summary><b>Gradle</b></summary>

```kotlin
repositories {
  mavenCentral()
}

dependencies {
  implementation("com.tidal.networktime:networktime:$VERSION")
}
```

</details>

<details open>
<summary><b>Swift Package Manager</b></summary>

```swift
dependencies: [
    .package(
        url: "https://github.com/tidal-music/networktime.git",
        .upToNextMajor(from: "$VERSION")
      )
]
```

If you plan to use this tool from Objective-C, all public API symbols are prefixed with TNT (for
TidalNetworkTime) to avoid naming conflicts.

</details>

Version numbers can be found under [Releases](https://github.com/tidal-music/networktime/releases).

## Usage

Create your `SNTPClient` via its constructor. Its API allows you to toggle synchronization (starts
off) and to retrieve the time based on the latest successful synchronization.

The nullable property `epochTime` retrieves the aforementioned time will return `null` if no
synchronization has occurred successfully during the lifetime of the process and no backup file has
been specified for the `SNTPClient` instance or said file contains no valid prior synchronization
data.

As an alternative, the `blockingEpochTime` method can be used to suspend the caller until a valid
synchronization or backup restoration occurs to avoid a nullable return type.
