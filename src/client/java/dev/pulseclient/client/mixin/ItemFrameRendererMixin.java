package dev.pulseclient.client.mixin;

import dev.pulseclient.client.PulseConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import net.minecraft.world.entity.decoration.ItemFrame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Beyond a distance, item frames are drawn empty: the frame stays, the item or map inside is skipped.
 * Maps on walls (map art) are especially expensive, this helps a lot in bases and server spawns.
 */
@Mixin(ItemFrameRenderer.class)
public abstract class ItemFrameRendererMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/decoration/ItemFrame;Lnet/minecraft/client/renderer/entity/state/ItemFrameRenderState;F)V",
		at = @At("TAIL"))
	private void pulseclient$hideDistantContents(ItemFrame frame, ItemFrameRenderState state, float partialTick, CallbackInfo ci) {
		PulseConfig cfg = PulseConfig.get();
		int dist = PulseConfig.forMode(cfg.itemFrameDistance, cfg.lowFpsItemFrameDistance);
		if (dist <= 0) return;
		var cam = Minecraft.getInstance().gameRenderer.mainCamera().position();
		if (frame.distanceToSqr(cam) <= (double) dist * dist) return;
		state.mapId = null;
		state.item.clear();
	}
}
