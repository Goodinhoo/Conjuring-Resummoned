package com.glisco.conjuring.util;

import com.glisco.conjuring.items.ConjuringFocus;
import com.glisco.conjuring.items.ConjuringItems;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.ItemStack;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class CreateConjuringFocusCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext access) {
        dispatcher.register(literal("create_conjuring_focus")
                .then(argument("entity_type", ResourceArgument.resource(access, Registries.ENTITY_TYPE)).suggests(SuggestionProviders.cast(SuggestionProviders.SUMMONABLE_ENTITIES))
                        .executes(context -> execute(context, false))
                        .then(argument("stabilized", BoolArgumentType.bool())
                                .executes(context -> execute(context, BoolArgumentType.getBool(context, "stabilized"))))));
    }

    private static int execute(CommandContext<CommandSourceStack> context, boolean stabilized) throws CommandSyntaxException {
        var stack = new ItemStack(stabilized ? ConjuringItems.STABILIZED_CONJURING_FOCUS.get() : ConjuringItems.CONJURING_FOCUS.get());
        ConjuringFocus.writeData(stack, ResourceArgument.getResource(context, "entity_type", Registries.ENTITY_TYPE).value());
        context.getSource().getPlayerOrException().getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);

        return 0;
    }

}
