package com.kinetica.locomotion.movement;

public final class MovementParameters {

    // Стандартная скорость ходьбы Minecraft
    // на обычной поверхности.

    public static final double VANILLA_WALK_SPEED = 4.317;

    // Ванильный множитель спринта.

    public static final double VANILLA_SPRINT_MULTIPLIER = 1.30;

    // Желаемая скорость ходьбы.

    public static final double WALK_SPEED = 2.0;

    // Желаемая скорость бега.

    public static final double RUN_SPEED = 4.5;

    // Время перехода от ходьбы к бегу.
    // В секундах.

    public static final double ACCELERATION_TIME = 0.85;

    // Время перехода от бега к ходьбе.

    public static final double DECELERATION_TIME = 0.65;

    // Продолжительность одного игрового тика.

    public static final double DELTA_TIME = 1.0 / 20.0;

    // Точность обновления модификатора.

    public static final double MODIFIER_EPSILON = 0.00001;

    private MovementParameters() {

    }

}