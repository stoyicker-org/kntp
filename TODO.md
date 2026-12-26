# kntp maintenance

## Upgrade all tools and dependencies

The release work moved the build to Kotlin 2.2.21 and Gradle 8.14.3.
Use that as the starting point for a full upgrade to compatible stable versions.
Keep each independently testable upgrade in a separate PR.

- [ ] Inventory direct and transitive dependencies, plugins, scripts and CI pins.
      Remove unused entries and document any versions that must stay pinned.
- [ ] Align the JDK in SDKMAN, Gradle and CI. Refresh the Gradle wrapper scripts,
      JAR, distribution and checksum, then address Gradle deprecations.
- [ ] Upgrade Kotlin Multiplatform, Kotlin/Native, the serialization and Compose
      compiler plugins, atomicfu, Android Gradle Plugin and build logic together
      where their compatibility requirements overlap.
- [ ] Update Android SDKs, build tools, AndroidX, the Compose BOM and Compose
      Multiplatform for the Android, desktop and iOS samples.
- [ ] Review Xcode, Swift tools, SDKs, deployment targets and native interop.
      Check each supported architecture and retire obsolete workarounds.
- [ ] Revisit Kotlin Swift export after upgrading Kotlin/Native. Check whether
      it can replace the Apple adapters while preserving duration semantics,
      SwiftPM distribution and supported deployment targets.
- [ ] Upgrade coroutines, datetime, serialization, Okio and test libraries.
      Verify that existing saved clock estimates can still be read.
- [ ] Update Maven publishing and signing plugins, ktlint, GitHub Actions,
      CodeQL, runner images and dependency reporting tools.
- [ ] Automate dependency update PRs for Gradle and GitHub Actions. Include
      version pins outside the catalog in the maintenance review.
- [ ] Run JVM and Apple tests, build all samples and inspect the published
      metadata, Swift imports, licenses and release artifacts before tagging.
