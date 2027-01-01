package com.glisco.conjuring.shim;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemStack;

/** Bridges the unified 26.x InteractionResult to 1.21.1's split ItemInteractionResult. */
public final class Interactions {
    private Interactions() {}

    public static ItemInteractionResult toItemResult(InteractionResult result, boolean clientSide) {
        return switch (result) {
            case SUCCESS, SUCCESS_NO_ITEM_USED -> ItemInteractionResult.sidedSuccess(clientSide);
            case CONSUME -> ItemInteractionResult.CONSUME;
            case CONSUME_PARTIAL -> ItemInteractionResult.CONSUME_PARTIAL;
            case FAIL -> ItemInteractionResult.FAIL;
            case PASS -> ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        };
    }

    public static InteractionResultHolder<ItemStack> toItemResultHolder(InteractionResult result, ItemStack stack) {
        return switch (result) {
            case SUCCESS, SUCCESS_NO_ITEM_USED -> InteractionResultHolder.success(stack);
            case CONSUME, CONSUME_PARTIAL -> InteractionResultHolder.consume(stack);
            case FAIL -> InteractionResultHolder.fail(stack);
            case PASS -> InteractionResultHolder.pass(stack);
        };
    }
}
