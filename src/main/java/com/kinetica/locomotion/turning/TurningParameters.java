package com.kinetica.locomotion.turning;

public final class TurningParameters {

    // Допустимое скручивание опорной ноги
    // относительно туловища до перестановки.

    public static final double TURN_THRESHOLD = 24.0;

    // Более ранняя перестановка
    // во время движения.

    public static final double MOVING_TURN_THRESHOLD = 32.0;

    // Максимальное отображаемое скручивание
    // ноги относительно модели.

    public static final double MAX_VISUAL_TWIST = 42.0;

    // Продолжительность шага при повороте на месте.

    public static final int TURN_STEP_DURATION = 5;

    // Высота подъёма ноги при повороте.

    public static final double TURN_STEP_HEIGHT = 0.065;

    // Угол, при котором необходимо
    // ускорить перестановку ноги.

    public static final double URGENT_TURN_ANGLE = 55.0;

    // Упреждение направления постановки ноги.

    public static final double TURN_PREDICTION_TICKS = 1.5;

    // Максимальное угловое упреждение.

    public static final double MAX_TURN_PREDICTION = 18.0;

    private TurningParameters() {

    }

}