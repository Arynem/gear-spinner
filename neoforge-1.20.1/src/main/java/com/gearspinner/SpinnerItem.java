package com.gearspinner;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Right-click to hop on. The item stays with you; sneaking to get off puts the spinner away. */
public class SpinnerItem extends Item {
    public SpinnerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isPassenger()) return InteractionResultHolder.pass(stack);
        if (!level.isClientSide) {
            SpinnerEntity spinner = new SpinnerEntity(GearSpinner.SPINNER_ENTITY.get(), level);
            spinner.moveTo(player.getX(), player.getY() + 0.1, player.getZ(), player.getYRot(), 0);
            spinner.setDeltaMovement(player.getDeltaMovement());
            level.addFreshEntity(spinner);
            player.startRiding(spinner);
            level.playSound(null, player.blockPosition(), SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.PLAYERS, 0.7F, 1.6F);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
