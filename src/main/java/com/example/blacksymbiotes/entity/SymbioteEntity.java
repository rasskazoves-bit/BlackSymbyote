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
    public SymbioteEntity(EntityType<? extends Monster> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 18.0)
            .add(Attributes.MOVEMENT_SPEED, 0.30)
            .add(Attributes.ATTACK_DAMAGE, 3.0)
            .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new HuntPlayerGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (!level.isClientSide && tickCount % 8 == 0) {
            level.addParticle(ParticleTypes.SMOKE, getX(), getY() + 0.2, getZ(), 0, 0.015, 0);
        }
    }

    public void bond(Player player) {
        if (level.isClientSide || player.getPersistentData().getBoolean("BlackSymbiotes_Bonded")) return;
        player.getPersistentData().putBoolean("BlackSymbiotes_Bonded", true);
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 20 * 60 * 10, 0, false, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 60 * 10, 0, false, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.JUMP, 20 * 60 * 10, 0, false, false, true));
        discard();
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
    public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); }

    private static class HuntPlayerGoal extends Goal {
        private final SymbioteEntity mob;
        private Player target;

        HuntPlayerGoal(SymbioteEntity mob) {
            this.mob = mob;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            target = mob.level.getEntitiesOfClass(Player.class, mob.getBoundingBox().inflate(24),
                p -> p.isAlive() && !p.getPersistentData().getBoolean("BlackSymbiotes_Bonded"))
                .stream().min(Comparator.comparingDouble(mob::distanceToSqr)).orElse(null);
            return target != null;
        }

        @Override
        public boolean canContinueToUse() {
            return target != null && target.isAlive() && mob.distanceToSqr(target) < 30 * 30
                && !target.getPersistentData().getBoolean("BlackSymbiotes_Bonded");
        }

        @Override
        public void tick() {
            if (target == null) return;
            mob.getLookControl().setLookAt(target, 30, 30);
            mob.getNavigation().moveTo(target, 1.15);
            if (mob.distanceToSqr(target) < 2.2) mob.bond(target);
        }
    }
}
