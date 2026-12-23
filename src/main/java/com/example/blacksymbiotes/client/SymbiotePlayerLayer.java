package com.example.blacksymbiotes.client;

import com.example.blacksymbiotes.BlackSymbiotes;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.client.model.geom.ModelPart;

public class SymbiotePlayerLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation TEXTURE =
        new ResourceLocation(BlackSymbiotes.MODID, "textures/entity/symbiote_player.png");

    public SymbiotePlayerLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                       AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                       float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!player.hasEffect(MobEffects.DAMAGE_BOOST)
            || !player.hasEffect(MobEffects.MOVEMENT_SPEED)
            || !player.hasEffect(MobEffects.JUMP)
            || !player.hasEffect(MobEffects.DAMAGE_RESISTANCE)) return;

        PlayerModel<AbstractClientPlayer> model = getParentModel();
        ModelPart[] parts = {
            model.head, model.hat, model.body, model.jacket,
            model.leftArm, model.leftSleeve, model.rightArm, model.rightSleeve,
            model.leftLeg, model.leftPants, model.rightLeg, model.rightPants
        };
        boolean[] wasVisible = new boolean[parts.length];
        for (int i = 0; i < parts.length; i++) {
            wasVisible[i] = parts[i].visible;
            parts[i].visible = false;
        }

        boolean hasHelmet = !player.getItemBySlot(EquipmentSlot.HEAD).isEmpty();
        boolean hasChest = !player.getItemBySlot(EquipmentSlot.CHEST).isEmpty();
        boolean hasLegArmor = !player.getItemBySlot(EquipmentSlot.LEGS).isEmpty()
            || !player.getItemBySlot(EquipmentSlot.FEET).isEmpty();

        model.head.visible = !hasHelmet;
        model.hat.visible = !hasHelmet;
        model.body.visible = !hasChest;
        model.jacket.visible = !hasChest;
        model.leftArm.visible = !hasChest;
        model.leftSleeve.visible = !hasChest;
        model.rightArm.visible = !hasChest;
        model.rightSleeve.visible = !hasChest;
        model.leftLeg.visible = !hasLegArmor;
        model.leftPants.visible = !hasLegArmor;
        model.rightLeg.visible = !hasLegArmor;
        model.rightPants.visible = !hasLegArmor;

        model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)),
            packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);

        for (int i = 0; i < parts.length; i++) parts[i].visible = wasVisible[i];
    }
}
