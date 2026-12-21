package com.kinetica.client.animation;

import com.kinetica.math.DampedSpring;

import com.kinetica.rig.RigSnapshot;

import com.kinetica.rig.constraints.PelvisSolver;

import com.kinetica.rig.pose.TerrainPose;

import net.minecraft.world.entity.player.Player;

public final class TerrainPoseController {

    private final DampedSpring pelvisSpring =
            new DampedSpring();

    private final DampedSpring leftLegSpring =
            new DampedSpring();

    private final DampedSpring rightLegSpring =
            new DampedSpring();

    private TerrainPose previousPose =
            TerrainPose.ZERO;

    private TerrainPose currentPose =
            TerrainPose.ZERO;

    private static final double TICK_TIME =
            1.0 / 20.0;

    private static final double PELVIS_FREQUENCY = 5.0;

    private static final double LEG_FREQUENCY = 9.0;

    public void tick(
            Player player,
            RigSnapshot rig
    ) {

        previousPose = currentPose;

        TerrainPose target = TerrainPose.ZERO;

        if (canAdapt(player)) {

            target = PelvisSolver.solve(rig);

        }

        pelvisSpring.update(
                target.pelvisOffsetY(),
                PELVIS_FREQUENCY,
                TICK_TIME
        );

        leftLegSpring.update(
                target.leftLegOffsetY(),
                LEG_FREQUENCY,
                TICK_TIME
        );

        rightLegSpring.update(
                target.rightLegOffsetY(),
                LEG_FREQUENCY,
                TICK_TIME
        );

        currentPose = new TerrainPose(

                pelvisSpring.getValue(),

                leftLegSpring.getValue(),

                rightLegSpring.getValue()

        );

    }

    private boolean canAdapt(Player player) {

        if (!player.onGround()) {
            return false;
        }

        if (player.isPassenger()) {
            return false;
        }

        if (player.isSwimming()) {
            return false;
        }

        if (player.isFallFlying()) {
            return false;
        }

        if (player.isSleeping()) {
            return false;
        }

        if (player.isCrouching()) {
            return false;
        }

        if (player.isSpectator()) {
            return false;
        }

        // Пока адаптация работает только
        // в состоянии покоя

        double speedSqr =
                player.getDeltaMovement()
                        .horizontalDistanceSqr();

        return speedSqr < 0.0004;

    }

    public TerrainPose getInterpolatedPose(
            float partialTick
    ) {

        return previousPose.interpolate(
                currentPose,
                partialTick
        );

    }

    public void reset() {

        pelvisSpring.reset(0.0);

        leftLegSpring.reset(0.0);

        rightLegSpring.reset(0.0);

        previousPose = TerrainPose.ZERO;

        currentPose = TerrainPose.ZERO;

    }

}