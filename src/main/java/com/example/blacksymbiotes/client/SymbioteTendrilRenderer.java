package com.example.blacksymbiotes.client;

import com.example.blacksymbiotes.BlackSymbiotes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelLastEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.mojang.blaze3d.systems.RenderSystem;

@Mod.EventBusSubscriber(modid = BlackSymbiotes.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SymbioteTendrilRenderer {
    private static volatile int targetEntityId = -1;

    private SymbioteTendrilRenderer() {}

    public static void setTargetEntityId(int entityId) {
        targetEntityId = entityId;
    }

    @SubscribeEvent
    public static void onRenderLevelLast(RenderLevelLastEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || targetEntityId < 0 || minecraft.level == null) {
            return;
        }

        if (!(minecraft.level.getEntity(targetEntityId) instanceof LivingEntity target)
            || !target.isAlive()) {
            return;
        }

        float partialTick = event.getPartialTick();
        Vec3 playerPosition = player.getPosition(partialTick);
        Vec3 targetPosition = target.getPosition(partialTick);
        Vec3 cameraPosition = minecraft.gameRenderer.getMainCamera().getPosition();

        Vec3 start = new Vec3(playerPosition.x,
            playerPosition.y + player.getBbHeight() * 0.72D, playerPosition.z);
        Vec3 end = new Vec3(targetPosition.x,
            targetPosition.y + target.getBbHeight() * 0.55D, targetPosition.z);

        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(-cameraPosition.x, -cameraPosition.y, -cameraPosition.z);

        VertexConsumer lines = minecraft.renderBuffers().bufferSource().getBuffer(RenderType.lines());
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        float sway = (float) Math.sin((player.tickCount + partialTick) * 0.22F);

        // Three irregular, very thin strands give the thread a living silhouette.
        for (int strand = 0; strand < 3; strand++) {
            float sideOffset = (strand - 1) * 0.035F;
            Vec3 previous = strandPoint(start, end, 0.0D, sideOffset, sway, strand);
            for (int segment = 1; segment <= 12; segment++) {
                double progress = segment / 12.0D;
                Vec3 next = strandPoint(start, end, progress, sideOffset, sway, strand);
                lines.vertex(pose, (float) previous.x, (float) previous.y, (float) previous.z)
                    .color(0.008F, 0.008F, 0.008F, 0.98F)
                    .normal(normal, 0.0F, 1.0F, 0.0F).endVertex();
                lines.vertex(pose, (float) next.x, (float) next.y, (float) next.z)
                    .color(0.008F, 0.008F, 0.008F, 0.98F)
                    .normal(normal, 0.0F, 1.0F, 0.0F).endVertex();
                previous = next;
            }
        }

        poseStack.popPose();
        minecraft.renderBuffers().bufferSource().endBatch(RenderType.lines());
    }

    private static Vec3 strandPoint(Vec3 start, Vec3 end, double progress,
                                    float sideOffset, float sway, int strand) {
        double x = start.x + (end.x - start.x) * progress;
        double y = start.y + (end.y - start.y) * progress;
        double z = start.z + (end.z - start.z) * progress;
        double envelope = Math.sin(progress * Math.PI);
        double wave = Math.sin(progress * Math.PI * 3.0D + strand * 1.7D + sway) * 0.10D;
        return new Vec3(x + sideOffset * envelope,
            y + wave * envelope,
            z + (sideOffset + wave * 0.35D) * envelope);
    }
}
