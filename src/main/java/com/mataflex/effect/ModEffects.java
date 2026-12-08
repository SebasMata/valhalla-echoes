package com.mataflex.effect;

import com.mataflex.ValhallaEchoes;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;

public final class ModEffects {

    public static final Holder<MobEffect> BERSERKER_FURY = register("berserker_fury", new BerserkerFuryEffect());
    public static final Holder<MobEffect> RUNIC_WARD = register("runic_ward", new RunicWardEffect());
    public static final Holder<MobEffect> FROST_SKIN = register("frost_skin", new FrostSkinEffect());
    public static final Holder<MobEffect> NORTHERN_WARMTH = register("northern_warmth", new NorthernWarmthEffect());
    public static final Holder<MobEffect> SERPENT_VENOM = register("serpent_venom", new SerpentVenomEffect());

    private ModEffects() {
    }

    private static Holder<MobEffect> register(String name, MobEffect effect) {
        return Registry.registerForHolder(
                BuiltInRegistries.MOB_EFFECT,
                Identifier.fromNamespaceAndPath(ValhallaEchoes.MOD_ID, name),
                effect
        );
    }

    public static void initialize() {
        SerpentVenomEffect.registerEvents();
        ValhallaEchoes.LOGGER.info("Registered Valhalla Echoes status effects.");
    }
}
