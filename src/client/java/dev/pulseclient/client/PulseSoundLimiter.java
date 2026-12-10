package dev.pulseclient.client;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

/**
 * Counts how often each sound was started in the current tick.
 * Music, records, voice and UI sounds are never limited.
 */
public final class PulseSoundLimiter {
	private static final Map<Identifier, Integer> playedThisTick = new HashMap<>();

	private PulseSoundLimiter() {}

	public static synchronized boolean allow(SoundInstance sound) {
		PulseConfig cfg = PulseConfig.get();
		int limit = PulsePerformanceManager.isLowFps() ? cfg.lowFpsMaxSameSoundPerTick : cfg.maxSameSoundPerTick;
		if (limit <= 0 || sound.isRelative()) return true; // 0 = off; relative = UI / player-attached sounds
		switch (sound.getSource().name()) {
			case "MASTER", "MUSIC", "RECORDS", "VOICE", "UI" -> {
				return true;
			}
			default -> {
			}
		}
		Identifier id = sound.getIdentifier();
		if (id == null) return true;
		int count = playedThisTick.merge(id, 1, Integer::sum);
		return count <= limit;
	}

	static synchronized void onTickEnd() {
		if (!playedThisTick.isEmpty()) playedThisTick.clear();
	}
}
