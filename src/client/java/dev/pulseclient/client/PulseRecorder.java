package dev.pulseclient.client;

import dev.pulseclient.PulseClient;
import jdk.jfr.Configuration;
import jdk.jfr.Recording;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * /pulse record [seconds]: records a Java Flight Recorder profile (CPU, memory allocation, GC)
 * into pulseclient-recordings/ in the game folder. Nothing is uploaded anywhere.
 */
public final class PulseRecorder {
	private static final Path DIR = FabricLoader.getInstance().getGameDir().resolve("pulseclient-recordings");
	private static Recording recording;
	private static Path target;
	private static long endNanos;

	private PulseRecorder() {}

	static void start(int seconds) {
		if (recording != null) {
			say("[PulseClient] A recording is already running.", ChatFormatting.YELLOW);
			return;
		}
		try {
			Files.createDirectories(DIR);
			target = DIR.resolve("record-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")) + ".jfr");
			recording = new Recording(Configuration.getConfiguration("profile"));
			recording.setName("PulseClient");
			recording.setToDisk(true);
			recording.start();
			endNanos = System.nanoTime() + seconds * 1_000_000_000L;
			say("[PulseClient] Recording for " + seconds + "s. Do the thing that lags now!", ChatFormatting.AQUA);
		} catch (Exception e) {
			recording = null;
			PulseClient.LOGGER.warn("Could not start recording", e);
			say("[PulseClient] Could not start recording: " + e.getMessage(), ChatFormatting.RED);
		}
	}

	static void stop() {
		if (recording == null) return;
		Recording r = recording;
		recording = null;
		try {
			r.stop();
			r.dump(target);
			say("[PulseClient] Recording saved: pulseclient-recordings/" + target.getFileName(), ChatFormatting.GREEN);
		} catch (Exception e) {
			PulseClient.LOGGER.warn("Could not save recording", e);
			say("[PulseClient] Could not save recording: " + e.getMessage(), ChatFormatting.RED);
		} finally {
			r.close();
		}
	}

	/** Called every client tick to stop the recording on time. */
	static void onTick(Minecraft client) {
		if (recording != null && System.nanoTime() >= endNanos) stop();
	}

	private static void say(String text, ChatFormatting color) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player != null) mc.player.sendSystemMessage(Component.literal(text).withStyle(color));
	}
}
