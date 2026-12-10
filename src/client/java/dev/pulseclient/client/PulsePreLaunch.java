package dev.pulseclient.client;

import dev.pulseclient.PulseClient;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

/**
 * Runs before any Minecraft class is loaded. Minecraft reads "max.bg.threads" once when it creates
 * its background worker pool (world generation, chunk loading), so it has to be set this early.
 * Must not touch Minecraft classes here.
 */
public class PulsePreLaunch implements PreLaunchEntrypoint {
	@Override
	public void onPreLaunch() {
		PulseConfig.load();
		int threads = PulseConfig.get().backgroundThreads;
		if (threads <= 0) return; // Auto: vanilla decides (CPU threads - 1)
		if (System.getProperty("max.bg.threads") != null) {
			PulseClient.LOGGER.info("max.bg.threads already set by JVM flag ({}), PulseClient setting ignored",
				System.getProperty("max.bg.threads"));
			return;
		}
		System.setProperty("max.bg.threads", Integer.toString(threads));
		PulseClient.LOGGER.info("Background worker threads set to {}", threads);
	}
}
