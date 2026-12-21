package com.kinetica.rig.ik;

public final class LegGeometry {

    private LegGeometry() {}

    public static final double MODEL_SCALE = 0.9375;

    public static final double PIXEL =
            MODEL_SCALE / 16.0;

    public static final double LENGTH =
            12.0 * PIXEL;

    public static final double WIDTH =
            4.0 * PIXEL;

    public static final double DEPTH =
            4.0 * PIXEL;

    public static final double HALF_WIDTH =
            WIDTH * 0.5;

    public static final double HALF_DEPTH =
            DEPTH * 0.5;

    public static final double HIP_OFFSET =
            1.9 * PIXEL;

    // Максимальные допустимые углы

    public static final double MAX_PITCH =
            Math.toRadians(65.0);

    public static final double MAX_ROLL =
            Math.toRadians(28.0);

    // Ограничение для предотвращения
    // вырожденных положений IK

    public static final double REACH_MARGIN =
            0.0001;

}