package dev.pulseclient.client.mixin;

import dev.pulseclient.client.PulseConfig;
import dev.pulseclient.client.PulsePerformanceManager;
import dev.pulseclient.client.PulseSimplifiedState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Distant mobs are drawn in a simplified way: no extra layers (armor, held items, saddles, overlays)
 * and no limb swing animation. From far away this is hard to see, but it saves draw calls.
 * Players and bosses are never simplified (armor matters in PvP).
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
		at = @At("TAIL"))
	private void pulseclient$markDistant(LivingEntity entity, LivingEntityRenderState state, float partialTick, CallbackInfo ci) {
		PulseSimplifiedState flag = (PulseSimplifiedState) state;
		flag.pulseclient$setSimplified(false);
		if (entity instanceof Player || entity instanceof EnderDragon || entity instanceof WitherBoss) return;
		// Wool and slime shells are layers too: without them sheep look shorn and slimes lose their body.
		if (entity instanceof Sheep || entity instanceof Slime) return;
		// Armor stands are often decoration that consists only of its layers: simplify them only in Low-FPS mode.
		if (entity instanceof ArmorStand && !PulsePerformanceManager.isLowFps()) return;
		PulseConfig cfg = PulseConfig.get();
		int dist = PulseConfig.forMode(cfg.simpleMobDistance, cfg.lowFpsSimpleMobDistance);
		if (dist <= 0) return;
		var cam = Minecraft.getInstance().gameRenderer.mainCamera().position();
		if (entity.distanceToSqr(cam) <= (double) dist * dist) return;
		flag.pulseclient$setSimplified(true);
		state.walkAnimationSpeed = 0f; // limbs stand still
	}

	@Inject(method = "shouldRenderLayers(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;)Z",
		at = @At("HEAD"), cancellable = true)
	private void pulseclient$skipLayers(LivingEntityRenderState state, CallbackInfoReturnable<Boolean> cir) {
		if (((PulseSimplifiedState) state).pulseclient$isSimplified()) cir.setReturnValue(false);
	}
}
