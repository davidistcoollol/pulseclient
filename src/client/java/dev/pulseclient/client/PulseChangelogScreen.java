package dev.pulseclient.client;

import dev.pulseclient.PulseClient;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.FittingMultiLineTextWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Scrollable in-game update log, built from the CHANGELOG.md packed into the mod jar. */
public class PulseChangelogScreen extends Screen {
	private final Screen parent;
	private HeaderAndFooterLayout layout;
	private FittingMultiLineTextWidget text;

	public PulseChangelogScreen(Screen parent) {
		super(Component.literal("PulseClient " + PulseClient.version() + " - Update Log"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		layout = new HeaderAndFooterLayout(this);
		layout.addTitleHeader(getTitle(), font);
		text = layout.addToContents(new FittingMultiLineTextWidget(0, 0, contentWidth(), layout.getContentHeight(), loadChangelog(), font));
		layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, b -> onClose()).width(200).build());
		layout.visitWidgets(this::addRenderableWidget);
		repositionElements();
	}

	@Override
	protected void repositionElements() {
		if (text != null && layout != null) {
			text.setWidth(contentWidth());
			text.setHeight(layout.getContentHeight());
		}
		if (layout != null) layout.arrangeElements();
	}

	private int contentWidth() {
		return Math.min(width - 40, 360);
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}

	/** Turns the simple markdown of CHANGELOG.md into styled text. */
	private static Component loadChangelog() {
		MutableComponent out = Component.empty();
		try (InputStream in = PulseChangelogScreen.class.getResourceAsStream("/assets/pulseclient/CHANGELOG.md")) {
			if (in == null) return Component.literal("Update log not found.");
			BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
			String line;
			boolean first = true;
			while ((line = reader.readLine()) != null) {
				if (line.startsWith("# ")) continue; // file title, the screen has its own
				if (line.startsWith("## ")) {
					if (!first) out.append("\n");
					out.append(Component.literal("Version " + line.substring(3).trim()).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)).append("\n");
					first = false;
				} else if (line.startsWith("- ")) {
					out.append(Component.literal(" • " + line.substring(2))).append("\n");
				} else if (!line.isBlank()) {
					out.append(line).append("\n");
				}
			}
		} catch (Exception e) {
			PulseClient.LOGGER.warn("Could not read update log", e);
			return Component.literal("Update log could not be loaded.");
		}
		return out;
	}
}
