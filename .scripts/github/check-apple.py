"""Type-check each XCFramework slice with every installed stable Xcode."""
import os
import plistlib
import re
import subprocess
import tempfile
from pathlib import Path


def toolchains():
    apps = Path("/Applications")
    return sorted({
        path.resolve() for path in apps.glob("Xcode*.app")
        if re.fullmatch(r"Xcode(?:_[0-9.]+)?", path.stem)
    })


def targets(framework):
    with (framework / "Info.plist").open("rb") as stream:
        libraries = plistlib.load(stream)["AvailableLibraries"]
    if not libraries:
        raise ValueError("XCFramework contains no libraries")
    for library in libraries:
        platform = library["SupportedPlatform"]
        variant = library.get("SupportedPlatformVariant", "")
        sdk = {
            ("macos", ""): "macosx",
            ("ios", ""): "iphoneos",
            ("ios", "simulator"): "iphonesimulator",
            ("tvos", ""): "appletvos",
            ("tvos", "simulator"): "appletvsimulator",
        }[platform, variant]
        for arch in library["SupportedArchitectures"]:
            yield sdk, arch, platform, variant, framework / library["LibraryIdentifier"]


def check(framework, source):
    apps = toolchains()
    if not apps:
        raise RuntimeError("No stable Xcode installation found")
    for app in apps:
        env = dict(os.environ, DEVELOPER_DIR=str(app / "Contents/Developer"))

        def sdk_info(sdk, option):
            return subprocess.check_output(
                ["xcrun", "--sdk", sdk, option], text=True, env=env
            ).strip()

        subprocess.run(["swift", "package", "dump-package"], env=env, check=True,
                       stdout=subprocess.DEVNULL)
        for sdk, arch, platform, variant, folder in targets(framework):
            version = sdk_info(sdk, "--show-sdk-version")
            os_name = "macosx" if platform == "macos" else platform
            target = f"{arch}-apple-{os_name}{version}"
            if variant:
                target += "-" + variant
            print(app.name, target, flush=True)
            subprocess.run([
                "xcrun", "--sdk", sdk, "swiftc", "-typecheck", "-target", target,
                "-sdk", sdk_info(sdk, "--show-sdk-path"), "-F", folder, source,
            ], env=env, check=True)


if __name__ == "__main__":
    with tempfile.TemporaryDirectory() as tmp:
        probe = Path(tmp) / "Probe.swift"
        probe.write_text("import KNTP\nfunc read(_ client: SNTPClient) { _ = client.epochTimeOrNullMs }\n")
        check(Path("KNTP.xcframework"), probe)
