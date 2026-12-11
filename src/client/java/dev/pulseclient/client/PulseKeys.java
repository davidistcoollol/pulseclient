package dev.pulseclient.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.pulseclient.PulseClient;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Key bindings, listed under "PulseClient" in Minecraft's controls screen. */
public final class PulseKeys {
	private static KeyMapping forceLowFps;

	private PulseKeys() {}

	static void register() {
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(PulseClient.MOD_ID, "main"));
		forceLowFps = KeyMappingHelper.registerKeyMapping(
			new KeyMapping("key.pulseclient.force_low_fps", InputConstants.KEY_H, category));
	}

	static void onTick(Minecraft client) {
		while (forceLowFps.consumeClick()) {
			if (client.player == null) continue;
			boolean on = PulsePerformanceManager.toggleForced();
			Component message = on
				? Component.literal("Low-FPS mode: always on").withStyle(ChatFormatting.GREEN)
				: Component.literal(PulseConfig.get().adaptiveEnabled ? "Low-FPS mode: automatic" : "Low-FPS mode: off")
					.withStyle(ChatFormatting.YELLOW);
			client.player.sendOverlayMessage(message);
		}
	}

	/** Name of the currently bound key, e.g. "H". */
	static Component forceLowFpsKey() {
		return forceLowFps.getTranslatedKeyMessage();
	}
}
