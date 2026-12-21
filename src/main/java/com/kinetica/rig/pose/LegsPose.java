package com.kinetica.rig.pose;

import com.kinetica.rig.ik.LegIKResult;

public record LegsPose(

        LegIKResult leftLeg,

        LegIKResult rightLeg

) {

    public static final LegsPose ZERO =
            new LegsPose(

                    LegIKResult.ZERO,

                    LegIKResult.ZERO

            );

}