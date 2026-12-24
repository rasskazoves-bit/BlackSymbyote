package com.example.blacksymbiotes.combat;

import com.example.blacksymbiotes.BlackSymbiotes;
import com.example.blacksymbiotes.network.SymbioteNetwork;
import com.example.blacksymbiotes.network.SyncTendrilTargetMessage;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.UUID;

/**
 * Autonomous 360-degree symbiote tendrils retaliate against entities that hit
 * the bonded player or were hit by the player. They always focus the nearest
 * valid remembered target, attacking only one target at a time.
 */
@Mod.EventBusSubscriber(modid = BlackSymbiotes.MODID)
public final class SymbioteTendrilHandler {
    private static final String BONDED_KEY = "BlackSymbiotes_Bonded";
    private static final String TARGETS_KEY = "BlackSymbiotes_TendrilTargets";
    private static final String TARGET_KEY = "BlackSymbiotes_TendrilTarget";
    private static final String SYNCED_TARGET_KEY = "BlackSymbiotes_TendrilSyncedTarget";
    private static final String NEXT_ATTACK_KEY = "BlackSymbiotes_TendrilNextAttack";
    private static final double MAX_RANGE_SQR = 12.0D * 12.0D;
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
            addTarget(bondedPlayer, attacker);
        }

        if (event.getSource().getEntity() instanceof Player attacker
            && attacker.getPersistentData().getBoolean(BONDED_KEY)) {
            addTarget(attacker, victim);
        }
    }

    private static void addTarget(Player player, LivingEntity target) {
        if (target == null || target == player || !target.isAlive()
            || target.level != player.level || target.distanceToSqr(player) > MAX_RANGE_SQR) {
            return;
        }

        ListTag targets = player.getPersistentData().getList(TARGETS_KEY, 8);
        String id = target.getUUID().toString();
        if (!targets.contains(net.minecraft.nbt.StringTag.valueOf(id))) {
            targets.add(net.minecraft.nbt.StringTag.valueOf(id));
        }
        player.getPersistentData().put(TARGETS_KEY, targets);
        if (player.getPersistentData().getString(TARGET_KEY).isEmpty()) {
            player.getPersistentData().putLong(NEXT_ATTACK_KEY, player.level.getGameTime());
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        if (event.phase != TickEvent.Phase.END || player.level.isClientSide) {
            return;
        }

        if (!player.getPersistentData().getBoolean(BONDED_KEY)) {
            clearTargets(player);
            syncTarget(player, -1);
            return;
        }
        if (!(player.level instanceof ServerLevel serverLevel)) {
            return;
        }

        ListTag targets = player.getPersistentData().getList(TARGETS_KEY, 8);
        LivingEntity target = getNearestTarget(serverLevel, player, targets);
        player.getPersistentData().put(TARGETS_KEY, targets);
        if (target == null) {
            player.getPersistentData().remove(TARGET_KEY);
            player.getPersistentData().remove(NEXT_ATTACK_KEY);
            syncTarget(player, -1);
            return;
        }

        // Re-evaluate the nearest target every tick, so a closer attacker can
        // take priority immediately, regardless of which direction it is in.
        player.getPersistentData().putString(TARGET_KEY, target.getUUID().toString());
        syncTarget(player, target.getId());

        long now = player.level.getGameTime();
        if (now < player.getPersistentData().getLong(NEXT_ATTACK_KEY)) {
            return;
        }
        player.getPersistentData().putLong(NEXT_ATTACK_KEY, now + ATTACK_INTERVAL_TICKS);

        // Only the nearest selected target is hit; all other remembered targets wait.
        target.hurt(DamageSource.playerAttack(player), TENDRIL_DAMAGE);
        target.knockback(0.35D,
            player.getX() - target.getX(),
            player.getZ() - target.getZ());
        renderTendrilStrike(serverLevel, player, target);

        if (!target.isAlive()) {
            removeTarget(targets, target.getUUID().toString());
            player.getPersistentData().remove(TARGET_KEY);
            player.getPersistentData().putLong(NEXT_ATTACK_KEY, now + 5L);
            player.getPersistentData().put(TARGETS_KEY, targets);
        }
    }

    private static void syncTarget(Player player, int entityId) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        int previous = player.getPersistentData().getInt(SYNCED_TARGET_KEY);
        boolean hasPrevious = player.getPersistentData().contains(SYNCED_TARGET_KEY);
        if (hasPrevious && previous == entityId) {
            return;
        }
        player.getPersistentData().putInt(SYNCED_TARGET_KEY, entityId);
        SymbioteNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> serverPlayer),
            new SyncTendrilTargetMessage(entityId));
    }

    private static LivingEntity getNearestTarget(ServerLevel level, Player player, ListTag targets) {
        LivingEntity nearest = null;
        double nearestDistance = Double.MAX_VALUE;

        for (int i = targets.size() - 1; i >= 0; i--) {
            String id = targets.getString(i);
            LivingEntity candidate = findValidTarget(level, player, id);
            if (candidate == null) {
                targets.remove(i);
                continue;
            }

            double distance = player.distanceToSqr(candidate);
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = candidate;
            }
        }
        return nearest;
    }

    private static LivingEntity findValidTarget(ServerLevel level, Player player, String id) {
        try {
            UUID uuid = UUID.fromString(id);
            if (level.getEntity(uuid) instanceof LivingEntity living
                && living.isAlive() && living != player
                && living.distanceToSqr(player) <= MAX_RANGE_SQR) {
                return living;
            }
        } catch (IllegalArgumentException ignored) {
            // Invalid or stale UUIDs are discarded from the target list.
        }
        return null;
    }

    private static void removeTarget(ListTag targets, String id) {
        for (int i = targets.size() - 1; i >= 0; i--) {
            if (targets.getString(i).equals(id)) {
                targets.remove(i);
            }
        }
    }

    private static void clearTargets(Player player) {
        player.getPersistentData().remove(TARGETS_KEY);
        player.getPersistentData().remove(TARGET_KEY);
        player.getPersistentData().remove(NEXT_ATTACK_KEY);
    }

    private static void renderTendrilStrike(ServerLevel level, Player player, LivingEntity target) {
        double dx = target.getX() - player.getX();
        double dz = target.getZ() - player.getZ();
        double horizontalLength = Math.sqrt(dx * dx + dz * dz);
        if (horizontalLength < 0.001D) {
            horizontalLength = 1.0D;
        }
        dx /= horizontalLength;
        dz /= horizontalLength;

        double startX = player.getX() + dx * 0.38D;
        double startY = player.getY() + player.getBbHeight() * 0.65D;
        double startZ = player.getZ() + dz * 0.38D;
        double endX = target.getX();
        double endY = target.getY() + target.getBbHeight() * 0.55D;
        double endZ = target.getZ();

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
