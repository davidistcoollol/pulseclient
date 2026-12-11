package dev.pulseclient.client;

import com.mojang.blaze3d.platform.FramerateLimitTracker;
import dev.pulseclient.PulseClient;
import net.minecraft.client.Minecraft;

/**
 * Decides once per second whether the game is in "low FPS" mode.
 * Uses an average over a few seconds plus two thresholds (hysteresis) and a minimum hold time,
 * so the mode does not flip back and forth every second.
 */
public final class PulsePerformanceManager {
	private static final int MAX_SAMPLES = 10;
	private static final int[] samples = new int[MAX_SAMPLES];
	private static int sampleCount;
	private static int sampleIndex;
	private static int tickCounter;
	private static int secondsInLowMode;
	private static volatile boolean lowFps;
	private static volatile boolean forced;
	private static Object lastLevel;
	private static int warmupSeconds;
	private static int secondsSinceLowEnded = Integer.MAX_VALUE;
	private static int currentHoldSeconds;

	private PulsePerformanceManager() {}

	public static boolean isLowFps() {
		return forced || lowFps;
	}

	/** True while the player keeps Low-FPS mode on with the key. */
	static boolean isForced() {
		return forced;
	}

	/** Switches between "always on" and automatic. Returns the new state. */
	static boolean toggleForced() {
		forced = !forced;
		// Start the automatic mode fresh, with FPS measured from now on.
		reset();
		PulseClient.LOGGER.info("Low-FPS mode {}", forced ? "forced on by key" : "back to automatic");
		return forced;
	}

	static void onClientTick(Minecraft client) {
		// getFps() itself is only updated once per second, so sampling every 20 ticks is enough.
		if (++tickCounter < 20) return;
		tickCounter = 0;

		PulseConfig cfg = PulseConfig.get();
		if (secondsSinceLowEnded < Integer.MAX_VALUE) secondsSinceLowEnded++;

		// New world / dimension: give chunk loading and Java warm-up a moment before measuring.
		if (client.level != lastLevel) {
			lastLevel = client.level;
			warmupSeconds = cfg.warmupSeconds;
			reset();
		}
		if (client.level == null) forced = false; // only for the current world or server
		if (!cfg.adaptiveEnabled || client.level == null) {
			reset();
			return;
		}
		// Paused, a menu/inventory open, window in background or player AFK: the FPS are lowered on purpose,
		// so do not measure. The current mode is kept, otherwise it would flip on every opened chest.
		var limiter = client.getFramerateLimitTracker();
		if (client.isPaused() || client.gui.screen() != null || !client.isWindowActive()
			|| limiter.getThrottleReason() != FramerateLimitTracker.FramerateThrottleReason.NONE) {
			sampleCount = 0;
			return;
		}
		if (forced) { // nothing to decide, and these FPS say nothing about normal mode
			sampleCount = 0;
			return;
		}
		if (warmupSeconds > 0) {
			warmupSeconds--;
			return;
		}

		int fps = client.getFps();
		// Values this low are not real gameplay FPS (loading stall, FPS limiter of another mod): ignore.
		if (fps < cfg.ignoreBelowFps) return;
		samples[sampleIndex] = fps;
		sampleIndex = (sampleIndex + 1) % MAX_SAMPLES;
		if (sampleCount < MAX_SAMPLES) sampleCount++;

		int window = Math.max(1, Math.min(cfg.averageSeconds, MAX_SAMPLES));
		if (sampleCount < window) return;
		int avg = average(window);
		int cap = fpsCap(client, limiter.getFramerateLimit());
		int exit = effectiveExit(cfg.exitLowFps, cap);
		int enter = effectiveEnter(cfg.enterLowFps, exit);

		if (!lowFps && avg < enter) {
			setLow(true, avg);
		} else if (lowFps) {
			secondsInLowMode++;
			if (avg > exit && secondsInLowMode >= currentHoldSeconds) setLow(false, avg);
		}
	}

	/** The most FPS this setup can show: the FPS limit or the refresh rate of the screen. */
	private static int fpsCap(Minecraft client, int limit) {
		var monitor = client.getWindow().findBestMonitor();
		int refresh = monitor == null ? 0 : Math.round(monitor.currentMode().getRefreshRate());
		return refresh > 0 ? Math.min(limit, refresh) : limit;
	}

	/** With a 30 or 60 FPS cap the configured value may be out of reach; 90% of the cap is always reachable. */
	static int effectiveExit(int configured, int cap) {
		return Math.min(configured, cap * 9 / 10);
	}

	/** Keeps a gap below the exit value, so the mode does not flicker and a low cap alone never triggers it. */
	static int effectiveEnter(int configured, int exit) {
		return Math.min(configured, exit - Math.max(3, exit / 10));
	}

	private static int average(int window) {
		int sum = 0;
		for (int i = 1; i <= window; i++) {
			sum += samples[(sampleIndex - i + MAX_SAMPLES) % MAX_SAMPLES];
		}
		return sum / window;
	}

	private static void setLow(boolean value, int avg) {
		PulseConfig cfg = PulseConfig.get();
		if (value) {
			// Came back quickly after the last low phase? Then the scene is simply heavy:
			// stay in low mode longer each time (up to maxLowSeconds) instead of bouncing in and out.
			currentHoldSeconds = secondsSinceLowEnded <= cfg.reEnterWindowSeconds
				? Math.min(currentHoldSeconds * 2, cfg.maxLowSeconds)
				: cfg.minLowSeconds;
		} else {
			secondsSinceLowEnded = 0;
		}
		lowFps = value;
		secondsInLowMode = 0;
		PulseClient.LOGGER.info("Low-FPS mode {} (avg {} FPS{})", value ? "ON" : "OFF", avg,
			value ? ", hold " + currentHoldSeconds + "s" : "");
	}

	private static void reset() {
		if (lowFps) {
			PulseClient.LOGGER.info("Low-FPS mode OFF (neutral state)");
			secondsSinceLowEnded = 0;
		}
		lowFps = false;
		sampleCount = 0;
		secondsInLowMode = 0;
	}
}
