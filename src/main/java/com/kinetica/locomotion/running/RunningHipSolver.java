package com.kinetica.locomotion.running;

import com.kinetica.locomotion.stepping.FootFrame;
import com.kinetica.locomotion.stepping.FootPhase;

import com.kinetica.rig.ik.LegGeometry;

public final class RunningHipSolver {

    // При отведении ноги назад её верхнее
    // крепление немного уходит внутрь туловища.

    private static final double REAR_TUCK =

            0.35 * LegGeometry.PIXEL;

    // Максимальный вынос бедра вперёд.

    private static final double FRONT_OFFSET =

            0.95 * LegGeometry.PIXEL;

    private RunningHipSolver() {

    }

    public static double calculateForwardOffset(

            FootFrame foot,

            double runWeight

    ) {

        if (foot.phase() != FootPhase.SWINGING) {

            return 0.0;

        }

        double t = Math.clamp(

                foot.progress(),

                0.0,

                1.0

        );

        double offset;

        // Завершение отталкивания.
        // Нижний конец ноги уходит назад,
        // а крепление остаётся ближе к туловищу.

        if (t < 0.22) {

            double local = t / 0.22;

            offset = lerp(

                    0.0,

                    REAR_TUCK,

                    smoothStep(local)

            );

        }

        // Активный вынос бедра вперёд.

        else if (t < 0.68) {

            double local =

                    (t - 0.22) / 0.46;

            offset = lerp(

                    REAR_TUCK,

                    FRONT_OFFSET,

                    smoothStep(local)

            );

        }

        // Возвращение крепления
        // перед контактом с землёй.

        else {

            double local =

                    (t - 0.68) / 0.32;

            offset = lerp(

                    FRONT_OFFSET,

                    0.0,

                    smoothStep(local)

            );

        }

        return offset * Math.clamp(

                runWeight,

                0.0,

                1.0

        );

    }

    private static double smoothStep(double t) {

        t = Math.clamp(t, 0.0, 1.0);

        return t * t * (3.0 - 2.0 * t);

    }

    private static double lerp(

            double start,

            double end,

            double alpha

    ) {

        return start + (end - start) * alpha;

    }

}