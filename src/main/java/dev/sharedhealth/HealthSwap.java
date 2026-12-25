package dev.sharedhealth;

import dev.challengecore.Challenge;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

/** Every so often the health bars change owners. Nobody keeps their own. */
final class HealthSwap {
    private final Challenge challenge = Challenge.register("health-swap", "Health Swap", "Your hearts go to someone else, and you get theirs.")
            .setting(60, 5, 3600, n -> "every " + n + " s").onStart(server -> this.ticks = 0);
    private int ticks;

    void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> ticks = 0);
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (!challenge.isRunning(server) || !server.tickRateManager().runsNormally()) return;
            if (++ticks < challenge.value(server) * 20) return;
            ticks = 0;
            swap(server);
        });
    }

    private void swap(MinecraftServer server) {
        List<ServerPlayer> players = new ArrayList<>(server.getPlayerList().getPlayers().stream()
                .filter(p -> p.isAlive() && SharedHealthMod.counts(p) && challenge.affects(p)).toList());
        if (players.size() < 2) return;
        Collections.shuffle(players, ThreadLocalRandom.current());
        List<Float> health = players.stream().map(ServerPlayer::getHealth).toList();
        for (int i = 0; i < players.size(); i++) {
            int from = (i + 1) % players.size();
            ServerPlayer player = players.get(i);
            player.setHealth(health.get(from));
            player.sendSystemMessage(Component.literal("You got " + players.get(from).getName().getString() + "'s health: "
                    + String.format(Locale.ROOT, "%.1f", player.getHealth() / 2).replace(".0", "") + " hearts.")
                    .withStyle(health.get(from) < health.get(i) ? ChatFormatting.RED : ChatFormatting.GREEN));
        }
    }
}
