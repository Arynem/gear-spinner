package com.gearspinner.client;

import com.gearspinner.GearSpinner;
import com.gearspinner.SpinnerEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;

public final class ClientSetup {
    @EventBusSubscriber(modid = GearSpinner.ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    static final class ModBus {
        @SubscribeEvent
        static void renderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(GearSpinner.SPINNER_ENTITY.get(), SpinnerRenderer::new);
        }
    }

    @EventBusSubscriber(modid = GearSpinner.ID, value = Dist.CLIENT)
    static final class GameBus {
        @SubscribeEvent
        static void input(MovementInputUpdateEvent event) {
            if (event.getEntity().getVehicle() instanceof SpinnerEntity spinner) {
                spinner.jumpHeld = event.getInput().jumping;
            }
        }
    }
}
