
package dev.nova.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import org.lwjgl.glfw.GLFW;

public class NovaUtilityClient implements ClientModInitializer {

    private static final int PURPLE = 0xFF9B65FF;
    private static final int PANEL = 0xDD111118;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int MUTED = 0xFFAAAAB8;

    private static KeyMapping openGuiKey;

    @Override
    public void onInitializeClient() {

        KeyMapping.Category category = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("nova-hack", "general")
        );

        openGuiKey = KeyBindingHelper.registerKeyBinding(
            new KeyMapping(
                "key.nova-hack.open_gui",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                category
            )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.consumeClick()) {
                if (client.player == null) return;

                if (client.screen instanceof NovaClickGuiScreen) {
                    client.setScreen(null);
                } else if (client.screen == null) {
                    client.setScreen(new NovaClickGuiScreen());
                }
            }
        });

        HudElementRegistry.attachElementBefore(
            VanillaHudElements.CHAT,
            Identifier.fromNamespaceAndPath("nova-hack", "main_hud"),
            NovaUtilityClient::renderHud
        );

        NovaCommandManager.register();

        System.out.println("[Nova Hack] Initialized.");
    }

    private static void renderHud(
        GuiGraphics graphics,
        DeltaTracker tickCounter
    ) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null || mc.level == null) return;

        int x = 12;
        int y = 12;

        graphics.fill(x, y, x + 154, y + 48, PANEL);
        graphics.fill(x, y, x + 3, y + 48, PURPLE);

        graphics.drawString(
            mc.font, "NOVA HACK",
            x + 11, y + 8, PURPLE, false
        );

        graphics.drawString(
            mc.font, "DONUT SMP",
            x + 11, y + 23, WHITE, false
        );

        graphics.drawString(
            mc.font, "FPS: " + mc.getFps(),
            x + 91, y + 23, MUTED, false
        );
    }
}
