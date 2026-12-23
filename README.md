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
off) and to retrieve the time based on the latest successful synchronization.

The nullable property `epochTime` retrieves the aforementioned time will return `null` if no
synchronization has occurred successfully during the lifetime of the process and no backup file has
been specified for the `SNTPClient` instance or said file contains no valid prior synchronization
data.

As an alternative, the `blockingEpochTime` method can be used to suspend the caller until a valid
synchronization or backup restoration occurs to avoid a nullable return type.
