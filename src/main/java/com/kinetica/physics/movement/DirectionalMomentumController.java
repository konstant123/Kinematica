package com.kinetica.physics.movement;

import net.minecraft.world.phys.Vec3;

/**
 * Applies a bounded horizontal acceleration when the requested movement
 * direction differs from the player's current velocity direction.
 */
public final class DirectionalMomentumController {

    private Vec3 desiredDirection = Vec3.ZERO;

    private Vec3 velocityBefore = Vec3.ZERO;

    private Vec3 velocityAfter = Vec3.ZERO;

    private double angleDegrees;

    private double appliedAcceleration;

    private boolean active;

    private boolean activeBraking;

    private boolean collision;

    private int activeTicks;

    public Vec3 beforeTravel(
            Vec3 velocity,
            Vec3 requestedDirection,
            boolean running,
            boolean canControl
    ) {
        if (!canControl) {
            reset();
            return velocity;
        }

        Vec3 horizontalVelocity = horizontal(velocity);
        Vec3 horizontalIntent = normalizeHorizontal(requestedDirection);
        double speed = horizontalVelocity.length()
                / MomentumParameters.DELTA_TIME;

        if (horizontalIntent.lengthSqr() < 1.0e-8
                || speed < DirectionalParameters.MIN_SPEED) {
            clearTickState();
            return velocity;
        }

        double dot = clamp(horizontalVelocity.normalize().dot(horizontalIntent), -1.0, 1.0);
        double cross = horizontalVelocity.x * horizontalIntent.z
                - horizontalVelocity.z * horizontalIntent.x;
        double angle = Math.toDegrees(Math.atan2(Math.abs(cross), dot));

        desiredDirection = horizontalIntent;
        velocityBefore = horizontalVelocity;
        velocityAfter = horizontalVelocity;
        angleDegrees = angle;
        appliedAcceleration = 0.0;
        collision = false;
        activeBraking = false;

        if (angle < DirectionalParameters.TURN_ACTIVATION_ANGLE_DEGREES) {
            active = false;
            activeTicks = 0;
            return velocity;
        }

        double dt = MomentumParameters.DELTA_TIME;
        double nextSpeed;
        Vec3 adjusted;

        if (angle >= DirectionalParameters.ACTIVE_BRAKING_ANGLE_DEGREES) {
            double deceleration = running
                    ? DirectionalParameters.RUN_ACTIVE_BRAKING
                    : DirectionalParameters.WALK_ACTIVE_BRAKING;
            nextSpeed = Math.max(0.0, speed - deceleration * dt);
            adjusted = horizontalVelocity.scale(nextSpeed / speed);
            appliedAcceleration = (speed - nextSpeed) / dt;
            activeBraking = true;
        } else {
            double turnAcceleration = running
                    ? DirectionalParameters.RUN_TURN_ACCELERATION
                    : DirectionalParameters.WALK_TURN_ACCELERATION;

            // Remove only the component perpendicular to the requested
            // direction. The vanilla input remains responsible for building
            // forward speed, while the fixed per-tick correction turns the
            // retained velocity without an instantaneous direction change.
            double lateralSpeed = Math.abs(cross)
                    / horizontalVelocity.length()
                    / dt;
            double lateralDelta = Math.min(lateralSpeed, turnAcceleration * dt);
            if (lateralSpeed > 1.0e-8) {
                Vec3 lateral = horizontalVelocity.subtract(
                        horizontalIntent.scale(horizontalVelocity.dot(horizontalIntent))
                );
                adjusted = horizontalVelocity.subtract(
                        lateral.scale(lateralDelta / lateralSpeed)
                );
                appliedAcceleration = lateralDelta / dt;
            } else {
                adjusted = horizontalVelocity;
            }
        }

        active = true;
        activeTicks++;
        velocityAfter = adjusted;
        return new Vec3(adjusted.x, velocity.y, adjusted.z);
    }

    /** Records the result after vanilla movement and collision resolution. */
    public void afterTravel(Vec3 resultingVelocity, boolean horizontalCollision) {
        if (!active) {
            return;
        }

        velocityAfter = horizontal(resultingVelocity);
        collision = horizontalCollision;
    }

    public DirectionalState getState() {
        return new DirectionalState(
                active,
                activeBraking,
                collision,
                desiredDirection,
                velocityBefore,
                velocityAfter,
                angleDegrees,
                appliedAcceleration,
                activeTicks
        );
    }

    public void reset() {
        activeTicks = 0;
        clearTickState();
    }

    private void clearTickState() {
        desiredDirection = Vec3.ZERO;
        velocityBefore = Vec3.ZERO;
        velocityAfter = Vec3.ZERO;
        angleDegrees = 0.0;
        appliedAcceleration = 0.0;
        active = false;
        activeBraking = false;
        collision = false;
        activeTicks = 0;
    }

    private static Vec3 horizontal(Vec3 vector) {
        return new Vec3(vector.x, 0.0, vector.z);
    }

    private static Vec3 normalizeHorizontal(Vec3 vector) {
        Vec3 horizontal = horizontal(vector);
        double lengthSqr = horizontal.lengthSqr();
        if (lengthSqr < 1.0e-8) {
            return Vec3.ZERO;
        }
        return horizontal.scale(1.0 / Math.sqrt(lengthSqr));
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
