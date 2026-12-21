package com.kinetica.locomotion.braking;

import com.kinetica.locomotion.stepping.FootSide;
import com.kinetica.locomotion.stepping.FootState;

import com.kinetica.locomotion.turning.TurningController;

import com.kinetica.rig.RigSnapshot;
import com.kinetica.rig.stance.StanceParameters;

import net.minecraft.world.phys.Vec3;

public final class BrakingPlanner {

    @FunctionalInterface
    public interface GroundQuery {

        Vec3 find(FootSide side, Vec3 desired);

    }

    private BrakingPhase phase =
            BrakingPhase.INACTIVE;

    private FootSide brakingSide;

    private FootSide lastStartedSide;

    private Vec3 direction = Vec3.ZERO;

    private double intensity;

    private int elapsedTicks;

    private boolean recoveryPending;

    private boolean settlingPending;

    public boolean canEnter(

            Vec3 previousMovement,

            Vec3 movement,

            RigSnapshot rig

    ) {

        if (isActive()) {

            return false;

        }

        double previousSpeed =
                previousMovement.length();

        double speed = movement.length();

        if (previousSpeed

                < BrakingParameters.MIN_ENTRY_SPEED) {

            return false;

        }

        // Пока торможение предназначено
        // преимущественно для движения вперёд.

        double forwardFraction =

                previousMovement.normalize()

                        .dot(rig.forward());

        if (forwardFraction < 0.60) {

            return false;

        }

        return speed < previousSpeed

                * BrakingParameters.ENTRY_SPEED_RATIO;

    }

    public boolean shouldCancel(

            Vec3 previousMovement,

            Vec3 movement

    ) {

        if (!isActive()) {

            return false;

        }

        double speed = movement.length();

        double previousSpeed =
                previousMovement.length();

        // Игрок снова набирает скорость.

        if (speed > BrakingParameters.RESUME_SPEED

                && speed - previousSpeed

                > BrakingParameters.RESUME_ACCELERATION) {

            return true;

        }

        // Игрок начал движение в другую сторону.

        return speed > BrakingParameters.RESUME_SPEED

                && movement.normalize().dot(direction)

                < 0.35;

    }

    public boolean start(

            RigSnapshot rig,

            FootState leftFoot,

            FootState rightFoot,

            Vec3 previousMovement,

            Vec3 movement,

            TurningController turning,

            GroundQuery ground

    ) {

        direction = previousMovement.normalize();

        double speed = previousMovement.length();

        intensity = Math.clamp(

                (speed - BrakingParameters.WALK_SPEED)

                        / (

                        BrakingParameters.RUN_SPEED

                                - BrakingParameters.WALK_SPEED

                ),

                0.0,

                1.0

        );

        elapsedTicks = 0;

        lastStartedSide = null;

        boolean leftSwinging =
                leftFoot.isSwinging();

        boolean rightSwinging =
                rightFoot.isSwinging();

        // Определяем, какая нога первой
        // должна принять тормозящую нагрузку.

        if (leftSwinging && rightSwinging) {

            brakingSide = leftFoot.getProgress()

                    >= rightFoot.getProgress()

                    ? FootSide.LEFT

                    : FootSide.RIGHT;

        } else if (leftSwinging) {

            brakingSide = FootSide.LEFT;

        } else if (rightSwinging) {

            brakingSide = FootSide.RIGHT;

        } else {

            double leftForward =

                    leftFoot.getPosition()

                            .subtract(rig.root())

                            .dot(direction);

            double rightForward =

                    rightFoot.getPosition()

                            .subtract(rig.root())

                            .dot(direction);

            // Если обе ноги опорные,
            // вперёд переносим заднюю.

            brakingSide = leftForward < rightForward

                    ? FootSide.LEFT

                    : FootSide.RIGHT;

        }

        recoveryPending = true;

        settlingPending = true;

        if (leftSwinging || rightSwinging) {

            phase = BrakingPhase.LANDING;

            if (leftSwinging) {

                if (!prepareLanding(

                        rig,

                        leftFoot,

                        movement,

                        ground

                )) {

                    return false;

                }

            }

            if (rightSwinging) {

                if (!prepareLanding(

                        rig,

                        rightFoot,

                        movement,

                        ground

                )) {

                    return false;

                }

            }

            return true;

        }

        phase = BrakingPhase.BRAKING_STEP;

        FootState brakingFoot = getFoot(

                brakingSide,

                leftFoot,

                rightFoot

        );

        return startStep(

                rig,

                brakingFoot,

                movement,

                getBrakeLead(),

                BrakingParameters.BRAKE_DURATION,

                getBrakeHeight(),

                turning,

                ground

        );

    }

    private boolean prepareLanding(

            RigSnapshot rig,

            FootState foot,

            Vec3 movement,

            GroundQuery ground

    ) {

        boolean leading =

                foot.getSide() == brakingSide;

        double lead = leading

                ? getBrakeLead()

                : getRecoveryLead();

        int remaining = foot.getRemainingTicks();

        int duration;

        if (leading) {

            duration = Math.clamp(

                    remaining,

                    2,

                    5

            );

        } else {

            duration = Math.clamp(

                    remaining,

                    4,

                    7

            );

        }

        Vec3 target = calculateTarget(

                rig,

                foot.getSide(),

                movement,

                lead,

                ground

        );

        if (target == null) {

            return false;

        }

        foot.beginRecovery(

                target,

                duration

        );

        return true;

    }

    public boolean tick(

            RigSnapshot rig,

            FootState leftFoot,

            FootState rightFoot,

            Vec3 movement,

            TurningController turning,

            GroundQuery ground

    ) {

        if (!isActive()) {

            return true;

        }

        elapsedTicks++;

        boolean leftWasSwinging =
                leftFoot.isSwinging();

        boolean rightWasSwinging =
                rightFoot.isSwinging();

        if (leftWasSwinging) {

            if (!advanceFoot(

                    rig,

                    leftFoot,

                    movement,

                    ground

            )) {

                return false;

            }

        }

        if (rightWasSwinging) {

            if (!advanceFoot(

                    rig,

                    rightFoot,

                    movement,

                    ground

            )) {

                return false;

            }

        }

        turning.updateFoot(

                leftFoot,

                leftWasSwinging

        );

        turning.updateFoot(

                rightFoot,

                rightWasSwinging

        );

        // Не начинаем новый шаг,
        // пока предыдущий ещё не завершён.

        if (leftFoot.isSwinging()

                || rightFoot.isSwinging()) {

            return true;

        }

        if (elapsedTicks

                >= BrakingParameters.MAX_BRAKING_TICKS) {

            finish();

            return true;

        }

        // Второй, более короткий шаг.

        if (recoveryPending) {

            recoveryPending = false;

            phase = BrakingPhase.RECOVERY_STEP;

            FootState recoveryFoot = getFoot(

                    brakingSide.opposite(),

                    leftFoot,

                    rightFoot

            );

            if (!startStep(

                    rig,

                    recoveryFoot,

                    movement,

                    getRecoveryLead(),

                    BrakingParameters.RECOVERY_DURATION,

                    getRecoveryHeight(),

                    turning,

                    ground

            )) {

                return false;

            }

            if (recoveryFoot.isSwinging()) {

                return true;

            }

        }

        // Последний короткий шаг.
        // Возвращаем переднюю ногу в стойку.

        if (settlingPending) {

            settlingPending = false;

            phase = BrakingPhase.SETTLING;

            FootState settlingFoot = getFoot(

                    brakingSide,

                    leftFoot,

                    rightFoot

            );

            if (!startStep(

                    rig,

                    settlingFoot,

                    movement,

                    0.0,

                    BrakingParameters.SETTLE_DURATION,

                    BrakingParameters.SETTLE_HEIGHT,

                    turning,

                    ground

            )) {

                return false;

            }

            if (settlingFoot.isSwinging()) {

                return true;

            }

        }

        finish();

        return true;

    }

    private boolean advanceFoot(

            RigSnapshot rig,

            FootState foot,

            Vec3 movement,

            GroundQuery ground

    ) {

        double lead;

        if (phase == BrakingPhase.LANDING) {

            lead = foot.getSide() == brakingSide

                    ? getBrakeLead()

                    : getRecoveryLead();

        } else if (phase == BrakingPhase.BRAKING_STEP) {

            lead = getBrakeLead();

        } else if (phase == BrakingPhase.RECOVERY_STEP) {

            lead = getRecoveryLead();

        } else {

            lead = 0.0;

        }

        Vec3 target = calculateTarget(

                rig,

                foot.getSide(),

                movement,

                lead,

                ground

        );

        if (target == null) {

            return false;

        }

        if (phase == BrakingPhase.LANDING) {

            foot.tickRecovery(target);

        } else {

            foot.tickAdaptive(target, false);

        }

        return true;

    }

    private boolean startStep(

            RigSnapshot rig,

            FootState foot,

            Vec3 movement,

            double lead,

            int duration,

            double height,

            TurningController turning,

            GroundQuery ground

    ) {

        if (!foot.isPlanted()) {

            return false;

        }

        Vec3 target = calculateTarget(

                rig,

                foot.getSide(),

                movement,

                lead,

                ground

        );

        if (target == null) {

            return false;

        }

        double distance =

                foot.horizontalDistanceTo(target);

        if (distance

                < BrakingParameters.MIN_STEP_DISTANCE) {

            return true;

        }

        double heightFactor = Math.clamp(

                distance / 0.20,

                0.35,

                1.0

        );

        foot.startStep(

                target,

                duration,

                height * heightFactor

        );

        turning.onStepStarted(foot.getSide());

        lastStartedSide = foot.getSide();

        return true;

    }

    private Vec3 calculateTarget(

            RigSnapshot rig,

            FootSide side,

            Vec3 movement,

            double lead,

            GroundQuery ground

    ) {

        Vec3 ideal = rig.root().add(

                rig.left().scale(

                        side.sign()

                                * StanceParameters.IDLE_FOOT_OFFSET

                )

        );

        // Небольшой прогноз остаточного
        // движения игровой сущности.

        double remainingMotion = Math.min(

                movement.length() * 1.2,

                0.14

        );

        Vec3 desired = ideal.add(

                direction.scale(

                        lead + remainingMotion

                )

        );

        return ground.find(side, desired);

    }

    private FootState getFoot(

            FootSide side,

            FootState left,

            FootState right

    ) {

        return side == FootSide.LEFT

                ? left

                : right;

    }

    private double getBrakeLead() {

        return lerp(

                BrakingParameters.WALK_BRAKE_LEAD,

                BrakingParameters.RUN_BRAKE_LEAD,

                intensity

        );

    }

    private double getRecoveryLead() {

        return lerp(

                BrakingParameters.WALK_RECOVERY_LEAD,

                BrakingParameters.RUN_RECOVERY_LEAD,

                intensity

        );

    }

    private double getBrakeHeight() {

        return lerp(

                BrakingParameters.WALK_BRAKE_HEIGHT,

                BrakingParameters.RUN_BRAKE_HEIGHT,

                intensity

        );

    }

    private double getRecoveryHeight() {

        return lerp(

                BrakingParameters.WALK_RECOVERY_HEIGHT,

                BrakingParameters.RUN_RECOVERY_HEIGHT,

                intensity

        );

    }

    private double lerp(

            double start,

            double end,

            double alpha

    ) {

        return start + (end - start) * alpha;

    }

    public boolean isActive() {

        return phase != BrakingPhase.INACTIVE;

    }

    public BrakingPhase getPhase() {

        return phase;

    }

    public FootSide getLastStartedSide() {

        return lastStartedSide;

    }

    private void finish() {

        phase = BrakingPhase.INACTIVE;

        recoveryPending = false;

        settlingPending = false;

    }

    public void reset() {

        finish();

        brakingSide = null;

        lastStartedSide = null;

        direction = Vec3.ZERO;

        intensity = 0.0;

        elapsedTicks = 0;

    }

}