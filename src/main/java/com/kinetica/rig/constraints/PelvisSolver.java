package com.kinetica.rig.constraints;

import com.kinetica.physics.contact.FootContact;

import com.kinetica.rig.RigSnapshot;

import com.kinetica.rig.pose.TerrainPose;

public final class PelvisSolver {

    private PelvisSolver() {}

    public static final double MAX_STEP_DOWN = 0.52;

    public static final double MAX_STEP_UP = 0.52;

    public static final double MAX_HEIGHT_DIFFERENCE = 0.52;

    public static final double MIN_SUPPORT_RATIO = 0.20;

    public static TerrainPose solve(
            RigSnapshot rig
    ) {

        double rootY = rig.root().y;

        double leftOffset = getFootOffset(
                rig.leftFoot(),
                rootY
        );

        double rightOffset = getFootOffset(
                rig.rightFoot(),
                rootY
        );

        // Обе ноги потеряли доступную опору

        if (!Double.isFinite(leftOffset)
                && !Double.isFinite(rightOffset)) {

            return TerrainPose.ZERO;

        }

        // Перепад слишком большой:
        // используем более близкую к основанию поверхность

        if (Double.isFinite(leftOffset)
                && Double.isFinite(rightOffset)) {

            double difference =
                    Math.abs(leftOffset - rightOffset);

            if (difference > MAX_HEIGHT_DIFFERENCE) {

                if (Math.abs(leftOffset)
                        > Math.abs(rightOffset)) {

                    leftOffset = Double.NaN;

                } else {

                    rightOffset = Double.NaN;

                }
            }
        }

        // Пока свободная нога сохраняет
        // нейтральное положение относительно основания

        if (!Double.isFinite(leftOffset)) {

            leftOffset = 0.0;

        }

        if (!Double.isFinite(rightOffset)) {

            rightOffset = 0.0;

        }

        // Туловище опускается до уровня
        // наиболее низкой доступной ноги

        double pelvisOffset = Math.min(
                0.0,
                Math.min(leftOffset, rightOffset)
        );

        pelvisOffset = Math.clamp(
                pelvisOffset,
                -MAX_STEP_DOWN,
                0.0
        );

        return new TerrainPose(
                pelvisOffset,
                leftOffset,
                rightOffset
        );

    }

    private static double getFootOffset(
            FootContact foot,
            double rootY
    ) {

        if (!foot.hasSupport()) {

            return Double.NaN;

        }

        if (foot.supportRatio() < MIN_SUPPORT_RATIO) {

            return Double.NaN;

        }

        double offset =
                foot.supportHeight() - rootY;

        if (offset < -MAX_STEP_DOWN) {

            return Double.NaN;

        }

        if (offset > MAX_STEP_UP) {

            return Double.NaN;

        }

        return offset;

    }

}