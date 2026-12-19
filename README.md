<p align="center"><img src=".github/logo.svg" width="140" alt="PulseClient logo"></p>

# PulseClient

A lightweight performance mod for Minecraft Java (Fabric, 26.3), made for weak laptops.
It only removes work the player does not notice: distant details, floods of particles and
sounds, and lag spikes while chunks load. No cheats, no autoclicker.

## Features

- **Adaptive Low-FPS mode**: averages FPS over 3 seconds, turns on below 40 FPS and off above 52 FPS
  (lower automatically if your FPS limit or screen cannot reach that).
  While it is on, unimportant particles and distant ordinary entities are skipped and clouds are hidden.
  Combat particles, players, projectiles, bosses, ghasts and end crystals always stay.
- **Block entities** (chests, signs, banners, heads) are not drawn beyond 48 blocks (24 in Low-FPS mode).
  Beacon beams stay visible.
- **Entities**: distant mobs are drawn simplified, distant item frames are drawn empty, and name tags
  of distant mobs are hidden. Players are never simplified.
- **Dropped items**: distant stacks are drawn as one item; very far items are not drawn.
- **Particles and sounds**: per-type particle cap and a same-sound limiter, so big farms and TNT
  do not flood the game. Lighter rain splashes.
- **Smoother chunk loading**: fewer chunks requested per tick, so flying causes fewer spikes.
- **Low-FPS key** (default H): keeps Low-FPS mode on until you press it again.
- **FPS limit**: on a fresh install the limit is set to your screen's refresh rate and VSync is
  turned off. Settings you changed yourself are never touched.
- **Presets**: Laptop, Balanced (default) and Quality, plus "Reset All to Defaults".
- **Tools**: `/pulse bench [seconds]` measures FPS, 1% and 0.1% lows, stutters, GC pauses and
  singleplayer server load; one click copies the result with your PC specs. `/pulse record [seconds]` saves a Java Flight Recorder profile.
  Nothing is uploaded.

All options are in **Video Settings > PulseClient** (Sodium), split into pages.
An in-game update log opens once after each update and from Mod Menu.

## Install

1. Install Fabric Loader 0.20.1 or newer for Minecraft 26.3 (Java 25).
   Quilt Loader 0.30.2 or newer works too, with the same files.
2. Put these mods into the `mods` folder: Fabric API, Sodium `0.9.4` and the PulseClient jar.
   Mod Menu is optional.
3. Or, recommended: import the full pack `PulseClient-x.y.z.mrpack` from the
   [releases](../../releases) into Prism Launcher or the Modrinth App.

### Recommended Java settings (4-core laptop, 8 GB RAM)

- Memory: 2 GB (`-Xmx2G`). In our tests 2 GB gave smoother frames than 3 GB.
- JVM arguments:
  `-XX:+UseCompactObjectHeaders -XX:+UseG1GC -XX:MaxGCPauseMillis=50 -XX:+UseStringDeduplication`
- Tested and worse on this hardware: ZGC, `MaxGCPauseMillis=25`, fewer world-generation threads.

## PulseClient Launcher (in development)

A small launcher of its own is being built: sign in with your Microsoft account, pick a
Minecraft version, press Play. It installs the official game and the PulseClient pack, keeps
them up to date, and closes its window while you play to leave the memory to the game.

Code and screenshots: **[pulseclient-launcher](https://github.com/davidistcoollol/pulseclient-launcher)**.
There is no download yet: the launcher is waiting for Mojang's approval of its sign-in. Until then,
use the pack with Prism Launcher or the Modrinth App.

## Build

```
./gradlew build
```

Needs JDK 25. The jar is in `build/libs/`.

## Testing mods and settings

`tools/ab_test.py` runs unattended A/B benchmarks: for each setup it enables or disables mods,
restores a test world snapshot, starts Prism into the world, and PulseClient's auto benchmark
(`config/pulseclient-autobench.txt`) measures and closes the game. Results are labeled in
`config/pulseclient-bench.txt`. Compare 1% and 0.1% lows; the average can be capped at 60 FPS
when the window starts without focus.

## Update log

See [CHANGELOG.md](CHANGELOG.md).

## Feedback

Bug reports, performance problems and ideas are welcome as [issues](../../issues/new/choose).
Pull requests are not accepted at the moment.

## License

The source is visible so you can check what the mod does, but it is not open source.
You may use PulseClient for free; copying the code, publishing modified versions and
re-uploading are not allowed. See [LICENSE](LICENSE).
