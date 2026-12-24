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
Read `client.epochTimeOrNull` for the latest estimate or null. In a coroutine,
`client.epochTime()` suspends until a backup or network result is available.
Use a timeout if the device may stay offline. Both APIs return time since the Unix
epoch as a Kotlin Duration.

Use `SynchronizedSNTPClient(NTPServer("time.google.com"))` to start
polling immediately. Stop it when the client is no longer needed.

Swift and Objective-C use integer milliseconds for all timeouts, intervals and epoch
values. Use `epochTimeOrNullMs` for a nullable number or await `epochTimeMs()`.
For example, pass 64000 for a 64-second synchronization interval.

In Kotlin, import `io.github.stoyickerorg.kntp.SynchronizedSNTPClient` to use the
factory. It returns an ordinary `SNTPClient`. Synchronization starts asynchronously.

The Swift framework exposes the factory through the companion object. For example,
inside an async throwing function:

```swift
import KNTP

let server = NTPServer.companion.withDefaults(hostName: "time.google.com")
let servers = KotlinArray<NTPServer>(size: 1) { _ in server }
let client = SNTPClient.companion.synchronizedClient(
    ntpServers: servers, synchronizationIntervalMs: 64_000, backupFilePath: nil
)
defer { _ = client.disableSynchronization() }
let immediate = client.epochTimeOrNullMs?.int64Value
let time = try await client.epochTimeMs()
```

## Linux

The Kotlin Multiplatform dependency selects Linux x64 and arm64 automatically.
These targets use glibc, POSIX address resolution and connected UDP sockets.
Blocking system DNS resolution can outlast the configured timeout. Socket reads
check cancellation between nonblocking receives. See [the target policy](COMPATIBILITY.md).
