package com.example.blacksymbiotes.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import java.util.Comparator;
import java.util.EnumSet;

public class SymbioteEntity extends Monster {
    private static final String BONDED_KEY = "BlackSymbiotes_Bonded";

    public SymbioteEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 8.0)
            .add(Attributes.MOVEMENT_SPEED, 0.34)
            .add(Attributes.ATTACK_DAMAGE, 2.0)
            .add(Attributes.ARMOR, 4.0)
            .add(Attributes.FOLLOW_RANGE, 32.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.65);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new HuntPlayerGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (!level.isClientSide && tickCount % 4 == 0) {
            level.addParticle(ParticleTypes.SQUID_INK, getX(), getY() + 0.15, getZ(),
                (random.nextDouble() - 0.5) * 0.035, 0.015, (random.nextDouble() - 0.5) * 0.035);
        }
    }

    public void bond(Player player) {
        if (level.isClientSide || !player.isAlive() || player.getPersistentData().getBoolean(BONDED_KEY)) return;
        player.getPersistentData().putBoolean(BONDED_KEY, true);
        player.getPersistentData().putInt("BlackSymbiotes_BondLevel", 1);
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, -1, 0, false, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 60 * 30, 0, false, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.JUMP, 20 * 60 * 30, 0, false, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 60 * 30, 0, false, false, true));
        discard();
    }

    @Override
    protected void dropCustomDeathLoot(net.minecraft.world.damagesource.DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        if (!level.isClientSide) {
            spawnAtLocation(com.example.blacksymbiotes.registry.ModItems.SYMBIOTE_NEST_ITEM.get());
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (target instanceof Player player) {
            bond(player);
            return true;
        }
        return super.doHurtTarget(target);
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        return super.hurt(source, amount);
    }

    private static class HuntPlayerGoal extends Goal {
        private final SymbioteEntity mob;
        private Player target;
        private int repathDelay;

        HuntPlayerGoal(SymbioteEntity mob) {
            this.mob = mob;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            target = mob.level.getEntitiesOfClass(Player.class, mob.getBoundingBox().inflate(32),
                p -> p.isAlive() && !p.isCreative() && !p.isSpectator()
                    && !p.getPersistentData().getBoolean(BONDED_KEY))
                .stream().min(Comparator.comparingDouble(mob::distanceToSqr)).orElse(null);
            return target != null;
        }

        @Override
        public boolean canContinueToUse() {
            return target != null && target.isAlive() && !target.isCreative() && !target.isSpectator()
                && mob.distanceToSqr(target) < 40 * 40
                && !target.getPersistentData().getBoolean(BONDED_KEY);
        }

        @Override
        public void stop() {
            target = null;
            mob.getNavigation().stop();
        }

        @Override
        public void tick() {
            if (target == null) return;
            mob.getLookControl().setLookAt(target, 30, 30);
            if (--repathDelay <= 0) {
                repathDelay = 4;
                mob.getNavigation().moveTo(target, 1.2);
            }
            if (mob.distanceToSqr(target) < 2.6) mob.bond(target);
        }
    }
}
