package com.example.blacksymbiotes.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class SymbioteAbilityItem extends Item {
    public SymbioteAbilityItem(Properties properties) { super(properties); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.getPersistentData().getBoolean("BlackSymbiotes_Bonded")) {
            return InteractionResultHolder.fail(stack);
        }
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(stack);

        if (!level.isClientSide) {
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 20 * 8, 1, false, true, true));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 8, 1, false, true, true));
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 5, 0, false, true, true));
            player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 20 * 8, 0, false, false, true));
            level.playSound(null, player.blockPosition(), SoundEvents.SLIME_BLOCK_FALL,
                SoundSource.PLAYERS, 0.8F, 0.65F);
            for (int i = 0; i < 18; i++) {
                double angle = i * Math.PI / 9.0;
                level.addParticle(ParticleTypes.SQUID_INK, player.getX() + Math.cos(angle) * 0.8,
                    player.getY() + 0.8, player.getZ() + Math.sin(angle) * 0.8, 0, 0.025, 0);
            }
        }
        player.getCooldowns().addCooldown(this, 20 * 25);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
