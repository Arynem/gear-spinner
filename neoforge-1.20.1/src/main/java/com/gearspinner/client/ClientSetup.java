package com.gearspinner.client;

import com.gearspinner.GearSpinner;
import com.gearspinner.SpinnerEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class ClientSetup {
    @Mod.EventBusSubscriber(modid = GearSpinner.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    static final class ModBus {
        @SubscribeEvent
        static void renderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(GearSpinner.SPINNER_ENTITY.get(), SpinnerRenderer::new);
        }
    }

    @Mod.EventBusSubscriber(modid = GearSpinner.ID, value = Dist.CLIENT)
    static final class GameBus {
        @SubscribeEvent
        static void input(MovementInputUpdateEvent event) {
            if (event.getEntity().getVehicle() instanceof SpinnerEntity spinner) {
                spinner.jumpHeld = event.getInput().jumping;
            }
        }
    }
}
