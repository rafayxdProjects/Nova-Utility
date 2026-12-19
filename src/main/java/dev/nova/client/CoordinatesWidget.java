package dev.nova.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;

public class CoordinatesWidget extends NovaWidget {

    private static final int PANEL = 0xEE191A1D;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int MUTED = 0xFFAAAAAA;
    private static final int ACCENT = 0xFF9B65FF;

    public CoordinatesWidget() {
        super("Coordinates", "Displays your current coordinates");
    }

    @Override
    public void render(
        GuiGraphics graphics,
        DeltaTracker tickCounter,
        Minecraft mc
    ) {
        if (mc.player == null) return;

        BlockPos pos = mc.player.blockPosition();

        int x = 12;
        int y = 66;

        graphics.fill(x, y, x + 154, y + 42, PANEL);
        graphics.fill(x, y, x + 3, y + 42, ACCENT);

        graphics.drawString(
            mc.font,
            "COORDINATES",
            x + 10,
            y + 6,
            ACCENT,
            false
        );

        String coordinates = String.format(
            "X: %d  Y: %d  Z: %d",
            pos.getX(),
            pos.getY(),
            pos.getZ()
        );

        graphics.drawString(
            mc.font,
            coordinates,
            x + 10,
            y + 23,
            TEXT,
            false
        );
    }
}
