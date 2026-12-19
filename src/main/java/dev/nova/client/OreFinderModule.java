
package dev.nova.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.LinkedHashMap;
import java.util.Map;

public class OreFinderModule extends NovaModule {

    private static final int RADIUS = 12;
    private static final long ALERT_DELAY = 4000;

    private static final Map<Block, String> ORES = new LinkedHashMap<>();

    private long lastAlert = 0;

    static {
        ORES.put(Blocks.DIAMOND_ORE, "Diamond Ore");
        ORES.put(Blocks.DEEPSLATE_DIAMOND_ORE, "Deepslate Diamond Ore");
        ORES.put(Blocks.EMERALD_ORE, "Emerald Ore");
        ORES.put(Blocks.DEEPSLATE_EMERALD_ORE, "Deepslate Emerald Ore");
        ORES.put(Blocks.GOLD_ORE, "Gold Ore");
        ORES.put(Blocks.DEEPSLATE_GOLD_ORE, "Deepslate Gold Ore");
        ORES.put(Blocks.IRON_ORE, "Iron Ore");
        ORES.put(Blocks.DEEPSLATE_IRON_ORE, "Deepslate Iron Ore");
        ORES.put(Blocks.ANCIENT_DEBRIS, "Ancient Debris");
        ORES.put(Blocks.COPPER_ORE, "Copper Ore");
        ORES.put(Blocks.DEEPSLATE_COPPER_ORE, "Deepslate Copper Ore");
        ORES.put(Blocks.LAPIS_ORE, "Lapis Ore");
        ORES.put(Blocks.DEEPSLATE_LAPIS_ORE, "Deepslate Lapis Ore");
        ORES.put(Blocks.REDSTONE_ORE, "Redstone Ore");
        ORES.put(Blocks.DEEPSLATE_REDSTONE_ORE, "Deepslate Redstone Ore");
    }

    public OreFinderModule() {
        super(
            "Ore Finder",
            "Notifies you when ores are nearby",
            Category.RENDER
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isActive() || client.player == null || client.level == null) {
                return;
            }

            long now = System.currentTimeMillis();

            if (now - lastAlert < ALERT_DELAY) return;

            BlockPos playerPos = client.player.blockPosition();

            for (BlockPos pos : BlockPos.betweenClosed(
                playerPos.offset(-RADIUS, -RADIUS, -RADIUS),
                playerPos.offset(RADIUS, RADIUS, RADIUS)
            )) {
                Block block = client.level.getBlockState(pos).getBlock();

                String oreName = ORES.get(block);

                if (oreName == null) continue;

                double distance = Math.sqrt(
                    client.player.distanceToSqr(
                        pos.getX() + 0.5,
                        pos.getY() + 0.5,
                        pos.getZ() + 0.5
                    )
                );

                client.player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal(
                        "§8[§bNHACK§8] §f" + oreName +
                        " §7nearby! §8(" +
                        String.format("%.1f", distance) +
                        " blocks)"
                    ),
                    false
                );

                lastAlert = now;
                break;
            }
        });
    }
}
