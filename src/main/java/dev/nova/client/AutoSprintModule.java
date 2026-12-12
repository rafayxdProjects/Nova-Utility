
package dev.nova.client;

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
        Minecraft mc = Minecraft.getInstance();

        if (mc.player != null) {
            mc.player.setSprinting(true);
        }
    }

    @Override
    protected void onDisable() {
        Minecraft mc = Minecraft.getInstance();

        if (mc.player != null) {
            mc.player.setSprinting(false);
        }
    }
}
