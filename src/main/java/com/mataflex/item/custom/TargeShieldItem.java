package com.mataflex.item.custom;

import com.mataflex.clan.ClanComponents;
import com.mataflex.clan.VikingClan;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;

import java.util.function.Consumer;

public class TargeShieldItem extends ShieldItem {

    public static final int PARRY_WINDOW_TICKS = 5;
    public static final int PARRY_COOLDOWN_TICKS = 40;
    public static final int NORMAL_BLOCK_DURABILITY_COST = 1;
    public static final int PARRY_DURABILITY_COST = 2;

    public TargeShieldItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public @NonNull Component getName(@NonNull ItemStack stack) {
        return stack.getComponents().getOrDefault(
                DataComponents.ITEM_NAME,
                Component.translatable(this.getDescriptionId())
        );
    }

    @Override
    public @NonNull ItemUseAnimation getUseAnimation(@NonNull ItemStack stack) {
        return ItemUseAnimation.BLOCK;
    }

    @Override
    public int getUseDuration(@NonNull ItemStack stack, @NonNull LivingEntity entity) {
        return 72000;
    }

    @Override
    public @NonNull InteractionResult use(@NonNull Level level, Player player, @NonNull InteractionHand interactionHand) {
        ItemStack stack = player.getItemInHand(interactionHand);
        if (player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.FAIL;
        }
        player.startUsingItem(interactionHand);
        return InteractionResult.CONSUME;
    }

    @Override
    public void onUseTick(@NonNull Level level, @NonNull LivingEntity entity, @NonNull ItemStack stack, int remainingUseDuration) {
        super.onUseTick(level, entity, stack, remainingUseDuration);
        if (level.isClientSide() || !(entity instanceof Player player)) {
            return;
        }
        int useTicks = this.getUseDuration(stack, entity) - remainingUseDuration;
        // Cuando expira la ventana de parry sin acertar un parry, aplicamos el cooldown de 40 ticks
        // sin interrumpir el bloqueo normal en curso.
        if (useTicks == PARRY_WINDOW_TICKS + 1 && !player.getCooldowns().isOnCooldown(stack)) {
            player.getCooldowns().addCooldown(stack, PARRY_COOLDOWN_TICKS);
        }
    }

    @Override
    public boolean releaseUsing(@NonNull ItemStack stack, @NonNull Level level, @NonNull LivingEntity entity, int timeLeft) {
        if (!level.isClientSide() && entity instanceof Player player) {
            int useTicks = this.getUseDuration(stack, entity) - timeLeft;
            // Si el jugador suelta el botón durante o justo tras intentar un parry,
            // aplicamos el cooldown de 40 ticks (respetando un cooldown mayor, ej. deshabilitación por hacha).
            if (useTicks <= PARRY_WINDOW_TICKS && !player.getCooldowns().isOnCooldown(stack)) {
                player.getCooldowns().addCooldown(stack, PARRY_COOLDOWN_TICKS);
            }
        }
        return super.releaseUsing(stack, level, entity, timeLeft);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(
            @NonNull ItemStack stack,
            @NonNull TooltipContext context,
            @NonNull TooltipDisplay displayComponent,
            @NonNull Consumer<Component> textConsumer,
            @NonNull TooltipFlag type
    ) {
        super.appendHoverText(stack, context, displayComponent, textConsumer, type);
        VikingClan clan = stack.get(ClanComponents.CLAN);
        if (clan != null) {
            textConsumer.accept(Component.translatable(
                    "itemTooltip.valhalla-echoes.targe_shield.clan",
                    clan.getDisplayName()
            ).withStyle(ChatFormatting.GRAY));
        }
    }
}
