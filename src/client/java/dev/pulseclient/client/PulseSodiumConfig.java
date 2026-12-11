package dev.pulseclient.client;

import dev.pulseclient.PulseClient;
import net.caffeinemc.mods.sodium.api.config.ConfigEntryPoint;
import net.caffeinemc.mods.sodium.api.config.StorageEventHandler;
import net.caffeinemc.mods.sodium.api.config.option.ControlValueFormatter;
import net.caffeinemc.mods.sodium.api.config.option.OptionFlag;
import net.caffeinemc.mods.sodium.api.config.option.OptionImpact;
import net.caffeinemc.mods.sodium.api.config.structure.BooleanOptionBuilder;
import net.caffeinemc.mods.sodium.api.config.structure.ConfigBuilder;
import net.caffeinemc.mods.sodium.api.config.structure.IntegerOptionBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Adds a "PulseClient" page to Sodium's Video Settings (same place as Sodium Extra and MoreCulling).
 * Only loaded by Sodium; PulseClient still works without Sodium.
 */
public class PulseSodiumConfig implements ConfigEntryPoint {
	private static final StorageEventHandler SAVE = PulseConfig::save;
	private static final PulseConfig DEFAULTS = new PulseConfig();

	@Override
	public void registerConfigLate(ConfigBuilder builder) {
		PulseConfig cfg = PulseConfig.get();

		var adaptive = builder.createOptionGroup()
			.setName(Component.literal("Adaptive Low-FPS Mode"))
			.addOption(bool(builder, "adaptive_enabled", "Low-FPS Mode",
				"Automatically lowers particles, entities and block entities when your FPS drop, and restores them when FPS recover. With the key in Controls > PulseClient (default: H) you can also keep it on, for example before a big explosion.",
				DEFAULTS.adaptiveEnabled, v -> cfg.adaptiveEnabled = v, () -> cfg.adaptiveEnabled, OptionImpact.HIGH))
			.addOption(integer(builder, "enter_low_fps", "Turn On Below",
				"Low-FPS mode turns on when the average FPS fall below this value.",
				10, 120, 1, DEFAULTS.enterLowFps, fps(),
				v -> { cfg.enterLowFps = v; if (cfg.exitLowFps < v + 5) cfg.exitLowFps = v + 5; },
				() -> cfg.enterLowFps, OptionImpact.MEDIUM))
			.addOption(integer(builder, "exit_low_fps", "Turn Off Above",
				"Low-FPS mode turns off again only when the average FPS rise above this value. Always at least 5 above \"Turn On Below\", so it does not flicker.",
				15, 144, 1, DEFAULTS.exitLowFps, fps(),
				v -> cfg.exitLowFps = Math.max(v, cfg.enterLowFps + 5),
				() -> cfg.exitLowFps, OptionImpact.MEDIUM))
			.addOption(integer(builder, "particle_keep", "Particles Kept",
				"Share of unimportant particles still shown in Low-FPS mode. Combat particles (totem, crits, sweep, damage, explosions) are always shown.",
				0, 100, 5, (int) Math.round(DEFAULTS.lowFpsParticleKeepRatio * 100), percent(),
				v -> cfg.lowFpsParticleKeepRatio = v / 100.0,
				() -> (int) Math.round(cfg.lowFpsParticleKeepRatio * 100), OptionImpact.MEDIUM))
			.addOption(integer(builder, "low_entity_distance", "Entity Distance",
				"In Low-FPS mode, ordinary entities farther away than this are hidden. Players, projectiles, bosses, end crystals and ghasts always stay visible.",
				8, 128, 4, DEFAULTS.lowFpsEntityDistance, blocks(),
				v -> cfg.lowFpsEntityDistance = v, () -> cfg.lowFpsEntityDistance, OptionImpact.HIGH));

		var blockEntities = builder.createOptionGroup()
			.setName(Component.literal("Block Entities"))
			.addOption(integer(builder, "block_entity_distance", "Render Distance",
				"Chests, signs, banners, heads and similar blocks farther away than this are not drawn. Beacon beams always stay visible. Off = vanilla.",
				0, 128, 8, DEFAULTS.blockEntityDistance, blocksOrOff(),
				v -> cfg.blockEntityDistance = v, () -> cfg.blockEntityDistance, OptionImpact.MEDIUM))
			.addOption(integer(builder, "low_block_entity_distance", "Render Distance (Low-FPS)",
				"Shorter block entity distance while Low-FPS mode is active. Off = use the normal distance.",
				0, 128, 8, DEFAULTS.lowFpsBlockEntityDistance, blocksOrOff(),
				v -> cfg.lowFpsBlockEntityDistance = v, () -> cfg.lowFpsBlockEntityDistance, OptionImpact.MEDIUM));

		var chunks = builder.createOptionGroup()
			.setName(Component.literal("Chunk Loading"))
			.addOption(integer(builder, "max_chunks_per_tick", "Chunks per Tick",
				"How many chunks per tick PulseClient asks the server for. Lower = fewer lag spikes when flying fast, but chunks appear a bit slower. Off = vanilla.",
				0, 32, 1, DEFAULTS.maxChunksPerTick, chunksOrOff(),
				v -> cfg.maxChunksPerTick = v, () -> cfg.maxChunksPerTick, OptionImpact.MEDIUM))
			.addOption(integer(builder, "low_max_chunks_per_tick", "Chunks per Tick (Low-FPS)",
				"Lower chunk limit while Low-FPS mode is active. Off = use the normal limit.",
				0, 32, 1, DEFAULTS.lowFpsMaxChunksPerTick, chunksOrOff(),
				v -> cfg.lowFpsMaxChunksPerTick = v, () -> cfg.lowFpsMaxChunksPerTick, OptionImpact.MEDIUM));

		int cpuThreads = Runtime.getRuntime().availableProcessors();
		int autoThreads = Math.max(1, cpuThreads - 1);
		var threads = builder.createOptionGroup()
			.setName(Component.literal("Background Threads"))
			.addOption(integer(builder, "background_threads", "World Generation Threads",
				"How many CPU threads Minecraft uses in the background for world generation and chunk loading (mostly matters in singleplayer). "
					+ "Fewer threads leave more CPU for rendering, but new chunks can take longer and the game may hang while waiting for them. "
					+ "Auto = vanilla (" + autoThreads + " on this PC). Requires a game restart.",
				0, Math.max(1, cpuThreads), 1, DEFAULTS.backgroundThreads,
				v -> Component.literal(v == 0 ? "Auto (" + autoThreads + ")" : String.valueOf(v)),
				v -> cfg.backgroundThreads = v, () -> cfg.backgroundThreads, OptionImpact.HIGH)
				.setFlags(OptionFlag.REQUIRES_GAME_RESTART));

		var items = builder.createOptionGroup()
			.setName(Component.literal("Dropped Items"))
			.addOption(integer(builder, "item_render_distance", "Item Render Distance",
				"Dropped items farther away than this are not drawn. In Low-FPS mode the Low-FPS entity distance is used if it is shorter. Off = vanilla.",
				0, 128, 8, DEFAULTS.itemRenderDistance, blocksOrOff(),
				v -> cfg.itemRenderDistance = v, () -> cfg.itemRenderDistance, OptionImpact.MEDIUM))
			.addOption(integer(builder, "item_simplify_distance", "Simple Stacks Beyond",
				"Vanilla draws a dropped stack as up to 5 overlapping items. Beyond this distance (and always in Low-FPS mode) only one is drawn. Off = vanilla.",
				0, 64, 4, DEFAULTS.itemStackSimplifyDistance, blocksOrOff(),
				v -> cfg.itemStackSimplifyDistance = v, () -> cfg.itemStackSimplifyDistance, OptionImpact.MEDIUM));

		var mobs = builder.createOptionGroup()
			.setName(Component.literal("Distant Mobs"))
			.addOption(integer(builder, "simple_mob_distance", "Simple Mobs Beyond",
				"Mobs farther away than this are drawn without armor, held items and other layers, and their legs stop swinging. Players and bosses are never simplified. Off = vanilla.",
				0, 128, 4, DEFAULTS.simpleMobDistance, blocksOrOff(),
				v -> cfg.simpleMobDistance = v, () -> cfg.simpleMobDistance, OptionImpact.MEDIUM))
			.addOption(integer(builder, "low_simple_mob_distance", "Simple Mobs Beyond (Low-FPS)",
				"Shorter distance while Low-FPS mode is active. Off = use the normal distance.",
				0, 128, 4, DEFAULTS.lowFpsSimpleMobDistance, blocksOrOff(),
				v -> cfg.lowFpsSimpleMobDistance = v, () -> cfg.lowFpsSimpleMobDistance, OptionImpact.MEDIUM));

		var frames = builder.createOptionGroup()
			.setName(Component.literal("Item Frames & Maps"))
			.addOption(integer(builder, "item_frame_distance", "Frame Contents Distance",
				"Item frames farther away than this are drawn empty (the frame stays, the item or map inside is hidden). Map walls are expensive, this helps a lot in bases and spawns. Off = vanilla.",
				0, 128, 4, DEFAULTS.itemFrameDistance, blocksOrOff(),
				v -> cfg.itemFrameDistance = v, () -> cfg.itemFrameDistance, OptionImpact.MEDIUM))
			.addOption(integer(builder, "low_item_frame_distance", "Frame Contents Distance (Low-FPS)",
				"Shorter distance while Low-FPS mode is active. Off = use the normal distance.",
				0, 128, 4, DEFAULTS.lowFpsItemFrameDistance, blocksOrOff(),
				v -> cfg.lowFpsItemFrameDistance = v, () -> cfg.lowFpsItemFrameDistance, OptionImpact.MEDIUM));

		var nameTags = builder.createOptionGroup()
			.setName(Component.literal("Name Tags"))
			.addOption(integer(builder, "name_tag_distance", "Name Tag Distance",
				"Name tags of mobs (and players, see below) farther away than this are hidden. Off = vanilla.",
				0, 64, 4, DEFAULTS.nameTagDistance, blocksOrOff(),
				v -> cfg.nameTagDistance = v, () -> cfg.nameTagDistance, OptionImpact.LOW))
			.addOption(integer(builder, "low_name_tag_distance", "Name Tag Distance (Low-FPS)",
				"Shorter distance while Low-FPS mode is active. Off = use the normal distance.",
				0, 64, 4, DEFAULTS.lowFpsNameTagDistance, blocksOrOff(),
				v -> cfg.lowFpsNameTagDistance = v, () -> cfg.lowFpsNameTagDistance, OptionImpact.LOW))
			.addOption(bool(builder, "keep_player_names", "Always Show Player Names",
				"Player name tags keep the vanilla range, so you always see who is around you.",
				DEFAULTS.keepPlayerNameTags, v -> cfg.keepPlayerNameTags = v, () -> cfg.keepPlayerNameTags, OptionImpact.LOW));

		var particles = builder.createOptionGroup()
			.setName(Component.literal("Particle Limit"))
			.addOption(integer(builder, "max_same_particle", "Same Particle per Tick",
				"How many particles of the same type may start in one tick (big farms, fire, redstone). Combat particles are never limited. Off = vanilla.",
				0, 200, 5, DEFAULTS.maxSameParticlePerTick, chunksOrOff(),
				v -> cfg.maxSameParticlePerTick = v, () -> cfg.maxSameParticlePerTick, OptionImpact.MEDIUM))
			.addOption(integer(builder, "low_max_same_particle", "Same Particle per Tick (Low-FPS)",
				"Same limit while Low-FPS mode is active. Off = no limit.",
				0, 200, 5, DEFAULTS.lowFpsMaxSameParticlePerTick, chunksOrOff(),
				v -> cfg.lowFpsMaxSameParticlePerTick = v, () -> cfg.lowFpsMaxSameParticlePerTick, OptionImpact.MEDIUM));

		var sky = builder.createOptionGroup()
			.setName(Component.literal("Clouds"))
			.addOption(bool(builder, "hide_clouds_low_fps", "Hide Clouds in Low-FPS Mode",
				"Clouds are surprisingly expensive on weak graphics chips. While Low-FPS mode is active they are not drawn.",
				DEFAULTS.hideCloudsInLowFps, v -> cfg.hideCloudsInLowFps = v, () -> cfg.hideCloudsInLowFps, OptionImpact.MEDIUM));

		var sounds = builder.createOptionGroup()
			.setName(Component.literal("Sounds"))
			.addOption(integer(builder, "max_same_sound", "Same Sound per Tick",
				"How often the same sound may start in one tick (e.g. 15 TNT exploding at once). Music, records and menu sounds are never limited. Off = vanilla.",
				0, 16, 1, DEFAULTS.maxSameSoundPerTick, chunksOrOff(),
				v -> cfg.maxSameSoundPerTick = v, () -> cfg.maxSameSoundPerTick, OptionImpact.LOW))
			.addOption(integer(builder, "low_max_same_sound", "Same Sound per Tick (Low-FPS)",
				"Same limit while Low-FPS mode is active. Off = no limit.",
				0, 16, 1, DEFAULTS.lowFpsMaxSameSoundPerTick, chunksOrOff(),
				v -> cfg.lowFpsMaxSameSoundPerTick = v, () -> cfg.lowFpsMaxSameSoundPerTick, OptionImpact.LOW));

		var weather = builder.createOptionGroup()
			.setName(Component.literal("Weather"))
			.addOption(integer(builder, "rain_particles", "Rain Splashes",
				"How many rain splash particles appear on the ground, compared to vanilla. The rain itself is not changed.",
				0, 100, 10, DEFAULTS.rainParticlePercent, percent(),
				v -> cfg.rainParticlePercent = v, () -> cfg.rainParticlePercent, OptionImpact.LOW))
			.addOption(integer(builder, "low_rain_particles", "Rain Splashes (Low-FPS)",
				"Rain splash particles while Low-FPS mode is active.",
				0, 100, 10, DEFAULTS.lowFpsRainParticlePercent, percent(),
				v -> cfg.lowFpsRainParticlePercent = v, () -> cfg.lowFpsRainParticlePercent, OptionImpact.LOW));

		var other = builder.createOptionGroup()
			.setName(Component.literal("Other"))
			.addOption(builder.createExternalButtonOption(id("open_menu"))
				.setName(Component.literal("Presets & Reset"))
				.setTooltip(Component.literal("Opens the PulseClient menu: one-click presets (Laptop, Balanced, Quality), reset all settings, and the update log."))
				.setScreenConsumer(parent -> net.minecraft.client.Minecraft.getInstance().gui.setScreen(new PulseMenuScreen(parent))))
			.addOption(bool(builder, "show_changelog", "Show Update Log After Updates",
				"Shows the PulseClient update log once on the title screen after an update. You can always open it from Mod Menu.",
				DEFAULTS.showChangelogOnUpdate, v -> cfg.showChangelogOnUpdate = v, () -> cfg.showChangelogOnUpdate, OptionImpact.LOW));

		// One page per area, listed under "PulseClient" in the Video Settings sidebar (like MoreCulling or Sodium Extra).
		builder.registerOwnModOptions()
			.setName("PulseClient")
			.setNonTintedIcon(id("textures/settings_icon.png"))
			.addPage(page(builder, "Low-FPS Mode", adaptive))
			.addPage(page(builder, "Block Entities", blockEntities))
			.addPage(page(builder, "Entities", mobs, frames, items, nameTags))
			.addPage(page(builder, "Particles & Sky", particles, sky))
			.addPage(page(builder, "Chunk Loading", chunks, threads))
			.addPage(page(builder, "Sounds & Weather", sounds, weather))
			.addPage(page(builder, "General", other));
	}

	private static net.caffeinemc.mods.sodium.api.config.structure.OptionPageBuilder page(
		ConfigBuilder builder, String name, net.caffeinemc.mods.sodium.api.config.structure.OptionGroupBuilder... groups) {
		var page = builder.createOptionPage().setName(Component.literal(name));
		for (var group : groups) page.addOptionGroup(group);
		return page;
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(PulseClient.MOD_ID, path);
	}

	private static BooleanOptionBuilder bool(ConfigBuilder b, String key, String name, String tooltip, boolean def,
											 Consumer<Boolean> set, Supplier<Boolean> get, OptionImpact impact) {
		return b.createBooleanOption(id(key))
			.setName(Component.literal(name))
			.setTooltip(Component.literal(tooltip))
			.setImpact(impact)
			.setStorageHandler(SAVE)
			.setDefaultValue(def)
			.setBinding(set, get);
	}

	private static IntegerOptionBuilder integer(ConfigBuilder b, String key, String name, String tooltip,
												int min, int max, int step, int def, ControlValueFormatter fmt,
												Consumer<Integer> set, Supplier<Integer> get, OptionImpact impact) {
		return b.createIntegerOption(id(key))
			.setName(Component.literal(name))
			.setTooltip(Component.literal(tooltip))
			.setImpact(impact)
			.setStorageHandler(SAVE)
			.setRange(min, max, step)
			.setValueFormatter(fmt)
			.setDefaultValue(def)
			.setBinding(set, get);
	}

	private static ControlValueFormatter fps() {
		return v -> Component.literal(v + " FPS");
	}

	private static ControlValueFormatter percent() {
		return v -> Component.literal(v + "%");
	}

	private static ControlValueFormatter blocks() {
		return v -> Component.literal(v + " blocks");
	}

	private static ControlValueFormatter blocksOrOff() {
		return v -> Component.literal(v == 0 ? "Off" : v + " blocks");
	}

	private static ControlValueFormatter chunksOrOff() {
		return v -> Component.literal(v == 0 ? "Off" : String.valueOf(v));
	}
}
