
package dev.nova.client;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class NovaModules {

    private static final List<NovaModule> MODULES = new ArrayList<>();

    static {

        // RENDER
        add("Crystal ESP", "Highlights nearby crystals", NovaModule.Category.RENDER);
        MODULES.add(new StorageESPModule());
        add("Player ESP", "Highlights nearby players", NovaModule.Category.RENDER);
        MODULES.add(new FullbrightModule());

        // MOVEMENT
        MODULES.add(new AutoSprintModule());
        MODULES.add(new AutoSneakModule());
        MODULES.add(new AutoWalkModule());
        MODULES.add(new SafeWalkModule());
        MODULES.add(new AutoToolModule());
        add("Toggle Sneak", "Toggles sneak", NovaModule.Category.MOVEMENT);

        // COMBAT
        MODULES.add(new HitSoundsModule());
        MODULES.add(new AttackCounterModule());

        // PLAYER
        add("Player Info", "Displays player information", NovaModule.Category.PLAYER);

        // MISC
        // Add miscellaneous modules here.

        // WIDGETS
        add("Totem Counter", "Displays totem count", NovaModule.Category.WIDGETS);
        add("Armor HUD", "Displays armor status", NovaModule.Category.WIDGETS);
        add("Coordinates", "Displays coordinates", NovaModule.Category.WIDGETS);
        add("FPS Counter", "Displays FPS", NovaModule.Category.WIDGETS);
    }

    private NovaModules() {}

    private static void add(
            String name,
            String description,
            NovaModule.Category category
    ) {
        MODULES.add(new NovaModule(name, description, category) {});
    }

    public static List<NovaModule> getModules() {
        return List.copyOf(MODULES);
    }

    public static List<NovaModule> getModulesByCategory(
            NovaModule.Category category
    ) {
        return MODULES.stream()
                .filter(module -> module.getCategory() == category)
                .toList();
    }

    public static Map<String, Boolean> snapshot() {
        Map<String, Boolean> result = new LinkedHashMap<>();

        for (NovaModule module : MODULES) {
            result.put(module.getName(), module.isEnabled());
        }

        return result;
    }

    public static boolean isEnabled(String name) {
        return find(name).isEnabled();
    }

    public static void setEnabled(String name, boolean enabled) {
        find(name).setEnabled(enabled);
    }

    private static NovaModule find(String name) {
        return MODULES.stream()
                .filter(module -> module.getName().equals(name))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Unknown module: " + name)
                );
    }
}
