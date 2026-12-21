package com.kinetica.rig.ik;

import net.minecraft.world.phys.Vec3;

import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class LegShapeSolver {

    private LegShapeSolver() {

    }

    // Старый вариант вызова сохраняем
    // для обратной совместимости.

    public static LegShape calculate(

            Vec3 nominalFootCenter,

            Vec3 left,

            Vec3 forward,

            LegIKResult result

    ) {

        return calculate(

                nominalFootCenter,

                left,

                forward,

                result,

                0.0

        );

    }

    // Новый вариант с независимым
    // вращением ноги.

    public static LegShape calculate(

            Vec3 nominalFootCenter,

            Vec3 left,

            Vec3 forward,

            LegIKResult result,

            double twist

    ) {

        Quaternionf rotation =

                LegRotationSolver.calculateRotation(

                        result.pitch(),

                        result.roll(),

                        twist

                );

        double heightCorrection =

                LegRotationSolver.calculateHeightCorrection(

                        result.pitch(),

                        result.roll(),

                        twist

                );

        // Мировая позиция верхнего крепления ноги.

        Vec3 pivot = nominalFootCenter

                .add(

                        left.scale(

                                result.pivotOffsetX()

                        )

                )

                .add(

                        forward.scale(

                                result.pivotOffsetForward()

                        )

                )

                .add(

                        0.0,

                        LegGeometry.LENGTH

                                + result.pivotOffsetY()

                                + heightCorrection,

                        0.0

                );

        double halfWidth =
                LegGeometry.HALF_WIDTH;

        double halfDepth =
                LegGeometry.HALF_DEPTH;

        double length =
                LegGeometry.LENGTH;

        Vec3[] corners = new Vec3[8];

        // Верхняя грань.

        corners[0] = transform(

                pivot, left, forward, rotation,

                -halfWidth, 0.0, -halfDepth

        );

        corners[1] = transform(

                pivot, left, forward, rotation,

                halfWidth, 0.0, -halfDepth

        );

        corners[2] = transform(

                pivot, left, forward, rotation,

                halfWidth, 0.0, halfDepth

        );

        corners[3] = transform(

                pivot, left, forward, rotation,

                -halfWidth, 0.0, halfDepth

        );

        // Нижняя грань.

        corners[4] = transform(

                pivot, left, forward, rotation,

                -halfWidth, length, -halfDepth

        );

        corners[5] = transform(

                pivot, left, forward, rotation,

                halfWidth, length, -halfDepth

        );

        corners[6] = transform(

                pivot, left, forward, rotation,

                halfWidth, length, halfDepth

        );

        corners[7] = transform(

                pivot, left, forward, rotation,

                -halfWidth, length, halfDepth

        );

        Vec3 bottomCenter = transform(

                pivot,

                left,

                forward,

                rotation,

                0.0,

                length,

                0.0

        );

        Vec3 lowestCorner = corners[0];

        for (Vec3 corner : corners) {

            if (corner.y < lowestCorner.y) {

                lowestCorner = corner;

            }

        }

        return new LegShape(

                pivot,

                bottomCenter,

                corners,

                lowestCorner

        );

    }

    private static Vec3 transform(

            Vec3 pivot,

            Vec3 left,

            Vec3 forward,

            Quaternionf rotation,

            double x,

            double y,

            double z

    ) {

        Vector3f local = new Vector3f(

                (float) x,

                (float) y,

                (float) z

        );

        rotation.transform(local);

        return pivot

                .add(left.scale(local.x))

                .add(forward.scale(-local.z))

                .add(0.0, -local.y, 0.0);

    }

}