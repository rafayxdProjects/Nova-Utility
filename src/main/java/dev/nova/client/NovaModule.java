package dev.nova.client.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class NovaModules {

    private static final List<NovaModule> MODULES = new ArrayList<>();

    static {
        register("Crystal ESP", "Highlights end crystals", NovaModule.Category.RENDER);
        register("Storage ESP", "Highlights nearby storage", NovaModule.Category.RENDER);
        register("Player ESP", "Highlights nearby players", NovaModule.Category.RENDER);
        register("Fullbright", "Improves visibility in dark areas", NovaModule.Category.RENDER);

        register("Auto Sprint", "Automatically maintains sprint", NovaModule.Category.MOVEMENT);
        register("Toggle Sneak", "Keeps sneak toggled", NovaModule.Category.MOVEMENT);

        register("Totem Counter", "Displays your totem count", NovaModule.Category.COMBAT);
        register("Armor HUD", "Displays equipped armor", NovaModule.Category.COMBAT);

        register("Coordinates", "Displays your coordinates", NovaModule.Category.PLAYER);
        register("FPS Counter", "Displays your current FPS", NovaModule.Category.PLAYER);
    }

    private NovaModules() {}

    private static void register(
        String name,
        String description,
        NovaModule.Category category
    ) {
        MODULES.add(new NovaModule(name, description, category) {});
    }

    public static List<NovaModule> getModules() {
        return Collections.unmodifiableList(MODULES);
    }

    public static List<NovaModule> getModulesByCategory(
        NovaModule.Category category
    ) {
        return MODULES.stream()
            .filter(module -> module.getCategory() == category)
            .toList();
    }
}
