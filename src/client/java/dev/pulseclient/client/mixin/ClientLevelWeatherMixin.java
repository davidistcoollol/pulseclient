package dev.pulseclient.client.mixin;

import dev.pulseclient.client.PulseConfig;
import dev.pulseclient.client.PulsePerformanceManager;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Rain itself stays, but fewer splash/smoke particles are spawned where drops hit the ground.
 * Vanilla uses 0.225 particles per block in the rain radius; we scale that number.
 */
@Mixin(ClientLevel.class)
public abstract class ClientLevelWeatherMixin {
	@ModifyConstant(method = "tickWeatherEffects", constant = @Constant(floatValue = 0.225f),
		require = 0) // cosmetic: if another rain mod changes this spot, skip it instead of crashing
	private float pulseclient$scaleRainParticles(float original) {
		PulseConfig cfg = PulseConfig.get();
		int percent = PulsePerformanceManager.isLowFps() ? cfg.lowFpsRainParticlePercent : cfg.rainParticlePercent;
		return original * Math.max(0, Math.min(percent, 100)) / 100f;
	}
}
