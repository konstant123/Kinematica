package com.kinetica.locomotion.turning;

import net.minecraft.util.Mth;

public final class FootOrientationState {

    private double previousYaw;

    private double currentYaw;

    private double startYaw;

    private double targetYaw;

    private boolean turning;

    public void initialize(double yaw) {

        previousYaw = yaw;

        currentYaw = yaw;

        startYaw = yaw;

        targetYaw = yaw;

        turning = false;

    }

    public void beginTick() {

        previousYaw = currentYaw;

    }

    public void startStep(double desiredYaw) {

        startYaw = currentYaw;

        targetYaw = nearestAngle(

                startYaw,

                desiredYaw

        );

        turning = true;

    }

    public void updateStep(

            double desiredYaw,

            double progress

    ) {

        if (!turning) {

            startStep(desiredYaw);

        }

        targetYaw = nearestAngle(

                startYaw,

                desiredYaw

        );

        double t = Math.clamp(

                progress,

                0.0,

                1.0

        );

        double smooth =

                t * t * (3.0 - 2.0 * t);

        currentYaw =

                startYaw

                        + (targetYaw - startYaw)

                        * smooth;

    }

    public void finishStep(double desiredYaw) {

        currentYaw = nearestAngle(

                currentYaw,

                desiredYaw

        );

        startYaw = currentYaw;

        targetYaw = currentYaw;

        turning = false;

    }

    public double getError(double desiredYaw) {

        return Math.abs(

                Mth.wrapDegrees(

                        desiredYaw - currentYaw

                )

        );

    }

    public double getInterpolatedYaw(
            float partialTick
    ) {

        return previousYaw

                + Mth.wrapDegrees(

                currentYaw - previousYaw

        ) * partialTick;

    }

    public double getCurrentYaw() {

        return currentYaw;

    }

    public void reset() {

        initialize(0.0);

    }

    private static double nearestAngle(

            double reference,

            double target

    ) {

        return reference

                + Mth.wrapDegrees(

                target - reference

        );

    }

}