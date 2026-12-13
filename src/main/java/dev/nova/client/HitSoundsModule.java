
package dev.nova.client;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;

public class HitSoundsModule extends NovaModule {

    public HitSoundsModule() {
        super(
                "Hit Sounds",
                "Plays a sound when attacking an entity",
                Category.COMBAT
        );

        AttackEntityCallback.EVENT.register(
                (player, world, hand, entity, hitResult) -> {

                    if (!isEnabled()) return InteractionResult.PASS;

                    Minecraft client = Minecraft.getInstance();

                    if (client.player == null || player != client.player) {
                        return InteractionResult.PASS;
                    }

                    player.playSound(
                            SoundEvents.EXPERIENCE_ORB_PICKUP,
                            0.7f,
                            1.5f
                    );

                    return InteractionResult.PASS;
                }
        );
    }
}
