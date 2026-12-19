
package dev.nova.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;

import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public final class NovaCommandManager {

    private static final String PREFIX = ".";
    private static final CommandDispatcher<CommandSourceStack> DISPATCHER =
        new CommandDispatcher<>();

    private static boolean registered = false;

    private NovaCommandManager() {}

    public static void register() {
        if (registered) return;
        registered = true;

        DISPATCHER.register(
            Commands.literal("help")
                .executes(context -> {
                    info("Available commands:");
                    info(".help");
                    info(".toggle <module>");
                    return 1;
                })
        );

        DISPATCHER.register(
            Commands.literal("toggle")
                .then(Commands.argument("module", StringArgumentType.greedyString())
                    .executes(context -> {
                        String module = StringArgumentType.getString(context, "module");

                        info("Toggle command received: " + module);
                        return 1;
                    })
                )
        );

        ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
            if (!message.startsWith(PREFIX)) return true;

            String command = message.substring(PREFIX.length()).trim();

            if (command.isEmpty()) return false;

            try {
                DISPATCHER.execute(command, Minecraft.getInstance().createCommandSourceStack());
            } catch (Exception e) {
                info("Unknown command or invalid arguments.");
            }

            return false;
        });
    }

    private static void info(String message) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.player != null) {
            mc.player.displayClientMessage(
                net.minecraft.network.chat.Component.literal(
                    "§8[§bNHACK§8] §7" + message
                ),
                false
            );
        }
    }
}
