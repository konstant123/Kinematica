package com.kinetica.physics.movement;

import net.minecraft.world.phys.Vec3;

public final class MomentumController {

    private boolean initialized;

    private boolean previousInput;

    private boolean braking;

    private boolean startedThisTick;

    private boolean controlledThisTick;

    private boolean crouching;

    private boolean collision;

    private boolean externalVelocityChange;

    private Vec3 previousMovement = Vec3.ZERO;

    private Vec3 expectedVanillaVelocity = Vec3.ZERO;

    private Vec3 direction = Vec3.ZERO;

    private Vec3 requestedMovement = Vec3.ZERO;

    private double initialSpeed;

    private double currentSpeed;

    private double deceleration;

    private double travelledDistance;

    private int brakingTicks;

    private MomentumState state =
            MomentumState.ZERO;

    // Вызывается до обработки перемещения.

    public Vec3 beforeTravel(

            Vec3 vanillaVelocity,

            boolean hasInput,

            boolean crouching,

            boolean canControl

    ) {

        externalVelocityChange = false;
        startedThisTick = false;

        controlledThisTick = false;

        requestedMovement = Vec3.ZERO;

        this.crouching = crouching;

        if (!canControl) {

            reset();

            return vanillaVelocity;

        }

        Vec3 horizontalVelocity = horizontal(

                vanillaVelocity

        );

        // Если скорость была изменена между
        // тиками внешним воздействием,
        // не перезаписываем её нашим торможением.

        if (initialized) {

            double difference = horizontalVelocity

                    .subtract(expectedVanillaVelocity)

                    .length();

            if (difference >

                    MomentumParameters
                            .EXTERNAL_VELOCITY_TOLERANCE) {

                externalVelocityChange = true;
                cancelBraking();

                previousInput = false;

            }

        }

        if (hasInput) {

            cancelBraking();

            previousInput = true;

            return vanillaVelocity;

        }

        // Начинаем торможение только после
        // отпускания клавиш движения.

        if (!braking && previousInput && initialized) {

            double speed = previousMovement.length()

                    / MomentumParameters.DELTA_TIME;

            if (speed >= MomentumParameters.MIN_ENTRY_SPEED

                    && speed <= MomentumParameters.MAX_ENTRY_SPEED) {

                startBraking(speed);

            }

        }

        previousInput = false;

        if (!braking) {

            return vanillaVelocity;

        }

        controlledThisTick = true;

        deceleration = calculateDeceleration(

                initialSpeed,

                crouching

        );

        double dt = MomentumParameters.DELTA_TIME;

        // Если персонаж должен остановиться
        // внутри тика, используем только
        // фактическое время движения.

        double movingTime = Math.min(

                dt,

                currentSpeed / deceleration

        );

        double nextSpeed = Math.max(

                0.0,

                currentSpeed - deceleration * movingTime

        );

        // Средняя скорость внутри интервала.

        double averageSpeed =

                (currentSpeed + nextSpeed) * 0.5;

        double distance = averageSpeed * movingTime;

        requestedMovement = direction.scale(distance);

        currentSpeed = nextSpeed;

        brakingTicks++;

        // Вертикальную скорость сохраняем.

        return new Vec3(

                requestedMovement.x,

                vanillaVelocity.y,

                requestedMovement.z

        );

    }

    // Вызывается после обработки перемещения
    // и ванильных коллизий.

    public Vec3 afterTravel(

            Vec3 actualMovement,

            Vec3 vanillaVelocity,

            boolean canControl

    ) {

        if (!canControl) {

            reset();

            return vanillaVelocity;

        }

        Vec3 actualHorizontal = horizontal(

                actualMovement

        );

        Vec3 resultVelocity = vanillaVelocity;

        boolean finishedThisTick = false;

        if (controlledThisTick) {

            travelledDistance += actualHorizontal.length();

            Vec3 difference = actualHorizontal.subtract(

                    requestedMovement

            );

            boolean blocked =

                    difference.length()

                            > MomentumParameters
                            .COLLISION_TOLERANCE;

            if (blocked) {

                collision = true;

                // При столкновении возвращаем
                // управление ванильной физике.
                // Не восстанавливаем заблокированный
                // компонент скорости.

                braking = false;

                currentSpeed = 0.0;

                finishedThisTick = true;

            } else if (currentSpeed

                    <= MomentumParameters.STOP_EPSILON) {

                currentSpeed = 0.0;

                braking = false;

                finishedThisTick = true;

                // Убираем остаток горизонтальной
                // скорости после полной остановки.

                resultVelocity = new Vec3(

                        0.0,

                        vanillaVelocity.y,

                        0.0

                );

            }

        }

        previousMovement = actualHorizontal;

        expectedVanillaVelocity = horizontal(

                resultVelocity

        );

        initialized = true;

        double remainingDistance = 0.0;

        if (braking && deceleration > 0.0001) {

            remainingDistance =

                    currentSpeed * currentSpeed

                            / (2.0 * deceleration);

        }

        state = new MomentumState(

                braking,

                startedThisTick,

                finishedThisTick,

                crouching,

                collision,

                direction,

                actualHorizontal,

                initialSpeed,

                currentSpeed,

                deceleration,

                remainingDistance,

                travelledDistance,

                brakingTicks

        );

        return resultVelocity;

    }

    private void startBraking(double speed) {

        braking = true;

        startedThisTick = true;

        collision = false;

        direction = previousMovement.normalize();

        initialSpeed = speed;

        currentSpeed = speed;

        travelledDistance = 0.0;

        brakingTicks = 0;

        deceleration = calculateDeceleration(

                speed,

                crouching

        );

    }

    private double calculateDeceleration(

            double speed,

            boolean crouching

    ) {

        double factor = Math.clamp(

                (speed - MomentumParameters.WALK_SPEED)

                        / (

                        MomentumParameters.RUN_SPEED

                                - MomentumParameters.WALK_SPEED

                ),

                0.0,

                1.0

        );

        double result =

                MomentumParameters.WALK_DECELERATION

                        + (

                        MomentumParameters.RUN_DECELERATION

                                - MomentumParameters.WALK_DECELERATION

                ) * factor;

        if (crouching) {

            result *=

                    MomentumParameters.CROUCH_MULTIPLIER;

        }

        return result;

    }

    private Vec3 horizontal(Vec3 vector) {

        return new Vec3(

                vector.x,

                0.0,

                vector.z

        );

    }

    private void cancelBraking() {

        braking = false;

        currentSpeed = 0.0;

    }

    public boolean hadExternalVelocityChange() {
        return externalVelocityChange;
    }

    public MomentumState getState() {

        return state;

    }

    public void reset() {

        initialized = false;

        previousInput = false;

        braking = false;

        startedThisTick = false;

        controlledThisTick = false;

        crouching = false;

        collision = false;

        externalVelocityChange = false;

        previousMovement = Vec3.ZERO;

        expectedVanillaVelocity = Vec3.ZERO;

        direction = Vec3.ZERO;

        requestedMovement = Vec3.ZERO;

        initialSpeed = 0.0;

        currentSpeed = 0.0;

        deceleration = 0.0;

        travelledDistance = 0.0;

        brakingTicks = 0;

        state = MomentumState.ZERO;

    }

}