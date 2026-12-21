package com.kinetica.physics.movement;

import net.minecraft.world.phys.Vec3;

/** Immutable debug snapshot of one directional-steering tick. */
public record DirectionalState(
        boolean active,
        boolean activeBraking,
        boolean collision,
        Vec3 desiredDirection,
        Vec3 velocityBefore,
        Vec3 velocityAfter,
        double angleDegrees,
        double appliedAcceleration,
        int activeTicks
) {

    public static final DirectionalState ZERO = new DirectionalState(
            false,
            false,
            false,
            Vec3.ZERO,
            Vec3.ZERO,
            Vec3.ZERO,
            0.0,
            0.0,
            0
    );

    public double getSpeedBefore() {
        return horizontal(velocityBefore).length() * 20.0;
    }

    public double getSpeedAfter() {
        return horizontal(velocityAfter).length() * 20.0;
    }

    private static Vec3 horizontal(Vec3 vector) {
        return new Vec3(vector.x, 0.0, vector.z);
    }
}
