package com.kinetica.physics.movement;

public final class MomentumParameters {

    // Физическое время одного игрового тика.

    public static final double DELTA_TIME = 1.0 / 20.0;

    // Скорости в блоках в секунду.

    public static final double WALK_SPEED = 2.0;

    public static final double RUN_SPEED = 4.5;

    // Замедление в блоках в секунду за секунду.

    public static final double WALK_DECELERATION =
            2.0 / 0.30;

    public static final double RUN_DECELERATION =
            7.5;

    // Усиленное торможение при приседании.

    public static final double CROUCH_MULTIPLIER =
            1.0;

    // Не активируем инерцию при совсем
    // небольших перемещениях.

    public static final double MIN_ENTRY_SPEED =
            0.35;

    // Не пытаемся управлять слишком большой
    // скоростью внешнего происхождения.

    public static final double MAX_ENTRY_SPEED =
            4.85;

    // Чувствительность определения ввода.

    public static final double INPUT_THRESHOLD =
            0.001;

    // Допустимое расхождение между ожидаемым
    // и фактическим перемещением за тик.

    public static final double COLLISION_TOLERANCE =
            0.003;

    // Попытка обнаружить посторонние изменения
    // горизонтальной скорости сущности.

    public static final double EXTERNAL_VELOCITY_TOLERANCE =
            0.012;

    // Порог полной остановки.

    public static final double STOP_EPSILON =
            0.0001;

    private MomentumParameters() {

    }

}