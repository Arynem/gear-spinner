package com.gearspinner.mixin;

import com.gearspinner.SpinnerEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Riders stand on the spinner instead of sitting. */
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin<T extends LivingEntity> {
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("HEAD"))
    private void gearspinner$stand(T entity, float a, float b, float c, float d, float e, CallbackInfo info) {
        if (entity.getVehicle() instanceof SpinnerEntity) {
            ((HumanoidModel<?>) (Object) this).riding = false;
        }
    }
}
