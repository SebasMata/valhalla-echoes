package com.mataflex.block;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;

public class VikingBarrelBlockItem extends BlockItem {

    public VikingBarrelBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay displayComponent,
            Consumer<Component> textConsumer,
            TooltipFlag type
    ) {
        VikingBarrelContents contents = stack.get(ModBlocks.VIKING_BARREL_CONTENTS);
        if (contents != null && contents.charges() > 0) {
            textConsumer.accept(Component.translatable(
                    "block.valhalla-echoes.viking_barrel.tooltip.filled",
                    Component.translatable(contents.meadType().getTranslationKey()),
                    contents.charges(),
                    VikingBarrelBlockEntity.MAX_CHARGES
            ).withStyle(ChatFormatting.GOLD));
        } else {
            textConsumer.accept(Component.translatable("block.valhalla-echoes.viking_barrel.tooltip.empty")
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
