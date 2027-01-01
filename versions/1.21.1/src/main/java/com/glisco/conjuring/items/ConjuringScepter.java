package com.glisco.conjuring.items;

import com.glisco.conjuring.blocks.BlackstonePedestalBlockEntity;
import com.glisco.conjuring.blocks.RitualCore;
import com.glisco.conjuring.shim.ClientParticles;
import com.glisco.conjuring.shim.Data;
import com.glisco.conjuring.shim.Interactions;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

public class ConjuringScepter extends Item {

    public ConjuringScepter(Item.Properties properties) {
        super(properties);
    }

    public static boolean isLinking(ItemStack scepter) {
        return Data.has(scepter, "LinkingFrom");
    }

    public static BlockPos getLinkingFrom(ItemStack scepter) {
        int[] intPos = Data.get(scepter).getIntArray("LinkingFrom");
        return intPos.length == 0 ? null : new BlockPos(intPos[0], intPos[1], intPos[2]);
    }

    public static void startLinking(ItemStack scepter, BlockPos pedestal) {
        Data.update(scepter, tag -> tag.putIntArray("LinkingFrom", new int[]{pedestal.getX(), pedestal.getY(), pedestal.getZ()}));
    }

    public static String finishLinking(Level world, ItemStack scepter, BlockPos core) {
        if (!isLinking(scepter)) return "INVALID_SCEPTER";
        BlockPos pedestal = getLinkingFrom(scepter);

        Data.remove(scepter, "LinkingFrom");

        if (pedestal == null) return "NO_PEDESTAL";
        BlockEntity pedestalBe = world.getBlockEntity(pedestal);
        if (!(pedestalBe instanceof BlackstonePedestalBlockEntity blackstonePedestal)) return "NO_PEDESTAL";
        BlockEntity coreBe = world.getBlockEntity(core);
        if (!(coreBe instanceof RitualCore ritualCore)) return "NO_FUNNEL";

        if (core.distManhattan(pedestal) != 3 || core.getY() != pedestal.getY()) {
            return "INCORRECT_POSITION";
        }

        if (ritualCore.linkPedestal(pedestal)) {
            blackstonePedestal.setLinkedFunnel(core);
            return "SUCCESS";
        } else {
            return "PEDESTAL_LIMIT_REACHED";
        }
    }

    public static InteractionResult onBlockUse(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isShiftKeyDown()) return InteractionResult.PASS;

        BlockPos pos = context.getClickedPos();
        Level world = context.getLevel();
        ItemStack scepter = context.getItemInHand();

        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (blockEntity instanceof BlackstonePedestalBlockEntity pedestal && !pedestal.isActive()) {
            startLinking(scepter, pos);
            return InteractionResult.SUCCESS;
        } else if (blockEntity instanceof RitualCore) {
            String result = finishLinking(world, scepter, pos);
            switch (result) {
                case "SUCCESS" -> {
                    player.displayClientMessage(Component.translatable("item.conjuring_resummoned.conjuring_scepter.linking_success").withStyle(ChatFormatting.GREEN), true);
                    return InteractionResult.SUCCESS;
                }
                case "PEDESTAL_LIMIT_REACHED" -> {
                    player.displayClientMessage(Component.translatable("item.conjuring_resummoned.conjuring_scepter.max_pedestals").withStyle(ChatFormatting.RED), true);
                    return InteractionResult.PASS;
                }
                case "INCORRECT_POSITION" -> {
                    player.displayClientMessage(Component.translatable("item.conjuring_resummoned.conjuring_scepter.incorrect_position").withStyle(ChatFormatting.RED), true);
                    return InteractionResult.PASS;
                }
                default -> {
                    return InteractionResult.PASS;
                }
            }
        } else {
            return InteractionResult.PASS;
        }
    }

    public static InteractionResult onUse(Player user, InteractionHand hand) {
        ItemStack scepter = user.getItemInHand(hand);

        if (!user.isShiftKeyDown()) return InteractionResult.PASS;
        if (!isLinking(scepter)) return InteractionResult.PASS;

        Data.remove(scepter, "LinkingFrom");
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return onBlockUse(context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        return Interactions.toItemResultHolder(onUse(user, hand), stack);
    }

    public static void clientTick(Player player) {
        if (player == null) return;
        if (!player.level().isClientSide()) return;

        ItemStack stack = player.getMainHandItem();
        if (stack.isEmpty() || !(stack.getItem() instanceof ConjuringScepter)) return;
        if (!isLinking(stack)) return;

        BlockPos pedestal = getLinkingFrom(stack);
        if (pedestal == null) return;

        ParticleOptions particle = new DustParticleOptions(net.minecraft.world.phys.Vec3.fromRGB24(0xFFFFFF).toVector3f(), 1f);
        ClientParticles.spawnWithOffsetFromBlock(particle, player.level(), pedestal, new Vec3(0.5, 1.25, 0.5), 0.15);

        MutableComponent linkingFrom = Component.translatable("item.conjuring_resummoned.conjuring_scepter.linking");
        MutableComponent text = Component.literal("\u00A77[\u00A73" + pedestal.getZ() + " " + pedestal.getY() + " " + pedestal.getX() + "\u00A77]");
        player.displayClientMessage(linkingFrom.append(text), true);
    }
}
