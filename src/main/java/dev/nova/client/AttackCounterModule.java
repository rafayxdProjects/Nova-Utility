
package dev.nova.client;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;

public class AttackCounterModule extends NovaModule {

    private int attacks;

    public AttackCounterModule() {
        super(
                "Attack Counter",
                "Counts your attacks",
                Category.COMBAT
        );

        AttackEntityCallback.EVENT.register(
                (player, world, hand, entity, hitResult) -> {

                    if (!isEnabled()) {
                        return InteractionResult.PASS;
                    }

                    Minecraft client = Minecraft.getInstance();

                    if (client.player == null || player != client.player) {
                        return InteractionResult.PASS;
                    }

                    attacks++;

                    return InteractionResult.PASS;
                }
        );
    }

    public int getAttacks() {
        return attacks;
    }

    public void reset() {
        attacks = 0;
    }
}
