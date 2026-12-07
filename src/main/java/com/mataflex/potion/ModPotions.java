package com.mataflex.potion;

import com.mataflex.ValhallaEchoes;
import com.mataflex.effect.ModEffects;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.alchemy.Potion;

public final class ModPotions {

    // Furia Berserker: I (1:30 base, 3:00 redstone), II (0:45 luminosa)
    public static final Holder<Potion> BERSERKER_FURY = register(
            "berserker_fury",
            new Potion("berserker_fury", new MobEffectInstance(ModEffects.BERSERKER_FURY, 90 * 20, 0))
    );
    public static final Holder<Potion> LONG_BERSERKER_FURY = register(
            "long_berserker_fury",
            new Potion("berserker_fury", new MobEffectInstance(ModEffects.BERSERKER_FURY, 180 * 20, 0))
    );
    public static final Holder<Potion> STRONG_BERSERKER_FURY = register(
            "strong_berserker_fury",
            new Potion("berserker_fury", new MobEffectInstance(ModEffects.BERSERKER_FURY, 45 * 20, 1))
    );

    // Resguardo Rúnico: I (2:00 base, 4:00 redstone), II (1:00 luminosa)
    public static final Holder<Potion> RUNIC_WARD = register(
            "runic_ward",
            new Potion("runic_ward", new MobEffectInstance(ModEffects.RUNIC_WARD, 120 * 20, 0))
    );
    public static final Holder<Potion> LONG_RUNIC_WARD = register(
            "long_runic_ward",
            new Potion("runic_ward", new MobEffectInstance(ModEffects.RUNIC_WARD, 240 * 20, 0))
    );
    public static final Holder<Potion> STRONG_RUNIC_WARD = register(
            "strong_runic_ward",
            new Potion("runic_ward", new MobEffectInstance(ModEffects.RUNIC_WARD, 60 * 20, 1))
    );

    // Sangre de Escarcha (Piel de Escarcha): I (3:00 base, 6:00 redstone), II (1:30 luminosa)
    public static final Holder<Potion> FROST_BLOOD = register(
            "frost_blood",
            new Potion("frost_blood", new MobEffectInstance(ModEffects.FROST_SKIN, 180 * 20, 0))
    );
    public static final Holder<Potion> LONG_FROST_BLOOD = register(
            "long_frost_blood",
            new Potion("frost_blood", new MobEffectInstance(ModEffects.FROST_SKIN, 360 * 20, 0))
    );
    public static final Holder<Potion> STRONG_FROST_BLOOD = register(
            "strong_frost_blood",
            new Potion("frost_blood", new MobEffectInstance(ModEffects.FROST_SKIN, 90 * 20, 1))
    );

    // Elixir del Cazador: Visión Nocturna + Fuerza I (3:00 base, 6:00 redstone)
    public static final Holder<Potion> HUNTERS_ELIXIR = register(
            "hunters_elixir",
            new Potion(
                    "hunters_elixir",
                    new MobEffectInstance(MobEffects.NIGHT_VISION, 180 * 20, 0),
                    new MobEffectInstance(MobEffects.STRENGTH, 180 * 20, 0)
            )
    );
    public static final Holder<Potion> LONG_HUNTERS_ELIXIR = register(
            "long_hunters_elixir",
            new Potion(
                    "hunters_elixir",
                    new MobEffectInstance(MobEffects.NIGHT_VISION, 360 * 20, 0),
                    new MobEffectInstance(MobEffects.STRENGTH, 360 * 20, 0)
            )
    );

    private ModPotions() {
    }

    private static Holder<Potion> register(String name, Potion potion) {
        return Registry.registerForHolder(
                BuiltInRegistries.POTION,
                Identifier.fromNamespaceAndPath(ValhallaEchoes.MOD_ID, name),
                potion
        );
    }

    public static void initialize() {
        ValhallaEchoes.LOGGER.info("Registered Valhalla Echoes potions.");
    }
}
