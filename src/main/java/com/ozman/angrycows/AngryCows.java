package com.ozman.angrycows;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;

public final class AngryCows implements ModInitializer {
    private static final double DETECTION_RANGE = 20.0;
    private static final double CHASE_SPEED = 1.15;
    private static final double ATTACK_RANGE_SQUARED = 3.0;
    private static final int ATTACK_COOLDOWN_TICKS = 20;
    private static final float ATTACK_DAMAGE = 3.0F;

    @Override
    public void onInitialize() {
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof Cow cow) {
                // Priority 0 lets the attack goal override the cow's panic/wander goals.
                cow.getGoalSelector().addGoal(0, new CowAttackPlayerGoal(cow));
            }
        });
    }

    private static final class CowAttackPlayerGoal extends Goal {
        private final PathfinderMob cow;
        private Player target;
        private int attackCooldown;

        private CowAttackPlayerGoal(PathfinderMob cow) {
            this.cow = cow;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            Player nearest = cow.level().getNearestPlayer(cow, DETECTION_RANGE);
            if (nearest == null || !nearest.isAlive() || nearest.isSpectator()) {
                return false;
            }
            target = nearest;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return target != null
                    && target.isAlive()
                    && !target.isSpectator()
                    && cow.distanceToSqr(target) <= DETECTION_RANGE * DETECTION_RANGE;
        }

        @Override
        public void start() {
            attackCooldown = 0;
        }

        @Override
        public void stop() {
            target = null;
            cow.getNavigation().stop();
        }

        @Override
        public void tick() {
            if (target == null || !target.isAlive() || target.isSpectator()) {
                return;
            }

            cow.getLookControl().setLookAt(target, 30.0F, 30.0F);
            cow.getNavigation().moveTo(target, CHASE_SPEED);

            if (attackCooldown > 0) {
                attackCooldown--;
            }

            if (cow.distanceToSqr(target) <= ATTACK_RANGE_SQUARED && attackCooldown <= 0
                    && cow.level() instanceof ServerLevel serverLevel) {
                target.hurtServer(
                        serverLevel,
                        cow.damageSources().mobAttack(cow),
                        ATTACK_DAMAGE
                );
                attackCooldown = ATTACK_COOLDOWN_TICKS;
            }
        }
    }
}
