package com.kinetica.client.animation;

import com.kinetica.locomotion.balance.BalanceSolver;
import com.kinetica.locomotion.balance.BalanceState;

import com.kinetica.math.DampedSpring;

import com.kinetica.rig.RigSnapshot;

import com.kinetica.rig.pose.BalancePose;

import net.minecraft.world.entity.player.Player;

public final class BalanceController {

    private final DampedSpring pelvisSpring =
            new DampedSpring();

    private final DampedSpring torsoSpring =
            new DampedSpring();

    private final DampedSpring headSpring =
            new DampedSpring();

    private final DampedSpring leftArmSpring =
            new DampedSpring();

    private final DampedSpring rightArmSpring =
            new DampedSpring();

    private BalancePose previousPose =
            BalancePose.ZERO;

    private BalancePose currentPose =
            BalancePose.ZERO;

    private BalanceState currentState;

    private static final double TICK_TIME =
            1.0 / 20.0;

    // Максимальные значения позы

    private static final double MAX_PELVIS_SHIFT =
            0.065;

    private static final double MAX_TORSO_ROLL =
            Math.toRadians(9.0);

    private static final double MAX_ARM_SPREAD =
            Math.toRadians(45.0);

    private static final double ARM_ASYMMETRY =
            Math.toRadians(12.0);

    private static final double HEAD_FOLLOW =
            0.10;

    // Параметры инерции

    private static final double PELVIS_FREQUENCY = 4.5;

    private static final double TORSO_FREQUENCY = 3.5;

    private static final double HEAD_FREQUENCY = 3.0;

    private static final double ARM_FREQUENCY = 3.2;

    public void tick(
            Player player,
            RigSnapshot rig
    ) {

        previousPose = currentPose;

        currentState = BalanceSolver.solve(rig);

        double balance = 0.0;

        double instability = 0.0;

        if (canBalance(player)) {

            balance = currentState.lateralBalance();

            instability = currentState.instability();

        }

        // Боковое смещение таза

        double pelvisTarget =
                balance * MAX_PELVIS_SHIFT;

        // Наклон корпуса

        double torsoTarget =
                balance * MAX_TORSO_ROLL;

        // Стабилизация головы

        double headTarget =
                torsoTarget * HEAD_FOLLOW;

        // Реакция рук

        double armSpread =
                instability * MAX_ARM_SPREAD;

        double asymmetry =
                balance * ARM_ASYMMETRY;

        double leftArmTarget =
                Math.max(
                        0.0,
                        armSpread - asymmetry
                );

        double rightArmTarget =
                Math.max(
                        0.0,
                        armSpread + asymmetry
                );

        // Не мешаем использованию предметов

        if (player.isUsingItem()
                || player.swinging) {

            leftArmTarget = 0.0;

            rightArmTarget = 0.0;

        }

        // Обновляем физические пружины

        pelvisSpring.update(
                pelvisTarget,
                PELVIS_FREQUENCY,
                TICK_TIME
        );

        torsoSpring.update(
                torsoTarget,
                TORSO_FREQUENCY,
                TICK_TIME
        );

        headSpring.update(
                headTarget,
                HEAD_FREQUENCY,
                TICK_TIME
        );

        leftArmSpring.update(
                leftArmTarget,
                ARM_FREQUENCY,
                TICK_TIME
        );

        rightArmSpring.update(
                rightArmTarget,
                ARM_FREQUENCY,
                TICK_TIME
        );

        currentPose = new BalancePose(

                pelvisSpring.getValue(),

                torsoSpring.getValue(),

                headSpring.getValue(),

                leftArmSpring.getValue(),

                rightArmSpring.getValue()

        );

    }

    private boolean canBalance(Player player) {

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

        return player.getDeltaMovement()
                .horizontalDistanceSqr() < 0.0004;

    }

    public BalancePose getInterpolatedPose(
            float partialTick
    ) {

        return previousPose.interpolate(
                currentPose,
                partialTick
        );

    }

    public BalanceState getCurrentState() {

        return currentState;

    }

    public void reset() {

        pelvisSpring.reset(0.0);

        torsoSpring.reset(0.0);

        headSpring.reset(0.0);

        leftArmSpring.reset(0.0);

        rightArmSpring.reset(0.0);

        previousPose = BalancePose.ZERO;

        currentPose = BalancePose.ZERO;

        currentState = null;

    }

}