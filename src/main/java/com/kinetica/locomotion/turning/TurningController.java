package com.kinetica.locomotion.turning;

import com.kinetica.locomotion.stepping.FootSide;
import com.kinetica.locomotion.stepping.FootState;

import net.minecraft.util.Mth;

public final class TurningController {

    private final FootOrientationState left =
            new FootOrientationState();

    private final FootOrientationState right =
            new FootOrientationState();

    private double previousBodyYaw;

    private double bodyYaw;

    private double angularVelocity;

    private boolean initialized;

    public void initialize(double yaw) {

        previousBodyYaw = yaw;

        bodyYaw = yaw;

        angularVelocity = 0.0;

        left.initialize(yaw);

        right.initialize(yaw);

        initialized = true;

    }

    public void beginTick(double yaw) {

        if (!initialized) {

            initialize(yaw);

            return;

        }

        left.beginTick();

        right.beginTick();

        previousBodyYaw = bodyYaw;

        bodyYaw = yaw;

        double rawVelocity =

                Mth.wrapDegrees(

                        bodyYaw - previousBodyYaw

                );

        // Небольшое сглаживание
        // угловой скорости.

        angularVelocity +=

                (rawVelocity - angularVelocity)

                        * 0.55;

    }

    public void onStepStarted(FootSide side) {

        getState(side).startStep(

                getPredictedYaw()

        );

    }

    public void updateFoot(

            FootState foot,

            boolean wasSwinging

    ) {

        FootOrientationState state =

                getState(foot.getSide());

        if (foot.isSwinging()) {

            state.updateStep(

                    getPredictedYaw(),

                    foot.getProgress()

            );

        } else if (wasSwinging) {

            state.finishStep(bodyYaw);

        }

    }

    public boolean needsTurnStep(

            FootSide side,

            boolean moving

    ) {

        double threshold = moving

                ? TurningParameters.MOVING_TURN_THRESHOLD

                : TurningParameters.TURN_THRESHOLD;

        return getState(side).getError(bodyYaw)

                > threshold;

    }

    public boolean needsUrgentStep(FootSide side) {

        return getState(side).getError(bodyYaw)

                > TurningParameters.URGENT_TURN_ANGLE;

    }

    public double getTurnError(FootSide side) {

        return getState(side).getError(bodyYaw);

    }

    public double getWorldYaw(

            FootSide side,

            float partialTick

    ) {

        return getState(side).getInterpolatedYaw(

                partialTick

        );

    }

    public double getAngularVelocity() {

        return angularVelocity;

    }

    private double getPredictedYaw() {

        double prediction = Math.clamp(

                angularVelocity

                        * TurningParameters.TURN_PREDICTION_TICKS,

                -TurningParameters.MAX_TURN_PREDICTION,

                TurningParameters.MAX_TURN_PREDICTION

        );

        return bodyYaw + prediction;

    }

    private FootOrientationState getState(
            FootSide side
    ) {

        return side == FootSide.LEFT

                ? left

                : right;

    }

    public void reset() {

        initialized = false;

        previousBodyYaw = 0.0;

        bodyYaw = 0.0;

        angularVelocity = 0.0;

        left.reset();

        right.reset();

    }

}