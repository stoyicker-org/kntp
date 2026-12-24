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

Use the Swift package inside an async throwing function.

```swift
import KNTP

let client = SynchronizedSNTPClient(NTPServer(hostName: "time.google.com"))
defer { client.disableSynchronization() }

let immediate: Int64? = client.epochTimeOrNullMs
let time: Int64 = try await client.epochTimeMs()
```

Both reads return Unix milliseconds. The immediate read is `nil` until the
first successful synchronization or backup restore. The async method waits
for an estimate and requires iOS 13, tvOS 13 or macOS 11.

Use `SNTPClient(server)` to start with synchronization disabled. Both forms
accept multiple servers or an array using `ntpServers:`. The interval defaults
to 64 seconds and the backup path to `nil`, as in Kotlin. For example, to
override just the read timeout and synchronization interval:

```swift
let server = NTPServer(hostName: "time.google.com", queryReadTimeoutMs: 1_500)
let client = SNTPClient(ntpServers: [server], synchronizationIntervalMs: 30_000)
client.enableSynchronization()
```

## Linux

The Kotlin Multiplatform dependency selects Linux x64 and arm64 automatically.
These targets use glibc, POSIX address resolution and connected UDP sockets.
Blocking system DNS resolution can outlast the configured timeout. Socket reads
check cancellation between nonblocking receives. See [the target policy](COMPATIBILITY.md).
