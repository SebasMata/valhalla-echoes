package com.mataflex.item.custom;

import com.mataflex.effect.ModEffects;
import com.mataflex.item.ModItems;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.RemoveStatusEffectsConsumeEffect;

import java.util.List;
import java.util.Optional;

public enum MeadType implements StringRepresentable {
    CLASSIC("classic"),
    BEAR("bear"),
    WOLF("wolf"),
    RAVEN("raven"),
    SERPENT("serpent");

    public static final MeadType[] VALUES = values();
    public static final Codec<MeadType> CODEC = StringRepresentable.fromEnum(MeadType::values);
    public static final StreamCodec<ByteBuf, MeadType> STREAM_CODEC = ByteBufCodecs.idMapper(
            index -> VALUES[Math.floorMod(index, VALUES.length)],
            Enum::ordinal
    );

    private final String serializedName;

    MeadType(String serializedName) {
        this.serializedName = serializedName;
    }

    @Override
    public String getSerializedName() {
        return this.serializedName;
    }

    public String getTranslationKey() {
        return "mead.valhalla-echoes." + this.serializedName;
    }

    public Item getBottleItem() {
        return switch (this) {
            case CLASSIC -> ModItems.CLASSIC_MEAD;
            case BEAR -> ModItems.BEAR_MEAD;
            case WOLF -> ModItems.WOLF_MEAD;
            case RAVEN -> ModItems.RAVEN_MEAD;
            case SERPENT -> ModItems.SERPENT_MEAD;
        };
    }

    public Item getTankardItem() {
        return switch (this) {
            case CLASSIC -> ModItems.CLASSIC_MEAD_TANKARD;
            case BEAR -> ModItems.BEAR_MEAD_TANKARD;
            case WOLF -> ModItems.WOLF_MEAD_TANKARD;
            case RAVEN -> ModItems.RAVEN_MEAD_TANKARD;
            case SERPENT -> ModItems.SERPENT_MEAD_TANKARD;
        };
    }

    public static Optional<MeadType> byName(String name) {
        for (MeadType type : VALUES) {
            if (type.serializedName.equals(name)) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }

    public static Optional<MeadType> fromBottle(ItemStack stack) {
        if (stack.getItem() instanceof MeadItem meadItem && !meadItem.isTankard()) {
            return Optional.of(meadItem.getMeadType());
        }
        return Optional.empty();
    }

    private static int ticks(int baseSeconds, boolean tankard) {
        int seconds = tankard ? (int) Math.ceil(baseSeconds * 0.75D) : baseSeconds;
        return seconds * 20;
    }

    public Consumable createConsumable(boolean tankard) {
        Consumable.Builder builder = Consumables.defaultDrink()
                .consumeSeconds(tankard ? MeadItem.TANKARD_CONSUME_SECONDS : MeadItem.BOTTLE_CONSUME_SECONDS);

        switch (this) {
            case CLASSIC -> builder.onConsume(new ApplyStatusEffectsConsumeEffect(List.of(
                    new MobEffectInstance(MobEffects.RESISTANCE, ticks(30, tankard), 0),
                    new MobEffectInstance(ModEffects.NORTHERN_WARMTH, ticks(120, tankard), 0)
            )));
            case BEAR -> builder.onConsume(new ApplyStatusEffectsConsumeEffect(List.of(
                    new MobEffectInstance(MobEffects.RESISTANCE, ticks(90, tankard), 0),
                    new MobEffectInstance(MobEffects.ABSORPTION, ticks(90, tankard), 0)
            )));
            case WOLF -> builder.onConsume(new ApplyStatusEffectsConsumeEffect(List.of(
                    new MobEffectInstance(MobEffects.STRENGTH, ticks(90, tankard), 0),
                    new MobEffectInstance(MobEffects.SPEED, ticks(90, tankard), 0)
            )));
            case RAVEN -> builder.onConsume(new ApplyStatusEffectsConsumeEffect(List.of(
                    new MobEffectInstance(MobEffects.NIGHT_VISION, ticks(120, tankard), 0),
                    new MobEffectInstance(MobEffects.SLOW_FALLING, ticks(60, tankard), 0)
            )));
            case SERPENT -> builder
                    .onConsume(new RemoveStatusEffectsConsumeEffect(MobEffects.POISON))
                    .onConsume(new ApplyStatusEffectsConsumeEffect(
                            new MobEffectInstance(ModEffects.SERPENT_VENOM, ticks(90, tankard), 0),
                            1.0F
                    ));
        }

        return builder.build();
    }
}
