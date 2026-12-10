package dev.pulseclient.client.mixin;

import dev.pulseclient.client.PulseSimplifiedState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public abstract class LivingEntityRenderStateMixin implements PulseSimplifiedState {
	@Unique
	private boolean pulseclient$simplified;

	@Override
	public boolean pulseclient$isSimplified() {
		return pulseclient$simplified;
	}

	@Override
	public void pulseclient$setSimplified(boolean value) {
		pulseclient$simplified = value;
	}
}
