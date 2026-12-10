package dev.pulseclient.client.mixin;

import dev.pulseclient.client.PulseConfig;
import net.minecraft.client.multiplayer.ChunkBatchSizeCalculator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The client tells the server how many chunks per tick it wants (chunk batching).
 * Vanilla only looks at how fast chunks are processed and can ask for big bursts,
 * which cause lag spikes while flying. We cap that wish, lower still in Low-FPS mode.
 */
@Mixin(ChunkBatchSizeCalculator.class)
public abstract class ChunkBatchSizeCalculatorMixin {
	@Inject(method = "getDesiredChunksPerTick", at = @At("RETURN"), cancellable = true)
	private void pulseclient$capChunksPerTick(CallbackInfoReturnable<Float> cir) {
		PulseConfig cfg = PulseConfig.get();
		int cap = PulseConfig.forMode(cfg.maxChunksPerTick, cfg.lowFpsMaxChunksPerTick);
		if (cap <= 0) return; // 0 = no cap
		if (cir.getReturnValueF() > cap) cir.setReturnValue((float) cap);
	}
}
