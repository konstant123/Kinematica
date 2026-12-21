package com.kinetica.client.animation;

import com.kinetica.math.DampedSpring;

import net.minecraft.world.phys.Vec3;

public final class CorneringController {

    private static final double DT = 1.0 / 20.0;

    // Эффективная гравитация
    // для художественного наклона.

    private static final double GRAVITY = 11.5;

    // Максимальный угол наклона при беге.

    private static final double MAX_RUN_LEAN =

            Math.toRadians(23.0);

    // Максимальный угол наклона при ходьбе.

    private static final double MAX_WALK_LEAN =

            Math.toRadians(7.0);

    private final DampedSpring leanSpring =
            new DampedSpring();

    private Vec3 previousDirection;

    private double smoothedAngularVelocity;

    public void tick(

            Vec3 movement,

            Vec3 left,

            double runWeight

    ) {

        Vec3 horizontal = new Vec3(

                movement.x,

                0.0,

                movement.z

        );

        double speedPerTick =
                horizontal.length();

        if (speedPerTick < 0.025) {

            previousDirection = null;

            smoothedAngularVelocity *= 0.65;

            leanSpring.update(

                    0.0,

                    3.5,

                    DT

            );

            return;

        }

        Vec3 direction = horizontal.normalize();

        if (previousDirection == null) {

            previousDirection = direction;

        }

        double dot = Math.clamp(

                previousDirection.dot(direction),

                -1.0,

                1.0

        );

        // Проекция изменения направления
        // на левую сторону тела.

        double lateralChange =

                direction.subtract(previousDirection)

                        .dot(left);

        double angle = Math.acos(dot);

        // Ограничиваем реакцию на резкую
        // смену направления и сетевые скачки.

        angle = Math.min(

                angle,

                Math.toRadians(18.0)

        );

        double signedAngularVelocity =

                Math.signum(lateralChange)

                        * angle / DT;

        previousDirection = direction;

        smoothedAngularVelocity +=

                (signedAngularVelocity

                        - smoothedAngularVelocity)

                        * 0.38;

        double speedPerSecond =

                speedPerTick * 20.0;

        double acceleration =

                speedPerSecond

                        * smoothedAngularVelocity;

        double physicalLean = Math.atan2(

                acceleration,

                GRAVITY

        );

        double maxLean =

                MAX_WALK_LEAN

                        + (MAX_RUN_LEAN - MAX_WALK_LEAN)

                        * runWeight;

        double movementWeight = Math.clamp(

                speedPerTick / 0.10,

                0.0,

                1.0

        );

        double target = Math.clamp(

                physicalLean,

                -maxLean,

                maxLean

        ) * movementWeight * (2.0 / 3.0);

        leanSpring.update(

                target,

                3.0,

                DT

        );

    }

    public double getLean() {

        return leanSpring.getValue();

    }

    public void reset() {

        previousDirection = null;

        smoothedAngularVelocity = 0.0;

        leanSpring.reset(0.0);

    }

}