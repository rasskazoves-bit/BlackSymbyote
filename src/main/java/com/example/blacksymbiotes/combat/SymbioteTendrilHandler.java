package com.example.blacksymbiotes.combat;

import com.example.blacksymbiotes.BlackSymbiotes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

/**
 * Autonomous symbiote tendrils retaliate against the last living attacker or
 * the last living entity damaged by the bonded player. Only one target is
 * tracked and attacked at a time.
 */
@Mod.EventBusSubscriber(modid = BlackSymbiotes.MODID)
public final class SymbioteTendrilHandler {
    private static final String BONDED_KEY = "BlackSymbiotes_Bonded";
    private static final String TARGET_KEY = "BlackSymbiotes_TendrilTarget";
    private static final String NEXT_ATTACK_KEY = "BlackSymbiotes_TendrilNextAttack";
    private static final double MAX_RANGE = 12.0D;
    private static final double MAX_RANGE_SQR = MAX_RANGE * MAX_RANGE;
    private static final long ATTACK_INTERVAL_TICKS = 20L;
    private static final float TENDRIL_DAMAGE = 2.0F;

    private SymbioteTendrilHandler() {}

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        LivingEntity victim = event.getEntityLiving();
        if (victim.level.isClientSide) {
            return;
        }

        if (victim instanceof Player bondedPlayer
            && bondedPlayer.getPersistentData().getBoolean(BONDED_KEY)) {
            LivingEntity attacker = event.getSource().getEntity() instanceof LivingEntity living
                ? living : null;
            setTarget(bondedPlayer, attacker);
        }

        if (event.getSource().getEntity() instanceof Player attacker
            && attacker.getPersistentData().getBoolean(BONDED_KEY)) {
            setTarget(attacker, victim);
        }
    }

    private static void setTarget(Player player, LivingEntity target) {
        if (target == null || target == player || !target.isAlive()
            || target.level != player.level || target.distanceToSqr(player) > MAX_RANGE_SQR) {
            return;
        }
        player.getPersistentData().putString(TARGET_KEY, target.getUUID().toString());
        // Start the tendril response promptly after the combat event.
        player.getPersistentData().putLong(NEXT_ATTACK_KEY, player.level.getGameTime());
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        if (event.phase != TickEvent.Phase.END || player.level.isClientSide) {
            return;
        }

        if (!player.getPersistentData().getBoolean(BONDED_KEY)) {
            player.getPersistentData().remove(TARGET_KEY);
            player.getPersistentData().remove(NEXT_ATTACK_KEY);
            return;
        }

        String targetId = player.getPersistentData().getString(TARGET_KEY);
        if (targetId.isEmpty()) {
            return;
        }

        UUID uuid;
        try {
            uuid = UUID.fromString(targetId);
        } catch (IllegalArgumentException ignored) {
            player.getPersistentData().remove(TARGET_KEY);
            return;
        }

        if (!(player.level instanceof ServerLevel serverLevel)) {
            return;
        }
        LivingEntity target = serverLevel.getEntity(uuid) instanceof LivingEntity living
            ? living : null;
        if (target == null || !target.isAlive() || target == player
            || target.distanceToSqr(player) > MAX_RANGE_SQR) {
            player.getPersistentData().remove(TARGET_KEY);
            return;
        }

        long now = player.level.getGameTime();
        if (now < player.getPersistentData().getLong(NEXT_ATTACK_KEY)) {
            return;
        }
        player.getPersistentData().putLong(NEXT_ATTACK_KEY, now + ATTACK_INTERVAL_TICKS);

        // A single target is damaged once per second; the tendrils do not
        // independently select or hit any other entity during this attack.
        target.hurt(DamageSource.playerAttack(player), TENDRIL_DAMAGE);
        target.knockback(0.35D,
            player.getX() - target.getX(),
            player.getZ() - target.getZ());
        renderTendrilStrike(serverLevel, player, target);
    }

    private static void renderTendrilStrike(ServerLevel level, Player player, LivingEntity target) {
        double startX = player.getX();
        double startY = player.getY() + player.getBbHeight() * 0.65D;
        double startZ = player.getZ();
        double endX = target.getX();
        double endY = target.getY() + target.getBbHeight() * 0.55D;
        double endZ = target.getZ();

        // Short-lived dark particles trace the tendril's strike path.
        for (int i = 1; i <= 8; i++) {
            double progress = i / 9.0D;
            level.sendParticles(ParticleTypes.SQUID_INK,
                startX + (endX - startX) * progress,
                startY + (endY - startY) * progress,
                startZ + (endZ - startZ) * progress,
                1, 0.015D, 0.015D, 0.015D, 0.0D);
        }
    }
}
