
package dev.nova.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Set;

public class XRayModule extends NovaModule {

    private static final Set<Block> ORES = Set.of(
        Blocks.COAL_ORE,
        Blocks.DEEPSLATE_COAL_ORE,
        Blocks.IRON_ORE,
        Blocks.DEEPSLATE_IRON_ORE,
        Blocks.GOLD_ORE,
        Blocks.DEEPSLATE_GOLD_ORE,
        Blocks.DIAMOND_ORE,
        Blocks.DEEPSLATE_DIAMOND_ORE,
        Blocks.EMERALD_ORE,
        Blocks.DEEPSLATE_EMERALD_ORE,
        Blocks.LAPIS_ORE,
        Blocks.DEEPSLATE_LAPIS_ORE,
        Blocks.REDSTONE_ORE,
        Blocks.DEEPSLATE_REDSTONE_ORE,
        Blocks.COPPER_ORE,
        Blocks.DEEPSLATE_COPPER_ORE,
        Blocks.ANCIENT_DEBRIS
    );

    public XRayModule() {
        super(
            "X-Ray",
            "Highlights selected ore blocks",
            Category.RENDER
        );
    }

    public static boolean shouldRender(Block block) {
        return ORES.contains(block);
    }

    @Override
    public void onActivate() {
        Minecraft mc = Minecraft.getInstance();

        if (mc.levelRenderer != null) {
            mc.levelRenderer.allChanged();
        }
    }

    @Override
    public void onDeactivate() {
        Minecraft mc = Minecraft.getInstance();

        if (mc.levelRenderer != null) {
            mc.levelRenderer.allChanged();
        }
    }
}
