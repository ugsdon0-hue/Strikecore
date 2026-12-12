package com.missileengineering.item;

import com.missileengineering.client.TabletClient;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * The tablet. Right-click to open it.
 * It has no durability and needs no fuel, so nothing is ever used up.
 */
public class TabletItem extends Item {
    public TabletItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            // The screen only exists on the client; the server does nothing here yet.
            TabletClient.openTablet();
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
