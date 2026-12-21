package com.kinetica.locomotion.running;

public final class RunningTrajectory {

    // Момент максимального отведения назад.

    public static final double REAR_PEAK = 0.22;

    // Момент прохождения ноги под телом.

    public static final double PASSING = 0.54;

    // Максимальный передний вынос.

    public static final double FRONT_PEAK = 0.82;

    // Максимальное отведение назад в блоках.

    public static final double REAR_DISTANCE = 0.495;

    // Максимальный вынос вперёд.

    public static final double FRONT_DISTANCE = 0.455;

    // Высота заднего выноса.

    public static final double REAR_HEIGHT = 0.235;

    // Высота ноги при прохождении под телом.

    public static final double PASSING_HEIGHT = 0.105;

    // Высота переднего выноса.

    public static final double FRONT_HEIGHT = 0.120;

    private RunningTrajectory() {

    }

    public static double calculateForward(

            double progress,

            double startForward,

            double landingForward,

            double intensity

    ) {

        double t = Math.clamp(

                progress,

                0.0,

                1.0

        );

        double rearDistance = lerp(

                0.365,

                REAR_DISTANCE,

                intensity

        );

        double frontDistance = lerp(

                0.345,

                FRONT_DISTANCE,

                intensity

        );

        // 1. Завершение отталкивания.
        // Нога продолжает уходить назад.

        if (t < REAR_PEAK) {

            double local = t / REAR_PEAK;

            return lerp(

                    startForward,

                    -rearDistance,

                    easeOut(local)

            );

        }

        // 2. Перенос ноги из заднего положения
        // в переднее через область под телом.

        if (t < FRONT_PEAK) {

            double local =

                    (t - REAR_PEAK)

                            / (FRONT_PEAK - REAR_PEAK);

            return lerp(

                    -rearDistance,

                    frontDistance,

                    smoothStep(local)

            );

        }

        // 3. Подготовка к контакту.
        // Нога немного возвращается назад
        // относительно движущегося тела.

        double local =

                (t - FRONT_PEAK)

                        / (1.0 - FRONT_PEAK);

        return lerp(

                frontDistance,

                landingForward,

                smoothStep(local)

        );

    }

    public static double calculateHeight(

            double progress,

            double intensity

    ) {

        double t = Math.clamp(

                progress,

                0.0,

                1.0

        );

        double rearHeight = lerp(

                0.155,

                REAR_HEIGHT,

                intensity

        );

        double passingHeight = lerp(

                0.075,

                PASSING_HEIGHT,

                intensity

        );

        double frontHeight = lerp(

                0.080,

                FRONT_HEIGHT,

                intensity

        );

        // Быстрый подъём задней ноги.

        if (t < REAR_PEAK) {

            double local = t / REAR_PEAK;

            return lerp(

                    0.0,

                    rearHeight,

                    smoothStep(local)

            );

        }

        // Движение ноги под телом.

        if (t < PASSING) {

            double local =

                    (t - REAR_PEAK)

                            / (PASSING - REAR_PEAK);

            return lerp(

                    rearHeight,

                    passingHeight,

                    smoothStep(local)

            );

        }

        // Небольшой дополнительный подъём
        // при выносе ноги вперёд.

        if (t < FRONT_PEAK) {

            double local =

                    (t - PASSING)

                            / (FRONT_PEAK - PASSING);

            return lerp(

                    passingHeight,

                    frontHeight,

                    smoothStep(local)

            );

        }

        // Приземление.

        double local =

                (t - FRONT_PEAK)

                        / (1.0 - FRONT_PEAK);

        return lerp(

                frontHeight,

                0.0,

                smoothStep(local)

        );

    }

    private static double smoothStep(double t) {

        t = Math.clamp(t, 0.0, 1.0);

        return t * t * (3.0 - 2.0 * t);

    }

    private static double easeOut(double t) {

        t = Math.clamp(t, 0.0, 1.0);

        double inverse = 1.0 - t;

        return 1.0 - inverse * inverse;

    }

    private static double lerp(

            double start,

            double end,

            double alpha

    ) {

        return start + (end - start) * alpha;

    }

}