package com.glisco.conjuring.items;

import com.glisco.conjuring.shim.Data;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class PizzaItem extends Item {

    public PizzaItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        if (!Data.has(stack, "Brinsa")) {
            Data.update(stack, tag -> tag.putBoolean("Brinsa", true));
            return InteractionResultHolder.success(stack);
        } else {
            return super.use(level, user, hand);
        }
    }
}
