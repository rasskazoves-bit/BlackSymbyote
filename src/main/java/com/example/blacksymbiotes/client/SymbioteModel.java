package com.example.blacksymbiotes.client;

import com.example.blacksymbiotes.BlackSymbiotes;
import com.example.blacksymbiotes.entity.SymbioteEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Low, irregular, animated body for a free-roaming symbiote.
 * Its neutral white source texture is tinted grayscale-black for the body;
 * the eyes are rendered separately in pure white.
 */
public class SymbioteModel extends EntityModel<SymbioteEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
        new ModelLayerLocation(new ResourceLocation(BlackSymbiotes.MODID, "symbiote"), "main");

    private final ModelPart body;
    private final ModelPart leftLobe;
    private final ModelPart rightLobe;
    private final ModelPart frontLobe;
    private final ModelPart leftEye;
    private final ModelPart rightEye;

    public SymbioteModel(ModelPart root) {
        this.body = root.getChild("body");
        this.leftLobe = root.getChild("left_lobe");
        this.rightLobe = root.getChild("right_lobe");
        this.frontLobe = root.getChild("front_lobe");
        this.leftEye = root.getChild("left_eye");
        this.rightEye = root.getChild("right_eye");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("body",
            CubeListBuilder.create().texOffs(0, 0)
                .addBox(-6.0F, -2.0F, -5.0F, 12.0F, 5.0F, 10.0F,
                    new CubeDeformation(1.0F)),
            PartPose.offset(0.0F, 15.0F, 0.0F));

        root.addOrReplaceChild("left_lobe",
            CubeListBuilder.create().texOffs(0, 0)
                .addBox(-3.0F, -1.0F, -3.0F, 6.0F, 3.0F, 6.0F,
                    new CubeDeformation(0.8F)),
            PartPose.offset(-5.0F, 15.0F, 2.0F));

        root.addOrReplaceChild("right_lobe",
            CubeListBuilder.create().texOffs(0, 0)
                .addBox(-3.0F, -1.0F, -3.0F, 6.0F, 3.0F, 6.0F,
                    new CubeDeformation(0.8F)),
            PartPose.offset(5.0F, 15.0F, 2.0F));

        root.addOrReplaceChild("front_lobe",
            CubeListBuilder.create().texOffs(0, 0)
                .addBox(-2.5F, -1.0F, -2.5F, 5.0F, 3.0F, 5.0F,
                    new CubeDeformation(0.7F)),
            PartPose.offset(0.0F, 16.0F, -5.0F));

        root.addOrReplaceChild("left_eye",
            CubeListBuilder.create().texOffs(0, 0)
                .addBox(-1.5F, -1.25F, -0.7F, 3.0F, 2.5F, 1.4F),
            PartPose.offset(-2.2F, 13.0F, -5.4F));

        root.addOrReplaceChild("right_eye",
            CubeListBuilder.create().texOffs(0, 0)
                .addBox(-1.5F, -1.25F, -0.7F, 3.0F, 2.5F, 1.4F),
            PartPose.offset(2.2F, 13.0F, -5.4F));

        return LayerDefinition.create(mesh, 16, 16);
    }

    @Override
    public void setupAnim(SymbioteEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float pulse = Mth.sin(ageInTicks * 0.11F);
        body.xRot = pulse * 0.035F;
        body.zRot = Mth.cos(ageInTicks * 0.075F) * 0.045F;
        body.yRot = Mth.sin(ageInTicks * 0.045F) * 0.08F;

        leftLobe.xRot = pulse * 0.10F;
        leftLobe.yRot = Mth.sin(ageInTicks * 0.06F) * 0.08F;
        leftLobe.zRot = -0.08F + pulse * 0.08F;
        rightLobe.xRot = -pulse * 0.09F;
        rightLobe.yRot = -Mth.sin(ageInTicks * 0.06F) * 0.08F;
        rightLobe.zRot = 0.08F - pulse * 0.08F;
        frontLobe.yRot = Mth.sin(ageInTicks * 0.09F) * 0.12F;
        frontLobe.xRot = Mth.cos(ageInTicks * 0.08F) * 0.06F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight,
                               int packedOverlay, float red, float green, float blue, float alpha) {
        renderBody(poseStack, consumer, packedLight, packedOverlay);
        renderEyes(poseStack, consumer, packedLight, packedOverlay);
    }

    public void renderBody(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay) {
        body.render(poseStack, consumer, packedLight, packedOverlay, 0.008F, 0.008F, 0.008F, 1.0F);
        leftLobe.render(poseStack, consumer, packedLight, packedOverlay, 0.008F, 0.008F, 0.008F, 1.0F);
        rightLobe.render(poseStack, consumer, packedLight, packedOverlay, 0.008F, 0.008F, 0.008F, 1.0F);
        frontLobe.render(poseStack, consumer, packedLight, packedOverlay, 0.008F, 0.008F, 0.008F, 1.0F);
    }

    public void renderEyes(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay) {
        leftEye.render(poseStack, consumer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
        rightEye.render(poseStack, consumer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
    }
}
