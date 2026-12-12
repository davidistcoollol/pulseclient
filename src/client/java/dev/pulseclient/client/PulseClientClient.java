package dev.pulseclient.client;

import dev.pulseclient.PulseClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;

public class PulseClientClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		PulseConfig.load();
		ClientTickEvents.END_CLIENT_TICK.register(PulsePerformanceManager::onClientTick);
		ClientTickEvents.END_CLIENT_TICK.register(PulseClientClient::maybeShowChangelog);
		ClientTickEvents.END_CLIENT_TICK.register(PulseClientClient::matchFpsLimitOnce);
		ClientTickEvents.END_CLIENT_TICK.register(client -> PulseSoundLimiter.onTickEnd());
		ClientTickEvents.END_CLIENT_TICK.register(client -> PulseParticleLimiter.onTickEnd());
		ClientTickEvents.END_CLIENT_TICK.register(PulseBenchmark::onTick);
		ClientTickEvents.END_CLIENT_TICK.register(PulseRecorder::onTick);
		PulseAutoBench.init();
		ClientTickEvents.END_CLIENT_TICK.register(PulseAutoBench::onTick);
		PulseKeys.register();
		ClientTickEvents.END_CLIENT_TICK.register(PulseKeys::onTick);
		PulseCommands.register();
		PulseClient.LOGGER.info("PulseClient loaded (adaptive mode: {})", PulseConfig.get().adaptiveEnabled ? "on" : "off");
	}

	/**
	 * Once: if the FPS limit is still vanilla's default (120 with VSync), set it to the screen's refresh rate and turn
	 * VSync off. More frames than the screen shows only cost CPU and heat; VSync adds input lag and can halve the FPS
	 * when a frame is late. Settings the player changed are never touched.
	 */
	private static void matchFpsLimitOnce(Minecraft client) {
		PulseConfig cfg = PulseConfig.get();
		if (cfg.fpsLimitChecked) return;
		var monitor = client.getWindow().findBestMonitor();
		if (monitor == null) return; // try again next tick
		int refresh = Math.round(monitor.currentMode().getRefreshRate());
		cfg.fpsLimitChecked = true;
		PulseConfig.save();
		if (refresh <= 0 || client.options.framerateLimit().get() != DEFAULT_FPS_LIMIT) return;
		// Steps of 10 like the video settings slider (Sodium resets other values), 260 would mean "unlimited".
		int limit = Math.max(30, Math.min(250, Math.round(refresh / 10f) * 10));
		client.options.framerateLimit().set(limit);
		client.options.enableVsync().set(false);
		client.options.save();
		PulseClient.LOGGER.info("FPS limit set to {} (screen: {} Hz), VSync off", limit, refresh);
	}

	private static final int DEFAULT_FPS_LIMIT = 120;

	/** Shows the update log once on the title screen after an update. */
	private static void maybeShowChangelog(Minecraft client) {
		PulseConfig cfg = PulseConfig.get();
		String version = PulseClient.version();
		if (!cfg.showChangelogOnUpdate || version.equals(cfg.lastSeenChangelogVersion)) return;
		if (!(client.gui.screen() instanceof TitleScreen title)) return;
		cfg.lastSeenChangelogVersion = version;
		PulseConfig.save();
		client.gui.setScreen(new PulseChangelogScreen(title));
	}
}
