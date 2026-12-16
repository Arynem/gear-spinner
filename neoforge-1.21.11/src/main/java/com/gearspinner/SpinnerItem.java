package com.gearspinner;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Right-click to hop on. The item stays with you; sneaking to get off puts the spinner away. */
public class SpinnerItem extends Item {
    public SpinnerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player.isPassenger()) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            SpinnerEntity spinner = new SpinnerEntity(GearSpinner.SPINNER_ENTITY.get(), level);
            spinner.snapTo(player.getX(), player.getY() + 0.1, player.getZ(), player.getYRot(), 0);
            spinner.setDeltaMovement(player.getDeltaMovement());
            level.addFreshEntity(spinner);
            player.startRiding(spinner);
            level.playSound(null, player.blockPosition(), SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.PLAYERS, 0.7F, 1.6F);
        }
        return InteractionResult.SUCCESS;
    }
}
