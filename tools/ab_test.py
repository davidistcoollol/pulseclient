"""Unattended A/B test of mods: for each setup, enable/disable jars, launch Prism into the
test world, let PulseClient 0.10.2+ run its auto benchmark, wait until the game closes.
Results are appended (with a label) to config/pulseclient-bench.txt."""
import ctypes, os, subprocess, sys, time, glob, shutil

INSTANCE = "PerfClient-0.1.0"
SNAPSHOT_WORLD = "New World"
WORLD = "pulseclient-bench"  # throwaway copy in saves/, so real worlds are never touched
WARMUP, BENCH = 120, 60
ROOT = os.path.expandvars(rf"%APPDATA%\PrismLauncher\instances\{INSTANCE}\minecraft")
MODS = os.path.join(ROOT, "mods")
OPTIONS = os.path.join(ROOT, "options.txt")
TEST_OPTIONS = {"maxFps": "260", "enableVsync": "false"}  # uncapped, so averages are comparable
TRIGGER = os.path.join(ROOT, "config", "pulseclient-autobench.txt")
SNAPSHOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "testworld", SNAPSHOT_WORLD)  # MCPerfClient/testworld (not in git, ~100 MB)
PRISM = os.path.expandvars(r"%LOCALAPPDATA%\Programs\PrismLauncher\prismlauncher.exe")

TESTED = {  # short name -> jar name prefix
    "debugify": "debugify-", "renderscale": "renderscale-", "gnetum": "Gnetum-",
    "ixeris": "Ixeris-", "brd": "BetterRenderDistance-", "jasione": "jasione-",
}
SETUPS = [
    ("baseline", []),
    ("+debugify", ["debugify"]),
    ("+renderscale", ["renderscale"]),
    ("+gnetum", ["gnetum"]),
    ("+ixeris", ["ixeris"]),
    ("+brd", ["brd"]),
    ("+jasione", ["jasione"]),
    ("all", list(TESTED)),
    ("baseline2", []),
]
# Optional extra setups: python tools/ab_test.py window fullscreen
EXTRA = {
    "window": ([], {"fullscreen": "false"}),
    "fullscreen": ([], {"fullscreen": "true"}),
    "opengl": ([], {"preferredGraphicsBackend": '"opengl"'}),
    "vulkan": ([], {"preferredGraphicsBackend": '"vulkan"'}),
}


def set_mods(enabled):
    for name, prefix in TESTED.items():
        for f in glob.glob(os.path.join(MODS, prefix + "*")):
            on = not f.endswith(".disabled")
            want = name in enabled
            if on and not want:
                os.rename(f, f + ".disabled")
            elif want and not on:
                os.rename(f, f[: -len(".disabled")])


def game_running():
    out = subprocess.run(["tasklist", "/FI", "IMAGENAME eq javaw.exe"], capture_output=True, text=True, errors="ignore").stdout or ""
    return "javaw.exe" in out


def kill_prism():
    subprocess.run(["taskkill", "/IM", "prismlauncher.exe", "/F"], capture_output=True)


def restore_world():
    """Same start for every run: cows, time of day and weather come from the snapshot."""
    if not os.path.isfile(os.path.join(SNAPSHOT, "level.dat")):
        sys.exit(f"World snapshot is missing: {SNAPSHOT}")
    remove_world()
    shutil.copytree(SNAPSHOT, os.path.join(ROOT, "saves", WORLD))


def remove_world():
    shutil.rmtree(os.path.join(ROOT, "saves", WORLD), ignore_errors=True)


def set_options(values):
    """Writes option values into options.txt, returns the old ones."""
    with open(OPTIONS, encoding="utf-8") as f:
        lines = f.read().splitlines()
    old = {}
    for i, line in enumerate(lines):
        key = line.split(":", 1)[0]
        if key in values:
            old[key] = line.split(":", 1)[1]
            lines[i] = f"{key}:{values[key]}"
    with open(OPTIONS, "w", encoding="utf-8", newline=chr(10)) as f:
        f.write(chr(10).join(lines) + chr(10))
    return old


def run(label, enabled, extra_options=None):
    set_mods(enabled)
    restore_world()
    saved = set_options({**TEST_OPTIONS, **(extra_options or {})})
    with open(TRIGGER, "w") as f:
        f.write(f"{WARMUP} {BENCH} {label}")
    print(f"[{time.strftime('%H:%M')}] {label}: starting", flush=True)
    subprocess.Popen([PRISM, "--launch", INSTANCE, "--world", WORLD])
    deadline = time.time() + WARMUP + BENCH + 400
    seen = False
    while time.time() < deadline:
        time.sleep(5)
        running = game_running()
        seen = seen or running
        if seen and not running:
            break
    else:
        print(f"  {label}: timeout, killing game", flush=True)
        subprocess.run(["taskkill", "/IM", "javaw.exe", "/F"], capture_output=True)
    kill_prism()
    time.sleep(10)
    set_options(saved)
    done = not os.path.exists(TRIGGER)
    print(f"  {label}: {'ok' if done else 'NO RESULT'}", flush=True)
    if os.path.exists(TRIGGER):
        os.remove(TRIGGER)


if __name__ == "__main__":
    only = sys.argv[1:]
    if game_running():
        sys.exit("A Java game is already running, close it first")
    # keep the display on (it turns off after 5 minutes and the game then renders differently)
    ctypes.windll.kernel32.SetThreadExecutionState(0x80000000 | 0x00000001 | 0x00000002)
    if only and all(name in EXTRA for name in only):
        for name in only:
            mods, opts = EXTRA[name]
            run(name, mods, opts)
    else:
        for label, enabled in SETUPS:
            if not only or label in only:
                run(label, enabled)
    set_mods([])
    remove_world()
    print("finished", flush=True)
