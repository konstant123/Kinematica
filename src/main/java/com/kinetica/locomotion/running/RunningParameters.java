package com.kinetica.locomotion.running;

public final class RunningParameters {

    // Скорость входа в полноценный бег.
    // 0.175 блока/тик = 3.5 блока/с.

    public static final double ENTER_SPEED = 0.175;

    // Скорость выхода из бега.
    // 0.145 блока/тик = 2.9 блока/с.

    public static final double EXIT_SPEED = 0.145;

    // Интервал между началом переноса
    // противоположных ног.

    public static final int STEP_INTERVAL = 6;

    // Продолжительность контакта одной ноги.

    public static final int CONTACT_TICKS = 3;

    // Продолжительность фазы полёта.

    public static final int FLIGHT_TICKS =

            STEP_INTERVAL - CONTACT_TICKS;

    // Полный перенос одной ноги.

    public static final int SWING_TICKS =

            STEP_INTERVAL + FLIGHT_TICKS;

    // Максимальная высота переноса ноги.

    public static final double STEP_HEIGHT = 0.215;

    // Минимальная высота при переходе от ходьбы.

    public static final double MIN_STEP_HEIGHT = 0.155;

    // Вынос ноги вперёд перед контактом.

    public static final double LANDING_LEAD_TICKS = 1.5;

    // Максимальный вынос перед телом.

    public static final double MAX_LANDING_LEAD = 0.365;

    // Предел отклонения переносимой ноги
    // относительно её крепления.

    public static final double MAX_SWING_DISTANCE = 0.505;

    // Допустимое боковое отклонение.

    public static final double MAX_SWING_LATERAL = 0.235;

    // Максимальная доля бокового движения.

    public static final double MAX_LATERAL_FRACTION = 0.55;

    // Когда опорная нога близка к пределу,
    // отталкиваемся раньше.

    public static final double PUSH_OFF_DISTANCE = 0.435;

    // Ограничение прогнозирования поворота.

    public static final double MAX_PREDICTED_TURN = 28.0;

    // Минимальное расстояние нижнего центра
// каждой ноги от центральной линии тела.

    public static final double MIN_FOOT_SIDE = 0.120;

// Обычная ширина постановки при беге.

    public static final double RUN_FOOT_SIDE = 0.135;

// Дополнительное разведение ног
// при движении по дуге.

    public static final double TURN_FOOT_SPREAD = 0.035;

// Максимальное удаление нижнего центра
// ноги вбок при беге.

    public static final double MAX_FOOT_SIDE = 0.250;

// Интенсивность боковой коррекции
// переносимой ноги.

    public static final double LATERAL_FOLLOW = 0.65;

    private RunningParameters() {

    }

}