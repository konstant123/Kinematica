package com.kinetica.locomotion.running;

import com.kinetica.locomotion.stepping.FootSide;
import com.kinetica.locomotion.stepping.FootState;

import com.kinetica.locomotion.turning.TurningController;

import com.kinetica.rig.RigSnapshot;
import com.kinetica.rig.ik.LegGeometry;

import net.minecraft.world.phys.Vec3;

public final class RunningPlanner {

    private boolean active;

    private boolean recovering;

    private RunningPhase phase =
            RunningPhase.INACTIVE;

    private int supportTicks;

    private FootSide supportSide;

    private FootSide lastStartedSide;

    private double leftStartForward;

    private double rightStartForward;

    // Интерфейс поиска поверхности.
    // Используем тот же детектор,
    // что и при обычной ходьбе.

    @FunctionalInterface
    public interface GroundQuery {

        Vec3 find(FootSide side, Vec3 position);

    }

    // Проверка возможности входа в бег.

    public boolean canEnter(

            double speed,

            double lateralFraction,

            double forwardSpeed

    ) {

        return speed >= RunningParameters.ENTER_SPEED

                && lateralFraction

                <= RunningParameters.MAX_LATERAL_FRACTION

                && forwardSpeed > 0.0;

    }

    // Вход в бег из состояния,
    // когда обе ноги находятся на земле.

    public boolean tryStart(

            RigSnapshot rig,

            FootState leftFoot,

            FootState rightFoot,

            Vec3 movement,

            TurningController turning,

            GroundQuery ground

    ) {

        if (active) {

            return true;

        }

        if (!leftFoot.isPlanted()
                || !rightFoot.isPlanted()) {

            return false;

        }

        Vec3 direction = movement.normalize();

        double leftForward = leftFoot.getPosition()

                .subtract(rig.root())

                .dot(direction);

        double rightForward = rightFoot.getPosition()

                .subtract(rig.root())

                .dot(direction);

        // Первой переносится задняя нога.

        FootState rearFoot = leftForward < rightForward

                ? leftFoot

                : rightFoot;

        FootState frontFoot = rearFoot == leftFoot

                ? rightFoot

                : leftFoot;

        // Передняя нога должна иметь запас
        // досягаемости хотя бы на следующий тик.

        Vec3 predictedHip = getHipPosition(

                rig,

                frontFoot.getSide()

        ).add(movement);

        if (frontFoot.horizontalDistanceTo(predictedHip)

                > RunningParameters.PUSH_OFF_DISTANCE) {

            return false;

        }

        // Первый перенос короче обычного.
        // Это вводит ноги в правильную фазу бега.

        if (!startSwing(

                rig,

                rearFoot,

                movement,

                turning,

                ground,

                RunningParameters.STEP_INTERVAL

        )) {

            return false;

        }

        active = true;

        recovering = false;

        supportTicks = 0;

        supportSide = frontFoot.getSide();

        lastStartedSide = rearFoot.getSide();

        updatePhase(leftFoot, rightFoot);

        return true;

    }

    public boolean tick(

            RigSnapshot rig,

            FootState leftFoot,

            FootState rightFoot,

            Vec3 movement,

            double lateralFraction,

            TurningController turning,

            GroundQuery ground

    ) {

        if (!active) {

            return true;

        }

        double speed = movement.length();

        double forwardSpeed =
                movement.dot(rig.forward());

        // Выход из бега при торможении,
        // развороте или переходе в боковое движение.

        if (speed < RunningParameters.EXIT_SPEED

                || lateralFraction

                > RunningParameters.MAX_LATERAL_FRACTION

                || forwardSpeed <= 0.0) {

            recovering = true;

        }

        boolean leftWasSwinging =
                leftFoot.isSwinging();

        boolean rightWasSwinging =
                rightFoot.isSwinging();

        // Независимо обновляем обе ноги.
        // В отличие от ходьбы здесь обе ноги
        // могут одновременно переноситься.

        if (leftWasSwinging) {

            if (!advanceSwing(

                    rig,

                    leftFoot,

                    movement,

                    turning,

                    ground

            )) {

                return false;

            }

        }

        if (rightWasSwinging) {

            if (!advanceSwing(

                    rig,

                    rightFoot,

                    movement,

                    turning,

                    ground

            )) {

                return false;

            }

        }

        // Обновляем мировое направление ног.

        turning.updateFoot(

                leftFoot,

                leftWasSwinging

        );

        turning.updateFoot(

                rightFoot,

                rightWasSwinging

        );

        boolean leftLanded =

                leftWasSwinging && leftFoot.isPlanted();

        boolean rightLanded =

                rightWasSwinging && rightFoot.isPlanted();

        if (leftLanded) {

            supportSide = FootSide.LEFT;

            supportTicks = 0;

        }

        if (rightLanded) {

            supportSide = FootSide.RIGHT;

            supportTicks = 0;

        }

        // Выходим в обычную ходьбу
        // только после окончания фазы полёта.

        if (recovering) {

            phase = RunningPhase.RECOVERY;

            if (leftFoot.isPlanted()

                    || rightFoot.isPlanted()) {

                active = false;

                recovering = false;

                phase = RunningPhase.INACTIVE;

            }

            return true;

        }

        if (leftFoot.isPlanted()

                && rightFoot.isPlanted()) {

            // Безопасный возврат к ходьбе,
            // если обе ноги одновременно приземлились.

            active = false;

            phase = RunningPhase.INACTIVE;

            return true;

        }

        FootState supportFoot = null;

        if (leftFoot.isPlanted()) {

            supportFoot = leftFoot;

        } else if (rightFoot.isPlanted()) {

            supportFoot = rightFoot;

        }

        if (supportFoot != null) {

            if (!leftLanded && !rightLanded) {

                supportTicks++;

            }

            Vec3 futureHip = getHipPosition(

                    rig,

                    supportFoot.getSide()

            ).add(movement);

            double futureDistance =

                    supportFoot.horizontalDistanceTo(

                            futureHip

                    );

            boolean normalPushOff =

                    supportTicks

                            >= RunningParameters.CONTACT_TICKS;

            boolean earlyPushOff =

                    futureDistance

                            > RunningParameters.PUSH_OFF_DISTANCE;

            boolean urgentTurn =

                    turning.needsUrgentStep(

                            supportFoot.getSide()

                    );

            if (normalPushOff

                    || earlyPushOff

                    || urgentTurn) {

                if (!startSwing(

                        rig,

                        supportFoot,

                        movement,

                        turning,

                        ground,

                        RunningParameters.SWING_TICKS

                )) {

                    return false;

                }

                lastStartedSide =
                        supportFoot.getSide();

                supportTicks = 0;

                supportSide = null;

            }

        }

        updatePhase(leftFoot, rightFoot);

        return true;

    }

    private boolean startSwing(

            RigSnapshot rig,

            FootState foot,

            Vec3 movement,

            TurningController turning,

            GroundQuery ground,

            int duration

    ) {

        Vec3 target = calculateLandingTarget(

                rig,

                foot.getSide(),

                movement,

                duration,

                turning

        );

        Vec3 groundedTarget = ground.find(

                foot.getSide(),

                target

        );

        if (groundedTarget == null) {

            return false;

        }

        double speed = movement.length();

        double intensity = Math.clamp(

                (speed - RunningParameters.EXIT_SPEED)

                        / (0.225 - RunningParameters.EXIT_SPEED),

                0.0,

                1.0

        );

        double height =

                RunningParameters.MIN_STEP_HEIGHT

                        + (

                        RunningParameters.STEP_HEIGHT

                                - RunningParameters.MIN_STEP_HEIGHT

                ) * intensity;

        // Сохраняем фактическое продольное
        // положение ноги в момент отрыва.

        double startForward = foot.getPosition()

                .subtract(rig.root())

                .dot(rig.forward());

        if (foot.getSide() == FootSide.LEFT) {

            leftStartForward = startForward;

        } else {

            rightStartForward = startForward;

        }

        foot.startStep(

                groundedTarget,

                duration,

                height

        );

        turning.onStepStarted(foot.getSide());

        return true;

    }

    private boolean advanceSwing(

            RigSnapshot rig,

            FootState foot,

            Vec3 movement,

            TurningController turning,

            GroundQuery ground

    ) {

        int remaining = Math.max(

                0,

                foot.getRemainingTicks() - 1

        );

        Vec3 target = calculateLandingTarget(

                rig,

                foot.getSide(),

                movement,

                remaining,

                turning

        );

        Vec3 groundedTarget = ground.find(

                foot.getSide(),

                target

        );

        if (groundedTarget == null) {

            return false;

        }

        // При полной остановке ускоряем
        // завершение переноса ноги.

        boolean finishEarly =

                recovering

                        && movement.length() < 0.025

                        && foot.getProgress() > 0.45;

        if (finishEarly) {

            Vec3 closeTarget = getHipPosition(

                    rig,

                    foot.getSide()

            );

            Vec3 closeGround = ground.find(

                    foot.getSide(),

                    closeTarget

            );

            if (closeGround == null) {

                return false;

            }

            groundedTarget = closeGround;

        }

        foot.tickAdaptive(

                groundedTarget,

                finishEarly

        );

        if (foot.isSwinging()) {

            constrainSwingPosition(

                    rig,

                    foot,

                    movement,

                    turning

            );

        }


        return true;

    }

    private Vec3 calculateLandingTarget(

            RigSnapshot rig,

            FootSide side,

            Vec3 movement,

            int remainingTicks,

            TurningController turning

    ) {

        double speed = movement.length();

        double additionalLead = recovering

                ? 0.5

                : RunningParameters.LANDING_LEAD_TICKS;

        double leadDistance = Math.min(

                speed * additionalLead,

                RunningParameters.MAX_LANDING_LEAD

        );

        double angularVelocity = Math.toRadians(

                turning.getAngularVelocity()

        );

        double maxTurn = Math.toRadians(

                RunningParameters.MAX_PREDICTED_TURN

        );

        Vec3 predictedRoot = rig.root();

        // Простое прогнозирование будущей
        // траектории при движении по дуге.

        for (int i = 1; i <= remainingTicks; i++) {

            double angle = Math.clamp(

                    angularVelocity * i,

                    -maxTurn,

                    maxTurn

            );

            predictedRoot = predictedRoot.add(

                    rotateHorizontal(

                            movement,

                            angle

                    )

            );

        }

        double finalAngle = Math.clamp(

                angularVelocity * remainingTicks,

                -maxTurn,

                maxTurn

        );

        Vec3 predictedLeft = rotateHorizontal(

                rig.left(),

                finalAngle

        );

        Vec3 predictedDirection =

                speed > 0.0001

                        ? rotateHorizontal(

                        movement.normalize(),

                        finalAngle

                )

                        : rig.forward();

        // Боковое движение не должно
        // чрезмерно разводить ноги.

        Vec3 lead = predictedDirection.scale(

                leadDistance

        );

        // При поворотах немного увеличиваем
// ширину постановки ног.

        double turnIntensity = Math.clamp(

                Math.abs(turning.getAngularVelocity())
                        / 12.0,

                0.0,

                1.0

        );

        double sideOffset =

                RunningParameters.RUN_FOOT_SIDE

                        + RunningParameters.TURN_FOOT_SPREAD

                        * turnIntensity;

// Проверяем, что вынос ноги вперёд
// не переводит её на другую сторону тела.

        Vec3 target = predictedRoot

                .add(

                        predictedLeft.scale(

                                side.sign() * sideOffset

                        )

                )

                .add(lead);

        Vec3 relative = target.subtract(predictedRoot);

        double lateral =

                relative.dot(predictedLeft)

                        * side.sign();

        double correctedLateral = Math.clamp(

                lateral,

                RunningParameters.MIN_FOOT_SIDE,

                RunningParameters.MAX_FOOT_SIDE

        );

        double correction =

                correctedLateral - lateral;

        return target.add(

                predictedLeft.scale(

                        correction * side.sign()

                )

        );

    }

    private void constrainSwingPosition(

            RigSnapshot rig,

            FootState foot,

            Vec3 movement,

            TurningController turning

    ) {

        Vec3 root = rig.root();

        Vec3 currentPosition =
                foot.getPosition();

        Vec3 relative =
                currentPosition.subtract(root);

        double sign =
                foot.getSide().sign();

        double speed =
                movement.length();

        double intensity = Math.clamp(

                (speed - RunningParameters.EXIT_SPEED)

                        / (0.225 - RunningParameters.EXIT_SPEED),

                0.0,

                1.0

        );

        double progress = foot.getProgress();

        double startForward =

                foot.getSide() == FootSide.LEFT

                        ? leftStartForward

                        : rightStartForward;

        // Вынос ноги в момент будущей постановки.

        double landingForward = Math.clamp(

                movement.dot(rig.forward())

                        * RunningParameters.LANDING_LEAD_TICKS,

                0.0,

                RunningParameters.MAX_LANDING_LEAD

        );

        // Новая пространственная траектория ноги.

        double trajectoryForward =

                RunningTrajectory.calculateForward(

                        progress,

                        startForward,

                        landingForward,

                        intensity

                );

        double trajectoryHeight =

                RunningTrajectory.calculateHeight(

                        progress,

                        intensity

                );

        // Существующее предсказание сохраняем
        // как дополнительный источник коррекции.

        double actualForward =

                relative.dot(rig.forward());

        double forwardDistance =

                trajectoryForward * 0.88

                        + actualForward * 0.12;

        // При выходе из бега постепенно
        // возвращаемся к обычной адаптивной дуге.

        if (recovering) {

            double recoveryWeight = Math.clamp(

                    speed / RunningParameters.EXIT_SPEED,

                    0.0,

                    1.0

            );

            forwardDistance =

                    actualForward

                            + (forwardDistance - actualForward)

                            * recoveryWeight;

            double actualHeight =

                    currentPosition.y - root.y;

            trajectoryHeight =

                    actualHeight

                            + (trajectoryHeight - actualHeight)

                            * recoveryWeight;

        }

        // Вычисляем боковую область своей ноги.

        double sideDistance =

                relative.dot(rig.left()) * sign;

        double turnIntensity = Math.clamp(

                Math.abs(turning.getAngularVelocity())

                        / 12.0,

                0.0,

                1.0

        );

        double desiredSide =

                RunningParameters.RUN_FOOT_SIDE

                        + RunningParameters.TURN_FOOT_SPREAD

                        * turnIntensity;

        // В середине переноса сильнее направляем
        // ногу по её естественному коридору.

        double passingWeight = Math.sin(

                Math.PI * progress

        );

        double lateralFollow =

                passingWeight

                        * RunningParameters.LATERAL_FOLLOW;

        sideDistance +=

                (desiredSide - sideDistance)

                        * lateralFollow;

        sideDistance = Math.clamp(

                sideDistance,

                RunningParameters.MIN_FOOT_SIDE,

                RunningParameters.MAX_FOOT_SIDE

        );

        // Ограничиваем отклонение относительно
        // фактической позиции крепления ноги.

        double hipSideDifference =

                sideDistance - LegGeometry.HIP_OFFSET;

        double maxForward = Math.sqrt(

                Math.max(

                        0.0,

                        RunningParameters.MAX_SWING_DISTANCE

                                * RunningParameters.MAX_SWING_DISTANCE

                                - hipSideDifference

                                * hipSideDifference

                )

        );

        forwardDistance = Math.clamp(

                forwardDistance,

                -maxForward,

                maxForward

        );

        Vec3 corrected = root

                .add(

                        rig.left().scale(

                                sideDistance * sign

                        )

                )

                .add(

                        rig.forward().scale(

                                forwardDistance

                        )

                );

        foot.setSwingPosition(

                new Vec3(

                        corrected.x,

                        root.y + trajectoryHeight,

                        corrected.z

                )

        );

    }

    private Vec3 getHipPosition(

            RigSnapshot rig,

            FootSide side

    ) {

        return rig.root().add(

                rig.left().scale(

                        side.sign()

                                * LegGeometry.HIP_OFFSET

                )

        );

    }

    private Vec3 rotateHorizontal(

            Vec3 vector,

            double angle

    ) {

        double cos = Math.cos(angle);

        double sin = Math.sin(angle);

        return new Vec3(

                vector.x * cos - vector.z * sin,

                vector.y,

                vector.x * sin + vector.z * cos

        );

    }

    private void updatePhase(

            FootState leftFoot,

            FootState rightFoot

    ) {

        if (recovering) {

            phase = RunningPhase.RECOVERY;

        } else if (leftFoot.isSwinging()

                && rightFoot.isSwinging()) {

            phase = RunningPhase.FLIGHT;

        } else if (leftFoot.isPlanted()) {

            phase = RunningPhase.LEFT_SUPPORT;

        } else if (rightFoot.isPlanted()) {

            phase = RunningPhase.RIGHT_SUPPORT;

        } else {

            phase = RunningPhase.INACTIVE;

        }

    }

    public boolean isActive() {

        return active;

    }

    public RunningPhase getPhase() {

        return phase;

    }

    public FootSide getSupportSide() {

        return supportSide;

    }

    public FootSide getLastStartedSide() {

        return lastStartedSide;

    }

    public int getSupportTicks() {

        return supportTicks;

    }

    public void reset() {

        active = false;

        recovering = false;

        supportTicks = 0;

        supportSide = null;

        lastStartedSide = null;

        phase = RunningPhase.INACTIVE;

        leftStartForward = 0.0;

        rightStartForward = 0.0;

    }

}