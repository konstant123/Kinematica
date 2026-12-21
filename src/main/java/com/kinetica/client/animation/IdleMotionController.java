package com.kinetica.client.animation;

import com.kinetica.math.DampedSpring;

import net.minecraft.util.RandomSource;

public final class IdleMotionController {

    private static final double DT = 1.0 / 20.0;

    private final RandomSource random =
            RandomSource.create();

    private final DampedSpring weightSpring =
            new DampedSpring();

    private final DampedSpring breathingSpring =
            new DampedSpring();

    private int standingTicks;

    private int nextShiftTicks;

    private double targetWeight;

    private double breathingTime;

    public void tick(boolean standing) {

        breathingTime += DT;

        if (standing) {

            standingTicks++;

            if (standingTicks == 1) {

                nextShiftTicks =
                        12 + random.nextInt(18);

            }

            nextShiftTicks--;

            if (nextShiftTicks <= 0) {

                chooseNextWeight();

            }

        } else {

            standingTicks = 0;

            targetWeight = 0.0;

        }

        // Медленный перенос веса в покое.
        // Быстрое освобождение при начале движения.

        double weightFrequency = standing

                ? 0.78

                : 4.0;

        weightSpring.update(

                targetWeight,

                weightFrequency,

                DT

        );

        // Медленное и слегка неравномерное дыхание.

        double breathing =

                Math.sin(breathingTime * 1.65)

                        * 0.78

                        + Math.sin(breathingTime * 0.73)

                        * 0.22;

        breathingSpring.update(

                standing ? breathing : 0.0,

                1.8,

                DT

        );

    }

    private void chooseNextWeight() {

        double magnitude =

                0.60 + random.nextDouble() * 0.40;

        if (Math.abs(targetWeight) < 0.1) {

            targetWeight = random.nextBoolean()

                    ? magnitude

                    : -magnitude;

        } else {

            targetWeight =

                    -Math.signum(targetWeight)

                            * magnitude;

        }

        // Следующее изменение основной опоры
        // через 45–75 секунд.

        nextShiftTicks =

                900 + random.nextInt(601);

    }

    public double getWeight() {

        return weightSpring.getValue();

    }

    public double getBreathing() {

        return breathingSpring.getValue();

    }

    public void reset() {

        standingTicks = 0;

        nextShiftTicks = 0;

        targetWeight = 0.0;

        breathingTime = 0.0;

        weightSpring.reset(0.0);

        breathingSpring.reset(0.0);

    }

}