package dev.pulseclient.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.pulseclient.PulseClient;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Simple JSON config in config/pulseclient.json. Missing values fall back to the defaults below. */
public final class PulseConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pulseclient.json");
	private static PulseConfig instance = new PulseConfig();
	private static boolean loaded;

	/** Master switch for the adaptive performance mode. */
	public boolean adaptiveEnabled = true;
	/** Low-FPS mode turns ON when the average FPS falls below this value. */
	public int enterLowFps = 40;
	/** Low-FPS mode turns OFF again only when the average FPS rises above this value (hysteresis). */
	public int exitLowFps = 52;
	/** How many one-second FPS samples are averaged. */
	public int averageSeconds = 3;
	/** Low-FPS mode stays on at least this long, so it does not flicker on and off. */
	public int minLowSeconds = 5;
	/** If low mode is needed again within this many seconds, the hold time doubles... */
	public int reEnterWindowSeconds = 60;
	/** ...up to this maximum. */
	public int maxLowSeconds = 60;
	/** Seconds to wait after joining a world / changing dimension before measuring. */
	public int warmupSeconds = 10;
	/** FPS samples below this are ignored (loading stalls, other FPS limiters). */
	public int ignoreBelowFps = 5;
	/** Share of unimportant particles still spawned in low-FPS mode (0.0 = none, 1.0 = all). */
	public double lowFpsParticleKeepRatio = 0.25;
	/** In low-FPS mode, normal entities farther away than this (in blocks) are not drawn. */
	public int lowFpsEntityDistance = 24;
	/** Block entities (chests, signs, banners, ...) farther away than this are never drawn. 0 = off. */
	public int blockEntityDistance = 48;
	/** Shorter block entity limit while low-FPS mode is active. 0 = off. */
	public int lowFpsBlockEntityDistance = 24;
	/** Max chunks per tick the client asks the server for. 0 = vanilla (no cap). */
	public int maxChunksPerTick = 10;
	/** Lower chunk cap while Low-FPS mode is active. 0 = no cap. */
	public int lowFpsMaxChunksPerTick = 4;
	/** Dropped item stacks farther away than this are drawn as a single item instead of up to 5. 0 = off. */
	public int itemStackSimplifyDistance = 16;
	/** Dropped items farther away than this are not drawn at all. 0 = off. */
	public int itemRenderDistance = 48;
	/** Mobs farther away than this are drawn simplified (no armor/held items/layers, no limb swing). 0 = off. */
	public int simpleMobDistance = 32;
	/** Same, while Low-FPS mode is active. 0 = use normal distance. */
	public int lowFpsSimpleMobDistance = 16;
	/** Item frames farther away than this are drawn without their item or map. 0 = off. */
	public int itemFrameDistance = 32;
	/** Same, while Low-FPS mode is active. */
	public int lowFpsItemFrameDistance = 16;
	/** Name tags farther away than this are hidden. 0 = off (vanilla). */
	public int nameTagDistance = 32;
	/** Same, while Low-FPS mode is active. */
	public int lowFpsNameTagDistance = 16;
	/** Player names always use the vanilla range. */
	public boolean keepPlayerNameTags = true;
	/** Hide clouds while Low-FPS mode is active. */
	public boolean hideCloudsInLowFps = true;
	/** Max particles of the same type started per tick. 0 = no limit. */
	public int maxSameParticlePerTick = 60;
	/** Same, while Low-FPS mode is active. */
	public int lowFpsMaxSameParticlePerTick = 20;
	/** Max copies of the same sound started in one tick. 0 = no limit. */
	public int maxSameSoundPerTick = 4;
	/** Same, while Low-FPS mode is active. */
	public int lowFpsMaxSameSoundPerTick = 2;
	/** Share of rain splash particles (percent of vanilla). */
	public int rainParticlePercent = 50;
	/** Same, while Low-FPS mode is active. */
	public int lowFpsRainParticlePercent = 10;
	/** Worker threads for world generation and chunk loading. 0 = Auto (vanilla: CPU threads - 1). Needs restart. */
	public int backgroundThreads = 0;
	/** Show the update log once on the title screen after PulseClient was updated. */
	public boolean showChangelogOnUpdate = true;
	/** Internal: last preset applied from the PulseClient menu. */
	public String lastPreset = "BALANCED";
	/** Internal: last version whose update log was shown. */
	public String lastSeenChangelogVersion = "";
	/** Internal: the FPS limit was matched to the screen once (only if it was still vanilla's default). */
	public boolean fpsLimitChecked = false;

	public static PulseConfig get() {
		return instance;
	}

	/** Value for the current mode. A Low-FPS value of 0 means "use the normal value". */
	public static int forMode(int normal, int lowFps) {
		return PulsePerformanceManager.isLowFps() && lowFps > 0 ? lowFps : normal;
	}

	/** Reads the file once; later calls do nothing, so everyone keeps using the same instance. */
	public static synchronized void load() {
		if (loaded) return;
		loaded = true;
		try {
			if (Files.exists(FILE)) {
				PulseConfig fromFile = GSON.fromJson(Files.readString(FILE), PulseConfig.class);
				if (fromFile != null) instance = fromFile;
			} else {
				// First start ever: nothing was updated, so do not pop up the update log.
				instance.lastSeenChangelogVersion = PulseClient.version();
			}
		} catch (Exception e) {
			PulseClient.LOGGER.warn("Could not read {}, using defaults", FILE, e);
		}
		save(); // writes the file with all keys, including new ones
	}

	public static void save() {
		try {
			Files.createDirectories(FILE.getParent());
			Files.writeString(FILE, GSON.toJson(instance));
		} catch (IOException e) {
			PulseClient.LOGGER.warn("Could not write {}", FILE, e);
		}
	}
}
