package com.kinetica.locomotion.gait;

public final class GaitAnalyzer {

    private GaitAnalyzer() {

    }

    public static GaitProfile analyze(

            double speedPerTick,

            double lateralFraction

    ) {

        double speed = Math.max(

                0.0,

                speedPerTick

        );

        double lateral = clamp(

                Math.abs(lateralFraction),

                0.0,

                1.0

        );

        // Состояние покоя.

        if (speed < 0.003) {

            return new GaitProfile(

                    GaitType.IDLE,

                    speed,

                    5,

                    0.055,

                    0.055,

                    0.0,

                    0.0,

                    0.55

            );

        }

        // Нормализованная скорость
        // относительно обычной ходьбы.

        double walkFactor = clamp(

                speed / 0.10,

                0.0,

                1.0

        );

        // Прогресс между ходьбой и бегом.
        // Рассчитывается по реальному движению.

        double runFactor = clamp(

                (speed - 0.10) / 0.125,

                0.0,

                1.0

        );

        GaitType type;

        int duration;

        if (speed < 0.035) {

            type = GaitType.SLOW_WALK;

            duration = 8;

        } else if (speed < 0.075) {

            type = GaitType.SLOW_WALK;

            duration = 7;

        } else if (speed < 0.115) {

            type = GaitType.WALK;

            duration = 7;

        } else if (speed < 0.140) {

            type = GaitType.WALK;

            duration = 6;

        } else if (speed < 0.175) {

            type = GaitType.FAST_WALK;

            duration = 5;

        } else if (speed < 0.205) {

            type = GaitType.FAST_WALK;

            duration = 4;

        } else {

            type = GaitType.RUN;

            duration = 4;

        }

        // Высота шага.

        double walkHeight = lerp(

                0.045,

                0.085,

                walkFactor

        );

        double stepHeight = lerp(

                walkHeight,

                0.125,

                runFactor

        );

        // Порог начала следующего шага.

        double stepThreshold = lerp(

                0.085,

                0.115,

                walkFactor

        );

        // Боковые движения пока требуют
        // сокращённой продолжительности шага.

        if (lateral > 0.65) {

            if (speed > 0.105) {

                duration = 1;

            } else if (speed > 0.065) {

                duration = 2;

            } else {

                duration = Math.min(duration, 4);

            }

            stepHeight *= 0.80;

        } else if (lateral > 0.20) {

            duration = Math.min(duration, 3);

            stepHeight *= 0.90;

        }

        // Предсказание позиции тела.

        double predictionTicks =
                duration * 1.5;

        // Максимальное расстояние предсказания.

        double maxPrediction = lerp(

                0.30,

                1.10,

                walkFactor

        );

        maxPrediction = lerp(

                maxPrediction,

                1.40,

                runFactor

        );

        // Ограничение боковых шагов.

        maxPrediction *= 1.0 - lateral * 0.60;

        // Предельное удаление ноги.

        double maxFootDistance = 0.55;

        return new GaitProfile(

                type,

                speed,

                duration,

                stepHeight,

                stepThreshold,

                predictionTicks,

                maxPrediction,

                maxFootDistance

        );

    }

    private static double lerp(

            double start,

            double end,

            double alpha

    ) {

        return start + (end - start) * alpha;

    }

    private static double clamp(

            double value,

            double min,

            double max

    ) {

        return Math.max(

                min,

                Math.min(max, value)

        );

    }

}