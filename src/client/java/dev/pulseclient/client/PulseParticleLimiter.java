package dev.pulseclient.client;

import net.minecraft.core.particles.ParticleType;

import java.util.IdentityHashMap;
import java.util.Map;

/** Counts particles started per type in the current tick; extra ones are skipped. */
public final class PulseParticleLimiter {
	private static final Map<ParticleType<?>, Integer> spawnedThisTick = new IdentityHashMap<>();

	private PulseParticleLimiter() {}

	public static boolean allow(ParticleType<?> type) {
		PulseConfig cfg = PulseConfig.get();
		int limit = PulsePerformanceManager.isLowFps() ? cfg.lowFpsMaxSameParticlePerTick : cfg.maxSameParticlePerTick;
		if (limit <= 0) return true;
		return spawnedThisTick.merge(type, 1, Integer::sum) <= limit;
	}

	static void onTickEnd() {
		if (!spawnedThisTick.isEmpty()) spawnedThisTick.clear();
	}
}
