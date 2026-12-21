package com.kinetica.rig.ik;

public record LegIKResult(

        double pitch,

        double roll,

        double pivotOffsetX,

        double pivotOffsetY,

        double pivotOffsetForward,

        double contactCorrection,

        double horizontalError,

        boolean reachable

) {

    public static final LegIKResult ZERO =
            new LegIKResult(

                    0.0,

                    0.0,

                    0.0,

                    0.0,

                    0.0,

                    0.0,

                    0.0,

                    true

            );

}