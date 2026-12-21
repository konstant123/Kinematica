package com.kinetica.rig.pose;

public record TerrainPose(

        double pelvisOffsetY,

        double leftLegOffsetY,

        double rightLegOffsetY

) {

    public static final TerrainPose ZERO =
            new TerrainPose(
                    0.0,
                    0.0,
                    0.0
            );

    public TerrainPose interpolate(
            TerrainPose target,
            double alpha
    ) {

        alpha = Math.clamp(alpha, 0.0, 1.0);

        return new TerrainPose(

                pelvisOffsetY
                        + (target.pelvisOffsetY
                        - pelvisOffsetY) * alpha,

                leftLegOffsetY
                        + (target.leftLegOffsetY
                        - leftLegOffsetY) * alpha,

                rightLegOffsetY
                        + (target.rightLegOffsetY
                        - rightLegOffsetY) * alpha
        );

    }

}