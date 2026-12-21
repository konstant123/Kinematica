package com.kinetica.physics.movement;

import net.minecraft.world.phys.Vec3;

public final class AccelerationController {

    private boolean previousInput;

    private boolean active;

    private boolean initialized;

    private boolean currentInput;

    private int elapsedTicks;

    private int blockedTicks;

    private double initialSpeed;

    private double previousSpeed;

    private double initialProgress;

    private double progress;

    private double drive = 1.0;

    private AccelerationState state =
            AccelerationState.ZERO;

    public Vec3 beforeTravel(

            Vec3 travelVector,

            boolean hasInput,

            double actualSpeed,

            boolean canControl

    ) {

        if (!canControl) {

            reset();

            return travelVector;

        }

        currentInput = hasInput;

        if (!hasInput) {

            active = false;

            previousInput = false;

            elapsedTicks = 0;

            blockedTicks = 0;

            progress = 0.0;

            drive = 1.0;

            return travelVector;

        }

        // Определяем момент начала движения.

        if (!previousInput) {

            beginAcceleration(actualSpeed);

        }

        previousInput = true;

        if (active) {

            double timeProgress = Math.clamp(

                    elapsedTicks / (double)

                            AccelerationParameters
                                    .START_DURATION_TICKS,

                    0.0,

                    1.0

            );

            progress = initialProgress

                    + (1.0 - initialProgress)

                    * timeProgress;

            double smooth = smoothStep(progress);

            drive = AccelerationParameters.INITIAL_DRIVE

                    + (

                    1.0

                            - AccelerationParameters
                            .INITIAL_DRIVE

            ) * smooth;

            if (timeProgress >= 1.0) {

                active = false;

                drive = 1.0;

                progress = 1.0;

            } else {

                elapsedTicks++;

            }

        } else {

            drive = 1.0;

            progress = 1.0;

        }

        // Сохраняем аналоговую величину ввода,
        // но ограничиваем длину горизонтального
        // вектора до единицы до масштабирования.

        double horizontalLength = Math.sqrt(

                travelVector.x * travelVector.x

                        + travelVector.z * travelVector.z

        );

        double scale = drive

                / Math.max(1.0, horizontalLength);

        if (drive >= 0.999999) {

            return travelVector;

        }

        return new Vec3(

                travelVector.x * scale,

                travelVector.y,

                travelVector.z * scale

        );

    }

    public void afterTravel(

            Vec3 actualMovement,

            boolean canControl

    ) {

        if (!canControl) {

            reset();

            return;

        }

        double actualSpeed = Math.sqrt(

                actualMovement.x * actualMovement.x

                        + actualMovement.z * actualMovement.z

        ) * 20.0;

        double acceleration = initialized

                ? (actualSpeed - previousSpeed) * 20.0

                : 0.0;

        previousSpeed = actualSpeed;

        initialized = true;

        // Удержание клавиши возле препятствия
        // не должно накапливать разгон.

        if (currentInput

                && actualSpeed

                < AccelerationParameters.STATIONARY_SPEED) {

            blockedTicks++;

            if (blockedTicks

                    >= AccelerationParameters
                    .BLOCKED_RESET_TICKS) {

                previousInput = false;

                active = false;

                elapsedTicks = 0;

            }

        } else {

            blockedTicks = 0;

        }

        state = new AccelerationState(

                active,

                currentInput,

                drive,

                progress,

                initialSpeed,

                actualSpeed,

                acceleration,

                elapsedTicks

        );

    }

    private void beginAcceleration(double speed) {

        initialSpeed = Math.max(

                0.0,

                speed

        );

        // Не начинаем разгон заново с нуля,
        // если персонаж уже имеет скорость.

        initialProgress = Math.clamp(

                initialSpeed

                        / AccelerationParameters.RESUME_SPEED,

                0.0,

                1.0

        );

        progress = initialProgress;

        elapsedTicks = 0;

        active = initialProgress < 0.999;

    }

    private double smoothStep(double t) {

        t = Math.clamp(t, 0.0, 1.0);

        return t * t * (3.0 - 2.0 * t);

    }

    public AccelerationState getState() {

        return state;

    }

    public void reset() {

        previousInput = false;

        active = false;

        initialized = false;

        currentInput = false;

        elapsedTicks = 0;

        blockedTicks = 0;

        initialSpeed = 0.0;

        previousSpeed = 0.0;

        initialProgress = 0.0;

        progress = 0.0;

        drive = 1.0;

        state = AccelerationState.ZERO;

    }

}