package dev.pulseclient.client;

import dev.pulseclient.PulseClient;
import net.caffeinemc.mods.sodium.client.gui.VideoSettingsScreen;
import net.minecraft.client.gui.screens.Screen;

import java.lang.reflect.Field;

/** Only loaded when Sodium is installed. */
final class PulseSodiumCompat {
	private PulseSodiumCompat() {}

	/** If the given screen is Sodium's Video Settings, returns a freshly created one (same parent), else null. */
	static Screen reopenIfVideoSettings(Screen screen) {
		if (!(screen instanceof VideoSettingsScreen)) return null;
		try {
			Field prev = VideoSettingsScreen.class.getDeclaredField("prevScreen");
			prev.setAccessible(true);
			return VideoSettingsScreen.createScreen((Screen) prev.get(screen));
		} catch (ReflectiveOperationException | RuntimeException e) {
			PulseClient.LOGGER.warn("Could not refresh Sodium video settings", e);
			return null;
		}
	}
}
