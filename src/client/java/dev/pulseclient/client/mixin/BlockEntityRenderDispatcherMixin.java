package dev.pulseclient.client.mixin;

import dev.pulseclient.client.PulseConfig;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Skips distant block entities (chests, signs, banners, skulls, ...) before their render state is built.
 * Normal limit is always active; in low-FPS mode a shorter limit is used.
 * Renderers that must be seen from far away (beacon beams etc.) are never touched.
 */
@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderDispatcherMixin {
	@Shadow
	private Vec3 cameraPos;

	@Shadow
	public abstract <E extends BlockEntity, S extends BlockEntityRenderState> BlockEntityRenderer<E, S> getRenderer(E blockEntity);

	@Inject(method = "tryExtractRenderState", at = @At("HEAD"), cancellable = true)
	private <E extends BlockEntity, S extends BlockEntityRenderState> void pulseclient$distanceCull(
		E blockEntity, float partialTick, ModelFeatureRenderer.CrumblingOverlay crumbling, boolean flag,
		CallbackInfoReturnable<S> cir) {
		if (cameraPos == null) return;
		PulseConfig cfg = PulseConfig.get();
		int max = PulseConfig.forMode(cfg.blockEntityDistance, cfg.lowFpsBlockEntityDistance);
		if (max <= 0) return; // 0 = feature off

		var pos = blockEntity.getBlockPos();
		double dx = pos.getX() + 0.5 - cameraPos.x;
		double dy = pos.getY() + 0.5 - cameraPos.y;
		double dz = pos.getZ() + 0.5 - cameraPos.z;
		if (dx * dx + dy * dy + dz * dz <= (double) max * max) return;

		BlockEntityRenderer<E, S> renderer = getRenderer(blockEntity);
		if (renderer != null && renderer.shouldRenderOffScreen()) return; // beacons and similar stay visible
		cir.setReturnValue(null); // vanilla already returns null for "do not render"
	}
}
