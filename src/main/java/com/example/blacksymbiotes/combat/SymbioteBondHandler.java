package com.example.blacksymbiotes.combat;

import com.example.blacksymbiotes.BlackSymbiotes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Keeps the symbiote's passive effects active for the entire bonded state
 * and restores the bond marker/effects when a player respawns after death.
 */
@Mod.EventBusSubscriber(modid = BlackSymbiotes.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SymbioteBondHandler {
    private static final String BONDED_KEY = "BlackSymbiotes_Bonded";
    private static final String BOND_LEVEL_KEY = "BlackSymbiotes_BondLevel";

    private SymbioteBondHandler() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        if (event.phase != TickEvent.Phase.END || player.level.isClientSide
            || !player.isAlive()
            || !player.getPersistentData().getBoolean(BONDED_KEY)) {
            return;
        }

        restoreMissingEffects(player);
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) {
            return;
        }

        Player original = event.getOriginal();
        if (!original.getPersistentData().getBoolean(BONDED_KEY)) {
            return;
        }

        Player respawned = event.getPlayer();
        respawned.getPersistentData().putBoolean(BONDED_KEY, true);
        respawned.getPersistentData().putInt(BOND_LEVEL_KEY,
            original.getPersistentData().getInt(BOND_LEVEL_KEY));
        restoreMissingEffects(respawned);
    }

    private static void restoreMissingEffects(Player player) {
        addIfMissing(player, MobEffects.DAMAGE_BOOST);
        addIfMissing(player, MobEffects.MOVEMENT_SPEED);
        addIfMissing(player, MobEffects.JUMP);
        addIfMissing(player, MobEffects.DAMAGE_RESISTANCE);
    }

    private static void addIfMissing(Player player, MobEffect effect) {
        if (!player.hasEffect(effect)) {
            player.addEffect(new MobEffectInstance(effect, -1, 0, false, false, true));
        }
    }
}
