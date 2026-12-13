
package dev.nova.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

public class AutoWalkModule extends NovaModule {

    public AutoWalkModule() {
        super(
                "Auto Walk",
                "Automatically walks forward",
                Category.MOVEMENT
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled()) return;
            if (client.player == null || client.screen != null) return;

            client.options.keyUp.setDown(true);
        });
    }

    @Override
    public void onDisable() {
        Minecraft client = Minecraft.getInstance();
        client.options.keyUp.setDown(false);
    }
}
