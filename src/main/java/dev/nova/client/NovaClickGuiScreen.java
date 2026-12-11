
package dev.nova.client;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class NovaClickGuiScreen extends Screen {

    private static final int PURPLE = 0xFF9B65FF;
    private static final int PANEL = 0xF014141D;
    private static final int CARD = 0xFF20202C;
    private static final int MUTED = 0xFF9999AA;
    private static final int WHITE = 0xFFFFFFFF;

    private NovaModule.Category selectedCategory = NovaModule.Category.COMBAT;

    private int panelX;
    private int panelY;
    private final int panelWidth = 520;
    private final int panelHeight = 320;

    public NovaClickGuiScreen() {
        super(Component.literal("Nova Hack"));
    }

    @Override
    protected void init() {
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0x99000000);

        int left = panelX;
        int top = panelY;

        g.fill(left, top, left + panelWidth, top + panelHeight, PANEL);
        g.fill(left, top, left + panelWidth, top + 3, PURPLE);

        g.drawString(font, "NOVA HACK", left + 20, top + 17, PURPLE);
        g.drawString(font, "DONUT SMP CLIENT", left + 112, top + 18, MUTED);
        g.drawString(font, "v1.0", left + panelWidth - 43, top + 18, MUTED);

        // Sidebar
        g.fill(left + 1, top + 42, left + 135, top + panelHeight - 1, 0xFF191922);
        g.drawString(font, "CATEGORIES", left + 15, top + 57, MUTED);

        NovaModule.Category[] categories = NovaModule.Category.values();

        for (int i = 0; i < categories.length; i++) {
            NovaModule.Category category = categories[i];
            int y = top + 78 + i * 34;
            boolean selected = category == selectedCategory;

            if (selected) {
                g.fill(left + 9, y - 5, left + 126, y + 21, 0xFF30263F);
                g.fill(left + 9, y - 5, left + 12, y + 21, PURPLE);
            }

            g.drawString(font, category.name(), left + 20, y + 3,
                selected ? PURPLE : WHITE);
        }

        // Module area
        g.drawString(font, selectedCategory.name() + " MODULES",
            left + 155, top + 57, WHITE);

        g.drawString(font, "Click a module to toggle it",
            left + 155, top + 73, MUTED);

        List<NovaModule> modules =
            NovaModules.getModulesByCategory(selectedCategory);

        for (int i = 0; i < modules.size(); i++) {
            NovaModule module = modules.get(i);

            int x = left + 150 + (i % 2) * 175;
            int y = top + 100 + (i / 2) * 65;

            g.fill(x, y, x + 165, y + 54, CARD);

            g.drawString(font, module.getName(),
                x + 10, y + 10, WHITE);

            g.drawString(font, module.getDescription(),
                x + 10, y + 25, MUTED);

            g.fill(x + 10, y + 42, x + 45, y + 46,
                module.isEnabled() ? PURPLE : 0xFF555566);

            g.drawString(font, module.isEnabled() ? "ON" : "OFF",
                x + 125, y + 10,
                module.isEnabled() ? PURPLE : MUTED);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return super.mouseClicked(event, doubleClick);
        }

        double mouseX = event.x();
        double mouseY = event.y();

        // Category selection
        for (int i = 0; i < NovaModule.Category.values().length; i++) {
            int y = panelY + 78 + i * 34;

            if (mouseX >= panelX + 9 && mouseX <= panelX + 126
                && mouseY >= y - 5 && mouseY <= y + 21) {
                selectedCategory = NovaModule.Category.values()[i];
                return true;
            }
        }

        // Module toggles
        List<NovaModule> modules =
            NovaModules.getModulesByCategory(selectedCategory);

        for (int i = 0; i < modules.size(); i++) {
            int x = panelX + 150 + (i % 2) * 175;
            int y = panelY + 100 + (i / 2) * 65;

            if (mouseX >= x && mouseX <= x + 165
                && mouseY >= y && mouseY <= y + 54) {
                modules.get(i).toggle();
                return true;
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_ESCAPE
            || event.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            Minecraft.getInstance().setScreen(null);
            return true;
        }

        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
