### Contributing code

1. Fork the repository.
2. Create your branch.
3. Commit your changes.
4. Push the branch to your fork.
5. Create a new pull request on this repository from your branch.

## Release kntp

Verify ownership of the Maven Central namespace `io.github.stoyickerorg.kntp`.
Configure repository secrets `MAVEN_CENTRAL_USER` and `MAVEN_CENTRAL_PASSWORD`
with portal token credentials, plus `GPG_SIGNING_KEY_ID`, `GPG_SIGNING_PASSWORD`
and `GPG_SIGNING_IN_MEMORY_KEY` for the signing key.

After CI passes, add release notes in `changelog/X.Y.Z` on main. From the clean
release commit run `.scripts/dispatch_release.sh -v X.Y.Z`. This pushes a dispatch
tag and starts publication. The workflow verifies ancestry, tests the library,
checks Swift imports, publishes Maven artifacts and creates a release tag with
a SwiftPM checksum pointing at the zipped GitHub release asset. Only the release
tag contains the remote binary URL. If GitHub fails after Maven succeeds, recover
the GitHub release separately to avoid publishing the same Maven version twice.

Each Apple platform and architecture is declared in the build convention plugin.
One XCFramework packages the slices. The compatibility job discovers installed
stable Xcodes and SDKs on macos-latest weekly and on PRs. Each compiler type-checks
the Swift API for every packaged architecture. This checks SDK compatibility,
not runtime behavior on every OS version. For a new platform, extend the SDK map
in `.scripts/github/check-apple.py` alongside the Kotlin targets.

To reconcile the default branch ruleset after editing `.github/rulesets/main.json`,
run `.scripts/github/apply-ruleset.sh` as a repository administrator.
