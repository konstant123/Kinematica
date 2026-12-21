package com.kinetica.client.animation;

import com.kinetica.Kinetica;

import com.kinetica.locomotion.balance.BalanceState;

import com.kinetica.locomotion.stepping.WalkingFrame;

import com.kinetica.rig.PlayerRig;
import com.kinetica.rig.RigSnapshot;

import com.kinetica.rig.pose.BalancePose;
import com.kinetica.rig.pose.TerrainPose;

import net.minecraft.client.Minecraft;

import net.minecraft.client.player.LocalPlayer;

import net.neoforged.api.distmarker.Dist;

import net.neoforged.bus.api.SubscribeEvent;

import net.neoforged.fml.common.EventBusSubscriber;

import net.neoforged.neoforge.client.event.ClientTickEvent;

import com.kinetica.locomotion.gait.GaitProfile;

import com.kinetica.rig.pose.FullBodyPose;

import com.kinetica.locomotion.stepping.FootSide;

import com.kinetica.locomotion.running.RunningPhase;

import com.kinetica.locomotion.braking.BrakingPhase;

import com.kinetica.client.physics.ClientMomentum;

@EventBusSubscriber(
        modid = Kinetica.MOD_ID,
        value = Dist.CLIENT
)

public final class AnimationManager {

    private AnimationManager() {}

    private static final TerrainPoseController terrainController =
            new TerrainPoseController();

    private static final BalanceController balanceController =
            new BalanceController();

    private static final WalkingController walkingController =
            new WalkingController();

    private static RigSnapshot currentRig;

    private static LocalPlayer trackedPlayer;

    private static final FullBodyController fullBodyController =
            new FullBodyController();

    @SubscribeEvent
    public static void onClientTick(
            ClientTickEvent.Post event
    ) {

        Minecraft minecraft = Minecraft.getInstance();

        LocalPlayer player = minecraft.player;

        if (player == null || minecraft.level == null) {

            ClientMomentum.reset();

            clear();

            return;

        }

        if (trackedPlayer != player) {

            clear();

            trackedPlayer = player;

        }

        if (minecraft.isPaused()) {

            return;

        }

        currentRig = PlayerRig.calculate(player);

        terrainController.tick(

                player,

                currentRig

        );

        balanceController.tick(

                player,

                currentRig

        );

        walkingController.tick(

                player,

                currentRig

        );


        fullBodyController.tick(

                player,

                currentRig,

                walkingController.getFrame(1.0F)

        );

    }

    public static RigSnapshot getCurrentRig() {

        return currentRig;

    }

    public static TerrainPose getPose(
            float partialTick
    ) {

        return terrainController.getInterpolatedPose(

                partialTick

        );

    }

    public static BalancePose getBalancePose(
            float partialTick
    ) {

        return balanceController.getInterpolatedPose(

                partialTick

        );

    }

    public static BalanceState getBalanceState() {

        return balanceController.getCurrentState();

    }

    public static WalkingFrame getWalkingFrame(
            float partialTick
    ) {

        return walkingController.getFrame(

                partialTick

        );

    }

    public static boolean isWalkingActive() {

        return walkingController.isActive();

    }

    public static void clear() {

        terrainController.reset();

        balanceController.reset();

        walkingController.reset();

        fullBodyController.reset();

        currentRig = null;

        trackedPlayer = null;

    }

    public static GaitProfile getGaitProfile() {

        return walkingController.getCurrentProfile();

    }

    public static int getWalkingResetCount() {

        return walkingController.getResetCount();

    }

    public static FullBodyPose getFullBodyPose(
            float partialTick
    ) {

        return fullBodyController.getInterpolatedPose(
                partialTick
        );

    }

    public static double getFootYaw(

            FootSide side,

            float partialTick

    ) {

        return walkingController.getFootYaw(

                side,

                partialTick

        );

    }

    public static double getAngularVelocity() {

        return walkingController.getAngularVelocity();

    }

    public static boolean isRunningActive() {

        return walkingController.isRunningActive();

    }

    public static RunningPhase getRunningPhase() {

        return walkingController.getRunningPhase();

    }

    public static int getRunningSupportTicks() {

        return walkingController.getRunningSupportTicks();

    }

    public static boolean isBrakingActive() {

        return walkingController.isBrakingActive();

    }

    public static BrakingPhase getBrakingPhase() {

        return walkingController.getBrakingPhase();

    }
}