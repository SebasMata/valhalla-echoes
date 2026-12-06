package com.mataflex.mixin;

import com.mataflex.item.ModItems;
import com.mataflex.item.custom.TargeShieldItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class TargeShieldMixin {

	@Inject(method = "applyItemBlocking", at = @At("HEAD"), cancellable = true)
	private void valhalla$handleTargeParry(
			ServerLevel level,
			DamageSource source,
			float amount,
			CallbackInfoReturnable<Float> cir
	) {
		if (amount <= 0.0F || !((Object) this instanceof Player player)) {
			return;
		}
		if (!player.isUsingItem()) {
			return;
		}

		ItemStack shieldStack = player.getUseItem();
		if (!shieldStack.is(ModItems.TARGE_SHIELD)) {
			return;
		}

		// Solo permitimos parry durante los primeros 5 ticks y si el escudo no está en cooldown
		if (player.getCooldowns().isOnCooldown(shieldStack)) {
			return;
		}
		if (player.getTicksUsingItem() > TargeShieldItem.PARRY_WINDOW_TICKS) {
			return;
		}

		// Respetar tipos de daño imbloqueables y flechas perforantes
		if (source.is(DamageTypeTags.BYPASSES_SHIELD) || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return;
		}
		if (source.getDirectEntity() instanceof AbstractArrow arrow && arrow.getPierceLevel() > 0) {
			return;
		}

		// Validar ángulo frontal respecto a la dirección de visión del jugador
		if (!valhalla$isFrontalAttack(player, source)) {
			return;
		}

		// PARRY EXITOSO
		level.playSound(
				null,
				player.getX(),
				player.getY(),
				player.getZ(),
				SoundEvents.MACE_SMASH_GROUND,
				SoundSource.PLAYERS,
				1.5F,
				1.0F
		);

		InteractionHand usedHand = player.getUsedItemHand();
		BlocksAttacks blocksAttacks = shieldStack.get(DataComponents.BLOCKS_ATTACKS);
		ItemStack cooldownReference = shieldStack.copyWithCount(1);
		player.awardStat(Stats.ITEM_USED.get(shieldStack.getItem()));
		shieldStack.hurtAndBreak(TargeShieldItem.PARRY_DURABILITY_COST, player, usedHand.asEquipmentSlot());

		boolean disabledByAxe = false;
		if (!source.is(DamageTypeTags.IS_PROJECTILE)
				&& source.getDirectEntity() instanceof LivingEntity attacker
				&& attacker != player) {
			attacker.knockback(1.0D, player.getX() - attacker.getX(), player.getZ() - attacker.getZ(), source, amount);

			float disableSeconds = attacker.getSecondsToDisableBlocking();
			if (disableSeconds > 0.0F && blocksAttacks != null && !shieldStack.isEmpty()) {
				blocksAttacks.disable(level, player, disableSeconds, shieldStack);
				disabledByAxe = true;
			}
		}

		if (!disabledByAxe) {
			player.getCooldowns().addCooldown(cooldownReference, TargeShieldItem.PARRY_COOLDOWN_TICKS);
		}

		cir.setReturnValue(amount);
	}

	@Inject(method = "applyItemBlocking", at = @At("TAIL"))
	private void valhalla$playTargeNormalBlockSound(
			ServerLevel level,
			DamageSource source,
			float amount,
			CallbackInfoReturnable<Float> cir
	) {
		// TAIL solo se ejecuta cuando el cuerpo vanilla de applyItemBlocking termina (bloqueo normal, no parry)
		if (cir.getReturnValueF() <= 0.0F || !((Object) this instanceof Player player)) {
			return;
		}
		if (player.isUsingItem() && player.getUseItem().is(ModItems.TARGE_SHIELD)) {
			level.playSound(
					null,
					player.getX(),
					player.getY(),
					player.getZ(),
					SoundEvents.SHIELD_BLOCK,
					SoundSource.PLAYERS,
					1.0F,
					1.0F
			);
		}
	}

	@Unique
	private static boolean valhalla$isFrontalAttack(Player player, DamageSource source) {
		Vec3 sourcePos = source.getSourcePosition();
		if (sourcePos == null) {
			return false;
		}
		Vec3 viewVec = player.getViewVector(1.0F);
		Vec3 horizontalView = new Vec3(viewVec.x, 0.0D, viewVec.z);
		Vec3 toSource = new Vec3(sourcePos.x - player.getX(), 0.0D, sourcePos.z - player.getZ());

		if (horizontalView.lengthSqr() <= 1.0E-6D || toSource.lengthSqr() <= 1.0E-6D) {
			return true;
		}
		return horizontalView.normalize().dot(toSource.normalize()) >= 0.0D;
	}
}