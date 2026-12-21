package com.kinetica.rig;

public final class PlayerDimensions {

    private PlayerDimensions() {}

    // Один пиксель ванильной модели в блоках
    public static final double PIXEL = 1.0 / 16.0;

    // Ноги

    public static final double LEG_LENGTH = 12.0 * PIXEL;

    public static final double LEG_WIDTH = 4.0 * PIXEL;

    public static final double LEG_DEPTH = 4.0 * PIXEL;

    public static final double HIP_OFFSET = 1.9 * PIXEL;

    // Туловище

    public static final double TORSO_HEIGHT = 12.0 * PIXEL;

    public static final double TORSO_WIDTH = 8.0 * PIXEL;

    public static final double TORSO_DEPTH = 4.0 * PIXEL;

    // Голова

    public static final double HEAD_HEIGHT = 8.0 * PIXEL;

    public static final double HEAD_WIDTH = 8.0 * PIXEL;

    public static final double HEAD_DEPTH = 8.0 * PIXEL;

    // Руки

    public static final double ARM_LENGTH = 12.0 * PIXEL;

    public static final double ARM_WIDTH = 4.0 * PIXEL;

    public static final double SHOULDER_OFFSET = 5.0 * PIXEL;

    public static final double SHOULDER_DROP = 2.0 * PIXEL;

    // Начальные параметры физического рига

    public static final double PELVIS_HEIGHT = LEG_LENGTH;

    public static final double NECK_HEIGHT =
            LEG_LENGTH + TORSO_HEIGHT;

    public static final double HEAD_CENTER_HEIGHT =
            NECK_HEIGHT + HEAD_HEIGHT * 0.5;

    public static final double INITIAL_COM_HEIGHT = 1.0;

    // Параметры проверки поверхности

    public static final double GROUND_SEARCH_UP = 0.65;

    public static final double GROUND_SEARCH_DOWN = 1.5;

    public static final double CONTACT_TOLERANCE = 0.015;

    public static final double FOOT_SAMPLE_MARGIN = 0.005;
}