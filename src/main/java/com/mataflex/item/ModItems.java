package com.mataflex.item;

import com.mataflex.ValhallaEchoes;
import com.mataflex.clan.VikingClan;
import com.mataflex.effect.ModEffects;
import com.mataflex.item.custom.HornedHelmetItem;
import com.mataflex.item.custom.MeadItem;
import com.mataflex.item.custom.MeadType;
import com.mataflex.item.custom.TargeShieldItem;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.block.entity.BannerPattern;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class ModItems {

    public static <GenericItem extends Item> GenericItem register(String name, Function<Item.Properties, GenericItem> itemFactory, Item.Properties settings) {
        // Create the item key.
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ValhallaEchoes.MOD_ID, name));

        // Create the item instance.
        GenericItem item = itemFactory.apply(settings.setId(itemKey));

        // Register the item.
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);

        return item;
    }

    private static Item registerBannerPattern(String name, TagKey<BannerPattern> patternTagKey) {
        return register(
                name,
                Item::new,
                new Item.Properties()
                        .stacksTo(1)
                        .rarity(Rarity.RARE)
                        .delayedComponent(
                                DataComponents.PROVIDES_BANNER_PATTERNS,
                                provider -> provider.getOrThrow(patternTagKey)
                        )
        );
    }

    // ITEMS
    public static final Item SUSPICIOUS_SUBSTANCE = register("suspicious_substance", Item::new, new Item.Properties());

    public static final Consumable REGENERATION_FOOD_CONSUMABLE_COMPONENT = Consumables.defaultFood()
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.REGENERATION, 180 * 20, 1), 1.0f))
            .build();

    public static final FoodProperties REGENERATION_FOOD_COMPONENT = new FoodProperties.Builder()
            .alwaysEdible()
            .build();

    public static final Item MYSTICAL_ESSENCE = register("mystical_essence", Item::new,
            new Item.Properties().food(REGENERATION_FOOD_COMPONENT, REGENERATION_FOOD_CONSUMABLE_COMPONENT).rarity(Rarity.EPIC));

    public static final Item MYSTICAL_INGOT = register("mystical_ingot", Item::new, new Item.Properties().rarity(Rarity.EPIC));

    public static final Item OBSIDIAN_ROD = register("obsidian_rod", Item::new, new Item.Properties().rarity(Rarity.EPIC));

    public static final Item RUNIC_GEM = register("runic_gem", Item::new, new Item.Properties().rarity(Rarity.EPIC));

    public static final Item DRAUGR_ASH = register("draugr_ash", Item::new, new Item.Properties());

    // NORDIC FOODS
    public static final FoodProperties NORDIC_JERKY_FOOD = new FoodProperties.Builder()
            .nutrition(5)
            .saturationModifier(0.7F)
            .build();
    public static final Consumable NORDIC_JERKY_CONSUMABLE = Consumables.defaultFood()
            .consumeSeconds(0.8F)
            .build();
    public static final Item NORDIC_JERKY = register(
            "nordic_jerky",
            Item::new,
            new Item.Properties().food(NORDIC_JERKY_FOOD, NORDIC_JERKY_CONSUMABLE)
    );

    public static final FoodProperties VIKING_FLATBREAD_FOOD = new FoodProperties.Builder()
            .nutrition(6)
            .saturationModifier(0.85F)
            .build();
    public static final Item VIKING_FLATBREAD = register(
            "viking_flatbread",
            Item::new,
            new Item.Properties().food(VIKING_FLATBREAD_FOOD)
    );

    public static final FoodProperties BERRY_GLAZED_SALMON_FOOD = new FoodProperties.Builder()
            .nutrition(8)
            .saturationModifier(0.9F)
            .build();
    public static final Consumable BERRY_GLAZED_SALMON_CONSUMABLE = Consumables.defaultFood()
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.REGENERATION, 4 * 20, 0), 1.0F))
            .build();
    public static final Item BERRY_GLAZED_SALMON = register(
            "berry_glazed_salmon",
            Item::new,
            new Item.Properties().food(BERRY_GLAZED_SALMON_FOOD, BERRY_GLAZED_SALMON_CONSUMABLE)
    );

    public static final FoodProperties VALHALLA_STEW_FOOD = new FoodProperties.Builder()
            .nutrition(12)
            .saturationModifier(1.2F)
            .build();
    public static final Consumable VALHALLA_STEW_CONSUMABLE = Consumables.defaultFood()
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ModEffects.NORTHERN_WARMTH, 120 * 20, 0), 1.0F))
            .build();
    public static final Item VALHALLA_STEW = register(
            "valhalla_stew",
            Item::new,
            new Item.Properties()
                    .stacksTo(1)
                    .usingConvertsTo(Items.BOWL)
                    .food(VALHALLA_STEW_FOOD, VALHALLA_STEW_CONSUMABLE)
    );

    public static final FoodProperties HONEY_BERRY_TART_FOOD = new FoodProperties.Builder()
            .nutrition(7)
            .saturationModifier(0.6F)
            .build();
    public static final Consumable HONEY_BERRY_TART_CONSUMABLE = Consumables.defaultFood()
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.SPEED, 10 * 20, 0), 1.0F))
            .build();
    public static final Item HONEY_BERRY_TART = register(
            "honey_berry_tart",
            Item::new,
            new Item.Properties().food(HONEY_BERRY_TART_FOOD, HONEY_BERRY_TART_CONSUMABLE)
    );

    // WOODEN TANKARD & MEADS
    public static final Item WOODEN_TANKARD = register(
            "wooden_tankard",
            Item::new,
            new Item.Properties().stacksTo(16)
    );

    private static MeadItem registerMead(String name, MeadType type, boolean tankard) {
        Item remainder = tankard ? WOODEN_TANKARD : Items.GLASS_BOTTLE;
        return register(
                name,
                properties -> new MeadItem(properties, type, tankard),
                MeadItem.createProperties(type, tankard, remainder)
        );
    }

    public static final MeadItem CLASSIC_MEAD = registerMead("classic_mead", MeadType.CLASSIC, false);
    public static final MeadItem BEAR_MEAD = registerMead("bear_mead", MeadType.BEAR, false);
    public static final MeadItem WOLF_MEAD = registerMead("wolf_mead", MeadType.WOLF, false);
    public static final MeadItem RAVEN_MEAD = registerMead("raven_mead", MeadType.RAVEN, false);
    public static final MeadItem SERPENT_MEAD = registerMead("serpent_mead", MeadType.SERPENT, false);

    public static final MeadItem CLASSIC_MEAD_TANKARD = registerMead("classic_mead_tankard", MeadType.CLASSIC, true);
    public static final MeadItem BEAR_MEAD_TANKARD = registerMead("bear_mead_tankard", MeadType.BEAR, true);
    public static final MeadItem WOLF_MEAD_TANKARD = registerMead("wolf_mead_tankard", MeadType.WOLF, true);
    public static final MeadItem RAVEN_MEAD_TANKARD = registerMead("raven_mead_tankard", MeadType.RAVEN, true);
    public static final MeadItem SERPENT_MEAD_TANKARD = registerMead("serpent_mead_tankard", MeadType.SERPENT, true);

    // CLAN BANNER PATTERNS
    public static final Item WOLF_BANNER_PATTERN = registerBannerPattern("wolf_banner_pattern", VikingClan.WOLF.getPatternItemTag());
    public static final Item RAVEN_BANNER_PATTERN = registerBannerPattern("raven_banner_pattern", VikingClan.RAVEN.getPatternItemTag());
    public static final Item BEAR_BANNER_PATTERN = registerBannerPattern("bear_banner_pattern", VikingClan.BEAR.getPatternItemTag());
    public static final Item SERPENT_BANNER_PATTERN = registerBannerPattern("serpent_banner_pattern", VikingClan.SERPENT.getPatternItemTag());

    public static final SpawnEggItem VIKING_SPAWN_EGG = register(
            "viking_spawn_egg",
            SpawnEggItem::new,
            new Item.Properties().spawnEgg(ValhallaEchoes.MYSTICAL_VIKING)
    );

    public static final SpawnEggItem DRAUGR_SPAWN_EGG = register(
            "draugr_spawn_egg",
            SpawnEggItem::new,
            new Item.Properties().spawnEgg(ValhallaEchoes.DRAUGR)
    );

    // MYSTICAL TOOL MATERIAL
    public static final ToolMaterial MYSTICAL_TOOL_MATERIAL = new ToolMaterial(
            BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
            8192,
            20F,
            1.5F,
            15,
            ModArmorMaterials.REPAIRS_MYSTICAL_ARMOR
    );

    // MYSTICAL TOOLS
    public static final Item MYSTICAL_SWORD = register(
            "mystical_sword",
            Item::new,
            new Item.Properties().sword(MYSTICAL_TOOL_MATERIAL, 15f, -2.0f)
                    .rarity(Rarity.EPIC)
    );

    public static final Item MYSTICAL_AXE = register (
            "mystical_axe",
            Item::new,
            new Item.Properties().axe(MYSTICAL_TOOL_MATERIAL, 18.5f, -3.0f)
                    .rarity(Rarity.EPIC)
    );

    public static final Item MYSTICAL_PICKAXE = register (
            "mystical_pickaxe",
            Item::new,
            new Item.Properties().pickaxe(MYSTICAL_TOOL_MATERIAL, 4.5f, -2.8f)
                    .rarity(Rarity.EPIC)
    );

    public static final Item MYSTICAL_SHOVEL = register(
            "mystical_shovel",
            Item::new,
            new Item.Properties().shovel(MYSTICAL_TOOL_MATERIAL, 4.5f, -3.0f)
                    .rarity(Rarity.EPIC)
    );

    // Targe shield
    public static final Item TARGE_SHIELD = register(
            "targe_shield",
            TargeShieldItem::new,
            new Item.Properties()
                    .durability(1024)
                    .rarity(Rarity.EPIC)
                    .repairable(ItemTags.WOODEN_TOOL_MATERIALS)
                    .equippableUnswappable(EquipmentSlot.OFFHAND)
                    .delayedComponent(
                            DataComponents.BLOCKS_ATTACKS,
                            provider -> new BlocksAttacks(
                                    0.0F,
                                    1.0F,
                                    List.of(new BlocksAttacks.DamageReduction(90.0F, Optional.empty(), 0.0F, 1.0F)),
                                    new BlocksAttacks.ItemDamageFunction(0.0F, TargeShieldItem.NORMAL_BLOCK_DURABILITY_COST, 0.0F),
                                    Optional.of(provider.getOrThrow(DamageTypeTags.BYPASSES_SHIELD)),
                                    Optional.empty(),
                                    Optional.of(SoundEvents.SHIELD_BREAK)
                            )
                    )
                    .component(DataComponents.BREAK_SOUND, SoundEvents.SHIELD_BREAK)
    );

    // ARMOR
    public static final Item MYSTICAL_HELMET = register(
            "mystical_helmet",
            Item::new,
            new Item.Properties()
                    .humanoidArmor(ModArmorMaterials.MYSTICAL, ArmorType.HELMET)
                    .durability(2048)
                    .rarity(Rarity.EPIC)
    );

    public static final Item MYSTICAL_CHESTPLATE = register(
            "mystical_chestplate",
            Item::new,
            new Item.Properties()
                    .humanoidArmor(ModArmorMaterials.MYSTICAL, ArmorType.CHESTPLATE)
                    .durability(2048)
                    .rarity(Rarity.EPIC)
    );

    public static final Item MYSTICAL_LEGGINGS = register(
            "mystical_leggings",
            Item::new,
            new Item.Properties()
                    .humanoidArmor(ModArmorMaterials.MYSTICAL, ArmorType.LEGGINGS)
                    .durability(2048)
                    .rarity(Rarity.EPIC)
    );

    public static final Item MYSTICAL_BOOTS = register(
            "mystical_boots",
            Item::new,
            new Item.Properties()
                    .humanoidArmor(ModArmorMaterials.MYSTICAL, ArmorType.BOOTS)
                    .durability(2048)
                    .rarity(Rarity.EPIC)
    );

    public static final Item HORNED_HELMET = registerHornedHelmet(
            new Item.Properties()
                    .humanoidArmor(ModArmorMaterials.MYSTICAL, ArmorType.HELMET)
                    .durability(3196)
                    .rarity(Rarity.EPIC)
    );

    public static HornedHelmetItem registerHornedHelmet(Item.Properties properties) {

        HornedHelmetItem helmetItem;

        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ValhallaEchoes.MOD_ID, "horned_helmet"));

        properties.setId(itemKey);

        helmetItem = new HornedHelmetItem(properties);

        Registry.register(BuiltInRegistries.ITEM, itemKey, helmetItem);

        return helmetItem;
    }

    public static void initialize() {

        // ITEMS
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS)
                .register((itemGroup) -> {
                    itemGroup.accept(ModItems.SUSPICIOUS_SUBSTANCE);
                    itemGroup.accept(ModItems.DRAUGR_ASH);
                    itemGroup.accept(ModItems.MYSTICAL_INGOT);
                    itemGroup.accept(ModItems.OBSIDIAN_ROD);
                    itemGroup.accept(ModItems.WOODEN_TANKARD);
                    itemGroup.accept(ModItems.WOLF_BANNER_PATTERN);
                    itemGroup.accept(ModItems.RAVEN_BANNER_PATTERN);
                    itemGroup.accept(ModItems.BEAR_BANNER_PATTERN);
                    itemGroup.accept(ModItems.SERPENT_BANNER_PATTERN);
                });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
                .register((itemGroup) -> {
                    itemGroup.accept(ModItems.MYSTICAL_ESSENCE);
                    itemGroup.accept(ModItems.NORDIC_JERKY);
                    itemGroup.accept(ModItems.VIKING_FLATBREAD);
                    itemGroup.accept(ModItems.BERRY_GLAZED_SALMON);
                    itemGroup.accept(ModItems.VALHALLA_STEW);
                    itemGroup.accept(ModItems.HONEY_BERRY_TART);
                    itemGroup.accept(ModItems.CLASSIC_MEAD);
                    itemGroup.accept(ModItems.BEAR_MEAD);
                    itemGroup.accept(ModItems.WOLF_MEAD);
                    itemGroup.accept(ModItems.RAVEN_MEAD);
                    itemGroup.accept(ModItems.SERPENT_MEAD);
                    itemGroup.accept(ModItems.CLASSIC_MEAD_TANKARD);
                    itemGroup.accept(ModItems.BEAR_MEAD_TANKARD);
                    itemGroup.accept(ModItems.WOLF_MEAD_TANKARD);
                    itemGroup.accept(ModItems.RAVEN_MEAD_TANKARD);
                    itemGroup.accept(ModItems.SERPENT_MEAD_TANKARD);
                });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS)
                .register(itemGroup -> {
                    itemGroup.accept(ModItems.VIKING_SPAWN_EGG);
                    itemGroup.accept(ModItems.DRAUGR_SPAWN_EGG);
                });

        // TOOLS
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT)
                .register((itemGroup) -> itemGroup.accept(ModItems.MYSTICAL_SWORD));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT)
                .register((itemGroup) -> itemGroup.accept(ModItems.MYSTICAL_AXE));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register((itemGroup) -> itemGroup.accept(ModItems.MYSTICAL_PICKAXE));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register((itemGroup) -> itemGroup.accept(ModItems.MYSTICAL_SHOVEL));
    }

}