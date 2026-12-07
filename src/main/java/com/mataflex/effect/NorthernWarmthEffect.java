package com.mataflex.effect;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.biome.Biome;

/**
 * Calor del Norte:
 * - Inmunidad al daño por congelación.
 * - Reducción del 30% en el agotamiento de hambre al correr en biomas fríos (taiga y montañas).
 */
public class NorthernWarmthEffect extends MobEffect {

    public static final float SPRINT_EXHAUSTION_MULTIPLIER = 0.70F;

    public NorthernWarmthEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xE88A2E);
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

    public static boolean isInColdBiome(LivingEntity entity) {
        Holder<Biome> biome = entity.level().getBiome(entity.blockPosition());
        return biome.is(BiomeTags.IS_TAIGA) || biome.is(BiomeTags.IS_MOUNTAIN);
    }
}
