package dev.pulseclient.client.mixin;

import dev.pulseclient.client.PulseConfig;
import dev.pulseclient.client.PulsePerformanceManager;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.ThreadLocalRandom;

/**
 * In low-FPS mode, skips most unimportant particles BEFORE they are created
 * (no object is allocated, so the garbage collector has less to clean up).
 * Combat-relevant particles are always kept.
 */
@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
	@Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
	private void pulseclient$throttle(ParticleOptions options, double x, double y, double z,
									  double xSpeed, double ySpeed, double zSpeed,
									  CallbackInfoReturnable<Particle> cir) {
		ParticleType<?> type = options.getType();
		if (pulseclient$isImportant(type)) return;
		// Per-type cap: big farms / fire / redstone can spawn hundreds of the same particle per tick.
		if (!dev.pulseclient.client.PulseParticleLimiter.allow(type)) {
			cir.setReturnValue(null);
			return;
		}
		// Explosions stay visible in Low-FPS mode; only the per-type cap above applies to them.
		if (type == ParticleTypes.EXPLOSION || !PulsePerformanceManager.isLowFps()) return;
		if (ThreadLocalRandom.current().nextDouble() >= PulseConfig.get().lowFpsParticleKeepRatio) {
			cir.setReturnValue(null); // vanilla already handles a null particle here
		}
	}

	@org.spongepowered.asm.mixin.Unique
	private static boolean pulseclient$isImportant(ParticleType<?> type) {
		return type == ParticleTypes.TOTEM_OF_UNDYING
			|| type == ParticleTypes.CRIT
			|| type == ParticleTypes.ENCHANTED_HIT
			|| type == ParticleTypes.SWEEP_ATTACK
			|| type == ParticleTypes.DAMAGE_INDICATOR
			|| type == ParticleTypes.EXPLOSION_EMITTER;
	}
}
