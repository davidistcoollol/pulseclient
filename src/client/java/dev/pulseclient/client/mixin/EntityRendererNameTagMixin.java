package dev.pulseclient.client.mixin;

import dev.pulseclient.client.PulseConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Name tags are text with a background, drawn for every named mob and player in range.
 * Beyond a distance PulseClient skips them. Player names can be kept at vanilla range.
 */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererNameTagMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V",
		at = @At("TAIL"))
	private void pulseclient$limitNameTags(Entity entity, EntityRenderState state, float partialTick, CallbackInfo ci) {
		if (state.nameTag == null && state.scoreText == null) return;
		PulseConfig cfg = PulseConfig.get();
		if (entity instanceof Player && cfg.keepPlayerNameTags) return;
		int dist = PulseConfig.forMode(cfg.nameTagDistance, cfg.lowFpsNameTagDistance);
		if (dist <= 0) return;
		var cam = Minecraft.getInstance().gameRenderer.mainCamera().position();
		if (entity.distanceToSqr(cam) <= (double) dist * dist) return;
		state.nameTag = null;
		state.scoreText = null;
	}
}
