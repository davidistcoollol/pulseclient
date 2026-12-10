package dev.pulseclient.client.mixin;

import dev.pulseclient.client.PulseSoundLimiter;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Drops extra copies of the same sound in one tick (15 TNT = 15 identical explosion sounds at once). */
@Mixin(SoundManager.class)
public abstract class SoundManagerMixin {
	@Inject(method = "play", at = @At("HEAD"), cancellable = true)
	private void pulseclient$limitSameSound(SoundInstance sound, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
		if (!PulseSoundLimiter.allow(sound)) {
			cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
		}
	}
}
