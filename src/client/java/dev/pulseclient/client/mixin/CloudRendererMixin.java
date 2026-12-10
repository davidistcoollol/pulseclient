package dev.pulseclient.client.mixin;

import dev.pulseclient.client.PulseConfig;
import dev.pulseclient.client.PulsePerformanceManager;
import net.minecraft.client.renderer.CloudRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Clouds are surprisingly expensive on weak GPUs: skip drawing them while Low-FPS mode is active. */
@Mixin(CloudRenderer.class)
public abstract class CloudRendererMixin {
	@Inject(method = "render(Lnet/minecraft/client/CloudStatus;Lcom/mojang/renderpearl/api/commands/RenderPass;)V",
		at = @At("HEAD"), cancellable = true)
	private void pulseclient$skipClouds(CallbackInfo ci) {
		if (pulseclient$hide()) ci.cancel();
	}

	@Inject(method = "renderOit", at = @At("HEAD"), cancellable = true)
	private void pulseclient$skipCloudsOit(CallbackInfo ci) {
		if (pulseclient$hide()) ci.cancel();
	}

	private static boolean pulseclient$hide() {
		return PulseConfig.get().hideCloudsInLowFps && PulsePerformanceManager.isLowFps();
	}
}
