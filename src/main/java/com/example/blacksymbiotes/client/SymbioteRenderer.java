package com.example.blacksymbiotes.client;

import com.example.blacksymbiotes.BlackSymbiotes;
import com.example.blacksymbiotes.entity.SymbioteEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class SymbioteRenderer extends EntityRenderer<SymbioteEntity> {
    private static final ResourceLocation WHITE_TEXTURE =
        new ResourceLocation(BlackSymbiotes.MODID, "textures/entity/symbiote_white.png");

    private final SymbioteModel model;

    public SymbioteRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new SymbioteModel(context.bakeLayer(SymbioteModel.LAYER_LOCATION));
        this.shadowRadius = 0.28F;
    }

    @Override
    public void render(SymbioteEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(Vector3f.YP.rotationDegrees(180.0F - entityYaw));
        poseStack.translate(0.0D, 0.02D, 0.0D);
        model.setupAnim(entity, 0.0F, 0.0F, entity.tickCount + partialTick, entityYaw, 0.0F);

        var consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(WHITE_TEXTURE));
        model.renderBody(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);
        model.renderEyes(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(SymbioteEntity entity) {
        return WHITE_TEXTURE;
    }
}
