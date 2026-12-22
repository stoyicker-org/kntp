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

Add the `KNTP` product to your target and use `import KNTP`. The standalone
Objective-C framework retains its `KNTP` prefix.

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

In Kotlin, import `io.github.stoyickerorg.kntp.SynchronizedSNTPClient` to use the
factory. It returns an ordinary `SNTPClient`. Synchronization starts asynchronously.

### Swift

The `KNTP` product uses Swift `Duration` on iOS 16, tvOS 16 and macOS 13 or later.
Both reads return elapsed time since the Unix epoch. Inside an async throwing
function, the immediate read returns `nil` until the first estimate is available,
and the async read waits for one.

```swift
import KNTP

let server = NTPServer(hostName: "time.google.com", queryReadTimeout: .milliseconds(1_500))
let client = SynchronizedSNTPClient(server, synchronizationInterval: .seconds(30))
defer { client.disableSynchronization() }

let immediate: Duration? = client.epochTimeOrNull
let time: Duration = try await client.epochTime()
```

Use `SNTPClient(server)` to start with synchronization disabled. Both forms
accept multiple servers or an array using `ntpServers:`. The interval defaults
to 64 seconds and the backup path to `nil`, as in Kotlin. A `nil` root delay
or dispersion limit means unlimited. The bridge truncates durations toward
zero to whole milliseconds. Use a synchronization interval of at least 1 ms.

For older deployments, select the `KNTPMilliseconds` product instead. It uses
`Int64` milliseconds and supports iOS 12, tvOS 12 and macOS 11. The async
method requires iOS 13, tvOS 13 or macOS 11.

```swift
import KNTPMilliseconds

let client = SynchronizedSNTPClient(NTPServer(hostName: "time.google.com"))
defer { client.disableSynchronization() }

let immediate: Int64? = client.epochTimeOrNullMs
let time: Int64 = try await client.epochTimeMs()
```

## Linux

The Kotlin Multiplatform dependency selects Linux x64 and arm64 automatically.
These targets use glibc, POSIX address resolution and connected UDP sockets.
Blocking system DNS resolution can outlast the configured timeout. Socket reads
check cancellation between nonblocking receives. See [the target policy](COMPATIBILITY.md).
