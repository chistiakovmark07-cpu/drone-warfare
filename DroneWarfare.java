package com.silvxer.dronewarfare;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public class DroneWarfare implements ModInitializer {
    public static final String MOD_ID = "drone_warfare";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModEntities.initialize();
        ModItems.initialize();

        // Команда из старой версии 0.2.0: проверка эффекта взрыва (только частицы).
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) ->
                dispatcher.register(Commands.literal("shahedboom").executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    ServerLevel level = context.getSource().getLevel();
                    ShahedExplosion.play(level, player.getX(), player.getY(), player.getZ());
                    context.getSource().sendSuccess(() -> Component.literal("Drone Warfare: boom"), false);
                    return 1;
                })));
    }
}
