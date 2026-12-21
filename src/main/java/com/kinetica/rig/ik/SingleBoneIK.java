package com.kinetica.rig.ik;

public final class SingleBoneIK {

    private SingleBoneIK() {}

    public static LegIKResult solve(

            double hipSideOffset,

            double hipForwardOffset,

            double footSideOffset,

            double footForwardOffset,

            double footHeightOffset

    ) {

        double length = LegGeometry.LENGTH;

        // Желаемое горизонтальное смещение
        // центра нижней грани относительно бедра

        double desiredSide =
                footSideOffset - hipSideOffset;

        double desiredForward =
                footForwardOffset - hipForwardOffset;

        double maxReach =
                length - LegGeometry.REACH_MARGIN;

        // ------------------------------
        // Вращение вперёд / назад
        // ------------------------------

        double forwardClamped = Math.clamp(

                desiredForward,

                -maxReach,

                maxReach
        );

        // В модели Minecraft вперёд соответствует -Z

        double pitch = -Math.asin(
                forwardClamped / length
        );

        pitch = Math.clamp(

                pitch,

                -LegGeometry.MAX_PITCH,

                LegGeometry.MAX_PITCH
        );

        double cosPitch = Math.cos(pitch);

        double sinPitch = Math.sin(pitch);

        // ------------------------------
        // Боковое вращение
        // ------------------------------

        double availableSideLength =
                length * cosPitch;

        double sideLimit = Math.max(

                0.0001,

                availableSideLength
                        - LegGeometry.REACH_MARGIN
        );

        double sideClamped = Math.clamp(

                desiredSide,

                -sideLimit,

                sideLimit
        );

        double roll = -Math.asin(

                sideClamped / availableSideLength
        );

        roll = Math.clamp(

                roll,

                -LegGeometry.MAX_ROLL,

                LegGeometry.MAX_ROLL
        );

        double cosRoll = Math.cos(roll);

        double sinRoll = Math.sin(roll);

        // ------------------------------
        // Фактически достигнутая позиция
        // ------------------------------

        double actualSide =
                -length * cosPitch * sinRoll;

        double actualForward =
                -length * sinPitch;

        double sideError =
                desiredSide - actualSide;

        double forwardError =
                desiredForward - actualForward;

        double horizontalError = Math.sqrt(

                sideError * sideError
                        + forwardError * forwardError
        );

        // ------------------------------
        // Геометрическая компенсация
        // ------------------------------

        double verticalLength =
                length * cosPitch * cosRoll;

        double widthContribution =
                LegGeometry.HALF_WIDTH
                        * Math.abs(sinRoll);

        double depthContribution =
                LegGeometry.HALF_DEPTH
                        * Math.abs(sinPitch * cosRoll);

        double lowestPointDistance =

                verticalLength
                        + widthContribution
                        + depthContribution;

        double contactCorrection =
                lowestPointDistance - length;

        double pivotOffsetY =
                footHeightOffset + contactCorrection;

        // Допустимая погрешность — 1 миллиблок

        boolean reachable =
                horizontalError < 0.001;

        return new LegIKResult(

                pitch,

                roll,

                hipSideOffset,

                pivotOffsetY,

                hipForwardOffset,

                contactCorrection,

                horizontalError,

                reachable

        );

    }

}