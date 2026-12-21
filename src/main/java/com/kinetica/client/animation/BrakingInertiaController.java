package com.kinetica.client.animation;

import com.kinetica.client.physics.ClientMomentum;

import com.kinetica.math.DampedSpring;

import com.kinetica.physics.movement.MomentumState;

import net.minecraft.world.phys.Vec3;

public final class BrakingInertiaController {

    private static final double DT = 1.0 / 20.0;

    private static final double RUN_SPEED = 0.225;

    private static final double BRAKE_THRESHOLD = 0.012;

    private static final double FULL_BRAKE = 0.085;

    private static final double MAX_BODY_PITCH =
            Math.toRadians(22.0);

    private static final double MAX_ARM_PITCH =
            Math.toRadians(31.0);

    private static final double MAX_COMPRESSION =
            0.038;

    private final DampedSpring bodySpring =
            new DampedSpring();

    private final DampedSpring armSpring =
            new DampedSpring();

    private final DampedSpring compressionSpring =
            new DampedSpring();

    private Vec3 previousMovement = Vec3.ZERO;

    private boolean initialized;

    private double brakingImpulse;

    public void tick(

            Vec3 movement,

            Vec3 forward

    ) {

        Vec3 horizontal = new Vec3(

                movement.x,

                0.0,

                movement.z

        );

        if (!initialized) {

            previousMovement = horizontal;

            initialized = true;

            return;

        }

        MomentumState momentum =

                ClientMomentum.getState();

        double previousSpeed =
                previousMovement.length();

        double currentSpeed =
                horizontal.length();

        double speedLoss =

                previousSpeed - currentSpeed;

        double forwardFactor =

                previousSpeed > 0.0001

                        ? Math.clamp(

                        previousMovement.dot(forward)

                        / previousSpeed,

                        0.0,

                        1.0

                )

                        : 0.0;

        // Обычная реакция на резкое
        // изменение скорости и столкновения.

        double collisionImpulse = Math.clamp(

                (speedLoss - BRAKE_THRESHOLD)

                        / (FULL_BRAKE - BRAKE_THRESHOLD),

                0.0,

                1.0

        );

        collisionImpulse *= Math.clamp(

                previousSpeed / RUN_SPEED,

                0.0,

                1.0

        );

        collisionImpulse *= forwardFactor;

        // Реакция на физическое торможение.

        double physicalImpulse = 0.0;

        if (momentum.brakingStarted()

                || momentum.braking()) {

            double intensity = Math.clamp(

                    momentum.initialSpeed() / 4.5,

                    0.0,

                    1.0

            );

            double progress = momentum.getProgress();

            double facing = Math.clamp(

                    momentum.direction().dot(forward),

                    0.0,

                    1.0

            );

            double envelope = Math.exp(

                    -progress * 2.8

            );

            physicalImpulse =

                    intensity

                            * envelope

                            * facing;

            if (momentum.brakingStarted()) {

                physicalImpulse =

                        intensity * facing;

            }

        }

        double impulse = Math.max(

                collisionImpulse,

                physicalImpulse

        );

        brakingImpulse = Math.max(

                brakingImpulse * Math.exp(-DT / 0.16),

                impulse

        );

        bodySpring.update(

                brakingImpulse,

                3.2,

                DT

        );

        armSpring.update(

                brakingImpulse,

                2.15,

                DT

        );

        compressionSpring.update(

                brakingImpulse,

                4.5,

                DT

        );

        previousMovement = horizontal;

    }

    public double getBodyPitch() {

        return bodySpring.getValue()

                * MAX_BODY_PITCH;

    }

    public double getArmPitch() {

        return armSpring.getValue()

                * MAX_ARM_PITCH;

    }

    public double getCompression() {

        return compressionSpring.getValue()

                * MAX_COMPRESSION;

    }

    public double getIntensity() {

        return bodySpring.getValue();

    }

    public void reset() {

        previousMovement = Vec3.ZERO;

        initialized = false;

        brakingImpulse = 0.0;

        bodySpring.reset(0.0);

        armSpring.reset(0.0);

        compressionSpring.reset(0.0);

    }

}