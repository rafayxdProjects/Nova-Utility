
package dev.nova.client;

import java.util.List;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class NovaClickGuiScreen extends Screen {

    private static final int PANEL = 0xEE191A1D;
    private static final int COLUMN = 0xE91F2024;
    private static final int MODULE = 0xFF17181B;
    private static final int MODULE_HOVER = 0xFF292A2E;
    private static final int MODULE_ENABLED = 0xFF45464B;
    private static final int BORDER = 0xFF38393D;
    private static final int WHITE = 0xFFE8E8E8;
    private static final int MUTED = 0xFF85868B;

    private static final int HEADER_HEIGHT = 48;
    private static final int COLUMN_GAP = 8;
    private static final int MODULE_HEIGHT = 25;
    private static final int MODULE_GAP = 5;

    private int panelX, panelY;
    private int panelWidth, panelHeight;

    private boolean dragging;
    private boolean searching;

    private double dragOffsetX;
    private double dragOffsetY;

    private String search = "";

    private int scrollOffset;
    private int maxScroll;

    public NovaClickGuiScreen() {
        super(Component.literal("NovaH4CKK"));
    }

    @Override
    protected void init() {
        panelWidth = Math.min(width - 20, 820);
        panelHeight = Math.min(height - 20, 390);

        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
    }

    private List<NovaModule> getModules(NovaModule.Category category) {
        return NovaModules.getModulesByCategory(category)
                .stream()
                .filter(module -> module.getName()
                        .toLowerCase()
                        .contains(search.toLowerCase()))
                .toList();
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        graphics.fill(0, 0, width, height, 0x66000000);

        graphics.fill(
                panelX, panelY,
                panelX + panelWidth,
                panelY + panelHeight,
                PANEL
        );

        graphics.fill(
                panelX, panelY,
                panelX + panelWidth,
                panelY + 1,
                BORDER
        );

        // Header
        graphics.drawString(
                font, "NOVA H4CKK",
                panelX + 16, panelY + 10,
                WHITE, false
        );

        graphics.drawString(
                font, "DONUT SMP CLIENT",
                panelX + 16, panelY + 25,
                MUTED, false
        );

        // Search
        int searchX = panelX + panelWidth - 165;

        graphics.fill(
                searchX, panelY + 12,
                searchX + 150, panelY + 34,
                MODULE
        );

        graphics.drawString(
                font,
                search.isEmpty() ? "Search modules..." : search,
                searchX + 8,
                panelY + 19,
                search.isEmpty() ? MUTED : WHITE,
                false
        );

        NovaModule.Category[] categories =
                NovaModule.Category.values();

        int columnWidth =
                (panelWidth - 24 - COLUMN_GAP * (categories.length - 1))
                        / categories.length;

        int columnY = panelY + HEADER_HEIGHT;
        int columnBottom = panelY + panelHeight - 12;

        int visibleHeight = columnBottom - columnY - 38;

        int largestCount = 0;

        for (NovaModule.Category category : categories) {
            largestCount = Math.max(
                    largestCount,
                    getModules(category).size()
            );
        }

        int contentHeight =
                largestCount * (MODULE_HEIGHT + MODULE_GAP);

        maxScroll = Math.max(0, contentHeight - visibleHeight);

        scrollOffset = Math.max(
                0,
                Math.min(scrollOffset, maxScroll)
        );

        for (int i = 0; i < categories.length; i++) {

            NovaModule.Category category = categories[i];

            int columnX =
                    panelX + 12 + i * (columnWidth + COLUMN_GAP);

            graphics.fill(
                    columnX, columnY,
                    columnX + columnWidth, columnBottom,
                    COLUMN
            );

            graphics.fill(
                    columnX, columnY,
                    columnX + columnWidth, columnY + 1,
                    BORDER
            );

            // Category title
            String categoryName = formatCategory(category);

            if (category == NovaModule.Category.WIDGETS) {
                drawCatIcon(
                        graphics,
                        columnX + 7,
                        columnY + 10
                );

                graphics.drawString(
                        font,
                        categoryName,
                        columnX + 24,
                        columnY + 12,
                        WHITE,
                        false
                );
            } else {
                int titleWidth = font.width(categoryName);

                graphics.drawString(
                        font,
                        categoryName,
                        columnX + (columnWidth - titleWidth) / 2,
                        columnY + 12,
                        WHITE,
                        false
                );
            }

            graphics.fill(
                    columnX + 7,
                    columnY + 30,
                    columnX + columnWidth - 7,
                    columnY + 31,
                    BORDER
            );

            List<NovaModule> modules = getModules(category);

            graphics.enableScissor(
                    columnX,
                    columnY + 36,
                    columnX + columnWidth,
                    columnBottom - 4
            );

            int moduleY = columnY + 38 - scrollOffset;

            for (NovaModule module : modules) {

                boolean enabled = module.isEnabled();

                boolean hovered =
                        mouseX >= columnX + 6
                        && mouseX <= columnX + columnWidth - 6
                        && mouseY >= moduleY
                        && mouseY <= moduleY + MODULE_HEIGHT;

                int buttonColor = enabled
                        ? MODULE_ENABLED
                        : hovered ? MODULE_HOVER : MODULE;

                graphics.fill(
                        columnX + 6,
                        moduleY,
                        columnX + columnWidth - 6,
                        moduleY + MODULE_HEIGHT,
                        buttonColor
                );

                graphics.drawString(
                        font,
                        module.getName(),
                        columnX + 12,
                        moduleY + 9,
                        enabled ? WHITE : MUTED,
                        false
                );

                moduleY += MODULE_HEIGHT + MODULE_GAP;
            }

            graphics.disableScissor();

            if (modules.isEmpty()) {
                graphics.drawString(
                        font,
                        "No modules",
                        columnX + 12,
                        columnY + 43,
                        MUTED,
                        false
                );
            }
        }

        graphics.drawString(
                font,
                "NOVA H4CKK",
                panelX + 14,
                panelY + panelHeight - 9,
                MUTED,
                false
        );

        super.render(graphics, mouseX, mouseY, delta);
    }

    private void drawCatIcon(
            GuiGraphics graphics,
            int x,
            int y
    ) {
        // Ears
        graphics.fill(x + 1, y + 2, x + 5, y + 6, WHITE);
        graphics.fill(x + 8, y + 2, x + 12, y + 6, WHITE);

        // Head
        graphics.fill(x, y + 5, x + 13, y + 13, WHITE);

        // Eyes
        graphics.fill(x + 3, y + 8, x + 5, y + 10, MUTED);
        graphics.fill(x + 8, y + 8, x + 10, y + 10, MUTED);

        // Mouth
        graphics.fill(x + 6, y + 11, x + 7, y + 12, MUTED);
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

        if (event.button() != 0) {
            return super.mouseClicked(event, doubleClick);
        }

        int searchX = panelX + panelWidth - 165;

        if (mouseX >= searchX
                && mouseX <= searchX + 150
                && mouseY >= panelY + 12
                && mouseY <= panelY + 34) {

            searching = true;
            return true;
        }

        if (mouseX >= panelX
                && mouseX <= panelX + panelWidth
                && mouseY >= panelY
                && mouseY <= panelY + HEADER_HEIGHT) {

            dragging = true;
            searching = false;

            dragOffsetX = mouseX - panelX;
            dragOffsetY = mouseY - panelY;

            return true;
        }

        NovaModule.Category[] categories =
                NovaModule.Category.values();

        int columnWidth =
                (panelWidth - 24 - COLUMN_GAP * (categories.length - 1))
                        / categories.length;

        int columnY = panelY + HEADER_HEIGHT;
        int columnBottom = panelY + panelHeight - 12;

        if (mouseY >= columnY + 36
                && mouseY <= columnBottom - 4) {

            for (int i = 0; i < categories.length; i++) {

                NovaModule.Category category = categories[i];

                int columnX =
                        panelX + 12 + i * (columnWidth + COLUMN_GAP);

                if (mouseX < columnX + 6
                        || mouseX > columnX + columnWidth - 6) {
                    continue;
                }

                List<NovaModule> modules = getModules(category);

                int moduleY = columnY + 38 - scrollOffset;

                for (NovaModule module : modules) {

                    if (mouseY >= moduleY
                            && mouseY <= moduleY + MODULE_HEIGHT) {

                        module.toggle();
                        return true;
                    }

                    moduleY += MODULE_HEIGHT + MODULE_GAP;
                }
            }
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

            panelX = Math.max(
                    0,
                    Math.min(panelX, width - panelWidth)
            );

            panelY = Math.max(
                    0,
                    Math.min(panelY, height - panelHeight)
            );

            return true;
        }

        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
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
        if (mouseX >= panelX
                && mouseX <= panelX + panelWidth
                && mouseY >= panelY + HEADER_HEIGHT
                && mouseY <= panelY + panelHeight - 12) {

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
            search += Character.toString(event.codepoint());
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
