package com.kinetica.locomotion.braking;

public final class BrakingParameters {

    // Минимальная скорость до начала остановки.

    public static final double MIN_ENTRY_SPEED = 0.055;

    // Максимальная доля скорости, оставшаяся
    // после резкого торможения.

    public static final double ENTRY_SPEED_RATIO = 0.78;

    // Скорость полноценного бега.

    public static final double RUN_SPEED = 0.225;

    // Скорость обычной ходьбы.

    public static final double WALK_SPEED = 0.10;

    // Повторное ускорение прерывает торможение.

    public static final double RESUME_ACCELERATION = 0.008;

    public static final double RESUME_SPEED = 0.035;

    // Вынос тормозящей ноги вперёд.

    public static final double WALK_BRAKE_LEAD = 0.115;

    public static final double RUN_BRAKE_LEAD = 0.255;

    // Остаточный вынос второй ноги.

    public static final double WALK_RECOVERY_LEAD = 0.012;

    public static final double RUN_RECOVERY_LEAD = 0.035;

    // Высота первого тормозящего шага.

    public static final double WALK_BRAKE_HEIGHT = 0.055;

    public static final double RUN_BRAKE_HEIGHT = 0.130;

    // Высота стабилизирующего шага.

    public static final double WALK_RECOVERY_HEIGHT = 0.025;

    public static final double RUN_RECOVERY_HEIGHT = 0.065;

    // Высота последнего короткого шага.

    public static final double SETTLE_HEIGHT = 0.026;

    // Продолжительность шагов в тиках.

    public static final int BRAKE_DURATION = 5;

    public static final int RECOVERY_DURATION = 4;

    public static final int SETTLE_DURATION = 4;

    // Если нога уже почти находится
    // в требуемой позиции, шаг не нужен.

    public static final double MIN_STEP_DISTANCE = 0.035;

    // Максимальная продолжительность режима
    // торможения, защита от зависания.

    public static final int MAX_BRAKING_TICKS = 24;

    private BrakingParameters() {

    }

}