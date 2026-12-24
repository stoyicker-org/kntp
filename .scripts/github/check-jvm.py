"""Reject accidental JVM or Android bytecode target bumps."""
import io
import sys
import zipfile


def check(archive):
    classes = [n for n in archive.namelist() if n.endswith(".class") and not n.startswith("META-INF/")]
    if not classes:
        raise ValueError("Missing classes")
    for name in classes:
        major = int.from_bytes(archive.read(name)[6:8], "big")
        if major > 52:
            raise ValueError(f"{name} requires Java {major - 44}, expected Java 8 bytecode")


if __name__ == "__main__":
    if len(sys.argv) < 2:
        raise SystemExit("Pass a library JAR or AAR")
    for path in sys.argv[1:]:
        with zipfile.ZipFile(path) as archive:
            if path.endswith(".aar"):
                with zipfile.ZipFile(io.BytesIO(archive.read("classes.jar"))) as classes:
                    check(classes)
            else:
                check(archive)
