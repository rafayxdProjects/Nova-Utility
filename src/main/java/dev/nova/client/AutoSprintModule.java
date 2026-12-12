
package dev.nova.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

public class AutoSprintModule extends NovaModule {

    public AutoSprintModule() {
        super(
            "Auto Sprint",
            "Automatically sprints while moving forward",
            Category.MOVEMENT
        );
    }

    @Override
    protected void onEnable() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled()) return;

            if (client.player == null || client.level == null) return;

            if (client.player.input.hasForwardImpulse()
                    && !client.player.isUsingItem()
                    && !client.player.isCrouching()) {
                client.player.setSprinting(true);
            }
        });
    }
}
