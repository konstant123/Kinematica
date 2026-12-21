package com.kinetica.locomotion.movement;

import com.kinetica.Kinetica;

import net.minecraft.server.level.ServerPlayer;

import net.neoforged.bus.api.SubscribeEvent;

import net.neoforged.fml.common.EventBusSubscriber;

import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = Kinetica.MOD_ID)
public final class MovementManager {

    private static final Map<UUID, MovementController>
            CONTROLLERS = new HashMap<>();

    private MovementManager() {

    }

    @SubscribeEvent
    public static void onPlayerTick(
            PlayerTickEvent.Pre event
    ) {

        if (!(event.getEntity()
                instanceof ServerPlayer player)) {

            return;

        }

        MovementController controller =
                CONTROLLERS.computeIfAbsent(

                        player.getUUID(),

                        id -> new MovementController()

                );

        controller.tick(player);

    }

    @SubscribeEvent
    public static void onPlayerLogout(
            PlayerEvent.PlayerLoggedOutEvent event
    ) {

        if (!(event.getEntity()
                instanceof ServerPlayer player)) {

            return;

        }

        MovementController controller =
                CONTROLLERS.remove(player.getUUID());

        if (controller != null) {

            controller.reset(player);

        }

    }

    @SubscribeEvent
    public static void onPlayerRespawn(
            PlayerEvent.PlayerRespawnEvent event
    ) {

        if (!(event.getEntity()
                instanceof ServerPlayer player)) {

            return;

        }

        MovementController controller =
                CONTROLLERS.remove(player.getUUID());

        if (controller != null) {

            controller.reset(player);

        }

    }

    public static MovementController getController(
            ServerPlayer player
    ) {

        return CONTROLLERS.get(player.getUUID());

    }

}