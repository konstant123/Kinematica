package com.kinetica.physics.movement;

public record AccelerationState(

        boolean active,

        boolean hasInput,

        double drive,

        double progress,

        double initialSpeed,

        double actualSpeed,

        double acceleration,

        int elapsedTicks

) {

    public static final AccelerationState ZERO =

            new AccelerationState(

                    false,

                    false,

                    1.0,

                    0.0,

                    0.0,

                    0.0,

                    0.0,

                    0

            );

}