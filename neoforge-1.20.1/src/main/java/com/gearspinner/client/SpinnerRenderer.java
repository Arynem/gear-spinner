package com.gearspinner.client;

import com.gearspinner.GearSpinner;
import com.gearspinner.SpinnerEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Draws the spinner item lying flat, scaled up and turning. */
public class SpinnerRenderer extends EntityRenderer<SpinnerEntity> {
    private final ItemRenderer items;

    public SpinnerRenderer(EntityRendererProvider.Context context) {
        super(context);
        items = context.getItemRenderer();
    }

    @Override
    public void render(SpinnerEntity spinner, float yaw, float partialTick, PoseStack pose,
            MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.translate(0, 0.18, 0);
        pose.mulPose(Axis.YP.rotationDegrees((spinner.tickCount + partialTick) * 40 % 360));
        pose.mulPose(Axis.XP.rotationDegrees(90));
        pose.scale(2.4F, 2.4F, 4F); // the extra depth makes it a chunky disc
        items.renderStatic(new ItemStack(GearSpinner.SPINNER.get()), ItemDisplayContext.FIXED, light,
                OverlayTexture.NO_OVERLAY, pose, buffers, spinner.level(), spinner.getId());
        pose.popPose();
        super.render(spinner, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(SpinnerEntity spinner) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
