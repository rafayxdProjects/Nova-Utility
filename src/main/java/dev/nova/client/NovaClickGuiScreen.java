
package dev.nova.client;

import java.util.List;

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

    private NovaModule.Category selectedCategory =
            NovaModule.Category.COMBAT;

    private int panelX;
    private int panelY;

    private final int panelWidth = 520;
    private final int panelHeight = 320;

    private boolean dragging;
    private double dragOffsetX;
    private double dragOffsetY;

    private int scrollOffset;
    private int maxScroll;

    private String search = "";
    private boolean searching;

    public NovaClickGuiScreen() {
        super(Component.literal("Nova Hack"));
    }

    @Override
    protected void init() {
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        renderBackground(graphics, mouseX, mouseY, delta);

        drawGlassPanel(
                graphics,
                panelX,
                panelY,
                panelWidth,
                panelHeight
        );

        // Header
        graphics.drawString(
                font,
                "NOVA HACK",
                panelX + 18,
                panelY + 15,
                PURPLE,
                false
        );

        graphics.drawString(
                font,
                "DONUT SMP CLIENT",
                panelX + 18,
                panelY + 29,
                MUTED,
                false
        );

        // Search bar
        graphics.fill(
                panelX + 350,
                panelY + 12,
                panelX + 500,
                panelY + 34,
                CARD
        );

        graphics.drawString(
                font,
                search.isEmpty() ? "Search modules..." : search,
                panelX + 358,
                panelY + 19,
                search.isEmpty() ? MUTED : WHITE,
                false
        );

        // Sidebar
        int sidebarX = panelX + 12;
        int sidebarY = panelY + 55;

        graphics.fill(
                sidebarX,
                sidebarY,
                sidebarX + 125,
                panelY + panelHeight - 12,
                0xAA101018
        );

        int categoryY = sidebarY + 12;

        for (NovaModule.Category category : NovaModule.Category.values()) {
            boolean selected = category == selectedCategory;

            if (selected) {
                graphics.fill(
                        sidebarX + 7,
                        categoryY - 5,
                        sidebarX + 118,
                        categoryY + 16,
                        0xFF34264B
                );

                graphics.fill(
                        sidebarX + 7,
                        categoryY - 5,
                        sidebarX + 10,
                        categoryY + 16,
                        PURPLE
                );
            }

            graphics.drawString(
                    font,
                    formatCategory(category),
                    sidebarX + 17,
                    categoryY,
                    selected ? PURPLE : MUTED,
                    false
            );

            categoryY += 32;
        }

        // Module list
        int listX = panelX + 150;
        int listY = panelY + 58;
        int listWidth = 350;
        int listBottom = panelY + panelHeight - 14;

        graphics.fill(
                listX,
                listY,
                listX + listWidth,
                listBottom,
                0x66101018
        );

        List<NovaModule> modules =
                NovaModules.getModulesByCategory(selectedCategory)
                        .stream()
                        .filter(module ->
                                module.getName()
                                        .toLowerCase()
                                        .contains(search.toLowerCase())
                        )
                        .toList();

        int cardHeight = 48;
        int spacing = 7;
        int visibleHeight = listBottom - listY - 10;

        int contentHeight = modules.size() * (cardHeight + spacing);
        maxScroll = Math.max(0, contentHeight - visibleHeight);

        scrollOffset = Math.max(
                0,
                Math.min(scrollOffset, maxScroll)
        );

        graphics.enableScissor(
                listX,
                listY,
                listX + listWidth,
                listBottom
        );

        int moduleY = listY + 8 - scrollOffset;

        for (NovaModule module : modules) {
            int cardY = moduleY;

            graphics.fill(
                    listX + 8,
                    cardY,
                    listX + listWidth - 8,
                    cardY + cardHeight,
                    CARD
            );

            graphics.drawString(
                    font,
                    module.getName(),
                    listX + 18,
                    cardY + 9,
                    WHITE,
                    false
            );

            graphics.drawString(
                    font,
                    module.getDescription(),
                    listX + 18,
                    cardY + 25,
                    MUTED,
                    false
            );

            int toggleColor = module.isEnabled()
                    ? PURPLE
                    : 0xFF555560;

            graphics.fill(
                    listX + listWidth - 48,
                    cardY + 16,
                    listX + listWidth - 18,
                    cardY + 31,
                    toggleColor
            );

            graphics.fill(
                    module.isEnabled()
                            ? listX + listWidth - 32
                            : listX + listWidth - 46,
                    cardY + 18,
                    module.isEnabled()
                            ? listX + listWidth - 20
                            : listX + listWidth - 34,
                    cardY + 29,
                    WHITE
            );

            moduleY += cardHeight + spacing;
        }

        graphics.disableScissor();

        if (modules.isEmpty()) {
            graphics.drawString(
                    font,
                    "No modules found",
                    listX + 18,
                    listY + 18,
                    MUTED,
                    false
            );
        }

        super.render(graphics, mouseX, mouseY, delta);
    }

    private void drawGlassPanel(
            GuiGraphics graphics,
            int x,
            int y,
            int width,
            int height
    ) {
        graphics.fill(
                x,
                y,
                x + width,
                y + height,
                PANEL
        );

        graphics.fill(
                x,
                y,
                x + width,
                y + 2,
                0xFF393344
        );

        graphics.fill(
                x,
                y,
                x + 2,
                y + height,
                0xFF393344
        );

        graphics.fill(
                x + width - 2,
                y,
                x + width,
                y + height,
                0xFF393344
        );

        graphics.fill(
                x,
                y + height - 2,
                x + width,
                y + height,
                0xFF393344
        );
    }

    private String formatCategory(NovaModule.Category category) {
        String name = category.name().toLowerCase();
        return Character.toUpperCase(name.charAt(0))
                + name.substring(1);
    }

    @Override
    public boolean mouseClicked(
            MouseButtonEvent event,
            boolean doubleClick
    ) {
        double mouseX = event.x();
        double mouseY = event.y();

        int button = event.button();

        if (button != 0) {
            return super.mouseClicked(event, doubleClick);
        }

        // Drag header
        if (mouseX >= panelX
                && mouseX <= panelX + panelWidth
                && mouseY >= panelY
                && mouseY <= panelY + 48) {

            dragging = true;
            dragOffsetX = mouseX - panelX;
            dragOffsetY = mouseY - panelY;
            return true;
        }

        // Categories
        int sidebarX = panelX + 12;
        int categoryY = panelY + 67;

        for (NovaModule.Category category : NovaModule.Category.values()) {
            if (mouseX >= sidebarX
                    && mouseX <= sidebarX + 125
                    && mouseY >= categoryY - 5
                    && mouseY <= categoryY + 16) {

                selectedCategory = category;
                scrollOffset = 0;
                return true;
            }

            categoryY += 32;
        }

        // Module toggles
        int listX = panelX + 150;
        int listY = panelY + 66;
        int listBottom = panelY + panelHeight - 14;

        if (mouseX >= listX
                && mouseX <= listX + 350
                && mouseY >= listY
                && mouseY <= listBottom) {

            List<NovaModule> modules =
                    NovaModules.getModulesByCategory(selectedCategory)
                            .stream()
                            .filter(module ->
                                    module.getName()
                                            .toLowerCase()
                                            .contains(search.toLowerCase())
                            )
                            .toList();

            int moduleY = listY + 8 - scrollOffset;

            for (NovaModule module : modules) {
                if (mouseY >= moduleY
                        && mouseY <= moduleY + 48) {
                    module.toggle();
                    return true;
                }

                moduleY += 55;
            }
        }

        // Search
        if (mouseX >= panelX + 350
                && mouseX <= panelX + 500
                && mouseY >= panelY + 12
                && mouseY <= panelY + 34) {

            searching = true;
            return true;
        }

        searching = false;

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(
            MouseButtonEvent event,
            double dragX,
            double dragY
    ) {
        if (dragging) {
            panelX = (int) (event.x() - dragOffsetX);
            panelY = (int) (event.y() - dragOffsetY);

            panelX = Math.max(0, Math.min(panelX, width - panelWidth));
            panelY = Math.max(0, Math.min(panelY, height - panelHeight));

            return true;
        }

        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(
            MouseButtonEvent event
    ) {
        dragging = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(
            double mouseX,
            double mouseY,
            double horizontalAmount,
            double verticalAmount
    ) {
        if (mouseX >= panelX + 150
                && mouseX <= panelX + 500
                && mouseY >= panelY + 58
                && mouseY <= panelY + panelHeight - 14) {

            scrollOffset -= (int) (verticalAmount * 25);
            scrollOffset = Math.max(
                    0,
                    Math.min(scrollOffset, maxScroll)
            );

            return true;
        }

        return super.mouseScrolled(
                mouseX,
                mouseY,
                horizontalAmount,
                verticalAmount
        );
    }

    @Override
    public boolean charTyped(
            net.minecraft.client.input.CharacterEvent event
    ) {
        if (searching) {
            search += event.codepoint();
            scrollOffset = 0;
            return true;
        }

        return super.charTyped(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();

        if (key == GLFW.GLFW_KEY_ESCAPE
                || key == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            onClose();
            return true;
        }

        if (searching && key == GLFW.GLFW_KEY_BACKSPACE) {
            if (!search.isEmpty()) {
                search = search.substring(0, search.length() - 1);
                scrollOffset = 0;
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
