"""Builds PulseClient-<version>.mrpack from pack/ and the jar in build/libs.
Run ./gradlew build first. Usage: python tools/build_pack.py [output folder, default: build]"""
import json, shutil, sys, zipfile
from pathlib import Path

REPO = Path(__file__).resolve().parent.parent
PACK = REPO / "pack"
INDEX = PACK / "modrinth.index.json"

props = dict(line.split("=", 1) for line in (REPO / "gradle.properties").read_text(encoding="utf-8").splitlines()
             if "=" in line and not line.startswith("#"))
version = props["version"].strip()
jar = REPO / "build" / "libs" / f"pulseclient-{version}.jar"
if not jar.exists():
    sys.exit(f"{jar} is missing, run ./gradlew build first")

mods = PACK / "overrides" / "mods"
mods.mkdir(parents=True, exist_ok=True)
for old in mods.glob("pulseclient-*.jar"):
    old.unlink()
shutil.copy2(jar, mods)

index = json.loads(INDEX.read_text(encoding="utf-8"))
index["versionId"] = version
INDEX.write_text(json.dumps(index, indent=2) + "\n", encoding="utf-8", newline="\n")

out = Path(sys.argv[1] if len(sys.argv) > 1 else REPO / "build") / f"PulseClient-{version}.mrpack"
with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as z:
    for f in sorted(PACK.rglob("*")):
        if f.is_file():
            z.write(f, f.relative_to(PACK).as_posix())
print(f"{out.resolve()}: {len(index['files'])} mods + PulseClient {version}")
