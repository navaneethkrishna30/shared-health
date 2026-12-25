package dev.sharedhealth;

import dev.challengecore.Challenge;
import net.fabricmc.api.ModInitializer;
import net.minecraft.server.level.ServerPlayer;

/** Three challenges about hearts. */
public class SharedHealthMod implements ModInitializer {
    private static final Challenge NO_REGEN = Challenge.register("no-natural-regen", "No Natural Regen",
            "Food no longer heals you. Use potions, golden apples or beacons.");

    @Override
    public void onInitialize() {
        new SharedHealth().register();
        new HealthSwap().register();
    }

    /** Whether a full stomach must not heal this player. */
    public static boolean blocksRegen(ServerPlayer player) {
        return NO_REGEN.affects(player);
    }

    static boolean counts(ServerPlayer player) {
        return !player.isSpectator() && !player.isCreative();
    }
}
