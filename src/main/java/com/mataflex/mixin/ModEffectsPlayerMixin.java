package com.mataflex.mixin;

import com.mataflex.effect.ModEffects;
import com.mataflex.effect.NorthernWarmthEffect;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Player.class)
public abstract class ModEffectsPlayerMixin {

    @ModifyVariable(method = "causeFoodExhaustion", at = @At("HEAD"), argsOnly = true)
    private float valhalla$reduceColdBiomeSprintExhaustion(float exhaustion) {
        Player self = (Player) (Object) this;
        if (exhaustion > 0.0F
                && self.isSprinting()
                && !self.level().isClientSide()
                && self.hasEffect(ModEffects.NORTHERN_WARMTH)
                && NorthernWarmthEffect.isInColdBiome(self)) {
            return exhaustion * NorthernWarmthEffect.SPRINT_EXHAUSTION_MULTIPLIER;
        }
        return exhaustion;
    }
}
