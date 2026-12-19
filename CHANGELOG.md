# PulseClient Update Log

## 0.12.3
- New: PulseClient now also runs with Quilt Loader. Use the same file as for Fabric, together with Fabric API.

## 0.12.2
- New: the Website and Issues buttons in Mod Menu now work for PulseClient. Found a bug? Click Issues to report it on GitHub.
- Fixed: Mod Menu still showed "All Rights Reserved" instead of the PulseClient License.

## 0.12.1
- New: on a fresh install, the FPS limit is set to your screen's refresh rate and VSync is turned off. Extra frames your screen cannot show only cost CPU and heat, and VSync adds input lag. If you changed these settings yourself, nothing is touched.
- Updated the modpack: Sodium, Sodium Extra and Reese's Sodium Options are now stable releases. Also newer Lithium, EntityCulling, BadOptimizations, Dynamic FPS, Mod Menu and Chunky.

## 0.12.0
- New: a key to keep Low-FPS mode on, for example before a big explosion. Default: H. Press it again to go back to automatic. You can change it in Controls > PulseClient. It resets when you leave the world.
- New: after /pulse bench, click the green chat message to copy the result together with your CPU, graphics card and RAM.
- New: "Copy Benchmark" button in the PulseClient menu. Nothing is uploaded, the text only goes to your clipboard.

## 0.11.1
- New: PulseClient has a logo. You can see it in Mod Menu and next to the PulseClient pages in Video Settings.

## 0.11.0
- Fixed: with a 30 or 60 FPS limit, Low-FPS mode could turn on for no reason or never turn off again. It now takes your FPS limit and your screen's refresh rate into account.
- Fixed: Low-FPS mode turned on while you were AFK, because Minecraft lowers the FPS then.
- Fixed: three values of the Laptop preset were changed back when you opened Video Settings. If you use the Laptop preset, choose it once more.
- Fixed: setting a "(Low-FPS)" distance or chunk limit to Off switched the feature off in Low-FPS mode instead of using the normal value.
- Fixed: most explosions were invisible in Low-FPS mode.
- Changed: opening an inventory, chat or menu no longer switches Low-FPS mode off and on again.
- Changed: ghasts and end crystals always stay visible in Low-FPS mode, because they are dangerous from far away.
- Changed: distant sheep keep their wool and slimes their shell. Armor stands are only simplified in Low-FPS mode.
- Changed: the update log no longer pops up on the very first start, only after updates.
- Better compatibility with other rain mods and other Sodium versions.

## 0.10.2
- New (for testing): unattended benchmark. If config/pulseclient-autobench.txt exists, PulseClient waits in the world, runs the benchmark and closes the game by itself.
- The unattended benchmark turns off vanilla's AFK frame limit while it runs, so idle runs are not capped at 30 FPS. It also asks for no VSync and no FPS limit (some setups still stay at the screen's refresh rate) and restores your settings afterwards.

## 0.10.1
- Fixed: the PulseClient menu showed its buttons twice after choosing a preset.
- Fixed: the same could happen in the update log after resizing the window.

## 0.10.0
- New: PulseClient menu with one-click presets: Laptop (maximum performance), Balanced (defaults) and Quality (light optimizations for stronger PCs).
- New: "Reset All to Defaults" button.
- Open the menu from Video Settings > PulseClient > General > "Presets & Reset", or from Mod Menu. The update log is in there too.

## 0.9.0
- New: name tags of mobs beyond 32 blocks (16 in Low-FPS mode) are hidden. Player names keep the vanilla range by default.
- New: particle limit per type. At most 60 particles of the same kind start per tick (20 in Low-FPS mode), so big farms, fire and redstone no longer flood the screen. Combat particles are never limited.
- New: clouds are hidden while Low-FPS mode is active.
- New settings page "Particles & Sky"; name tag options are on the "Entities" page.

## 0.8.0
- New: distant mobs are drawn simplified beyond 32 blocks (16 in Low-FPS mode): no armor, held items or other layers, and no leg swing. Players and bosses are never simplified.
- New: item frames beyond 32 blocks (16 in Low-FPS mode) are drawn empty. The frame stays, the item or map inside is hidden. Great for map walls.
- Settings page "Dropped Items" is now "Entities" and also holds Distant Mobs and Item Frames & Maps.

## 0.7.1
- New setting: World Generation Threads (Video Settings > PulseClient > Chunk Loading). Choose how many CPU threads Minecraft uses for world generation and chunk loading, or leave it on Auto. Requires a restart.
- Tested on a 4-core laptop: fewer threads (3 instead of 7) made flying in singleplayer worse, so Auto is the default.

## 0.7.0
- New: /pulse record [seconds] records a detailed performance profile (CPU, memory allocation, garbage collection) with Java Flight Recorder. Default 60s, /pulse record stop ends it early.
- Recordings are saved locally to pulseclient-recordings/ in the game folder. Nothing is uploaded.

## 0.6.2
- /pulse bench now measures garbage collection pauses correctly with ZGC as well as G1, and shows which collector is in use.

## 0.6.1
- /pulse bench now finds the cause of stutters: counts frames slower than 50 ms and 100 ms, checks which of them happened during a Java garbage collection pause, and (in singleplayer) measures how busy the local server was.
- A short diagnosis line tells you where the stutters most likely come from.

## 0.6.0
- New: /pulse bench [seconds] measures performance (default 30s): average FPS, 1% and 0.1% lows, worst frame time, RAM average and peak, and how often Low-FPS mode was on.
- Results appear in chat and are saved to config/pulseclient-bench.txt, so you can compare versions and settings.
- /pulse bench stop cancels a run. /pulse lowfps shows whether Low-FPS mode is active.

## 0.5.1
- PulseClient settings are now split into pages in Video Settings: Low-FPS Mode, Block Entities, Dropped Items, Chunk Loading, Sounds & Weather and General.

## 0.5.0
- New: dropped items. Stacks farther than 16 blocks (and all stacks in Low-FPS mode) are drawn as one item instead of up to 5. Items beyond 48 blocks are not drawn.
- New: sound limiter. The same sound can start at most 4 times per tick (2 in Low-FPS mode), so mass TNT or farms no longer flood the sound engine. Music, records and menu sounds are never limited.
- New: lighter rain. 50% of vanilla rain splash particles (10% in Low-FPS mode). The rain itself stays.
- All new options are on the PulseClient page in Video Settings.

## 0.4.0
- New: PulseClient settings page in Video Settings (next to Sodium, Sodium Extra and MoreCulling).
- Adjust Low-FPS mode (on/off, thresholds, particles kept, entity distance), block entity distance, chunks per tick and the update log popup in-game.
- Changes are saved to config/pulseclient.json and apply immediately.

## 0.3.0
- New: smoother chunk loading. PulseClient asks the server for fewer chunks per tick (10 normally, 4 in Low-FPS mode), so flying fast causes fewer lag spikes.
- New: this update log. Open it any time from Mod Menu (PulseClient > config button). It also shows once after each update.

## 0.2.0
- New: block entities (chests, signs, banners, heads, ...) are no longer drawn beyond 48 blocks, or 24 blocks in Low-FPS mode.
- Beacon beams and similar long-range effects always stay visible.

## 0.1.1
- Fixed: Low-FPS mode no longer turns on while a world is still loading.
- Waits 10 seconds after joining a world or changing dimension before measuring FPS.
- Menus, inventories and paused game are ignored.
- Smarter hold time: if Low-FPS mode is needed again within a minute, it stays on longer each time (5s up to 60s) instead of switching on and off.

## 0.1.0
- First release.
- Adaptive Low-FPS mode: averages FPS over 3 seconds, turns on below 40 FPS and off above 52 FPS.
- In Low-FPS mode, 75% of unimportant particles are skipped before they are created. Combat particles (totem, crits, sweep, damage, explosions) always stay.
- In Low-FPS mode, ordinary entities beyond 24 blocks are hidden. Players, projectiles and bosses always stay visible.
- Settings in config/pulseclient.json.
