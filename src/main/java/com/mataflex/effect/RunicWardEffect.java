package com.mataflex.effect;

import com.mataflex.ValhallaEchoes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Resguardo Rúnico:
 * - Otorga 4 puntos de vida de absorción (2 corazones) por nivel.
 * - Cuando un enemigo cuerpo a cuerpo rompe la absorción, recibe un empuje hacia atrás moderado.
 */
public class RunicWardEffect extends MobEffect {

    public static final float ABSORPTION_PER_LEVEL = 4.0F;
    public static final double BREAK_KNOCKBACK_STRENGTH = 0.75D;

    private static final Identifier MAX_ABSORPTION_MODIFIER_ID = Identifier.fromNamespaceAndPath(
            ValhallaEchoes.MOD_ID,
            "effect.runic_ward.max_absorption"
    );

    public RunicWardEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x3EC9E8);
        this.addAttributeModifier(
                Attributes.MAX_ABSORPTION,
                MAX_ABSORPTION_MODIFIER_ID,
                ABSORPTION_PER_LEVEL,
                AttributeModifier.Operation.ADD_VALUE
        );
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        return entity.getAbsorptionAmount() > 0.0F;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void onEffectStarted(LivingEntity entity, int amplifier) {
        super.onEffectStarted(entity, amplifier);
        entity.setAbsorptionAmount(Math.max(entity.getAbsorptionAmount(), ABSORPTION_PER_LEVEL * (1 + amplifier)));
    }

    /**
     * Se invoca cuando un golpe reduce la absorción del portador hasta 0 mientras Resguardo Rúnico está activo.
     */
    public static void onAbsorptionBroken(LivingEntity defender, DamageSource source, float amount) {
        if (source.is(DamageTypes.THORNS) || !source.isDirect() || source.is(DamageTypeTags.IS_PROJECTILE)) {
            return;
        }
        if (source.getDirectEntity() instanceof LivingEntity attacker
                && attacker != defender
                && attacker.isAlive()) {
            attacker.knockback(
                    BREAK_KNOCKBACK_STRENGTH,
                    defender.getX() - attacker.getX(),
                    defender.getZ() - attacker.getZ(),
                    source,
                    amount
            );
        }
    }
}
