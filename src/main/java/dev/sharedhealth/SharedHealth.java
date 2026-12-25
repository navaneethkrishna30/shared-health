package dev.sharedhealth;

import dev.challengecore.Challenge;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** One health bar for all its players. When it is empty, or one of them dies, they all die. */
final class SharedHealth {
    private final Challenge challenge = Challenge.register("shared-health", "Shared Health",
            "One health bar for everyone. If one dies, all die.").onStart(server -> reset());
    /** The health each player had at the end of the last tick. */
    private final Map<UUID, Float> last = new HashMap<>();
    private float pool = -1; // below zero: nobody alive yet
    private boolean wiping;

    void register() {
        ServerTickEvents.END_SERVER_TICK.register(this::tick);
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayer player && !wiping && challenge.affects(player) && SharedHealthMod.counts(player)) {
                wipe(player.level().getServer(), player);
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> reset());
    }

    private void reset() {
        last.clear();
        pool = -1;
    }

    private List<ServerPlayer> alive(MinecraftServer server) {
        return server.getPlayerList().getPlayers().stream()
                .filter(p -> p.isAlive() && SharedHealthMod.counts(p) && challenge.affects(p)).toList();
    }

    private void tick(MinecraftServer server) {
        List<ServerPlayer> players = challenge.isRunning(server) ? alive(server) : List.of();
        last.keySet().removeIf(id -> players.stream().noneMatch(p -> p.getUUID().equals(id)));
        if (players.isEmpty()) {
            pool = -1;
            return;
        }
        if (pool < 0) pool = (float) players.stream().mapToDouble(ServerPlayer::getHealth).average().orElseThrow();
        float lost = 0, healed = 0, max = 0;
        for (ServerPlayer p : players) {
            max = Math.max(max, p.getMaxHealth());
            float change = p.getHealth() - last.getOrDefault(p.getUUID(), p.getHealth());
            if (change < 0) lost += change;
            else healed = Math.max(healed, change); // not the sum, or a big group would heal many times faster
        }
        pool = Math.min(pool + lost + healed, max);
        if (pool <= 0) {
            wipe(server, null);
            return;
        }
        for (ServerPlayer p : players) {
            if (p.getHealth() != Math.min(pool, p.getMaxHealth())) p.setHealth(pool);
            last.put(p.getUUID(), p.getHealth());
        }
    }

    private void wipe(MinecraftServer server, ServerPlayer first) {
        List<ServerPlayer> others = alive(server).stream().filter(p -> p != first).toList();
        reset();
        if (others.isEmpty()) return;
        server.getPlayerList().broadcastSystemMessage(Component.literal(first == null ? "The shared health ran out."
                : first.getName().getString() + " died, and everyone with them.").withStyle(ChatFormatting.RED), false);
        wiping = true;
        try {
            for (ServerPlayer p : others) p.hurtServer(p.level(), p.damageSources().genericKill(), Float.MAX_VALUE);
        } finally {
            wiping = false;
        }
    }
}
