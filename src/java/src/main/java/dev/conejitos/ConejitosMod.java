
package dev.conejitos;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;

import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.RabbitEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;

import java.util.UUID;

public class ConejitosMod implements ModInitializer {

    @Override
    public void onInitialize() {

        // Domesticacion con zanahorias
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {

            if (!(entity instanceof RabbitEntity rabbit)) {
                return ActionResult.PASS;
            }

            if (world.isClient) {
                return ActionResult.SUCCESS;
            }

            if (!player.getStackInHand(hand).isOf(Items.CARROT)) {
                return ActionResult.PASS;
            }

            if (rabbit.getScoreboardTags().contains("conejo_domesticado")) {
                return ActionResult.PASS;
            }

            if (world.random.nextInt(3) == 0) {

                rabbit.addScoreboardTag("conejo_domesticado");
                rabbit.addScoreboardTag("owner:" + player.getUuid());

                world.sendEntityStatus(rabbit, (byte) 7);

            } else {
                world.sendEntityStatus(rabbit, (byte) 6);
            }

            if (!player.getAbilities().creativeMode) {
                player.getStackInHand(hand).decrement(1);
            }

            return ActionResult.SUCCESS;
        });

        // Aura de regeneracion
        ServerTickEvents.END_WORLD_TICK.register(world -> {

            for (Entity entity : world.iterateEntities()) {

                if (!(entity instanceof RabbitEntity rabbit)) continue;

                if (!rabbit.getScoreboardTags().contains("conejo_domesticado")) {
                    continue;
                }

                for (PlayerEntity player : world.getPlayers()) {

                    String ownerTag = "owner:" + player.getUuid();

                    if (rabbit.getScoreboardTags().contains(ownerTag)
                            && rabbit.squaredDistanceTo(player) <= 25) {

                        player.addStatusEffect(new StatusEffectInstance(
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
