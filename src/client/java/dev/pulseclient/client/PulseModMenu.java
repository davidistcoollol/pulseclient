package dev.pulseclient.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Mod Menu hook: the config button of PulseClient opens the PulseClient menu (presets, reset, update log). */
public class PulseModMenu implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return PulseMenuScreen::new;
	}
}
