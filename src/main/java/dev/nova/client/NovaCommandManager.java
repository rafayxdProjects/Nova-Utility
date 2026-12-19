
package dev.nova.client;

import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class NovaCommandManager {

    private static final String PREFIX = ".";

    private NovaCommandManager() {}

    public static void register() {
        ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
            if (!message.startsWith(PREFIX)) return true;

            String[] args = message.substring(1).trim().split("\\s+", 2);

            if (args[0].isEmpty()) return false;

            switch (args[0].toLowerCase()) {
                case "help" -> {
                    info("Available commands:");
                    info(".help");
                    info(".toggle <module>");
                }

                case "toggle" -> {
                    if (args.length < 2) {
                        info("Usage: .toggle <module>");
                        break;
                    }

                    String name = args[1].trim();

                    NovaModule module = NovaModules.getModules()
                        .stream()
                        .filter(m -> m.getName().equalsIgnoreCase(name))
                        .findFirst()
                        .orElse(null);

                    if (module == null) {
                        info("Module not found: " + name);
                    } else {
                        module.toggle();
                        info(module.getName() + ": " +
                            (module.isEnabled() ? "ON" : "OFF"));
                    }
                }

                default -> info("Unknown command. Use .help");
            }

            return false;
        });
    }

    private static void info(String message) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.player != null) {
            mc.player.displayClientMessage(
                Component.literal("§8[§bNHACK§8] §7" + message),
                false
            );
        }
    }
}
