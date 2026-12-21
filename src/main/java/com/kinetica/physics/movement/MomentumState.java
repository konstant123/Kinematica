package com.kinetica.physics.movement;

import net.minecraft.world.phys.Vec3;

public record MomentumState(

        boolean braking,

        boolean brakingStarted,

        boolean brakingFinished,

        boolean crouching,

        boolean collision,

        Vec3 direction,

        Vec3 actualMovement,

        double initialSpeed,

        double currentSpeed,

        double deceleration,

        double remainingDistance,

        double travelledDistance,

        int brakingTicks

) {

    public static final MomentumState ZERO =

            new MomentumState(

                    false,
                    false,
                    false,
                    false,
                    false,

                    Vec3.ZERO,
                    Vec3.ZERO,

                    0.0,
                    0.0,
                    0.0,
                    0.0,
                    0.0,

                    0

            );

    public double getProgress() {

        if (initialSpeed < 0.0001) {

            return 0.0;

        }

        return Math.clamp(

                1.0 - currentSpeed / initialSpeed,

                0.0,

                1.0

        );

    }

    public double getActualSpeed() {

        return actualMovement.length() * 20.0;

    }

    public double getRemainingTime() {

        if (deceleration < 0.0001) {

            return 0.0;

        }

        return currentSpeed / deceleration;

    }

}