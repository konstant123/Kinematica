package com.kinetica.client.debug;

import com.kinetica.client.animation.AnimationManager;

import com.kinetica.rig.RigSnapshot;

import net.minecraft.client.Minecraft;

import net.minecraft.world.item.Items;

public final class DebugRigManager {

    private DebugRigManager() {}

    public static RigSnapshot getCurrentRig() {

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null) {

            return null;

        }

        if (!minecraft.player
                .getMainHandItem()
                .is(Items.STICK)) {

            return null;

        }

        return AnimationManager.getCurrentRig();

    }

}
