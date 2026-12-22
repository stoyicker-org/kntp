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
    expected = {
        ("macos", ""): {"arm64", "x86_64"},
        ("ios", ""): {"arm64"},
        ("tvos", ""): {"arm64"},
        ("ios", "simulator"): {"arm64", "x86_64"},
        ("tvos", "simulator"): {"arm64", "x86_64"},
    }
    for lib in libraries:
        key = lib["SupportedPlatform"], lib.get("SupportedPlatformVariant", "")
        expected[key].difference_update(lib["SupportedArchitectures"])
    if any(expected.values()):
        raise ValueError(f"Missing Apple architectures: {expected}")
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


def check(framework, probes):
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
            version = "11.0" if platform == "macos" else "12.0"
            if variant and arch == "arm64":
                version = "14.0"
            binary = folder / "KNTPCore.framework" / "KNTPCore"
            headers = subprocess.check_output(
                ["xcrun", "otool", "-arch", arch, "-l", binary], text=True, env=env
            )
            minimums = re.findall(r"^\s*minos (\d+\.\d+)", headers, re.M)
            if not minimums or any(tuple(map(int, v.split("."))) > tuple(map(int, version.split(".")))
                                   for v in minimums):
                raise ValueError(f"{binary} {arch} exceeds {version} or lacks deployment metadata")
            os_name = "macosx" if platform == "macos" else platform
            target = f"{arch}-apple-{os_name}{version}"
            if variant:
                target += "-" + variant
            print(app.name, target, flush=True)
            compiler = [
                "xcrun", "--sdk", sdk, "swiftc", "-target", target,
                "-sdk", sdk_info(sdk, "--show-sdk-path"), "-F", folder,
            ]
            # Build in dependency order. Type-check both examples as external consumers.
            for name, source in probes.items():
                module = source.parent / f"{name}.swiftmodule"
                subprocess.run(compiler + [
                    "-emit-module", "-module-name", name, "-emit-module-path", module,
                    "-I", source.parent, *sorted((Path("Sources") / name).glob("*.swift")),
                ], env=env, check=True)
                subprocess.run(compiler + [
                    "-typecheck", "-I", source.parent, source,
                ], env=env, check=True)


def examples(folder):
    readme = Path("README.md").read_text()
    probes = {}
    for name, minimum in [
        ("KNTPMilliseconds", "iOS 13, tvOS 13, macOS 11"),
        ("KNTP", "iOS 16, tvOS 16, macOS 13"),
    ]:
        example = readme.split(f"```swift\nimport {name}\n", 1)[1].split("```", 1)[0]
        probe = folder / f"{name}Example.swift"
        probe.write_text(
            f"import {name}\n@available({minimum}, *)\n"
            "func read() async throws {\n" + example +
            "\n_ = (immediate, time)\n}\n"
        )
        probes[name] = probe
    return probes


if __name__ == "__main__":
    with tempfile.TemporaryDirectory() as tmp:
        check(Path("KNTPCore.xcframework"), examples(Path(tmp)))
