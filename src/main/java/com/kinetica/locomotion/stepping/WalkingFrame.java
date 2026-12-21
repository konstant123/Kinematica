package com.kinetica.locomotion.stepping;

public record WalkingFrame(

        FootFrame leftFoot,

        FootFrame rightFoot

) {

    public WalkingFrame interpolate(

            WalkingFrame next,

            double alpha

    ) {

        return interpolate(

                next,

                alpha,

                false

        );

    }

    public WalkingFrame interpolate(

            WalkingFrame next,

            double alpha,

            boolean running

    ) {

        return new WalkingFrame(

                leftFoot.interpolate(

                        next.leftFoot,

                        alpha,

                        running

                ),

                rightFoot.interpolate(

                        next.rightFoot,

                        alpha,

                        running

                )

        );

    }

}