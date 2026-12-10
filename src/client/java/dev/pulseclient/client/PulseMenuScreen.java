package dev.pulseclient.client;

import dev.pulseclient.PulseClient;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** PulseClient hub: presets, reset and update log. Opened from Mod Menu and from Video Settings. */
public class PulseMenuScreen extends Screen {
	private final Screen parent;
	private HeaderAndFooterLayout layout;
	private boolean changed;
	private Component status;

	public PulseMenuScreen(Screen parent) {
		super(Component.literal("PulseClient " + PulseClient.version()));
		this.parent = parent;
	}

	@Override
	protected void init() {
		// init() runs again after every click (rebuildWidgets), so always start with a fresh layout.
		layout = new HeaderAndFooterLayout(this);
		layout.addTitleHeader(getTitle(), font);
		LinearLayout column = layout.addToContents(LinearLayout.vertical().spacing(6));

		column.addChild(new StringWidget(Component.literal("Presets").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), font));
		for (PulsePreset preset : PulsePreset.values()) {
			boolean active = preset.name().equals(PulseConfig.get().lastPreset);
			Component label = Component.literal(preset.displayName + (active ? "  ✔" : ""));
			column.addChild(Button.builder(label, b -> {
				preset.apply(PulseConfig.get());
				changed = true;
				status = Component.literal("Applied preset: " + preset.displayName).withStyle(ChatFormatting.GREEN);
				rebuildWidgets();
			}).width(220).tooltip(Tooltip.create(Component.literal(preset.description))).build());
		}

		column.addChild(Button.builder(Component.literal("Reset All to Defaults"), b -> {
			PulsePreset.resetAll();
			changed = true;
			status = Component.literal("All PulseClient settings reset.").withStyle(ChatFormatting.YELLOW);
			rebuildWidgets();
		}).width(220).tooltip(Tooltip.create(Component.literal(
			"Puts every PulseClient setting back to its default, including World Generation Threads (restart needed for that one)."))).build());

		column.addChild(Button.builder(Component.literal("Update Log"),
			b -> minecraft.gui.setScreen(new PulseChangelogScreen(this))).width(220).build());

		if (status != null) column.addChild(new StringWidget(status, font));

		layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, b -> onClose()).width(200).build());
		layout.visitWidgets(this::addRenderableWidget);
		repositionElements();
	}

	@Override
	protected void repositionElements() {
		if (layout != null) layout.arrangeElements();
	}

	@Override
	public void onClose() {
		// Sodium reads option values only when its screen is created, so open a fresh one after a change.
		if (changed && FabricLoader.getInstance().isModLoaded("sodium")) {
			Screen fresh = null;
			try {
				fresh = PulseSodiumCompat.reopenIfVideoSettings(parent);
			} catch (LinkageError e) { // another Sodium version with a different settings screen
				PulseClient.LOGGER.warn("Could not refresh Sodium video settings", e);
			}
			if (fresh != null) {
				minecraft.gui.setScreen(fresh);
				return;
			}
		}
		minecraft.gui.setScreen(parent);
	}
}
