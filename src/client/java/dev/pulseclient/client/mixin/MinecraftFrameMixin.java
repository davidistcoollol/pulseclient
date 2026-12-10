package dev.pulseclient.client.mixin;

import dev.pulseclient.client.PulseBenchmark;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Feeds every rendered frame into the benchmark (does nothing unless /pulse bench is running). */
@Mixin(Minecraft.class)
public abstract class MinecraftFrameMixin {
	@Inject(method = "renderFrame", at = @At("HEAD"))
	private void pulseclient$onFrame(boolean advanceGameTime, CallbackInfo ci) {
		PulseBenchmark.onFrame();
	}
}
