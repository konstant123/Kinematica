package com.kinetica.common.event;

import com.kinetica.Kinetica;

import com.kinetica.physics.contact.FootContact;

import com.kinetica.rig.PlayerRig;
import com.kinetica.rig.RigSnapshot;

import net.minecraft.network.chat.Component;

import net.minecraft.server.level.ServerPlayer;

import net.minecraft.world.item.Items;

import net.neoforged.bus.api.SubscribeEvent;

import net.neoforged.fml.common.EventBusSubscriber;

import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Locale;

@EventBusSubscriber(modid = Kinetica.MOD_ID)
public final class PlayerTickHandler {

    private PlayerTickHandler() {}

    @SubscribeEvent
    public static void onPlayerTick(
            PlayerTickEvent.Post event
    ) {

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (!player.getMainHandItem().is(Items.STICK)) {
            return;
        }

        if (player.tickCount % 4 != 0) {
            return;
        }

        RigSnapshot rig = PlayerRig.calculate(player);

        String leftText = formatFoot(rig.leftFoot());

        String rightText = formatFoot(rig.rightFoot());

        String message =
                "§bL: " + leftText
                        + " §7| "
                        + "§cR: " + rightText;

        player.displayClientMessage(
                Component.literal(message),
                true
        );
    }

    private static String formatFoot(
            FootContact foot
    ) {

        if (!foot.hasSupport()) {
            return "§cNO GROUND";
        }

        String color;

        if (foot.supportRatio() >= 0.99) {

            color = "§a";

        } else if (foot.supportRatio() >= 0.5) {

            color = "§e";

        } else {

            color = "§6";

        }

        return String.format(
                Locale.ROOT,
                "§fY:%.2f §7D:%.2f %s%.0f%%",
                foot.supportHeight(),
                foot.getVerticalDistance(),
                color,
                foot.supportRatio() * 100.0
        );
    }
}