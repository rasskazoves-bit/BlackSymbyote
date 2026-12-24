package com.example.blacksymbiotes.combat;

import com.example.blacksymbiotes.BlackSymbiotes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Server-authoritative wall climbing while the bonded player holds the climb key. */
@Mod.EventBusSubscriber(modid = BlackSymbiotes.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SymbioteWallClimbHandler {
    private static final String BONDED_KEY = "BlackSymbiotes_Bonded";
    private static final String CLIMB_HELD_KEY = "BlackSymbiotes_WallClimbHeld";
    private static final double CLIMB_SPEED = 0.22D;

    private SymbioteWallClimbHandler() {}

    public static void setClimbHeld(ServerPlayer player, boolean held) {
        player.getPersistentData().putBoolean(CLIMB_HELD_KEY, held);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        if (event.phase != TickEvent.Phase.END || player.level.isClientSide
            || !player.getPersistentData().getBoolean(CLIMB_HELD_KEY)) {
            return;
        }

        if (!player.isAlive() || !player.getPersistentData().getBoolean(BONDED_KEY)) {
            player.getPersistentData().putBoolean(CLIMB_HELD_KEY, false);
            return;
        }

        // Only climb when colliding horizontally with a wall; the key alone
        // never grants flight or upward movement in open air.
        if (player.horizontalCollision && !player.isInWater() && !player.isPassenger()) {
            Vec3 motion = player.getDeltaMovement();
            player.setDeltaMovement(motion.x * 0.75D,
                Math.max(motion.y, CLIMB_SPEED), motion.z * 0.75D);
            player.fallDistance = 0.0F;
            player.hasImpulse = true;
        }
    }
}
