package com.k1sak1.goetyawaken.common.commands;

import com.k1sak1.goetyawaken.common.ritual.NetherConversionTask;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

public class NetherConversionCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        dispatcher.register(Commands.literal("goetyawaken")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("netherconvert")
                        .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                .then(Commands.argument("radius", IntegerArgumentType.integer(1, 256))
                                        .executes(commandContext -> convert(commandContext.getSource(),
                                                BlockPosArgument.getLoadedBlockPos(commandContext, "pos"),
                                                IntegerArgumentType.getInteger(commandContext, "radius")))))));
    }

    private static int convert(CommandSourceStack source, BlockPos pos, int radius) {
        ServerLevel level = source.getLevel();
        if (level.dimension() == Level.NETHER) {
            source.sendFailure(Component.translatable("commands.goetyawaken.netherconvert.nether"));
            return 0;
        }
        NetherConversionTask.start(level, pos, radius);
        source.sendSuccess(() -> Component.translatable("commands.goetyawaken.netherconvert.success",
                pos.getX(), pos.getY(), pos.getZ(), radius), true);
        return 1;
    }
}
