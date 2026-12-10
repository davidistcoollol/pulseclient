package dev.pulseclient.client.mixin;

import dev.pulseclient.client.PulseConfig;
import dev.pulseclient.client.PulsePerformanceManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla draws a dropped stack as up to 5 overlapping item models.
 * Far away (or in Low-FPS mode) PulseClient draws just one: looks the same from a distance,
 * but costs a fraction of the work in mob farms and item piles.
 */
@Mixin(ItemEntityRenderer.class)
public abstract class ItemEntityRendererMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V",
		at = @At("TAIL"))
	private void pulseclient$simplifyStack(ItemEntity entity, ItemEntityRenderState state, float partialTick, CallbackInfo ci) {
		if (state.count <= 1) return;
		PulseConfig cfg = PulseConfig.get();
		if (PulsePerformanceManager.isLowFps()) {
			state.count = 1;
			return;
		}
		int dist = cfg.itemStackSimplifyDistance;
		if (dist <= 0) return;
		Vec3 cam = Minecraft.getInstance().gameRenderer.mainCamera().position();
		if (entity.distanceToSqr(cam) > (double) dist * dist) state.count = 1;
	}
}
