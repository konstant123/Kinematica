package com.kinetica.rig.pose;

public record FullBodyPose(

        double stanceWeight,

        double pelvisSide,

        double bodyHeight,

        double bodyPitch,

        double bodyRoll,

        double shoulderYaw,

        double headPitch,

        double headRoll,

        double leftArmPitch,

        double rightArmPitch,

        double armSpread,

        double runWeight

) {

    public static final FullBodyPose ZERO =
            new FullBodyPose(

                    0.0,

                    0.0,

                    0.0,

                    0.0,

                    0.0,

                    0.0,

                    0.0,

                    0.0,

                    0.0,

                    0.0,

                    0.0,

                    0.0

            );

    public FullBodyPose interpolate(

            FullBodyPose target,

            double alpha

    ) {

        return new FullBodyPose(

                lerp(stanceWeight,
                        target.stanceWeight, alpha),

                lerp(pelvisSide,
                        target.pelvisSide, alpha),

                lerp(bodyHeight,
                        target.bodyHeight, alpha),

                lerp(bodyPitch,
                        target.bodyPitch, alpha),

                lerp(bodyRoll,
                        target.bodyRoll, alpha),

                lerp(shoulderYaw,
                        target.shoulderYaw, alpha),

                lerp(headPitch,
                        target.headPitch, alpha),

                lerp(headRoll,
                        target.headRoll, alpha),

                lerp(leftArmPitch,
                        target.leftArmPitch, alpha),

                lerp(rightArmPitch,
                        target.rightArmPitch, alpha),

                lerp(armSpread,
                        target.armSpread, alpha),

                lerp(runWeight,
                        target.runWeight, alpha)

        );

    }

    private static double lerp(

            double start,

            double end,

            double alpha

    ) {

        return start + (end - start) * alpha;

    }

}