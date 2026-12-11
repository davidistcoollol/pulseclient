package dev.pulseclient.client;

import dev.pulseclient.PulseClient;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.List;
import java.util.Locale;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

/**
 * /pulse bench [seconds]: records every frame time, then reports average FPS, 1% / 0.1% lows,
 * worst frame and RAM use. Results go to chat, the log and config/pulseclient-bench.txt.
 */
public final class PulseBenchmark {
	private static final Path RESULTS = FabricLoader.getInstance().getConfigDir().resolve("pulseclient-bench.txt");
	private static final int MAX_FRAMES = 200_000;

	private static long[] frameNanos = new long[0];
	private static int frames;
	private static long lastFrame;
	private static long startNanos;
	private static long durationNanos;
	private static boolean running;
	/** Optional tag written into the results line (set by the auto benchmark). */
	static String label = "";
	private static int ticks;
	private static long ramSum;
	private static long ramPeak;
	private static int inactiveTicks;
	private static int lowModeTicks;

	// Spike analysis
	private static final long SPIKE_NANOS = 50_000_000L;
	private static final long BIG_SPIKE_NANOS = 100_000_000L;
	private static List<GarbageCollectorMXBean> pauseCollectors = List.of();
	private static long lastGcCount;
	private static long gcCountStart;
	private static long gcTimeStart;
	private static int spikes;
	private static int bigSpikes;
	private static int gcSpikes;
	// Integrated server (singleplayer only)
	private static long serverTickSum;
	private static long serverTickPeak;
	private static int serverSamples;

	private PulseBenchmark() {}

	public static boolean isRunning() {
		return running;
	}

	public static void start(int seconds) {
		frameNanos = new long[Math.min(MAX_FRAMES, seconds * 1000)];
		frames = 0;
		lastFrame = 0;
		ticks = 0;
		ramSum = 0;
		ramPeak = 0;
		inactiveTicks = 0;
		lowModeTicks = 0;
		spikes = 0;
		bigSpikes = 0;
		gcSpikes = 0;
		serverTickSum = 0;
		serverTickPeak = 0;
		serverSamples = 0;
		// Only stop-the-world collectors; G1 "Concurrent" work runs beside the game and does not freeze frames.
		// ZGC reports real stop-the-world time in its "... Pauses" beans ("... Cycles" run beside the game).
		// G1 reports pauses in "Young/Old Generation"; "G1 Concurrent GC" runs beside the game.
		var all = ManagementFactory.getGarbageCollectorMXBeans();
		boolean hasPauseBeans = all.stream().anyMatch(b -> b.getName().endsWith("Pauses"));
		pauseCollectors = all.stream()
			.filter(b -> hasPauseBeans ? b.getName().endsWith("Pauses")
				: !b.getName().contains("Concurrent") && !b.getName().contains("Cycles"))
			.toList();
		gcCountStart = gcCount();
		gcTimeStart = gcTime();
		lastGcCount = gcCountStart;
		durationNanos = seconds * 1_000_000_000L;
		startNanos = System.nanoTime();
		running = true;
		say(Component.literal("[PulseClient] Benchmark running for " + seconds + "s. Play normally, keep the window focused.")
			.withStyle(ChatFormatting.AQUA));
	}

	public static void cancel() {
		if (!running) return;
		running = false;
		say(Component.literal("[PulseClient] Benchmark cancelled.").withStyle(ChatFormatting.YELLOW));
	}

	/** Called at the start of every rendered frame. */
	public static void onFrame() {
		if (!running) return;
		long now = System.nanoTime();
		long gc = gcCount();
		if (lastFrame != 0 && frames < frameNanos.length) {
			long dt = now - lastFrame;
			frameNanos[frames++] = dt;
			if (dt > SPIKE_NANOS) {
				spikes++;
				if (dt > BIG_SPIKE_NANOS) bigSpikes++;
				if (gc != lastGcCount) gcSpikes++; // a GC pause happened during this slow frame
			}
		}
		lastGcCount = gc;
		lastFrame = now;
		if (now - startNanos >= durationNanos) finish(now);
	}

	/** Called every client tick: RAM and state sampling. */
	static void onTick(Minecraft client) {
		if (!running) return;
		Runtime rt = Runtime.getRuntime();
		long used = rt.totalMemory() - rt.freeMemory();
		ramSum += used;
		ramPeak = Math.max(ramPeak, used);
		ticks++;
		if (!client.isWindowActive() || client.isPaused()) inactiveTicks++;
		if (PulsePerformanceManager.isLowFps()) lowModeTicks++;
		var server = client.getSingleplayerServer();
		if (server != null) {
			long tick = server.getAverageTickTimeNanos();
			serverTickSum += tick;
			serverTickPeak = Math.max(serverTickPeak, tick);
			serverSamples++;
		}
		if (client.level == null) {
			running = false;
			PulseClient.LOGGER.info("Benchmark stopped: left the world");
		}
	}

	private static void finish(long now) {
		running = false;
		if (frames < 10) {
			say(Component.literal("[PulseClient] Benchmark: not enough frames recorded.").withStyle(ChatFormatting.RED));
			return;
		}
		double seconds = (now - startNanos) / 1e9;
		long[] sorted = Arrays.copyOf(frameNanos, frames);
		Arrays.sort(sorted); // ascending: slowest frames at the end

		double avgFps = frames / seconds;
		double low1 = lowFps(sorted, 0.01);
		double low01 = lowFps(sorted, 0.001);
		double worstMs = sorted[frames - 1] / 1e6;
		long maxRam = Runtime.getRuntime().maxMemory();
		long avgRamMb = ticks > 0 ? ramSum / ticks / 1_048_576 : 0;
		long peakRamMb = ramPeak / 1_048_576;
		long maxRamMb = maxRam / 1_048_576;
		int lowModePct = ticks > 0 ? lowModeTicks * 100 / ticks : 0;
		boolean invalid = ticks > 0 && inactiveTicks * 10 > ticks; // >10% of the time unfocused/paused

		Minecraft mc = Minecraft.getInstance();
		int renderDistance = mc.options.renderDistance().get();

		String summary = String.format(Locale.ROOT, "avg %.0f FPS | 1%% low %.0f | 0.1%% low %.0f | worst frame %.1f ms | RAM avg %d MB, peak %d of %d MB (%d%%) | Low-FPS mode %d%% of the time",
			avgFps, low1, low01, worstMs, avgRamMb, peakRamMb, maxRamMb, peakRamMb * 100 / Math.max(1, maxRamMb), lowModePct);

		say(Component.literal("[PulseClient] Benchmark done (" + Math.round(seconds) + "s, " + frames + " frames, render distance " + renderDistance + "):")
			.withStyle(ChatFormatting.AQUA));
		say(Component.literal(summary).withStyle(ChatFormatting.WHITE));
		if (invalid) {
			say(Component.literal("Note: window was unfocused or paused for part of the run, results are not reliable.")
				.withStyle(ChatFormatting.YELLOW));
		}
		long gcPauses = gcCount() - gcCountStart;
		long gcMs = gcTime() - gcTimeStart;
		String spikeLine = String.format(Locale.ROOT, "Stutters: %d frames > 50 ms (%d > 100 ms), %d of them during a GC pause | GC: %d pauses, %d ms total",
			spikes, bigSpikes, gcSpikes, gcPauses, gcMs);
		String serverLine = serverSamples > 0
			? String.format(Locale.ROOT, " | Singleplayer server: avg %.1f ms/tick, peak %.1f ms/tick (50 = overloaded)",
				serverTickSum / (double) serverSamples / 1e6, serverTickPeak / 1e6)
			: " | Multiplayer (no local server)";
		spikeLine = spikeLine + " | GC: " + gcName();
		say(Component.literal(spikeLine + serverLine).withStyle(ChatFormatting.GRAY));
		say(Component.literal(diagnosis(gcPauses, serverSamples > 0 ? serverTickPeak / 1e6 : 0)).withStyle(ChatFormatting.GOLD));
		summary = summary + " | " + spikeLine + serverLine;
		say(Component.literal("Saved to config/pulseclient-bench.txt").withStyle(ChatFormatting.GRAY));

		PulseClient.LOGGER.info("Benchmark: {}", summary);
		String line = String.format(Locale.ROOT, "%s | PulseClient %s | RD %d | %ds | %s%s%n",
			LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), PulseClient.version(),
			renderDistance, Math.round(seconds), summary, (invalid ? " | UNRELIABLE (unfocused)" : "") + (label.isEmpty() ? "" : " | " + label));
		try {
			Files.writeString(RESULTS, line, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch (IOException e) {
			PulseClient.LOGGER.warn("Could not write {}", RESULTS, e);
		}
		offerCopy(line.trim());
	}

	/** Puts a clickable "copy" message into chat. Reading the hardware names can take a moment, so not on the render thread. */
	private static void offerCopy(String line) {
		String gpu = PulseSystemInfo.gpu();
		Thread.ofPlatform().daemon().name("PulseClient system info").start(() -> {
			String text = shareText(line, gpu);
			Minecraft.getInstance().execute(() -> say(Component.literal("[Click here to copy the result with your PC specs]")
				.withStyle(style -> style.withColor(ChatFormatting.GREEN).withUnderlined(true)
					.withClickEvent(new ClickEvent.CopyToClipboard(text)))));
		});
	}

	/** Last saved result as text for Discord or GitHub, or null if there is none. Render thread only. */
	static String lastResultForSharing() {
		String line = lastResult();
		return line == null ? null : shareText(line, PulseSystemInfo.gpu());
	}

	static String lastResult() {
		if (!Files.exists(RESULTS)) return null;
		try {
			return Files.readAllLines(RESULTS).stream().map(String::trim).filter(l -> !l.isEmpty())
				.reduce((first, second) -> second).orElse(null);
		} catch (IOException e) {
			PulseClient.LOGGER.warn("Could not read {}", RESULTS, e);
			return null;
		}
	}

	private static String shareText(String line, String gpu) {
		String readable = line.replace(" | avg ", "\navg ").replace(" | RAM avg", "\nRAM avg")
			.replace(" | Stutters:", "\nStutters:").replace(" | Singleplayer server:", "\nSingleplayer server:");
		return "```\n" + readable + "\n\nGPU: " + gpu + "\n" + PulseSystemInfo.cpuAndRam() + "\n```";
	}

	/** Short plain-language hint about where the stutters most likely come from. */
	private static String diagnosis(long gcPauses, double serverPeakMs) {
		if (spikes == 0) return "Diagnosis: no stutters, smooth run.";
		if (gcSpikes * 2 >= spikes) return "Diagnosis: most stutters line up with garbage collection (Java memory cleanup).";
		if (serverPeakMs >= 45) return "Diagnosis: the singleplayer server was overloaded (world generation / mobs), it competes with rendering for the CPU.";
		return "Diagnosis: stutters are mostly not GC; likely chunk building or rendering spikes.";
	}

	private static String gcName() {
		var names = ManagementFactory.getGarbageCollectorMXBeans().stream().map(GarbageCollectorMXBean::getName).toList();
		if (names.stream().anyMatch(n -> n.startsWith("ZGC"))) return "ZGC";
		if (names.stream().anyMatch(n -> n.startsWith("G1"))) return "G1";
		if (names.stream().anyMatch(n -> n.startsWith("Shenandoah"))) return "Shenandoah";
		return String.join("/", names);
	}

	private static long gcCount() {
		long sum = 0;
		for (GarbageCollectorMXBean b : pauseCollectors) sum += Math.max(0, b.getCollectionCount());
		return sum;
	}

	private static long gcTime() {
		long sum = 0;
		for (GarbageCollectorMXBean b : pauseCollectors) sum += Math.max(0, b.getCollectionTime());
		return sum;
	}

	/** "X% low": average FPS over the slowest X% of frames. */
	private static double lowFps(long[] sortedAsc, double share) {
		int n = Math.max(1, (int) Math.round(sortedAsc.length * share));
		long sum = 0;
		for (int i = sortedAsc.length - n; i < sortedAsc.length; i++) sum += sortedAsc[i];
		return 1e9 / (sum / (double) n);
	}

	private static void say(Component message) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player != null) mc.player.sendSystemMessage(message);
	}
}
