package dev.pulseclient.client.mixin;

import dev.pulseclient.client.PulseConfig;
import dev.pulseclient.client.PulsePerformanceManager;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * In low-FPS mode, distant ordinary entities are not drawn.
 * Players, projectiles, bosses, end crystals and ghasts always stay visible.
 * Does not touch the saved "entity distance" option, so nothing changes in options.txt.
 */
@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
	@Shadow
	public abstract double distanceToSqr(Entity entity);

	@Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
	private <E extends Entity> void pulseclient$distanceCull(E entity, Frustum frustum, double camX, double camY, double camZ,
															 float partialTick, CallbackInfoReturnable<Boolean> cir) {
		if (entity instanceof ItemEntity) {
			// Dropped items: always-on distance limit, shorter in Low-FPS mode.
			int itemMax = PulseConfig.get().itemRenderDistance;
			if (PulsePerformanceManager.isLowFps()) {
				int low = PulseConfig.get().lowFpsEntityDistance;
				itemMax = itemMax <= 0 ? low : Math.min(itemMax, low);
			}
			if (itemMax > 0 && distanceToSqr(entity) > (double) itemMax * itemMax) cir.setReturnValue(false);
			return;
		}
		if (!PulsePerformanceManager.isLowFps()) return;
		if (entity instanceof Player || entity instanceof Projectile
			|| entity instanceof EnderDragon || entity instanceof WitherBoss
			|| entity instanceof EndCrystal || entity instanceof Ghast) return; // dangerous from far away
		int max = PulseConfig.get().lowFpsEntityDistance;
		if (max > 0 && distanceToSqr(entity) > (double) max * max) {
			cir.setReturnValue(false);
		}
	}
}
