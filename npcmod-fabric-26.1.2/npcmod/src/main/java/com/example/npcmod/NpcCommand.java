package com.example.npcmod;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;

/**
 * /npc            -> spawns an unnamed NPC
 * /npc <name...>  -> spawns an NPC with a visible custom name (spaces allowed: /npc Guard Captain)
 */
public final class NpcCommand {
    private NpcCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("npc")
                // Add .requires(...) here if only operators should be able to use it.
                .executes(ctx -> spawn(ctx.getSource(), null))
                .then(Commands.argument("name", StringArgumentType.greedyString())
                        .executes(ctx -> spawn(ctx.getSource(),
                                StringArgumentType.getString(ctx, "name")))));
    }

    private static int spawn(CommandSourceStack source, String name) {
        ServerLevel level = source.getLevel();
        BlockPos pos = BlockPos.containing(source.getPosition());
        float yaw = source.getRotation().y;

        NpcEntity npc = NpcMod.NPC.spawn(level, entity -> {
            entity.setYRot(yaw + 180.0F); // face the caller
            entity.setYHeadRot(yaw + 180.0F);
            if (name != null && !name.isBlank()) {
                entity.setCustomName(Component.literal(name.trim()));
                entity.setCustomNameVisible(true);
            }
        }, pos, EntitySpawnReason.COMMAND, false, false);

        if (npc == null) {
            source.sendFailure(Component.literal("Could not spawn the NPC here."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal(
                name == null || name.isBlank() ? "Spawned an NPC." : "Spawned NPC " + name.trim() + "."), true);
        return 1;
    }
}
