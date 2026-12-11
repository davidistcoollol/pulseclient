package dev.pulseclient.client;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.pulseclient.PulseClient;
import oshi.SystemInfo;

import java.util.Locale;

/** CPU, graphics card, RAM and system for shared benchmark results. Only copied when the player asks for it. */
final class PulseSystemInfo {
	private static String cpuAndRam;

	private PulseSystemInfo() {}

	/** Render thread only. */
	static String gpu() {
		try {
			var info = RenderSystem.getDevice().getDeviceInfo();
			return info.name() + " (" + info.backendName() + ")";
		} catch (RuntimeException | LinkageError e) {
			PulseClient.LOGGER.warn("Could not read graphics card name", e);
			return "unknown";
		}
	}

	/** Slow on the first call (asks the operating system), so prefer a background thread. */
	static synchronized String cpuAndRam() {
		if (cpuAndRam != null) return cpuAndRam;
		String cpu = "unknown";
		String ram = "unknown";
		try {
			var hardware = new SystemInfo().getHardware();
			cpu = hardware.getProcessor().getProcessorIdentifier().getName().replaceAll("\\s+", " ").trim()
				+ " (" + hardware.getProcessor().getLogicalProcessorCount() + " threads)";
			ram = String.format(Locale.ROOT, "%.1f GB", hardware.getMemory().getTotal() / 1073741824.0);
		} catch (Throwable t) { // native system calls: never let this break the game
			PulseClient.LOGGER.warn("Could not read CPU/RAM info", t);
		}
		cpuAndRam = "CPU: " + cpu + "\nRAM: " + ram + ", " + Runtime.getRuntime().maxMemory() / 1_048_576 + " MB for Minecraft"
			+ "\nSystem: " + System.getProperty("os.name") + ", Java " + System.getProperty("java.version");
		return cpuAndRam;
	}
}
