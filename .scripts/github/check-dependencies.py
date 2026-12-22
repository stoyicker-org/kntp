"""Check published Gradle variants before accepting dependency updates."""
import json
import tomllib
import urllib.request
from pathlib import Path


catalog = tomllib.loads(Path("gradle/libs.versions.toml").read_text())
required = {
    "linux_x64", "linux_arm64",
    "ios_arm64", "ios_x64", "ios_simulator_arm64", "macos_arm64", "macos_x64",
    "tvos_arm64", "tvos_x64", "tvos_simulator_arm64",
}

for name in ("kotlinx-coroutines-core", "kotlinx-serialization-json-okio", "okio"):
    entry = catalog["libraries"][name]
    version = catalog["versions"][entry["version"]["ref"]]
    group, artifact = entry["module"].split(":")
    root = f"https://repo.maven.apache.org/maven2/{group.replace('.', '/')}/{artifact}"
    with urllib.request.urlopen(f"{root}/{version}/{artifact}-{version}.module", timeout=30) as data:
        variants = json.load(data)["variants"]
    targets = {v["attributes"].get("org.jetbrains.kotlin.native.target") for v in variants}
    if required - targets:
        raise SystemExit(f"{name} {version} lacks {sorted(required - targets)}")
    print(f"{name} {version} supports {len(required)} required native targets")
