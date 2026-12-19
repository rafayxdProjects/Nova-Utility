package dev.nova.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;

public abstract class NovaWidget extends NovaModule {

    public NovaWidget(String name, String description) {
        super(name, description, Category.WIDGETS);
    }

    public abstract void render(
        GuiGraphics graphics,
        DeltaTracker tickCounter,
        Minecraft mc
    );
}
