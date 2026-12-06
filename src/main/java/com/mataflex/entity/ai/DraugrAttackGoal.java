package com.mataflex.entity.ai;

import com.mataflex.entity.DraugrEntity;
import com.mataflex.sound.CustomSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

public class DraugrAttackGoal extends MeleeAttackGoal {

    public DraugrAttackGoal(DraugrEntity draugr, double speedModifier, boolean followingTargetEvenIfNotSeen) {
        super(draugr, speedModifier, followingTargetEvenIfNotSeen);
    }

    @Override
    protected void checkAndPerformAttack(LivingEntity target) {
        if (this.canPerformAttack(target)) {
            this.resetAttackCooldown();
            this.mob.swingForAttack(InteractionHand.MAIN_HAND);
            if (this.mob.level() instanceof ServerLevel serverLevel
                    && this.mob.doHurtTarget(serverLevel, target)) {
                this.mob.playSound(CustomSounds.DRAUGR_ATTACK, 1.0F, 1.0F);
            }
        }
    }
}
