package com.mataflex.effect;

import com.mataflex.ValhallaEchoes;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.function.BiConsumer;

/**
 * Furia Berserker:
 * - +30% de daño cuerpo a cuerpo por nivel (ADD_MULTIPLIED_TOTAL).
 * - +15% de velocidad de movimiento fija mientras esté activo (ADD_MULTIPLIED_TOTAL).
 * - +20% de daño recibido por el portador (aplicado en {@link com.mataflex.mixin.ModEffectsLivingEntityMixin}).
 */
public class BerserkerFuryEffect extends MobEffect {

    public static final double ATTACK_DAMAGE_PER_LEVEL = 0.30D;
    public static final double FLAT_MOVEMENT_SPEED_BONUS = 0.15D;
    public static final float INCOMING_DAMAGE_MULTIPLIER = 1.20F;

    private static final Identifier ATTACK_DAMAGE_MODIFIER_ID = Identifier.fromNamespaceAndPath(
            ValhallaEchoes.MOD_ID,
            "effect.berserker_fury.attack_damage"
    );
    private static final Identifier MOVEMENT_SPEED_MODIFIER_ID = Identifier.fromNamespaceAndPath(
            ValhallaEchoes.MOD_ID,
            "effect.berserker_fury.movement_speed"
    );

    public BerserkerFuryEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xB8251C);
        this.addAttributeModifier(
                Attributes.ATTACK_DAMAGE,
                ATTACK_DAMAGE_MODIFIER_ID,
                ATTACK_DAMAGE_PER_LEVEL,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
    }

    private static AttributeModifier createFlatSpeedModifier() {
        return new AttributeModifier(
                MOVEMENT_SPEED_MODIFIER_ID,
                FLAT_MOVEMENT_SPEED_BONUS,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
    }

    @Override
    public void createModifiers(int amplifier, BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {
        super.createModifiers(amplifier, consumer);
        consumer.accept(Attributes.MOVEMENT_SPEED, createFlatSpeedModifier());
    }

    @Override
    public void addAttributeModifiers(AttributeMap attributeMap, int amplifier) {
        super.addAttributeModifiers(attributeMap, amplifier);
        AttributeInstance speedInstance = attributeMap.getInstance(Attributes.MOVEMENT_SPEED);
        if (speedInstance != null) {
            speedInstance.removeModifier(MOVEMENT_SPEED_MODIFIER_ID);
            speedInstance.addPermanentModifier(createFlatSpeedModifier());
        }
    }

    @Override
    public void removeAttributeModifiers(AttributeMap attributeMap) {
        super.removeAttributeModifiers(attributeMap);
        AttributeInstance speedInstance = attributeMap.getInstance(Attributes.MOVEMENT_SPEED);
        if (speedInstance != null) {
            speedInstance.removeModifier(MOVEMENT_SPEED_MODIFIER_ID);
        }
    }
}
