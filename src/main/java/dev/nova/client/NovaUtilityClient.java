
package dev.nova.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;

public class NovaHackClient implements ClientModInitializer {

    private static final int PURPLE = 0xFF9B65FF;
    private static final int PANEL = 0xDD111118;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int MUTED = 0xFFAAAAB8;

    @Override
    public void onInitializeClient() {
        HudElementRegistry.attachElementBefore(
            VanillaHudElements.CHAT,
            Identifier.fromNamespaceAndPath("nova-hack", "main_hud"),
            NovaHackClient::renderHud
        );

        System.out.println("[Nova Hack] Client initialized.");
    }

    private static void renderHud(
        GuiGraphics graphics,
        DeltaTracker tickCounter
    ) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null || mc.level == null) return;

        int x = 12;
        int y = 12;

        // Main panel
        graphics.fill(x, y, x + 154, y + 48, PANEL);

        // Purple accent
        graphics.fill(x, y, x + 3, y + 48, PURPLE);

        // Branding
        graphics.drawString(
            mc.font,
            "NOVA HACK",
            x + 11,
            y + 8,
            PURPLE,
            false
        );

        // Profile
        graphics.drawString(
            mc.font,
            "DONUT SMP",
            x + 11,
            y + 23,
            WHITE,
            false
        );

        // FPS
        graphics.drawString(
            mc.font,
            "FPS: " + mc.getFps(),
            x + 91,
            y + 23,
            MUTED,
            false
        );
    }
}
