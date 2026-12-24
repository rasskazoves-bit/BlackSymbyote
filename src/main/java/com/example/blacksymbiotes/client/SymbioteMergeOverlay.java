package com.example.blacksymbiotes.client;

import com.example.blacksymbiotes.BlackSymbiotes;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Plays a ten-second screen-darkening transition when the symbiote bond appears.
 * The overlay is client-only; bond state itself remains authoritative on the server.
 */
@Mod.EventBusSubscriber(modid = BlackSymbiotes.MODID,
    bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class SymbioteMergeOverlay {
    private static final int TRANSITION_TICKS = 20 * 10;
    private static int remainingTicks;
    private static boolean wasBonded;

    private SymbioteMergeOverlay() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            wasBonded = false;
            remainingTicks = 0;
            return;
        }

        boolean bonded = hasSymbioteEffects(minecraft);
        if (bonded && !wasBonded) {
            remainingTicks = TRANSITION_TICKS;
        }
        wasBonded = bonded;

        if (remainingTicks > 0) {
            remainingTicks--;
        }
    }

    @SubscribeEvent
    public static void renderOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL || remainingTicks <= 0) {
            return;
        }

        float progress = 1.0F - remainingTicks / (float) TRANSITION_TICKS;
        // Smoothly darken toward the middle of the ten-second merge, then reveal the world.
        float opacity = (float) Math.sin(progress * Math.PI) * 0.78F;
        int alpha = Math.max(0, Math.min(255, Math.round(opacity * 255.0F)));
        if (alpha == 0) {
            return;
        }

        PoseStack poseStack = event.getMatrixStack();
        int width = event.getWindow().getGuiScaledWidth();
        int height = event.getWindow().getGuiScaledHeight();
        GuiComponent.fill(poseStack, 0, 0, width, height, alpha << 24);
    }

    private static boolean hasSymbioteEffects(Minecraft minecraft) {
        return minecraft.player.hasEffect(MobEffects.DAMAGE_BOOST)
            && minecraft.player.hasEffect(MobEffects.MOVEMENT_SPEED)
            && minecraft.player.hasEffect(MobEffects.JUMP)
            && minecraft.player.hasEffect(MobEffects.DAMAGE_RESISTANCE);
    }
}
