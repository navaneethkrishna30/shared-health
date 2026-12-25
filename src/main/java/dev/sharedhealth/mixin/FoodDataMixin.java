package dev.sharedhealth.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.sharedhealth.SharedHealthMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Answers "no" for one player when the game asks whether natural regeneration is allowed. */
@Mixin(FoodData.class)
abstract class FoodDataMixin {
    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"))
    private Object sharedHealth$noRegen(Object allowed, @Local(argsOnly = true) ServerPlayer player) {
        return SharedHealthMod.blocksRegen(player) ? Boolean.FALSE : allowed;
    }
}
