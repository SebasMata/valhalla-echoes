package com.mataflex.item.custom;

import com.mataflex.item.ModItems;
import com.mataflex.sound.CustomSounds;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;

public class HornedHelmetItem extends Item {

    private static final float THORNS_CHANCE = 0.85F;
    private static final float THORNS_DAMAGE = 3.0F;

    public HornedHelmetItem(Properties properties) {
        super(properties);
    }

    public static void registerEvents() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register(HornedHelmetItem::onAfterDamage);
    }

    private static void onAfterDamage(
            LivingEntity entity,
            DamageSource source,
            float baseDamageTaken,
            float damageTaken,
            boolean blocked
    ) {
        if (blocked || damageTaken <= 0.0F) {
            return;
        }
        if (!(entity instanceof ServerPlayer player)) {
            return;
        }
        if (!player.isAlive() || player.isDeadOrDying() || player.isCreative() || player.isSpectator()) {
            return;
        }
        if (!player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.HORNED_HELMET)) {
            return;
        }
        // Evitar recursión en PvP (thorns <-> thorns) y excluir ataques indirectos (proyectiles, pociones, etc.)
        if (source.is(DamageTypes.THORNS) || !source.isDirect()) {
            return;
        }
        if (!(source.getDirectEntity() instanceof LivingEntity attacker)
                || attacker == player
                || !attacker.isAlive()) {
            return;
        }

        ServerLevel serverLevel = player.level();
        if (player.getRandom().nextFloat() < THORNS_CHANCE) {
            attacker.hurtServer(serverLevel, serverLevel.damageSources().thorns(player), THORNS_DAMAGE);
            serverLevel.playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    CustomSounds.HORNED_HELMET_STAB,
                    SoundSource.PLAYERS,
                    1.0F,
                    1.0F
            );
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay displayComponent, Consumer<Component> textConsumer, TooltipFlag type) {
        textConsumer.accept(Component.translatable("itemTooltip.valhalla-echoes.horned_helmet").withStyle(ChatFormatting.DARK_RED));
    }
}