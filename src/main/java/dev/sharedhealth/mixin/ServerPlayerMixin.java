package dev.sharedhealth.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.sharedhealth.SharedHealthMod;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Answers "no" for one player when the game asks whether natural regeneration is allowed. */
@Mixin(ServerPlayer.class)
abstract class ServerPlayerMixin {
    @ModifyExpressionValue(method = "tickRegeneration", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"))
    private Object sharedHealth$noRegen(Object allowed) {
        return SharedHealthMod.blocksRegen((ServerPlayer) (Object) this) ? Boolean.FALSE : allowed;
    }
}
