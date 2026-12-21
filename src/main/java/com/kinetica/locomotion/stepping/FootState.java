package com.kinetica.locomotion.stepping;

import net.minecraft.world.phys.Vec3;

public final class FootState {

    private final FootSide side;

    private FootPhase phase =
            FootPhase.UNINITIALIZED;

    private Vec3 position = Vec3.ZERO;

    private Vec3 plantedPosition = Vec3.ZERO;

    private Vec3 stepStart = Vec3.ZERO;

    private Vec3 stepTarget = Vec3.ZERO;

    private int elapsedTicks;

    private int durationTicks;

    private double stepHeight;

    public FootState(FootSide side) {

        this.side = side;

    }

    public void plant(Vec3 worldPosition) {

        phase = FootPhase.PLANTED;

        position = worldPosition;

        plantedPosition = worldPosition;

        stepStart = worldPosition;

        stepTarget = worldPosition;

        elapsedTicks = 0;

        durationTicks = 0;

        stepHeight = 0.0;

    }

    public void startStep(

            Vec3 destination,

            int duration,

            double height

    ) {

        if (phase != FootPhase.PLANTED) {

            return;

        }

        phase = FootPhase.SWINGING;

        stepStart = position;

        stepTarget = destination;

        elapsedTicks = 0;

        durationTicks = Math.max(1, duration);

        stepHeight = height;

    }

    public void tick() {

        if (phase != FootPhase.SWINGING) {

            return;

        }

        elapsedTicks++;

        double progress = getProgress();

        position = FootFrame.calculateStepPosition(

                stepStart,

                stepTarget,

                progress,

                stepHeight

        );

        if (progress >= 1.0) {

            position = stepTarget;

            plantedPosition = stepTarget;

            phase = FootPhase.PLANTED;

        }

    }

    public double getProgress() {

        if (durationTicks <= 0) {

            return 0.0;

        }

        return Math.clamp(

                elapsedTicks / (double) durationTicks,

                0.0,

                1.0

        );

    }

    public double horizontalDistanceTo(
            Vec3 target
    ) {

        double dx = position.x - target.x;

        double dz = position.z - target.z;

        return Math.sqrt(

                dx * dx + dz * dz

        );

    }

    public FootFrame snapshot() {

        return new FootFrame(

                phase,

                position,

                plantedPosition,

                stepStart,

                stepTarget,

                getProgress(),

                stepHeight

        );

    }

    public void reset() {

        phase = FootPhase.UNINITIALIZED;

        position = Vec3.ZERO;

        plantedPosition = Vec3.ZERO;

        stepStart = Vec3.ZERO;

        stepTarget = Vec3.ZERO;

        elapsedTicks = 0;

        durationTicks = 0;

        stepHeight = 0.0;

    }

    public FootSide getSide() {

        return side;

    }

    public FootPhase getPhase() {

        return phase;

    }

    public Vec3 getPosition() {

        return position;

    }

    public Vec3 getPlantedPosition() {

        return plantedPosition;

    }

    public Vec3 getStepTarget() {

        return stepTarget;

    }

    public boolean isPlanted() {

        return phase == FootPhase.PLANTED;

    }

    public boolean isSwinging() {

        return phase == FootPhase.SWINGING;

    }

    public int getRemainingTicks() {

        if (!isSwinging()) {
            return 0;
        }

        return Math.max(
                0,
                durationTicks - elapsedTicks
        );

    }

    public int getStepDuration() {

        return durationTicks;

    }

    public void tickAdaptive(
            Vec3 newTarget,
            boolean finishEarly
    ) {

        if (!isSwinging()) {

            tick();

            return;

        }

        Vec3 oldPosition = position;

        double oldProgress = getProgress();

        stepTarget = newTarget;

        if (finishEarly
                || elapsedTicks + 1 >= durationTicks) {

            plant(newTarget);

            return;

        }

        elapsedTicks++;

        double newProgress = getProgress();

        // Определяем, какую долю оставшегося
        // пути нога должна пройти за этот тик.

        double oldCurve = smoothStep(oldProgress);

        double newCurve = smoothStep(newProgress);

        double remainingCurve =
                Math.max(0.000001, 1.0 - oldCurve);

        double advance = Math.clamp(

                (newCurve - oldCurve) / remainingCurve,

                0.0,

                1.0

        );

        // Горизонтальное положение рассчитывается
        // от фактической текущей позиции ноги.

        Vec3 horizontal = oldPosition.lerp(

                newTarget,

                advance

        );

        // Вертикальную дугу сохраняем.

        Vec3 arc = FootFrame.calculateStepPosition(

                stepStart,

                stepTarget,

                newProgress,

                stepHeight

        );

        position = new Vec3(

                horizontal.x,

                arc.y,

                horizontal.z

        );

    }

    private static double smoothStep(double t) {

        return t * t * (3.0 - 2.0 * t);

    }

    public void setSwingPosition(Vec3 newPosition) {

        if (!isSwinging()) {

            return;

        }

        position = newPosition;

    }

    // Продолжение уже начатого переноса
    // с переходом на тормозящую траекторию.

    public void beginRecovery(

            Vec3 destination,

            int duration

    ) {

        if (!isSwinging()) {

            return;

        }

        stepStart = position;

        stepTarget = destination;

        elapsedTicks = 0;

        durationTicks = Math.max(2, duration);

        // Нога уже находится в воздухе.
        // Повторно поднимать её не требуется.

        stepHeight = 0.0;

    }

    // Завершение переноса из фактической
    // пространственной позиции ноги.

    public void tickRecovery(Vec3 destination) {

        if (!isSwinging()) {

            return;

        }

        Vec3 oldPosition = position;

        double oldProgress = getProgress();

        stepTarget = destination;

        elapsedTicks++;

        if (elapsedTicks >= durationTicks) {

            plant(destination);

            return;

        }

        double newProgress = getProgress();

        double oldCurve = smoothStep(oldProgress);

        double newCurve = smoothStep(newProgress);

        double advance = Math.clamp(

                (newCurve - oldCurve)

                        / Math.max(

                        0.000001,

                        1.0 - oldCurve

                ),

                0.0,

                1.0

        );

        position = oldPosition.lerp(

                destination,

                advance

        );

    }
}