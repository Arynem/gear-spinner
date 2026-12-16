package com.gearspinner.client;

import com.gearspinner.GearSpinner;
import com.gearspinner.SpinnerEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Draws the spinner item lying flat, scaled up and turning. */
public class SpinnerRenderer extends EntityRenderer<SpinnerEntity, SpinnerRenderer.State> {
    public static class State extends EntityRenderState {
        final ItemStackRenderState item = new ItemStackRenderState();
    }

    private final ItemModelResolver models;

    public SpinnerRenderer(EntityRendererProvider.Context context) {
        super(context);
        models = context.getItemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SpinnerEntity spinner, State state, float partialTick) {
        super.extractRenderState(spinner, state, partialTick);
        models.updateForNonLiving(state.item, new ItemStack(GearSpinner.SPINNER.get()), ItemDisplayContext.FIXED, spinner);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0, 0.18, 0);
        pose.rotate(Axis.YP.rotationDegrees(state.ageInTicks * 40 % 360));
        pose.rotate(Axis.XP.rotationDegrees(90));
        pose.scale(2.4F, 2.4F, 4F); // the extra depth makes it a chunky disc
        state.item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }
}
