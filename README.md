<!-- Modified by kntp contributors. -->
# kntp

A Kotlin multiplatform implementation of an SNTP client.

## Importing

<details open>
<summary><b>Gradle</b></summary>

```kotlin
repositories {
  mavenCentral()
}

dependencies {
  implementation("io.github.stoyickerorg.kntp:kntp:$VERSION")
}
```

</details>

<details open>
<summary><b>Swift Package Manager</b></summary>

```swift
dependencies: [
    .package(
        url: "https://github.com/stoyickerorg/kntp.git",
        .upToNextMajor(from: "$VERSION")
      )
]
```

The Swift module and Objective-C prefix are `KNTP`.

</details>

Version numbers can be found under [Releases](https://github.com/stoyickerorg/kntp/releases).

## Usage

Create your `SNTPClient` via its constructor. Its API allows you to toggle synchronization (starts
Construct `SNTPClient(NTPServer("time.google.com"))` with synchronization off.
Call `enableSynchronization()` to start polling and `disableSynchronization()` to stop.
Read `client.currentEpochTime` for the latest estimate or null. In a coroutine,
`client.epochTime()` suspends until a backup or network result is available.
Use a timeout if the device may stay offline. Both APIs return time since the Unix
epoch as a Kotlin Duration.

Use `SNTPClient.synchronizedClient(NTPServer("time.google.com"))` to start
polling immediately. Stop it when the client is no longer needed.

Swift and Objective-C use integer milliseconds for all timeouts, intervals and epoch
values. Use `currentEpochTimeMs` for a nullable number or await `epochTimeMs()`.
For example, pass 64000 for a 64-second synchronization interval.
