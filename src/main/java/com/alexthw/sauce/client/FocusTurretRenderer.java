package com.alexthw.sauce.client;

import com.alexthw.sauce.common.block.FocusEnhancedSpellTurretTile;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.client.renderer.item.GenericItemBlockRenderer;
import com.hollingsworth.arsnouveau.client.renderer.tile.ArsGeoBlockRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;

public class FocusTurretRenderer extends ArsGeoBlockRenderer<FocusEnhancedSpellTurretTile> {

    public static GeoModel<FocusEnhancedSpellTurretTile> modelFire = new TurretModel<>("fire");
    public static GeoModel<FocusEnhancedSpellTurretTile> modelWater = new TurretModel<>("water");
    public static GeoModel<FocusEnhancedSpellTurretTile> modelAir = new TurretModel<>("air");
    public static GeoModel<FocusEnhancedSpellTurretTile> modelEarth = new TurretModel<>("earth");
    public static GeoModel<FocusEnhancedSpellTurretTile> modelShaper = new TurretModel<>("manipulation");

    public FocusTurretRenderer(BlockEntityRendererProvider.Context rendererDispatcherIn) {
        super(rendererDispatcherIn, modelShaper);
    }

    @Override
    public void preRender(PoseStack poseStack, FocusEnhancedSpellTurretTile animatable, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, int color) {
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, color);
        if (!isReRender) {
            poseStack.translate(0, 0.5, 0);
            poseStack.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partialTick, animatable.prevRotationX, animatable.rotationX) + 90));
            poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(partialTick, animatable.prevRotationY, animatable.rotationY)));
            poseStack.translate(0, -0.5, 0);
        }
    }

    //Disable geckolib automatic rotation based on blockstate
    @Override
    protected void rotateBlock(Direction facing, PoseStack poseStack) {
    }

    public static GenericItemBlockRenderer getISTER(String element) {
        GeoModel<?> model = switch (element) {
            case "fire" -> modelFire;
            case "water" -> modelWater;
            case "air" -> modelAir;
            case "earth" -> modelEarth;
            default -> modelShaper;
        };
        return new GenericItemBlockRenderer(model);
    }

    @Override
    public ResourceLocation getTextureLocation(FocusEnhancedSpellTurretTile instance) {
        return ResourceLocation.fromNamespaceAndPath(ArsNouveau.MODID, "textures/block/" + instance.getSchool().getId() + "_turret.png");
    }

    public static class TurretModel<T extends FocusEnhancedSpellTurretTile> extends GeoModel<T> {

        final String element;

        public TurretModel(String element) {
            this.element = element;
        }

        @Override
        public void setCustomAnimations(T animatable, long instanceId, AnimationState<T> animationState) {
            super.setCustomAnimations(animatable, instanceId, animationState);
            this.getBone("spell_turret").ifPresent(
                    master -> {
                        master.setRotX(0);
                        master.setRotY(0);
                    }
            );
        }

        @Override
        public ResourceLocation getModelResource(T t) {
            return ResourceLocation.fromNamespaceAndPath(ArsNouveau.MODID, "geo/basic_spell_turret.geo.json");
        }

        @Override
        public ResourceLocation getTextureResource(T t) {
            return ResourceLocation.fromNamespaceAndPath(ArsNouveau.MODID, "textures/block/" + element + "_turret.png");
        }

        @Override
        public ResourceLocation getAnimationResource(T t) {
            return ResourceLocation.fromNamespaceAndPath(ArsNouveau.MODID, "animations/basic_spell_turret_animations.json");
        }

    }

}