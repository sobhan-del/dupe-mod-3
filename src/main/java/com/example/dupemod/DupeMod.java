package com.example.dupemod;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class DupeMod implements ModInitializer {

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("dupe")
                .executes(ctx -> dupe(ctx.getSource().getPlayerOrThrow(), 1))
                .then(CommandManager.argument("times", IntegerArgumentType.integer(1, 64))
                    .executes(ctx -> dupe(
                        ctx.getSource().getPlayerOrThrow(),
                        IntegerArgumentType.getInteger(ctx, "times")))));
        });
    }

    private static int dupe(ServerPlayerEntity player, int times) {
        ItemStack held = player.getMainHandStack();

        if (held.isEmpty()) {
            player.sendMessage(Text.literal("Hold an item first!"), true);
            return 0;
        }

        for (int i = 0; i < times; i++) {
            player.getInventory().offerOrDrop(held.copy());
        }

        player.sendMessage(Text.literal("Duplicated x" + times), true);
        return 1;
    }
}
