package com.mataflex.effect;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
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
 * Bendición / Veneno de la Serpiente (otorgado por la Hidromiel de la Serpiente):
 * - Cura el veneno activo al iniciarse y otorga inmunidad total a Veneno mientras dure.
 * - Al golpear cuerpo a cuerpo a un objetivo, aplica Veneno I durante 4 segundos.
 */
public class SerpentVenomEffect extends MobEffect {

    public static final int MELEE_POISON_DURATION_TICKS = 4 * 20;

    public SerpentVenomEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x4DB83B);
    }

    public static void registerEvents() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register(SerpentVenomEffect::onAfterDamage);
    }

    private static void onAfterDamage(
            LivingEntity victim,
            DamageSource source,
            float baseDamageTaken,
            float damageTaken,
            boolean blocked
    ) {
        if (blocked || damageTaken <= 0.0F || !victim.isAlive()) {
            return;
        }
        if (source.is(DamageTypes.THORNS) || !source.isDirect() || source.is(DamageTypeTags.IS_PROJECTILE)) {
            return;
        }
        if (source.getDirectEntity() instanceof LivingEntity attacker
                && attacker != victim
                && attacker.hasEffect(ModEffects.SERPENT_VENOM)) {
            victim.addEffect(new MobEffectInstance(MobEffects.POISON, MELEE_POISON_DURATION_TICKS, 0), attacker);
        }
    }

    @Override
    public void onEffectStarted(LivingEntity entity, int amplifier) {
        super.onEffectStarted(entity, amplifier);
        entity.removeEffect(MobEffects.POISON);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity.hasEffect(MobEffects.POISON)) {
            entity.removeEffect(MobEffects.POISON);
        }
        return true;
    }
}
