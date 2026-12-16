package com.gearspinner.client;

import com.gearspinner.GearSpinner;
import com.gearspinner.SpinnerEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.minecraft.client.core.registries.ClientRegistries;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;

public final class ClientSetup {
    @EventBusSubscriber(modid = GearSpinner.ID, value = Dist.CLIENT)
    static final class ModBus {
        @SubscribeEvent
        static void renderers(RegisterEvent event) {
            net.minecraft.client.renderer.entity.EntityRendererProvider<SpinnerEntity> renderer = SpinnerRenderer::new;
            event.register(ClientRegistries.ENTITY_RENDERER,
                    net.minecraft.resources.Identifier.fromNamespaceAndPath(GearSpinner.ID, "spinner"), () -> renderer);
        }
    }

    @EventBusSubscriber(modid = GearSpinner.ID, value = Dist.CLIENT)
    static final class GameBus {
        @SubscribeEvent
        static void input(MovementInputUpdateEvent event) {
            if (event.getEntity().getVehicle() instanceof SpinnerEntity spinner) {
                spinner.jumpHeld = event.getInput().keyPresses.jump();
            }
        }
    }
}
