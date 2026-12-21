package com.kinetica.physics.movement;

/** Parameters for steering the horizontal velocity toward the movement input. */
public final class DirectionalParameters {

    public static final double WALK_TURN_ACCELERATION = 10.0;

    public static final double RUN_TURN_ACCELERATION = 13.5;

    public static final double WALK_ACTIVE_BRAKING = 12.0;

    public static final double RUN_ACTIVE_BRAKING = 13.5;

    public static final double TURN_ACTIVATION_ANGLE_DEGREES = 20.0;

    public static final double ACTIVE_BRAKING_ANGLE_DEGREES = 150.0;

    public static final double MIN_SPEED = 0.05;

    private DirectionalParameters() {
    }
}
