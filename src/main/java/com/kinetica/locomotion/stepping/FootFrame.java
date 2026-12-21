package com.kinetica.locomotion.stepping;

import net.minecraft.world.phys.Vec3;

public record FootFrame(

        FootPhase phase,

        Vec3 position,

        Vec3 plantedPosition,

        Vec3 stepStart,

        Vec3 stepTarget,

        double progress,

        double stepHeight

) {

    public FootFrame interpolate(

            FootFrame next,

            double alpha

    ) {

        return interpolate(

                next,

                alpha,

                false

        );

    }

    public FootFrame interpolate(

            FootFrame next,

            double alpha,

            boolean useActualHeight

    ) {

        alpha = Math.clamp(alpha, 0.0, 1.0);

        if (alpha <= 0.0) {
            return this;
        }

        if (alpha >= 1.0) {
            return next;
        }

        boolean previousSwinging =
                phase == FootPhase.SWINGING;

        boolean nextSwinging =
                next.phase == FootPhase.SWINGING;

        if (!previousSwinging && !nextSwinging) {

            return new FootFrame(

                    next.phase,

                    position.lerp(next.position, alpha),

                    next.plantedPosition,

                    next.stepStart,

                    next.stepTarget,

                    next.progress,

                    next.stepHeight

            );

        }

        Vec3 start = previousSwinging

                ? stepStart

                : next.stepStart;

        Vec3 target = nextSwinging

                ? next.stepTarget

                : next.position;

        double height = previousSwinging

                ? stepHeight

                : next.stepHeight;

        double from = previousSwinging

                ? progress

                : 0.0;

        double to = nextSwinging

                ? next.progress

                : 1.0;

        double t = from + (to - from) * alpha;

        // Интерполяция между фактическими
        // позициями на соседних тиках.

        double curveFrom = smoothStep(from);

        double curveTo = smoothStep(to);

        double curveNow = smoothStep(t);

        double curveRange = curveTo - curveFrom;

        double localAlpha = curveRange > 0.000001

                ? (curveNow - curveFrom) / curveRange

                : alpha;

        localAlpha = Math.clamp(
                localAlpha,
                0.0,
                1.0
        );

        Vec3 horizontal = position.lerp(

                next.position,

                localAlpha

        );

        Vec3 arc = calculateStepPosition(

                start,

                target,

                t,

                height

        );

        double interpolatedHeight;

        if (useActualHeight) {

            interpolatedHeight =

                    position.y

                            + (next.position.y - position.y)

                            * alpha;

        } else {

            interpolatedHeight = arc.y;

        }

        Vec3 interpolatedPosition = new Vec3(

                horizontal.x,

                interpolatedHeight,

                horizontal.z

        );

        return new FootFrame(

                FootPhase.SWINGING,

                interpolatedPosition,

                plantedPosition,

                start,

                target,

                t,

                height

        );

    }

    public static Vec3 calculateStepPosition(

            Vec3 start,

            Vec3 target,

            double progress,

            double height

    ) {

        double t = Math.clamp(

                progress,

                0.0,

                1.0

        );

        double horizontalProgress =
                smoothStep(t);

        Vec3 horizontalPosition = start.lerp(

                target,

                horizontalProgress

        );

        double liftProgress =

                t + 0.45 * t * (1.0 - t);

        double lift =

                16.0

                        * liftProgress

                        * liftProgress

                        * (1.0 - liftProgress)

                        * (1.0 - liftProgress);

        return horizontalPosition.add(

                0.0,

                lift * height,

                0.0

        );

    }

    public double contactWeight() {

        if (phase == FootPhase.PLANTED) {

            return 1.0;

        }

        if (phase != FootPhase.SWINGING) {

            return 0.0;

        }

        double edgeDistance = Math.min(

                progress,

                1.0 - progress

        );

        return Math.clamp(

                1.0 - edgeDistance / 0.15,

                0.0,

                1.0

        );

    }

    private static double smoothStep(double t) {

        return t * t * (3.0 - 2.0 * t);

    }

}