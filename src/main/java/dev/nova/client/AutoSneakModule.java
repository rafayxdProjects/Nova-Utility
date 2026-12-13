
package dev.nova.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class AutoSneakModule extends NovaModule {

    public AutoSneakModule() {
        super(
                "Auto Sneak",
                "Automatically keeps you sneaking",
                Category.MOVEMENT
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled()) return;
            if (client.player == null) return;

            client.player.setShiftKeyDown(true);
        });
    }

    @Override
    public void onDisable() {
        if (net.minecraft.client.Minecraft.getInstance().player != null) {
            net.minecraft.client.Minecraft.getInstance()
                    .player.setShiftKeyDown(false);
        }
    }
}
