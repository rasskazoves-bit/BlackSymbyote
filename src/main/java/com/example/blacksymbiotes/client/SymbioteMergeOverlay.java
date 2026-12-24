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
 * Plays a ten-second screen-darkening and liquid-drip transition when the
 * symbiote bond appears. The effect is client-only; bond state remains server-side.
 */
@Mod.EventBusSubscriber(modid = BlackSymbiotes.MODID,
    bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class SymbioteMergeOverlay {
    private static final int TRANSITION_TICKS = 20 * 10;
    private static final int DRIP_COUNT = 18;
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
        float envelope = (float) Math.sin(progress * Math.PI);
        float opacity = envelope * 0.78F;
        int alpha = Math.max(0, Math.min(255, Math.round(opacity * 255.0F)));
        if (alpha == 0) {
            return;
        }

        PoseStack poseStack = event.getMatrixStack();
        int width = event.getWindow().getGuiScaledWidth();
        int height = event.getWindow().getGuiScaledHeight();
        GuiComponent.fill(poseStack, 0, 0, width, height, alpha << 24);
        renderDrips(poseStack, width, height, progress, envelope);
    }

    /**
     * Draws deterministic, animated black rivulets over the fading screen.
     * Their positions are derived from transition progress, so no client RNG
     * or per-frame allocations are needed.
     */
    private static void renderDrips(PoseStack poseStack, int screenWidth, int screenHeight,
                                    float progress, float envelope) {
        if (screenWidth <= 0 || screenHeight <= 0 || envelope < 0.08F) {
            return;
        }

        int dripAlpha = Math.min(190, Math.round(envelope * 190.0F));
        int color = dripAlpha << 24;
        float travel = progress * screenHeight * 1.65F;

        for (int i = 0; i < DRIP_COUNT; i++) {
            int x = Math.floorMod(i * 47 + i * i * 19, screenWidth);
            int dripWidth = 3 + (i % 4) * 2;
            int dripLength = Math.max(12, screenHeight / (7 + i % 5));
            int phase = (int) (travel + i * (screenHeight / (float) DRIP_COUNT));
            int y = Math.floorMod(phase, screenHeight + dripLength) - dripLength;
            int right = Math.min(screenWidth, x + dripWidth);
            int bottom = Math.min(screenHeight, y + dripLength);
            if (right > x && bottom > Math.max(0, y)) {
                GuiComponent.fill(poseStack, x, Math.max(0, y), right, bottom, color);
            }
        }
    }

    private static boolean hasSymbioteEffects(Minecraft minecraft) {
        return minecraft.player.hasEffect(MobEffects.DAMAGE_BOOST)
            && minecraft.player.hasEffect(MobEffects.MOVEMENT_SPEED)
            && minecraft.player.hasEffect(MobEffects.JUMP)
            && minecraft.player.hasEffect(MobEffects.DAMAGE_RESISTANCE);
    }
}
