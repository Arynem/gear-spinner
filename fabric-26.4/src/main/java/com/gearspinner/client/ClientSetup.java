package com.gearspinner.client;

import com.gearspinner.GearSpinner;
import com.gearspinner.SpinnerEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class ClientSetup implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        net.minecraft.client.renderer.entity.EntityRendererProvider<SpinnerEntity> renderer = SpinnerRenderer::new;
        net.minecraft.core.Registry.register(net.minecraft.client.core.registries.BuiltInClientRegistries.ENTITY_RENDERER,
                net.minecraft.resources.Identifier.fromNamespaceAndPath(GearSpinner.ID, "spinner"), renderer);
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (client.player != null && client.player.getVehicle() instanceof SpinnerEntity spinner) {
                spinner.jumpHeld = client.player.input.keyPresses.jump();
            }
        });
    }
}
