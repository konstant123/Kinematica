package com.kinetica.physics.movement;

public final class AccelerationParameters {

    // Продолжительность начального
    // нарастания управляющего воздействия.

    public static final int START_DURATION_TICKS = 6;

    // Начальная доля силы движения.

    public static final double INITIAL_DRIVE = 0.45;

    // Скорость, при которой повторное начало
    // движения уже не требует разгона с нуля.

    public static final double RESUME_SPEED = 2.0;

    // Минимальное управляющее воздействие.

    public static final double INPUT_THRESHOLD = 0.001;

    // Скорость ниже этого значения
    // считается практически нулевой.

    public static final double STATIONARY_SPEED = 0.05;

    // Количество тиков неподвижности у стены,
    // после которых разгон подготавливается заново.

    public static final int BLOCKED_RESET_TICKS = 4;

    private AccelerationParameters() {

    }

}