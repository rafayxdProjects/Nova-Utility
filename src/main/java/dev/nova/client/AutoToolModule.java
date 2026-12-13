
package dev.nova.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class AutoToolModule extends NovaModule {

    public AutoToolModule() {
        super(
                "Auto Tool",
                "Automatically selects the best tool for mining",
                Category.MOVEMENT
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled()) return;
            if (client.player == null || client.level == null) return;
            if (client.screen != null) return;
            if (!client.options.keyAttack.isDown()) return;

            if (!(client.hitResult instanceof BlockHitResult hit)) return;
            if (hit.getType() != HitResult.Type.BLOCK) return;

            var state = client.level.getBlockState(hit.getBlockPos());
            var inventory = client.player.getInventory();

            int bestSlot = inventory.selected;
            float bestSpeed = 1.0f;

            for (int i = 0; i < 9; i++) {
                var stack = inventory.getItem(i);

                if (stack.isEmpty()) continue;

                float speed = stack.getDestroySpeed(state);

                if (speed > bestSpeed) {
                    bestSpeed = speed;
                    bestSlot = i;
                }
            }

            inventory.selected = bestSlot;
        });
    }
}
