
package dev.nova.client;

import net.minecraft.client.Minecraft;

public class FullbrightModule extends NovaModule {

    private double previousGamma;

    public FullbrightModule() {
        super(
            "Fullbright",
            "Improves visibility in dark areas",
            Category.RENDER
        );
    }

    @Override
    protected void onEnable() {
        Minecraft mc = Minecraft.getInstance();

        if (mc.options == null) return;

        previousGamma = mc.options.gamma().get();
        mc.options.gamma().set(16.0);
    }

    @Override
    protected void onDisable() {
        Minecraft mc = Minecraft.getInstance();

        if (mc.options == null) return;

        mc.options.gamma().set(previousGamma);
    }
}
