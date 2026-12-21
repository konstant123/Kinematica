package com.kinetica.math;

public final class DampedSpring {

    private double value;

    private double velocity;

    public DampedSpring() {

        this(0.0);

    }

    public DampedSpring(double initialValue) {

        this.value = initialValue;
        this.velocity = 0.0;

    }

    public void update(
            double target,
            double frequency,
            double deltaTime
    ) {

        if (deltaTime <= 0.0) {
            return;
        }

        double omega = 2.0 * Math.PI * frequency;

        double displacement = value - target;

        double coefficient =
                velocity + omega * displacement;

        double decay =
                Math.exp(-omega * deltaTime);

        value = target
                + (displacement
                + coefficient * deltaTime)
                * decay;

        velocity = (
                velocity
                        - omega * coefficient * deltaTime
        ) * decay;

    }

    public void reset(double newValue) {

        value = newValue;

        velocity = 0.0;

    }

    public double getValue() {

        return value;

    }

    public double getVelocity() {

        return velocity;

    }

}