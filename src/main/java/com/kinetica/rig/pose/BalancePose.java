package com.kinetica.rig.pose;

public record BalancePose(

        double pelvisOffsetX,

        double torsoRoll,

        double headRoll,

        double leftArmRoll,

        double rightArmRoll

) {

    public static final BalancePose ZERO =
            new BalancePose(
                    0.0,
                    0.0,
                    0.0,
                    0.0,
                    0.0
            );

    public BalancePose interpolate(
            BalancePose target,
            double alpha
    ) {

        alpha = Math.clamp(alpha, 0.0, 1.0);

        return new BalancePose(

                lerp(
                        pelvisOffsetX,
                        target.pelvisOffsetX,
                        alpha
                ),

                lerp(
                        torsoRoll,
                        target.torsoRoll,
                        alpha
                ),

                lerp(
                        headRoll,
                        target.headRoll,
                        alpha
                ),

                lerp(
                        leftArmRoll,
                        target.leftArmRoll,
                        alpha
                ),

                lerp(
                        rightArmRoll,
                        target.rightArmRoll,
                        alpha
                )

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