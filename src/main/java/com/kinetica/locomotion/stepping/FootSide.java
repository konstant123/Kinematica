package com.kinetica.locomotion.stepping;

public enum FootSide {

    LEFT(1.0),

    RIGHT(-1.0);

    private final double sign;

    FootSide(double sign) {

        this.sign = sign;

    }

    public double sign() {

        return sign;

    }

    public FootSide opposite() {

        return this == LEFT

                ? RIGHT

                : LEFT;

    }

}