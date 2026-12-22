"""Check published Gradle variants before accepting dependency updates."""
import json
import os
import time
import tomllib
import urllib.error
import urllib.request
from pathlib import Path


def metadata(group, artifact, version):
    filename = f"{artifact}-{version}.module"
    home = Path(os.environ.get("GRADLE_USER_HOME", Path.home() / ".gradle"))
    folder = home / "caches/modules-2/files-2.1" / group / artifact / version
    cached = next(folder.glob(f"*/{filename}"), None)
    if cached:
        return json.loads(cached.read_text())
    root = f"https://repo.maven.apache.org/maven2/{group.replace('.', '/')}/{artifact}"
    for attempt in range(4):
        try:
            with urllib.request.urlopen(f"{root}/{version}/{filename}", timeout=30) as data:
                return json.load(data)
        except urllib.error.HTTPError as error:
            if attempt == 3 or error.code not in (429, 502, 503, 504):
                raise
            time.sleep(5 * 2 ** attempt)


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
    variants = metadata(group, artifact, version)["variants"]
    targets = {v["attributes"].get("org.jetbrains.kotlin.native.target") for v in variants}
    if required - targets:
        raise SystemExit(f"{name} {version} lacks {sorted(required - targets)}")
    print(f"{name} {version} supports {len(required)} required native targets")
