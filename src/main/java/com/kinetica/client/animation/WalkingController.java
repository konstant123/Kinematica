package com.kinetica.client.animation;

import com.kinetica.locomotion.stepping.StepParameters;
import com.kinetica.locomotion.stepping.StepPlanner;
import com.kinetica.locomotion.stepping.WalkingFrame;

import com.kinetica.rig.RigSnapshot;

import net.minecraft.world.entity.player.Player;

import net.minecraft.world.phys.Vec3;

import com.kinetica.locomotion.gait.GaitProfile;

import com.kinetica.Kinetica;

import com.kinetica.locomotion.stepping.FootSide;

import com.kinetica.locomotion.running.RunningPhase;

import com.kinetica.locomotion.braking.BrakingPhase;

import com.kinetica.client.physics.ClientMomentum;
import com.kinetica.physics.movement.DirectionalState;

public final class WalkingController {

    private final StepPlanner planner =
            new StepPlanner();

    private WalkingFrame previousFrame;

    private WalkingFrame currentFrame;

    private boolean previousRunning;

    private boolean currentRunning;

    private Vec3 previousPosition;

    private int resetCount;

    public void tick(

            Player player,

            RigSnapshot rig

    ) {

        Vec3 currentPosition = player.position();

        if (!canWalk(player)) {

            if (currentFrame != null) {

                Kinetica.LOGGER.info(

                        "[WalkingController] Movement mode disabled"

                );

            }

            reset();

            previousPosition = currentPosition;

            return;

        }

        // Проверяем реальное перемещение сущности,
        // включая первый тик после сброса планировщика

        if (previousPosition != null) {

            Vec3 movement =
                    currentPosition.subtract(previousPosition);

            if (movement.horizontalDistanceSqr()
                    > StepParameters.MAX_SPEED
                    * StepParameters.MAX_SPEED

                    || Math.abs(movement.y)
                    > StepParameters.MAX_VERTICAL_MOVEMENT) {

                Kinetica.LOGGER.info(

                        "[WalkingController] Movement reset: {}",

                        movement

                );

                reset();

                previousPosition = currentPosition;

                return;

            }


        }

        previousPosition = currentPosition;

        boolean success = planner.tick(

                player,

                rig,

                ClientMomentum.getState(),

                ClientMomentum.getDirectionalState()

        );

        if (!success) {

            clearFrames();

            return;

        }

        previousFrame = currentFrame;

        previousRunning = currentRunning;

        currentFrame = planner.snapshot();

        currentRunning = planner.isRunningActive()

                || planner.usesRecoveryInterpolation();

        if (previousFrame == null) {

            previousFrame = currentFrame;

        }

    }

    private boolean canWalk(Player player) {

        if (!player.isAlive()) {
            return false;
        }

        if (!player.onGround()) {
            return false;
        }

        if (player.isCrouching()) {
            return false;
        }

        if (player.isPassenger()) {
            return false;
        }

        if (player.isSwimming()) {
            return false;
        }

        if (player.isInWater()) {
            return false;
        }

        if (player.isInLava()) {
            return false;
        }

        if (player.isFallFlying()) {
            return false;
        }

        if (player.isSleeping()) {
            return false;
        }

        if (player.isSpectator()) {
            return false;
        }

        if (player.getAbilities().flying) {
            return false;
        }

        return true;

    }

    public WalkingFrame getFrame(
            float partialTick
    ) {

        if (currentFrame == null
                || previousFrame == null) {

            return null;

        }

        return previousFrame.interpolate(

                currentFrame,

                partialTick,

                previousRunning || currentRunning

        );

    }

    public boolean isActive() {

        return currentFrame != null;

    }

    private void clearFrames() {

        if (currentFrame != null) {

            resetCount++;

        }

        previousFrame = null;

        currentFrame = null;

        previousRunning = false;

        currentRunning = false;

    }

    public void reset() {

        planner.reset();

        clearFrames();

        previousPosition = null;

    }

    public GaitProfile getCurrentProfile() {

        return planner.getCurrentProfile();

    }

    public int getResetCount() {

        return resetCount;

    }

    public double getFootYaw(

            FootSide side,

            float partialTick

    ) {

        return planner.getFootYaw(

                side,

                partialTick

        );

    }

    public double getAngularVelocity() {

        return planner.getAngularVelocity();

    }

    public boolean isRunningActive() {

        return planner.isRunningActive();

    }

    public RunningPhase getRunningPhase() {

        return planner.getRunningPhase();

    }

    public int getRunningSupportTicks() {

        return planner.getRunningSupportTicks();

    }

    public boolean isBrakingActive() {

        return planner.isBrakingActive();

    }

    public BrakingPhase getBrakingPhase() {

        return planner.getBrakingPhase();

    }
}