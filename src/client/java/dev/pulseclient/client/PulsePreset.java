package dev.pulseclient.client;

/**
 * One-click setting bundles. Presets change only performance values; world generation threads
 * and the update log popup are left alone (except by "reset").
 */
public enum PulsePreset {
	LAPTOP("Laptop", "Maximum performance for weak PCs. Things in the distance get simpler sooner."),
	BALANCED("Balanced", "The PulseClient defaults. Good performance, hardly visible changes."),
	QUALITY("Quality", "Only light optimizations, for stronger PCs. Looks almost like vanilla.");

	public final String displayName;
	public final String description;

	PulsePreset(String displayName, String description) {
		this.displayName = displayName;
		this.description = description;
	}

	public void apply(PulseConfig c) {
		PulseConfig d = new PulseConfig(); // defaults = Balanced
		copyPerformanceValues(d, c);
		switch (this) {
			case LAPTOP -> {
				c.enterLowFps = 45;
				c.exitLowFps = 58;
				c.lowFpsParticleKeepRatio = 0.15;
				c.lowFpsEntityDistance = 16;
				c.blockEntityDistance = 32;
				c.lowFpsBlockEntityDistance = 16;
				c.maxChunksPerTick = 8;
				c.lowFpsMaxChunksPerTick = 3;
				c.itemRenderDistance = 32;
				c.itemStackSimplifyDistance = 8;
				c.simpleMobDistance = 24;
				c.lowFpsSimpleMobDistance = 12;
				c.itemFrameDistance = 24;
				c.lowFpsItemFrameDistance = 12;
				c.nameTagDistance = 24;
				c.lowFpsNameTagDistance = 12;
				c.maxSameParticlePerTick = 40;
				c.lowFpsMaxSameParticlePerTick = 15;
				c.maxSameSoundPerTick = 3;
				c.rainParticlePercent = 30;
				c.lowFpsRainParticlePercent = 0;
			}
			case BALANCED -> {
			}
			case QUALITY -> {
				c.enterLowFps = 30;
				c.exitLowFps = 42;
				c.lowFpsParticleKeepRatio = 0.5;
				c.lowFpsEntityDistance = 48;
				c.blockEntityDistance = 64;
				c.lowFpsBlockEntityDistance = 32;
				c.maxChunksPerTick = 0;
				c.lowFpsMaxChunksPerTick = 6;
				c.itemRenderDistance = 64;
				c.itemStackSimplifyDistance = 24;
				c.simpleMobDistance = 64;
				c.lowFpsSimpleMobDistance = 32;
				c.itemFrameDistance = 64;
				c.lowFpsItemFrameDistance = 32;
				c.nameTagDistance = 0;
				c.lowFpsNameTagDistance = 24;
				c.maxSameParticlePerTick = 120;
				c.lowFpsMaxSameParticlePerTick = 40;
				c.maxSameSoundPerTick = 6;
				c.lowFpsMaxSameSoundPerTick = 3;
				c.rainParticlePercent = 100;
				c.lowFpsRainParticlePercent = 40;
			}
		}
		c.adaptiveEnabled = true;
		c.lastPreset = name();
		PulseConfig.save();
	}

	/** Back to factory defaults, including threads and popup settings. */
	public static void resetAll() {
		PulseConfig c = PulseConfig.get();
		PulseConfig d = new PulseConfig();
		copyPerformanceValues(d, c);
		c.adaptiveEnabled = d.adaptiveEnabled;
		c.backgroundThreads = d.backgroundThreads;
		c.showChangelogOnUpdate = d.showChangelogOnUpdate;
		c.lastPreset = BALANCED.name();
		PulseConfig.save();
	}

	private static void copyPerformanceValues(PulseConfig from, PulseConfig to) {
		to.enterLowFps = from.enterLowFps;
		to.exitLowFps = from.exitLowFps;
		to.averageSeconds = from.averageSeconds;
		to.minLowSeconds = from.minLowSeconds;
		to.reEnterWindowSeconds = from.reEnterWindowSeconds;
		to.maxLowSeconds = from.maxLowSeconds;
		to.warmupSeconds = from.warmupSeconds;
		to.ignoreBelowFps = from.ignoreBelowFps;
		to.lowFpsParticleKeepRatio = from.lowFpsParticleKeepRatio;
		to.lowFpsEntityDistance = from.lowFpsEntityDistance;
		to.blockEntityDistance = from.blockEntityDistance;
		to.lowFpsBlockEntityDistance = from.lowFpsBlockEntityDistance;
		to.maxChunksPerTick = from.maxChunksPerTick;
		to.lowFpsMaxChunksPerTick = from.lowFpsMaxChunksPerTick;
		to.itemStackSimplifyDistance = from.itemStackSimplifyDistance;
		to.itemRenderDistance = from.itemRenderDistance;
		to.simpleMobDistance = from.simpleMobDistance;
		to.lowFpsSimpleMobDistance = from.lowFpsSimpleMobDistance;
		to.itemFrameDistance = from.itemFrameDistance;
		to.lowFpsItemFrameDistance = from.lowFpsItemFrameDistance;
		to.nameTagDistance = from.nameTagDistance;
		to.lowFpsNameTagDistance = from.lowFpsNameTagDistance;
		to.keepPlayerNameTags = from.keepPlayerNameTags;
		to.hideCloudsInLowFps = from.hideCloudsInLowFps;
		to.maxSameParticlePerTick = from.maxSameParticlePerTick;
		to.lowFpsMaxSameParticlePerTick = from.lowFpsMaxSameParticlePerTick;
		to.maxSameSoundPerTick = from.maxSameSoundPerTick;
		to.lowFpsMaxSameSoundPerTick = from.lowFpsMaxSameSoundPerTick;
		to.rainParticlePercent = from.rainParticlePercent;
		to.lowFpsRainParticlePercent = from.lowFpsRainParticlePercent;
	}
}
