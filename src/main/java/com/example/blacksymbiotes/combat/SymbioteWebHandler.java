package com.example.blacksymbiotes.combat;

import com.example.blacksymbiotes.BlackSymbiotes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Comparator;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = BlackSymbiotes.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SymbioteWebHandler {
    private static final String BONDED = "BlackSymbiotes_Bonded";
    private static final String FLIGHT_MODE = "BlackSymbiotes_WebFlightMode";
    private static final String GRAPPLE_ACTIVE = "BlackSymbiotes_WebGrappleActive";
    private static final String ANCHOR_X = "BlackSymbiotes_WebAnchorX";
    private static final String ANCHOR_Y = "BlackSymbiotes_WebAnchorY";
    private static final String ANCHOR_Z = "BlackSymbiotes_WebAnchorZ";
    private static final String COOLDOWN = "BlackSymbiotes_WebCooldownUntil";
    private static final String WEBBED_UNTIL = "BlackSymbiotes_WebbedUntil";
    private static final String WEB_SOURCE = "BlackSymbiotes_WebSource";
    private static final double MAX_RANGE = 40.0D;
    private static final long COOLDOWN_TICKS = 10L;

    private SymbioteWebHandler() {}

    public static void toggleMode(ServerPlayer player) {
        if (!isBonded(player)) return;
        boolean flight = !player.getPersistentData().getBoolean(FLIGHT_MODE);
        player.getPersistentData().putBoolean(FLIGHT_MODE, flight);
        player.displayClientMessage(new net.minecraft.network.chat.TextComponent(
            flight ? "Режим паутины: полёт" : "Режим паутины: связывание"), true);
        player.level.playSound(null, player.blockPosition(), SoundEvents.SLIME_BLOCK_PLACE,
            SoundSource.PLAYERS, 0.55F, flight ? 1.25F : 0.85F);
    }

    public static void fire(ServerPlayer player) {
        if (!isBonded(player) || player.getPersistentData().getLong(COOLDOWN) > player.level.getGameTime()) return;
        player.getPersistentData().putLong(COOLDOWN, player.level.getGameTime() + COOLDOWN_TICKS);
        if (player.getPersistentData().getBoolean(FLIGHT_MODE)) {
            fireGrapple(player);
        } else {
            fireBindingWeb(player);
        }
    }

    private static void fireBindingWeb(ServerPlayer player) {
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getLookAngle().scale(MAX_RANGE));
        AABB searchBox = player.getBoundingBox().expandTowards(player.getLookAngle().scale(MAX_RANGE)).inflate(1.0D);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, start, end, searchBox,
            entity -> entity instanceof LivingEntity && entity != player && entity.isAlive()
                && !entity.isSpectator(), MAX_RANGE * MAX_RANGE);
        if (hit == null || !(hit.getEntity() instanceof LivingEntity target)) {
            webMiss(player, end);
            return;
        }

        target.getPersistentData().putLong(WEBBED_UNTIL, target.level.getGameTime() + 100L);
        target.getPersistentData().putString(WEB_SOURCE, player.getUUID().toString());
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 6, false, false, true));
        player.level.playSound(null, target.blockPosition(), SoundEvents.SLIME_BLOCK_HIT,
            SoundSource.PLAYERS, 0.9F, 0.7F);
        if (player.level instanceof ServerLevel level) {
            Vec3 from = player.getEyePosition();
            Vec3 to = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
            for (int i = 1; i <= 18; i++) {
                double t = i / 19.0D;
                level.sendParticles(ParticleTypes.SQUID_INK,
                    from.x + (to.x - from.x) * t,
                    from.y + (to.y - from.y) * t,
                    from.z + (to.z - from.z) * t,
                    1, 0.005D, 0.005D, 0.005D, 0.0D);
            }
        }
    }

    private static void fireGrapple(ServerPlayer player) {
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getLookAngle().scale(MAX_RANGE));
        BlockHitResult hit = player.level.clip(new ClipContext(start, end,
            ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.BLOCK || !player.level.getBlockState(hit.getBlockPos()).getMaterial().isSolid()) {
            webMiss(player, end);
            return;
        }

        Vec3 anchor = hit.getLocation();
        player.getPersistentData().putBoolean(GRAPPLE_ACTIVE, true);
        player.getPersistentData().putDouble(ANCHOR_X, anchor.x);
        player.getPersistentData().putDouble(ANCHOR_Y, anchor.y);
        player.getPersistentData().putDouble(ANCHOR_Z, anchor.z);
        player.fallDistance = 0.0F;
        player.level.playSound(null, player.blockPosition(), SoundEvents.FISHING_BOBBER_THROW,
            SoundSource.PLAYERS, 0.9F, 0.65F);
        if (player.level instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.SQUID_INK, anchor.x, anchor.y, anchor.z,
                8, 0.08D, 0.08D, 0.08D, 0.01D);
        }
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingUpdateEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (entity.level.isClientSide) return;
        long webbedUntil = entity.getPersistentData().getLong(WEBBED_UNTIL);
        if (webbedUntil == 0L) return;
        if (entity.level.getGameTime() >= webbedUntil || !entity.isAlive()) {
            entity.getPersistentData().remove(WEBBED_UNTIL);
            entity.getPersistentData().remove(WEB_SOURCE);
            return;
        }
        // Hold the target in place for the duration of the web bind.
        entity.setDeltaMovement(Vec3.ZERO);
        entity.fallDistance = 0.0F;
        entity.hasImpulse = true;

        // Keep a visible strand between the shooter and the bound target.
        // Sparse server particles avoid sending a dense stream every tick.
        if (entity.level instanceof ServerLevel level && entity.tickCount % 3 == 0) {
            String sourceId = entity.getPersistentData().getString(WEB_SOURCE);
            try {
                ServerPlayer shooter = level.getPlayerByUUID(UUID.fromString(sourceId));
                if (shooter != null && shooter.isAlive()) {
                    Vec3 from = shooter.getEyePosition();
                    Vec3 to = entity.position().add(0.0D, entity.getBbHeight() * 0.5D, 0.0D);
                    for (int i = 1; i <= 8; i++) {
                        double t = i / 9.0D;
                        level.sendParticles(ParticleTypes.SQUID_INK,
                            from.x + (to.x - from.x) * t,
                            from.y + (to.y - from.y) * t,
                            from.z + (to.z - from.z) * t,
                            1, 0.008D, 0.008D, 0.008D, 0.0D);
                    }
                }
            } catch (IllegalArgumentException ignored) {
                entity.getPersistentData().remove(WEB_SOURCE);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        if (event.phase != TickEvent.Phase.END || player.level.isClientSide
            || !player.getPersistentData().getBoolean(GRAPPLE_ACTIVE)) return;
        if (!isBonded(player) || !(player.level instanceof ServerLevel)) {
            stopGrapple(player);
            return;
        }

        Vec3 anchor = new Vec3(
            player.getPersistentData().getDouble(ANCHOR_X),
            player.getPersistentData().getDouble(ANCHOR_Y),
            player.getPersistentData().getDouble(ANCHOR_Z));
        Vec3 difference = anchor.subtract(player.getX(), player.getY() + player.getBbHeight() * 0.5D, player.getZ());
        double distance = difference.length();
        if (distance < 1.6D || distance > 64.0D) {
            stopGrapple(player);
            return;
        }

        // Repeated server-side impulses create a controllable web-swing/grapple pull.
        Vec3 pull = difference.normalize().scale(Math.min(1.35D, 0.55D + distance * 0.025D));
        Vec3 existing = player.getDeltaMovement();
        player.setDeltaMovement(pull.x, Math.max(pull.y, -0.15D), pull.z);
        player.fallDistance = 0.0F;
        player.hasImpulse = true;
        if (player.tickCount % 4 == 0 && player.level instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.SQUID_INK,
                player.getX(), player.getY() + 0.8D, player.getZ(),
                2, 0.06D, 0.06D, 0.06D, 0.0D);
        }
    }

    private static void stopGrapple(Player player) {
        player.getPersistentData().putBoolean(GRAPPLE_ACTIVE, false);
        player.getPersistentData().remove(ANCHOR_X);
        player.getPersistentData().remove(ANCHOR_Y);
        player.getPersistentData().remove(ANCHOR_Z);
    }

    private static boolean isBonded(Player player) {
        return player.getPersistentData().getBoolean(BONDED);
    }

    private static void webMiss(ServerPlayer player, Vec3 end) {
        player.level.playSound(null, player.blockPosition(), SoundEvents.SNOWBALL_THROW,
            SoundSource.PLAYERS, 0.25F, 0.7F);
    }
}
