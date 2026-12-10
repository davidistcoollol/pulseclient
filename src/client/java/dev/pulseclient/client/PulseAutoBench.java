package dev.pulseclient.client;

import dev.pulseclient.PulseClient;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.InactivityFpsLimit;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Unattended benchmark for A/B tests. If config/pulseclient-autobench.txt exists
 * ("warmupSeconds benchSeconds label"), PulseClient waits in the world, runs /pulse bench,
 * deletes the file and closes the game. Launch with: prismlauncher --launch INSTANCE --world WORLD
 */
public final class PulseAutoBench {
	private static final Path TRIGGER = FabricLoader.getInstance().getConfigDir().resolve("pulseclient-autobench.txt");

	private static boolean active;
	private static int warmupTicks;
	private static int benchSeconds;
	private static int inWorldTicks;
	private static boolean started;
	private static InactivityFpsLimit savedLimit;
	private static int savedMaxFps;
	private static boolean savedVsync;

	private PulseAutoBench() {}

	static void init() {
		if (!Files.exists(TRIGGER)) return;
		try {
			String[] parts = Files.readString(TRIGGER).trim().split("\s+", 3);
			warmupTicks = Integer.parseInt(parts[0]) * 20;
			benchSeconds = Integer.parseInt(parts[1]);
			PulseBenchmark.label = parts.length > 2 ? parts[2] : "auto";
			active = true;
			PulseClient.LOGGER.info("Auto benchmark armed: warmup {}s, bench {}s, label '{}'",
				warmupTicks / 20, benchSeconds, PulseBenchmark.label);
		} catch (IOException | RuntimeException e) {
			PulseClient.LOGGER.warn("Invalid {}", TRIGGER, e);
		}
	}

	static void onTick(Minecraft client) {
		if (!active || client.level == null || client.player == null) return;
		if (savedLimit == null) {
			// Nobody touches the game during an auto run, so vanilla's AFK limit (30 FPS) would kick in.
			savedLimit = client.options.inactivityFpsLimit().get();
			client.options.inactivityFpsLimit().set(InactivityFpsLimit.MINIMIZED);
			// Uncapped, so differences between setups are not hidden behind a 60 FPS cap.
			savedMaxFps = client.options.framerateLimit().get();
			savedVsync = client.options.enableVsync().get();
			client.options.framerateLimit().set(net.minecraft.client.Options.UNLIMITED_FRAMERATE_CUTOFF);
			client.options.enableVsync().set(false);
		}
		if (!started) {
			if (++inWorldTicks >= warmupTicks) {
				started = true;
				PulseBenchmark.start(benchSeconds);
			}
			return;
		}
		if (PulseBenchmark.isRunning()) return;
		active = false;
		client.options.inactivityFpsLimit().set(savedLimit);
		client.options.framerateLimit().set(savedMaxFps);
		client.options.enableVsync().set(savedVsync);
		client.options.save();
		try {
			Files.deleteIfExists(TRIGGER);
		} catch (IOException e) {
			PulseClient.LOGGER.warn("Could not delete {}", TRIGGER, e);
		}
		PulseClient.LOGGER.info("Auto benchmark done, closing the game");
		client.stop();
	}
}
