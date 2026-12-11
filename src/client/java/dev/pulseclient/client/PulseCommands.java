package dev.pulseclient.client;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.Component;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

/** Client-side commands (work on any server, nothing is sent to the server). */
public final class PulseCommands {
	private PulseCommands() {}

	static void register() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
			literal("pulse")
				.then(literal("bench")
					.executes(ctx -> startBench(30))
					.then(literal("stop").executes(ctx -> {
						PulseBenchmark.cancel();
						return 1;
					}))
					.then(argument("seconds", IntegerArgumentType.integer(5, 300))
						.executes(ctx -> startBench(IntegerArgumentType.getInteger(ctx, "seconds")))))
				.then(literal("record")
					.executes(ctx -> {
						PulseRecorder.start(60);
						return 1;
					})
					.then(literal("stop").executes(ctx -> {
						PulseRecorder.stop();
						return 1;
					}))
					.then(argument("seconds", IntegerArgumentType.integer(10, 300))
						.executes(ctx -> {
							PulseRecorder.start(IntegerArgumentType.getInteger(ctx, "seconds"));
							return 1;
						})))
				.then(literal("lowfps").executes(ctx -> {
					ctx.getSource().sendFeedback(Component.literal("[PulseClient] Low-FPS mode is "
						+ (PulsePerformanceManager.isForced() ? "ON (by key)" : PulsePerformanceManager.isLowFps() ? "ON" : "OFF")));
					return 1;
				}))));
	}

	private static int startBench(int seconds) {
		if (PulseBenchmark.isRunning()) PulseBenchmark.cancel();
		PulseBenchmark.start(seconds);
		return 1;
	}
}
