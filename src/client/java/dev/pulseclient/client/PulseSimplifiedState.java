package dev.pulseclient.client;

/** Added to LivingEntityRenderState by mixin: marks a mob that is drawn in simplified form this frame. */
public interface PulseSimplifiedState {
	boolean pulseclient$isSimplified();

	void pulseclient$setSimplified(boolean value);
}
