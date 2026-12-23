package com.example.blacksymbiotes.network;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ActivateInvisibilityMessage {
    private static final String BONDED_KEY = "BlackSymbiotes_Bonded";
    private static final String COOLDOWN_KEY = "BlackSymbiotes_InvisibilityCooldownUntil";
    private static final long COOLDOWN_TICKS = 20L * 25L;
    private static final int DURATION_TICKS = 20 * 8;

    public static void encode(ActivateInvisibilityMessage message, net.minecraft.network.FriendlyByteBuf buffer) {
        // No payload: the message represents one dedicated ability button.
    }

    public static ActivateInvisibilityMessage decode(net.minecraft.network.FriendlyByteBuf buffer) {
        return new ActivateInvisibilityMessage();
    }

    public static void handle(ActivateInvisibilityMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || !player.isAlive()
                || !player.getPersistentData().getBoolean(BONDED_KEY)) {
                return;
            }

            long now = player.level.getGameTime();
            long cooldownUntil = player.getPersistentData().getLong(COOLDOWN_KEY);
            if (now < cooldownUntil) {
                return;
            }

            player.getPersistentData().putLong(COOLDOWN_KEY, now + COOLDOWN_TICKS);
            player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY,
                DURATION_TICKS, 0, false, false, true));
            player.level.playSound(null, player.blockPosition(), SoundEvents.SLIME_BLOCK_FALL,
                SoundSource.PLAYERS, 0.8F, 0.65F);
            if (player.level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.SQUID_INK, player.getX(), player.getY() + 0.8,
                    player.getZ(), 18, 0.8, 0.35, 0.8, 0.025);
            }
        });
        context.setPacketHandled(true);
    }
}
