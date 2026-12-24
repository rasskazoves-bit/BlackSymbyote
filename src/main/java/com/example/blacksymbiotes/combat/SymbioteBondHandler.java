package com.example.blacksymbiotes.combat;

import com.example.blacksymbiotes.BlackSymbiotes;
import com.example.blacksymbiotes.entity.SymbioteEntity;
import com.example.blacksymbiotes.registry.ModEntities;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

/**
 * Maintains the bonded state, its permanent passive effects and the additional
 * health pool. The symbiote detaches when that additional pool is exhausted.
 */
@Mod.EventBusSubscriber(modid = BlackSymbiotes.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SymbioteBondHandler {
    private static final String BONDED_KEY = "BlackSymbiotes_Bonded";
    private static final String BOND_LEVEL_KEY = "BlackSymbiotes_BondLevel";
    private static final String BASE_HEALTH_KEY = "BlackSymbiotes_BaseMaxHealth";
    private static final String EXTRA_HEALTH_KEY = "BlackSymbiotes_ExtraHealth";
    private static final String DETACH_PENDING_KEY = "BlackSymbiotes_DetachPending";
    private static final UUID HEALTH_MODIFIER_ID =
        UUID.fromString("6d5f7c20-5c0c-4c3b-9f4d-6d3e2f5a1b80");

    private SymbioteBondHandler() {}

    /** Starts a bond and fills the newly granted health pool. Server-side only. */
    public static void establishBond(Player player) {
        if (player.level.isClientSide || !player.isAlive()
            || player.getPersistentData().getBoolean(BONDED_KEY)) {
            return;
        }

        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null) {
            return;
        }

        double baseMaxHealth = maxHealth.getValue();
        player.getPersistentData().putBoolean(BONDED_KEY, true);
        player.getPersistentData().putInt(BOND_LEVEL_KEY, 1);
        player.getPersistentData().putFloat(BASE_HEALTH_KEY, (float) baseMaxHealth);
        player.getPersistentData().putFloat(EXTRA_HEALTH_KEY, (float) baseMaxHealth);

        ensureHealthBonus(player);
        player.setHealth((float) Math.min(maxHealth.getValue(), player.getHealth() + baseMaxHealth));
        restoreMissingEffects(player);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        if (event.phase != TickEvent.Phase.END || player.level.isClientSide
            || !player.isAlive()
            || !player.getPersistentData().getBoolean(BONDED_KEY)) {
            return;
        }

        // A damage event only marks a possible detach. Do not detach blindly:
        // other damage processing may reduce or cancel the effective hit. The
        // actual health threshold is checked below after damage has been applied.
        if (player.getPersistentData().getBoolean(DETACH_PENDING_KEY)) {
            player.getPersistentData().remove(DETACH_PENDING_KEY);
        }

        ensureHealthBonus(player);
        restoreMissingEffects(player);

        float baseMaxHealth = player.getPersistentData().getFloat(BASE_HEALTH_KEY);
        if (baseMaxHealth <= 0.0F) {
            AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
            if (maxHealth == null) {
                detach(player);
                return;
            }
            baseMaxHealth = (float) (maxHealth.getValue() - getExtraHealth(player));
            player.getPersistentData().putFloat(BASE_HEALTH_KEY, baseMaxHealth);
        }

        if (player.getHealth() <= baseMaxHealth) {
            detach(player);
        }
    }

    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent event) {
        if (!(event.getEntityLiving() instanceof Player player)
            || player.level.isClientSide
            || !player.getPersistentData().getBoolean(BONDED_KEY)) {
            return;
        }

        float baseMaxHealth = player.getPersistentData().getFloat(BASE_HEALTH_KEY);
        if (baseMaxHealth > 0.0F
            && player.getHealth() - event.getAmount() <= baseMaxHealth) {
            // LivingDamageEvent is fired before health is reduced. Defer detachment
            // until the hit has actually been applied.
            player.getPersistentData().putBoolean(DETACH_PENDING_KEY, true);
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntityLiving() instanceof Player player
            && player.getPersistentData().getBoolean(DETACH_PENDING_KEY)) {
            detach(player);
        }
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
        respawned.getPersistentData().putFloat(BASE_HEALTH_KEY,
            original.getPersistentData().getFloat(BASE_HEALTH_KEY));
        respawned.getPersistentData().putFloat(EXTRA_HEALTH_KEY,
            original.getPersistentData().getFloat(EXTRA_HEALTH_KEY));

        ensureHealthBonus(respawned);
        restoreMissingEffects(respawned);

        // A bonded player respawns with the complete two-part health pool.
        AttributeInstance maxHealth = respawned.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            respawned.setHealth((float) maxHealth.getValue());
        }
    }

    private static void ensureHealthBonus(Player player) {
        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null) {
            return;
        }

        float extraHealth = getExtraHealth(player);
        boolean migratedOldBond = extraHealth <= 0.0F;
        float healthBeforeBonus = player.getHealth();
        if (migratedOldBond) {
            // Compatibility with players bonded before the extra-health feature.
            extraHealth = (float) maxHealth.getValue();
            player.getPersistentData().putFloat(BASE_HEALTH_KEY, extraHealth);
            player.getPersistentData().putFloat(EXTRA_HEALTH_KEY, extraHealth);
        }

        if (maxHealth.getModifier(HEALTH_MODIFIER_ID) == null) {
            maxHealth.addPermanentModifier(new AttributeModifier(
                HEALTH_MODIFIER_ID, "Black Symbiote extra health",
                extraHealth, AttributeModifier.Operation.ADDITION));
        }

        if (migratedOldBond) {
            player.setHealth((float) Math.min(maxHealth.getValue(), healthBeforeBonus + extraHealth));
        }
    }

    private static float getExtraHealth(Player player) {
        return player.getPersistentData().getFloat(EXTRA_HEALTH_KEY);
    }

    private static void restoreMissingEffects(Player player) {
        addIfMissing(player, MobEffects.DAMAGE_BOOST);
        addIfMissing(player, MobEffects.MOVEMENT_SPEED);
        addIfMissing(player, MobEffects.JUMP);
        addIfMissing(player, MobEffects.DAMAGE_RESISTANCE);
    }

    private static void addIfMissing(Player player, MobEffect effect) {
        MobEffectInstance current = player.getEffect(effect);
        if (current == null || current.getDuration() != -1) {
            // Keep a stronger existing amplifier, but never let a bonded effect expire.
            int amplifier = current == null ? 0 : Math.max(0, current.getAmplifier());
            player.addEffect(new MobEffectInstance(effect, -1, amplifier, false, false, true));
        }
    }

    private static void detach(Player player) {
        player.getPersistentData().putBoolean(BONDED_KEY, false);
        player.getPersistentData().remove(BOND_LEVEL_KEY);
        player.getPersistentData().remove(BASE_HEALTH_KEY);
        player.getPersistentData().remove(EXTRA_HEALTH_KEY);
        player.getPersistentData().remove(DETACH_PENDING_KEY);

        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            maxHealth.removeModifier(HEALTH_MODIFIER_ID);
            player.setHealth(Math.min(player.getHealth(), (float) maxHealth.getValue()));
        }

        player.removeEffect(MobEffects.DAMAGE_BOOST);
        player.removeEffect(MobEffects.MOVEMENT_SPEED);
        player.removeEffect(MobEffects.JUMP);
        player.removeEffect(MobEffects.DAMAGE_RESISTANCE);
        player.removeEffect(MobEffects.INVISIBILITY);

        // Show the symbiote separating from the player, then fading out through
        // its normal death animation. This visual entity must not drop another nest.
        if (player.level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            SymbioteEntity remnant = ModEntities.SYMBIOTE.get().create(serverLevel);
            if (remnant != null) {
                remnant.setPos(player.getX(), player.getY(), player.getZ());
                remnant.setYRot(player.getYRot());
                remnant.setDetachedVisual();
                serverLevel.addFreshEntity(remnant);
            }
        }
    }
}
