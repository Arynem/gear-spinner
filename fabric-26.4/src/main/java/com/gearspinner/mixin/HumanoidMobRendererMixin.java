package com.gearspinner.mixin;

import com.gearspinner.SpinnerEntity;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Riders stand on the spinner instead of sitting. */
@Mixin(HumanoidMobRenderer.class)
public abstract class HumanoidMobRendererMixin {
    @Inject(method = "extractHumanoidRenderState", at = @At("TAIL"))
    private static void gearspinner$stand(LivingEntity entity, HumanoidRenderState state, float partialTick,
            ItemModelResolver items, CallbackInfo info) {
        if (entity.getVehicle() instanceof SpinnerEntity) state.isPassenger = false;
    }
}
