package com.mataflex; // Tu paquete aquí

import com.mataflex.block.ModBlocks;
import com.mataflex.item.ModItems;
import com.mataflex.potion.ModPotions;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;

public class ModCreativeTabs {

    // Crear la clave para tu pestaña
    public static final ResourceKey<CreativeModeTab> MYSTICAL_TAB =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                    Identifier.fromNamespaceAndPath(ValhallaEchoes.MOD_ID, "mystical_tab"));

    public static void register() {
        Registry.register(
                BuiltInRegistries.CREATIVE_MODE_TAB,
                MYSTICAL_TAB,
                FabricCreativeModeTab.builder()
                        .title(Component.translatable("itemGroup.valhalla-echoes.mystical_tab"))
                        .icon(() -> new ItemStack(ModItems.MYSTICAL_SWORD))
                        .displayItems((itemDisplayParameters, output) -> {
                            output.accept(ModItems.SUSPICIOUS_SUBSTANCE);
                            output.accept(ModItems.DRAUGR_ASH);
                            output.accept(ModItems.MYSTICAL_ESSENCE);
                            output.accept(ModItems.MYSTICAL_INGOT);
                            output.accept(ModItems.OBSIDIAN_ROD);
                            output.accept(ModItems.RUNIC_GEM);
                            output.accept(ModItems.MYSTICAL_SWORD);
                            output.accept(ModItems.MYSTICAL_AXE);
                            output.accept(ModItems.MYSTICAL_PICKAXE);
                            output.accept(ModItems.MYSTICAL_SHOVEL);
                            output.accept(ModItems.TARGE_SHIELD);
                            output.accept(ModItems.MYSTICAL_HELMET);
                            output.accept(ModItems.MYSTICAL_CHESTPLATE);
                            output.accept(ModItems.MYSTICAL_LEGGINGS);
                            output.accept(ModItems.MYSTICAL_BOOTS);
                            output.accept(ModItems.HORNED_HELMET);
                            output.accept(ModItems.WOLF_BANNER_PATTERN);
                            output.accept(ModItems.RAVEN_BANNER_PATTERN);
                            output.accept(ModItems.BEAR_BANNER_PATTERN);
                            output.accept(ModItems.SERPENT_BANNER_PATTERN);
                            output.accept(ModItems.NORDIC_JERKY);
                            output.accept(ModItems.VIKING_FLATBREAD);
                            output.accept(ModItems.BERRY_GLAZED_SALMON);
                            output.accept(ModItems.VALHALLA_STEW);
                            output.accept(ModItems.HONEY_BERRY_TART);
                            output.accept(ModItems.WOODEN_TANKARD);
                            output.accept(ModBlocks.VIKING_BARREL_ITEM);
                            output.accept(ModItems.CLASSIC_MEAD);
                            output.accept(ModItems.BEAR_MEAD);
                            output.accept(ModItems.WOLF_MEAD);
                            output.accept(ModItems.RAVEN_MEAD);
                            output.accept(ModItems.SERPENT_MEAD);
                            output.accept(ModItems.CLASSIC_MEAD_TANKARD);
                            output.accept(ModItems.BEAR_MEAD_TANKARD);
                            output.accept(ModItems.WOLF_MEAD_TANKARD);
                            output.accept(ModItems.RAVEN_MEAD_TANKARD);
                            output.accept(ModItems.SERPENT_MEAD_TANKARD);
                            output.accept(PotionContents.createItemStack(Items.POTION, ModPotions.BERSERKER_FURY));
                            output.accept(PotionContents.createItemStack(Items.POTION, ModPotions.LONG_BERSERKER_FURY));
                            output.accept(PotionContents.createItemStack(Items.POTION, ModPotions.STRONG_BERSERKER_FURY));
                            output.accept(PotionContents.createItemStack(Items.POTION, ModPotions.RUNIC_WARD));
                            output.accept(PotionContents.createItemStack(Items.POTION, ModPotions.LONG_RUNIC_WARD));
                            output.accept(PotionContents.createItemStack(Items.POTION, ModPotions.STRONG_RUNIC_WARD));
                            output.accept(PotionContents.createItemStack(Items.POTION, ModPotions.FROST_BLOOD));
                            output.accept(PotionContents.createItemStack(Items.POTION, ModPotions.LONG_FROST_BLOOD));
                            output.accept(PotionContents.createItemStack(Items.POTION, ModPotions.STRONG_FROST_BLOOD));
                            output.accept(PotionContents.createItemStack(Items.POTION, ModPotions.HUNTERS_ELIXIR));
                            output.accept(PotionContents.createItemStack(Items.POTION, ModPotions.LONG_HUNTERS_ELIXIR));
                            output.accept(ModItems.VIKING_SPAWN_EGG);
                            output.accept(ModItems.DRAUGR_SPAWN_EGG);
                        })
                        .build()
        );
    }
}