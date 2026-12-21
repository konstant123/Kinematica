package com.kinetica.rig.stance;

import com.kinetica.rig.ik.LegGeometry;

public final class StanceParameters {

    // Верхний промежуток между ногами.

    public static final double HIP_GAP_PIXELS = 0.30;

    // Нижний промежуток между ногами.

    public static final double FOOT_GAP_PIXELS = 1.80;

    public static final double HALF_LEG_WIDTH_PIXELS = 2.0;

    public static final double IDLE_HIP_OFFSET =

            (HALF_LEG_WIDTH_PIXELS

                    + HIP_GAP_PIXELS * 0.5)

                    * LegGeometry.PIXEL;

    public static final double IDLE_FOOT_OFFSET =

            (HALF_LEG_WIDTH_PIXELS

                    + FOOT_GAP_PIXELS * 0.5)

                    * LegGeometry.PIXEL;

    public static final double HIP_ADJUSTMENT =

            IDLE_HIP_OFFSET

                    - LegGeometry.HIP_OFFSET;

    public static final double FOOT_ADJUSTMENT =

            IDLE_FOOT_OFFSET

                    - LegGeometry.HIP_OFFSET;

    // Основной разворот ног.

    public static final double FOOT_YAW =
            Math.toRadians(12.0);

    // Дополнительный разворот
    // при изменении опорной ноги.

    public static final double FOOT_YAW_VARIATION =
            Math.toRadians(3.0);

    // Расслабленное положение рук.

    public static final double ARM_ROLL =
            Math.toRadians(4.0);

    public static final double ARM_YAW =
            Math.toRadians(7.0);

    public static final double ARM_PITCH =
            Math.toRadians(-4.0);

    // Максимальный перенос веса
    // в состоянии покоя.

    public static final double IDLE_WEIGHT_SHIFT =
            0.028;

    // Амплитуда дыхания в блоках.

    public static final double BREATH_HEIGHT =
            0.006;

    private StanceParameters() {

    }

}