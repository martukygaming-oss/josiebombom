
package dev.conejitos;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.RabbitEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.item.Items;

public class ConejitosMod implements ModInitializer {

    @Override
    public void onInitialize() {
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            if (!(world instanceof ServerWorld)) return;

            for (Entity entity : world.iterateEntities()) {
                if (!(entity instanceof RabbitEntity rabbit)) continue;

                if (rabbit.getScoreboardTags().contains("conejo_domesticado")) {
                    PlayerEntity owner = world.getClosestPlayer(rabbit, 5);

                    if (owner != null) {
                        owner.addStatusEffect(new StatusEffectInstance(
                            StatusEffects.REGENERATION,
                            40,
                            0,
                            true,
                            false
                        ));
                    }
                }
            }
        });
    }
}
