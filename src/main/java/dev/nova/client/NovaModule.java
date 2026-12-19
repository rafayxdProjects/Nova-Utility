
package dev.nova.client;

public abstract class NovaModule {

    public enum Category {
        COMBAT, MOVEMENT, RENDER, PLAYER, MISC, WIDGETS
    }

    private final String name;
    private final String description;
    private final Category category;
    private boolean enabled;

    public NovaModule(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.enabled = false;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;

        this.enabled = enabled;

        if (enabled) onEnable();
        else onDisable();
    }

    protected void onEnable() {}

    protected void onDisable() {}
}
