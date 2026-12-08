package com.mataflex.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/**
 * Piel de Escarcha:
 * - Inmunidad total al daño por congelación en nieve en polvo.
 * - Aplica Lentitud I durante 4 segundos a cualquier enemigo que ataque cuerpo a cuerpo al portador.
 */
public class FrostSkinEffect extends MobEffect {

    public static final int RETALIATION_SLOWNESS_TICKS = 4 * 20;

    public FrostSkinEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x8AE3F8);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity.getTicksFrozen() > 0) {
            entity.setTicksFrozen(0);
        }
        return true;
    }

    @Override
    public void onMobHurt(ServerLevel level, LivingEntity entity, int amplifier, DamageSource source, float amount) {
        if (amount <= 0.0F || source.is(DamageTypes.THORNS) || !source.isDirect() || source.is(DamageTypeTags.IS_PROJECTILE)) {
            return;
        }
        if (source.getDirectEntity() instanceof LivingEntity attacker
                && attacker != entity
                && attacker.isAlive()) {
            attacker.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, RETALIATION_SLOWNESS_TICKS, amplifier), entity);
        }
    }
}
