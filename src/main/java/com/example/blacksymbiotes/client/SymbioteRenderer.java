package com.example.blacksymbiotes.client;

import com.example.blacksymbiotes.entity.SymbioteEntity;
import com.example.blacksymbiotes.registry.ModBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class SymbioteRenderer extends EntityRenderer<SymbioteEntity> {
    public SymbioteRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.25F;
    }

    @Override
    public void render(SymbioteEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.08D, 0.0D);
        poseStack.scale(0.72F, 0.48F, 0.72F);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
            ModBlocks.SYMBIOTE_NEST.get().defaultBlockState(), poseStack, buffer, packedLight,
            OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(SymbioteEntity entity) {
        return new ResourceLocation("blacksymbiotes", "textures/block/symbiote_nest.png");
    }
}
