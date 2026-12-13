
package dev.nova.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

public class SafeWalkModule extends NovaModule {

    public SafeWalkModule() {
        super(
                "Safe Walk",
                "Prevents walking off block edges",
                Category.MOVEMENT
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled()) return;
            if (client.player == null) return;
            if (client.screen != null) return;

            client.player.setShiftKeyDown(true);
        });
    }
}
