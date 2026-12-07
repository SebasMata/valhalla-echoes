package com.mataflex.block;

import com.mataflex.ValhallaEchoes;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ModBlocks {

    public static final DataComponentType<VikingBarrelContents> VIKING_BARREL_CONTENTS = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            Identifier.fromNamespaceAndPath(ValhallaEchoes.MOD_ID, "viking_barrel_contents"),
            DataComponentType.<VikingBarrelContents>builder()
                    .persistent(VikingBarrelContents.CODEC)
                    .networkSynchronized(VikingBarrelContents.STREAM_CODEC)
                    .build()
    );

    private static final Identifier VIKING_BARREL_ID = Identifier.fromNamespaceAndPath(ValhallaEchoes.MOD_ID, "viking_barrel");

    public static final Block VIKING_BARREL = Registry.register(
            BuiltInRegistries.BLOCK,
            VIKING_BARREL_ID,
            new VikingBarrelBlock(
                    BlockBehaviour.Properties.of()
                            .setId(ResourceKey.create(Registries.BLOCK, VIKING_BARREL_ID))
                            .mapColor(MapColor.WOOD)
                            .strength(2.5F)
                            .sound(SoundType.WOOD)
                            .ignitedByLava()
            )
    );

    public static final Item VIKING_BARREL_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            VIKING_BARREL_ID,
            new VikingBarrelBlockItem(
                    VIKING_BARREL,
                    new Item.Properties()
                            .setId(ResourceKey.create(Registries.ITEM, VIKING_BARREL_ID))
                            .useBlockDescriptionPrefix()
            )
    );

    public static final BlockEntityType<VikingBarrelBlockEntity> VIKING_BARREL_BLOCK_ENTITY = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            VIKING_BARREL_ID,
            FabricBlockEntityTypeBuilder.create(VikingBarrelBlockEntity::new, VIKING_BARREL).build()
    );

    private ModBlocks() {
    }

    public static void initialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                .register(entries -> entries.accept(VIKING_BARREL_ITEM));
        ValhallaEchoes.LOGGER.info("Registered Valhalla Echoes blocks and block entities.");
    }
}
