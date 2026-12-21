package com.kinetica.locomotion.stepping;

public final class StepParameters {

    private StepParameters() {}

    // Поддерживаем обычную скорость ходьбы.
    // Спринт пока отключён отдельно.

    public static final double MAX_SPEED = 0.245;

    // Допустимый перепад высоты поверхности

    public static final double SURFACE_TOLERANCE = 0.025;

    // Максимальное изменение высоты игрока за тик

    public static final double MAX_VERTICAL_MOVEMENT = 0.035;

    // Максимальное изменение ориентации тела
    // относительно начальной постановки ног

    public static final double MAX_YAW_CHANGE = 55.0;

    // Порог остановки

    public static final double STOP_SPEED = 0.003;

    // Расстояние, при котором необходим
    // корректирующий шаг после остановки

    public static final double SETTLE_THRESHOLD = 0.055;

    // Максимальное боковое отклонение
    // относительно номинального положения ноги

    public static final double MAX_LATERAL_ERROR = 0.305;

    // Расстояние между центрами ног,
    // ниже которого начинается риск пересечения

    public static final double MIN_STANCE_WIDTH = 0.165;

    // Размер короткого шага

    public static final double SHORT_STEP_LENGTH = 0.22;

}