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
