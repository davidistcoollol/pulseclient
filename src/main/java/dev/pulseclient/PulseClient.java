package dev.pulseclient;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Shared constants. PulseClient is client-only; all logic lives in the client source set. */
public final class PulseClient {
	public static final String MOD_ID = "pulseclient";
	public static final Logger LOGGER = LoggerFactory.getLogger("PulseClient");

	private PulseClient() {}

	public static String version() {
		return FabricLoader.getInstance().getModContainer(MOD_ID)
			.map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("?");
	}
}
