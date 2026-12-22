# kntp maintenance

## Upgrade checklist

- [x] Define the [compatibility policy](COMPATIBILITY.md) and check published
      coordinates, bytecode, Android manifest, Apple slices and deployment targets.
- [x] Align SDKMAN and CI on JDK 25. Refresh the Gradle wrapper, distribution
      checksum and scripts. Run JVM tests on Java 8 and 25.
- [x] Migrate the library to the Android KMP plugin, AGP 9.3.1 and SDK 37.
      Use Gradle 9.7 and Kotlin 2.4.21 for the eight-slice Apple build.
- [x] Upgrade coroutines, Okio and serialization. Remove unused atomicfu tooling
      and replace kotlinx-datetime with kotlin.time. Test a legacy clock backup.
- [x] Update Maven publishing, Actions and AndroidX Activity. Configure Dependabot
      for Gradle and Actions and verify native variants before release.
- [x] Add Linux x64 and arm64 targets and UDP loopback tests.
- [ ] Verify the Swift example, Apple tests and deployment floors on Apple silicon.
      Smoke-test the oldest supported and current OS versions before release.
- [ ] Review Kotlin 2.5 as a separate major release. It cannot build macosX64
      or tvosX64. Do not remove those variants from the compatibility line.
- [ ] Review Compose runtime and foundation beyond 1.10.3 and Material 3 beyond
      1.9.0 separately. Keep the iOS Intel simulator sample building.
- [ ] Review remaining transitive dependencies, ktlint, dependency submission
      scripts, CodeQL configuration, signing and runner image pins.
- [ ] Verify Maven Central credentials and signing with a staging build.
