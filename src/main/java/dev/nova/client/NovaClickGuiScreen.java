
package dev.nova.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class NovaClickGuiScreen extends Screen {

    private static final int PURPLE = 0xFFB58AFF;
    private static final int GLASS = 0xB812121C;
    private static final int SIDEBAR = 0xA8101019;
    private static final int CARD = 0xA51B1B28;
    private static final int CARD_HOVER = 0xC02B2639;
    private static final int BORDER = 0x45FFFFFF;
    private static final int MUTED = 0xFF9999AA;
    private static final int WHITE = 0xFFFFFFFF;

    private NovaModule.Category selectedCategory =
        NovaModule.Category.COMBAT;

    private int panelX;
    private int panelY;

    private final int panelWidth = 520;
    private final int panelHeight = 320;

    private String searchQuery = "";
    private boolean searching = false;

    public NovaClickGuiScreen() {
        super(Component.literal("Nova Hack"));
    }

    @Override
    protected void init() {
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
    }

    private void drawGlassPanel(
        GuiGraphics g, int x, int y, int w, int h, int color
    ) {
        g.fill(x, y, x + w, y + h, color);

        // Subtle glass border
        g.fill(x, y, x + w, y + 1, BORDER);
        g.fill(x, y, x + 1, y + h, BORDER);
        g.fill(x + w - 1, y, x + w, y + h, BORDER);
        g.fill(x, y + h - 1, x + w, y + h, BORDER);
    }

    private List<NovaModule> getFilteredModules() {
        List<NovaModule> filtered = new ArrayList<>();

        for (NovaModule module :
            NovaModules.getModulesByCategory(selectedCategory)) {

            if (module.getName().toLowerCase()
                .contains(searchQuery.toLowerCase())) {
                filtered.add(module);
            }
        }

        return filtered;
    }

    @Override
    public void render(
        GuiGraphics g,
        int mouseX,
        int mouseY,
        float partialTick
    ) {
        // Darken gameplay behind GUI
        g.fill(0, 0, width, height, 0x55000000);

        int left = panelX;
        int top = panelY;

        // Main glass window
        drawGlassPanel(
            g, left, top,
            panelWidth, panelHeight, GLASS
        );

        // Purple top accent
        g.fill(
            left + 1, top + 1,
            left + panelWidth - 1, top + 3,
            PURPLE
        );

        // Header
        g.drawString(
            font, "NOVA HACK",
            left + 20, top + 17, PURPLE
        );

        g.drawString(
            font, "DONUT SMP CLIENT",
            left + 112, top + 18, MUTED
        );

        g.drawString(
            font, "v1.0",
            left + panelWidth - 43, top + 18, MUTED
        );

        // Sidebar glass
        drawGlassPanel(
            g, left + 1, top + 42,
            134, panelHeight - 43, SIDEBAR
        );

        g.drawString(
            font, "CATEGORIES",
            left + 15, top + 57, MUTED
        );

        NovaModule.Category[] categories =
            NovaModule.Category.values();

        for (int i = 0; i < categories.length; i++) {

            NovaModule.Category category = categories[i];

            int y = top + 78 + i * 34;

            boolean selected =
                category == selectedCategory;

            boolean hovered =
                mouseX >= left + 9 &&
                mouseX <= left + 126 &&
                mouseY >= y - 5 &&
                mouseY <= y + 21;

            if (selected || hovered) {
                g.fill(
                    left + 9, y - 5,
                    left + 126, y + 21,
                    selected ? 0x8A8B55B5 : 0x554B4B65
                );
            }

            if (selected) {
                g.fill(
                    left + 9, y - 5,
                    left + 12, y + 21,
                    PURPLE
                );
            }

            g.drawString(
                font, category.name(),
                left + 20, y + 3,
                selected ? PURPLE : WHITE
            );
        }

        // Search glass
        int searchX = left + 150;
        int searchY = top + 38;

        drawGlassPanel(
            g, searchX, searchY,
            350, 24, 0xB509090F
        );

        g.drawString(
            font,
            searchQuery.isEmpty()
                ? "Search modules..."
                : searchQuery,
            searchX + 10, searchY + 8,
            searchQuery.isEmpty() ? MUTED : WHITE
        );

        if (searching) {
            g.fill(
                searchX + 338, searchY + 7,
                searchX + 340, searchY + 17,
                PURPLE
            );
        }

        // Module heading
        g.drawString(
            font, selectedCategory.name() + " MODULES",
            left + 155, top + 75, WHITE
        );

        g.drawString(
            font, "Manage your modules",
            left + 155, top + 88, MUTED
        );

        // Module cards
        List<NovaModule> modules = getFilteredModules();

        for (int i = 0; i < modules.size(); i++) {

            NovaModule module = modules.get(i);

            int x = left + 150 + (i % 2) * 175;
            int y = top + 110 + (i / 2) * 65;

            boolean hovered =
                mouseX >= x && mouseX <= x + 165 &&
                mouseY >= y && mouseY <= y + 54;

            drawGlassPanel(
                g, x, y, 165, 54,
                hovered ? CARD_HOVER : CARD
            );

            g.drawString(
                font, module.getName(),
                x + 10, y + 10, WHITE
            );

            g.drawString(
                font, module.getDescription(),
                x + 10, y + 25, MUTED
            );

            // Toggle indicator
            boolean enabled = module.isEnabled();

            g.fill(
                x + 10, y + 42,
                x + 45, y + 46,
                enabled ? PURPLE : 0xFF555566
            );

            g.drawString(
                font, enabled ? "ON" : "OFF",
                x + 125, y + 10,
                enabled ? PURPLE : MUTED
            );
        }

        if (modules.isEmpty()) {
            g.drawString(
                font, "No modules found",
                left + 155, top + 125, MUTED
            );
        }

        // Footer
        g.drawString(
            font, "RIGHT SHIFT / ESC  |  CLOSE",
            left + 155, top + 302, MUTED
        );

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(
        MouseButtonEvent event,
        boolean doubleClick
    ) {
        if (event.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return super.mouseClicked(event, doubleClick);
        }

        double mouseX = event.x();
        double mouseY = event.y();

        int searchX = panelX + 150;
        int searchY = panelY + 38;

        searching =
            mouseX >= searchX &&
            mouseX <= searchX + 350 &&
            mouseY >= searchY &&
            mouseY <= searchY + 24;

        // Category selection
        for (int i = 0;
             i < NovaModule.Category.values().length; i++) {

            int y = panelY + 78 + i * 34;

            if (mouseX >= panelX + 9 &&
                mouseX <= panelX + 126 &&
                mouseY >= y - 5 &&
                mouseY <= y + 21) {

                selectedCategory =
                    NovaModule.Category.values()[i];

                return true;
            }
        }

        // Module toggles
        List<NovaModule> modules = getFilteredModules();

        for (int i = 0; i < modules.size(); i++) {

            int x = panelX + 150 + (i % 2) * 175;
            int y = panelY + 110 + (i / 2) * 65;

            if (mouseX >= x && mouseX <= x + 165 &&
                mouseY >= y && mouseY <= y + 54) {

                modules.get(i).toggle();
                return true;
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean charTyped(
        net.minecraft.client.input.CharacterEvent event
    ) {
        if (searching) {
            searchQuery += event.codepoint() >= 32
                ? new String(Character.toChars(event.codepoint()))
                : "";

            return true;
        }

        return super.charTyped(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {

        if (event.key() == GLFW.GLFW_KEY_ESCAPE ||
            event.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) {

            if (searching) {
                searching = false;
                return true;
            }

            Minecraft.getInstance().setScreen(null);
            return true;
        }

        if (searching &&
            event.key() == GLFW.GLFW_KEY_BACKSPACE) {

            if (!searchQuery.isEmpty()) {
                searchQuery = searchQuery.substring(
                    0, searchQuery.length() - 1
                );
            }

            return true;
        }

        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
