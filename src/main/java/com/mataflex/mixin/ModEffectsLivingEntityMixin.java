package com.mataflex.mixin;

import com.mataflex.effect.BerserkerFuryEffect;
import com.mataflex.effect.ModEffects;
import com.mataflex.effect.RunicWardEffect;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class ModEffectsLivingEntityMixin {

    @Unique
    private float valhalla$absorptionBeforeHurt;

    @Inject(method = "canBeAffected", at = @At("HEAD"), cancellable = true)
    private void valhalla$preventPoisonWithSerpentVenom(
            MobEffectInstance effectInstance,
            CallbackInfoReturnable<Boolean> cir
    ) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (effectInstance.is(MobEffects.POISON) && self.hasEffect(ModEffects.SERPENT_VENOM)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "canFreeze", at = @At("HEAD"), cancellable = true)
    private void valhalla$preventFreezingWithEffects(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.hasEffect(ModEffects.FROST_SKIN) || self.hasEffect(ModEffects.NORTHERN_WARMTH)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void valhalla$blockFreezingDamageWithEffects(
            ServerLevel level,
            DamageSource source,
            float amount,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!source.is(DamageTypeTags.IS_FREEZING)) {
            return;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.hasEffect(ModEffects.FROST_SKIN) || self.hasEffect(ModEffects.NORTHERN_WARMTH)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getDamageAfterMagicAbsorb", at = @At("RETURN"), cancellable = true)
    private void valhalla$increaseIncomingDamageWithBerserkerFury(
            DamageSource source,
            float amount,
            CallbackInfoReturnable<Float> cir
    ) {
        float finalDamage = cir.getReturnValueF();
        if (finalDamage <= 0.0F
                || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || source.is(DamageTypeTags.BYPASSES_EFFECTS)) {
            return;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.hasEffect(ModEffects.BERSERKER_FURY)) {
            cir.setReturnValue(finalDamage * BerserkerFuryEffect.INCOMING_DAMAGE_MULTIPLIER);
        }
    }

    @Inject(
            method = "hurtServer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;actuallyHurt(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)V",
                    shift = At.Shift.BEFORE
            )
    )
    private void valhalla$captureAbsorptionBeforeHurt(
            ServerLevel level,
            DamageSource source,
            float amount,
            CallbackInfoReturnable<Boolean> cir
    ) {
        LivingEntity self = (LivingEntity) (Object) this;
        this.valhalla$absorptionBeforeHurt = self.hasEffect(ModEffects.RUNIC_WARD)
                ? self.getAbsorptionAmount()
                : 0.0F;
    }

    @Inject(
            method = "hurtServer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;actuallyHurt(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)V",
                    shift = At.Shift.AFTER
            )
    )
    private void valhalla$handleRunicWardAbsorptionBreak(
            ServerLevel level,
            DamageSource source,
            float amount,
            CallbackInfoReturnable<Boolean> cir
    ) {
        float previousAbsorption = this.valhalla$absorptionBeforeHurt;
        this.valhalla$absorptionBeforeHurt = 0.0F;
        if (previousAbsorption <= 0.0F) {
            return;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.getAbsorptionAmount() <= 0.0F && self.hasEffect(ModEffects.RUNIC_WARD)) {
            RunicWardEffect.onAbsorptionBroken(self, source, amount);
        }
    }
}
