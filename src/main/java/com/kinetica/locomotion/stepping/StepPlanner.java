package com.kinetica.locomotion.stepping;

import com.kinetica.Kinetica;

import com.kinetica.locomotion.gait.GaitAnalyzer;
import com.kinetica.locomotion.gait.GaitProfile;
import com.kinetica.locomotion.gait.GaitType;

import com.kinetica.locomotion.turning.TurningController;
import com.kinetica.locomotion.turning.TurningParameters;

import com.kinetica.physics.contact.FootContact;
import com.kinetica.physics.contact.FootContactSolver;

import com.kinetica.rig.RigSnapshot;
import com.kinetica.rig.ik.LegGeometry;
import com.kinetica.rig.stance.StanceParameters;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import com.kinetica.locomotion.running.RunningPlanner;
import com.kinetica.locomotion.running.RunningPhase;

import com.kinetica.locomotion.braking.BrakingPlanner;
import com.kinetica.locomotion.braking.BrakingParameters;
import com.kinetica.locomotion.braking.BrakingPhase;

import com.kinetica.physics.movement.DirectionalState;
import com.kinetica.physics.movement.MomentumState;

public final class StepPlanner {

    private final FootState leftFoot =
            new FootState(FootSide.LEFT);

    private final FootState rightFoot =
            new FootState(FootSide.RIGHT);

    private final TurningController turning =
            new TurningController();

    private final RunningPlanner running =
            new RunningPlanner();

    private final BrakingPlanner braking =
            new BrakingPlanner();

    private Vec3 previousMovement = Vec3.ZERO;

    private boolean recoveryInterpolation;

    private boolean brakingEventLatched;

    private FootSide lastStepSide =
            FootSide.RIGHT;

    private GaitProfile currentProfile =
            GaitAnalyzer.analyze(0.0, 0.0);

    private boolean initialized;

    private Vec3 previousRoot = Vec3.ZERO;

    public boolean tick(
            Player player,
            RigSnapshot rig,
            MomentumState momentum,
            DirectionalState directional
    ) {

        Vec3 root = rig.root();

        Vec3 movement = initialized

                ? root.subtract(previousRoot)

                : Vec3.ZERO;

        Vec3 horizontalMovement = new Vec3(

                movement.x,

                0.0,

                movement.z

        );

        double speed = horizontalMovement.length();

        Vec3 lastMovement = previousMovement;

        previousMovement = horizontalMovement;

        recoveryInterpolation = braking.isActive();

        boolean idleStance =

                !initialized

                        || speed < StepParameters.STOP_SPEED;

        double stanceOffset = idleStance

                ? StanceParameters.IDLE_FOOT_OFFSET

                : LegGeometry.HIP_OFFSET;

        Vec3 leftIdeal = getIdealPosition(

                rig,

                FootSide.LEFT,

                stanceOffset

        );

        Vec3 rightIdeal = getIdealPosition(

                rig,

                FootSide.RIGHT,

                stanceOffset

        );

        if (!initialized) {

            return initialize(

                    player,

                    rig,

                    leftIdeal,

                    rightIdeal

            );

        }

        previousRoot = root;

        if (speed > StepParameters.MAX_SPEED

                || Math.abs(movement.y)

                > StepParameters.MAX_VERTICAL_MOVEMENT) {

            return fail("Movement limit exceeded");

        }

        // Обновляем собственную систему поворотов.
        // Общего ограничения угла больше нет.

        turning.beginTick(player.yBodyRot);

        double lateralSpeed =
                horizontalMovement.dot(rig.left());

        double lateralFraction = speed > 0.0001

                ? Math.abs(lateralSpeed) / speed

                : 0.0;

        lateralFraction = Math.clamp(

                lateralFraction,

                0.0,

                1.0

        );

        currentProfile = GaitAnalyzer.analyze(

                speed,

                lateralFraction

        );

        boolean moving =
                currentProfile.type() != GaitType.IDLE;

        if (!validateFoot(player, rig, leftFoot)

                || !validateFoot(player, rig, rightFoot)) {

            return fail("Ground validation failed");

        }

        boolean resumedMovement = speed > BrakingParameters.RESUME_SPEED
                && speed - lastMovement.length()
                > BrakingParameters.RESUME_ACCELERATION;
        if (resumedMovement) {
            brakingEventLatched = false;
        }

        // Если игрок снова начал движение,
        // освобождаем управление ногами.

        if (braking.isActive()

                && braking.shouldCancel(

                lastMovement,

                horizontalMovement

        )) {

            // Если обе ноги ещё находятся в воздухе,
            // сначала необходимо получить хотя бы
            // одну опорную ногу.

            if (leftFoot.isPlanted()

                    || rightFoot.isPlanted()) {

                braking.reset();

            }

        }

        // Определяем момент резкого торможения.

        // Физическая остановка завершилась.
        // Теперь выполняем стабилизирующие шаги.

        boolean physicalStop =

                momentum.brakingFinished()

                        && !momentum.collision()

                        && momentum.initialSpeed() >= 1.1

                        && momentum.direction()
                        .dot(rig.forward()) > 0.60;

        // Активное торможение при развороте использует тот же
        // планировщик шага, но запускает его только один раз
        // на одно событие торможения.
        boolean directionalBrake = directional != null
                && directional.activeBraking()
                && !directional.collision()
                && lastMovement.length() >= BrakingParameters.MIN_ENTRY_SPEED;

        // Сохраняем реакцию на резкую остановку
        // при столкновении с препятствием.
        boolean suddenStop =
                !directionalBrake
                        && !momentum.braking()
                        && !momentum.brakingFinished()
                        && braking.canEnter(
                        lastMovement,
                        horizontalMovement,
                        rig
                );

        boolean brakingEvent = physicalStop || directionalBrake || suddenStop;
        if (!braking.isActive()
                && !brakingEventLatched
                && brakingEvent) {

            running.reset();

            Vec3 brakingMovement = physicalStop

                    ? momentum.direction().scale(

                    momentum.initialSpeed() / 20.0

            )

                    : lastMovement;

            boolean started = braking.start(

                    rig,

                    leftFoot,

                    rightFoot,

                    brakingMovement,

                    horizontalMovement,

                    turning,

                    (side, position) -> findBrakingTarget(

                            player,

                            rig,

                            side,

                            position

                    )

            );

            if (!started) {

                return fail("Braking start failed");

            }

            brakingEventLatched = true;

        }

        // Контроллер торможения имеет приоритет
        // над обычной ходьбой и бегом.

        if (braking.isActive()) {

            recoveryInterpolation = true;

            boolean success = braking.tick(

                    rig,

                    leftFoot,

                    rightFoot,

                    horizontalMovement,

                    turning,

                    (side, position) -> findBrakingTarget(

                            player,

                            rig,

                            side,

                            position

                    )

            );

            if (!success) {

                return fail("Braking planner failed");

            }

            constrainSwingNearWall(

                    player,

                    rig,

                    leftFoot

            );

            constrainSwingNearWall(

                    player,

                    rig,

                    rightFoot

            );

            if (!isFootReachable(leftFoot, rig)

                    || !isFootReachable(rightFoot, rig)) {

                return fail("Braking foot reach exceeded");

            }

            FootSide brakingStep =

                    braking.getLastStartedSide();

            if (brakingStep != null) {

                lastStepSide = brakingStep;

            }

            return true;

        }

        // Если контроллер бега уже активен,
// передаём ему управление обеими ногами.

        if (running.isActive()) {

            boolean success = running.tick(

                    rig,

                    leftFoot,

                    rightFoot,

                    horizontalMovement,

                    lateralFraction,

                    turning,

                    (side, position) -> findRunningTarget(

                            player,

                            rig,

                            side,

                            position

                    )

            );

            if (!success) {

                return fail("Running planner failed");

            }

            constrainSwingNearWall(

                    player,

                    rig,

                    leftFoot

            );

            constrainSwingNearWall(

                    player,

                    rig,

                    rightFoot

            );

            if (!isFootReachable(leftFoot, rig)

                    || !isFootReachable(rightFoot, rig)) {

                return fail("Running foot reach exceeded");

            }

            FootSide runningSide =
                    running.getLastStartedSide();

            if (runningSide != null) {

                lastStepSide = runningSide;

            }

            // Даже если бег завершился в этом тике,
            // не обновляем те же ноги второй раз.

            return true;

        }

        boolean leftWasSwinging =
                leftFoot.isSwinging();

        boolean rightWasSwinging =
                rightFoot.isSwinging();

        // Продолжаем активный перенос ноги.

        if (leftWasSwinging) {

            if (!updateSwingingFoot(

                    player,

                    rig,

                    leftFoot,

                    rightFoot,

                    leftIdeal,

                    rightIdeal,

                    horizontalMovement

            )) {

                return fail("Left foot retarget failed");

            }

        } else if (rightWasSwinging) {

            if (!updateSwingingFoot(

                    player,

                    rig,

                    rightFoot,

                    leftFoot,

                    rightIdeal,

                    leftIdeal,

                    horizontalMovement

            )) {

                return fail("Right foot retarget failed");

            }

        }

        // Обновляем ориентацию ног.

        turning.updateFoot(

                leftFoot,

                leftWasSwinging

        );

        turning.updateFoot(

                rightFoot,

                rightWasSwinging

        );

        double leftDistance =
                leftFoot.horizontalDistanceTo(leftIdeal);

        double rightDistance =
                rightFoot.horizontalDistanceTo(rightIdeal);

        // Сохраняем защиту от недостижимых поз.
        // Проверяем относительно настоящего положения
        // креплений, а не широкой стойки.

        if (!isFootReachable(leftFoot, rig)

                || !isFootReachable(rightFoot, rig)) {

            return fail(

                    "Foot reach exceeded: left="

                            + leftDistance

                            + ", right="

                            + rightDistance

            );

        }

        // Пока используется одноопорная ходьба.

        if (leftFoot.isSwinging()

                || rightFoot.isSwinging()) {

            return true;

        }

        // Переход из ходьбы в полноценный бег.
// Входим только в момент контакта обеих ног,
// не обрывая текущий шаг.

        double forwardSpeed =

                horizontalMovement.dot(rig.forward());

        if (running.canEnter(

                speed,

                lateralFraction,

                forwardSpeed

        )) {

            boolean started = running.tryStart(

                    rig,

                    leftFoot,

                    rightFoot,

                    horizontalMovement,

                    turning,

                    (side, position) -> findRunningTarget(

                            player,

                            rig,

                            side,

                            position

                    )

            );

            if (started) {

                FootSide runningSide =
                        running.getLastStartedSide();

                if (runningSide != null) {

                    lastStepSide = runningSide;

                }

                return true;

            }

        }

        double threshold = moving

                ? currentProfile.stepThreshold()

                : StepParameters.SETTLE_THRESHOLD;

        Vec3 predictedMovement = moving

                ? horizontalMovement

                : Vec3.ZERO;

        Vec3 leftFuture =
                leftIdeal.add(predictedMovement);

        Vec3 rightFuture =
                rightIdeal.add(predictedMovement);

        double leftNeed = Math.max(

                leftDistance,

                leftFoot.horizontalDistanceTo(leftFuture)

        );

        double rightNeed = Math.max(

                rightDistance,

                rightFoot.horizontalDistanceTo(rightFuture)

        );

        // Необходимость перестановки из-за вращения.

        boolean leftTurn = turning.needsTurnStep(

                FootSide.LEFT,

                moving

        );

        boolean rightTurn = turning.needsTurnStep(

                FootSide.RIGHT,

                moving

        );

        boolean leftNeedsStep =

                leftNeed > threshold

                        || leftTurn;

        boolean rightNeedsStep =

                rightNeed > threshold

                        || rightTurn;

        if (!leftNeedsStep && !rightNeedsStep) {

            return true;

        }

        FootState steppingFoot;

        // При повороте на месте выбираем
        // наиболее скрученную ногу.

        if (!moving && (leftTurn || rightTurn)) {

            steppingFoot = chooseTurningFoot(

                    leftTurn,

                    rightTurn

            );

        } else {

            steppingFoot = chooseSteppingFoot(

                    leftNeedsStep,

                    rightNeedsStep,

                    leftNeed,

                    rightNeed,

                    lateralSpeed,

                    horizontalMovement,

                    leftIdeal,

                    rightIdeal

            );

        }

        FootState supportFoot = steppingFoot == leftFoot

                ? rightFoot

                : leftFoot;

        Vec3 ideal = steppingFoot == leftFoot

                ? leftIdeal

                : rightIdeal;

        Vec3 supportIdeal = steppingFoot == leftFoot

                ? rightIdeal

                : leftIdeal;

        boolean turnStep = !moving

                && turning.needsTurnStep(

                steppingFoot.getSide(),

                false

        );

        int duration = calculateSafeDuration(

                supportFoot,

                supportIdeal,

                horizontalMovement,

                rig

        );

        if (turnStep) {

            duration =
                    TurningParameters.TURN_STEP_DURATION;

            if (turning.needsUrgentStep(

                    steppingFoot.getSide()

            )) {

                duration = 3;

            }

        }

        double predictionTicks = moving

                ? Math.min(

                currentProfile.predictionTicks(),

                duration * 1.5

        )

                : 0.0;

        Vec3 prediction = limitLength(

                horizontalMovement.scale(predictionTicks),

                currentProfile.maxPrediction()

        );

        Vec3 target = findWalkingTarget(

                player,

                rig,

                steppingFoot.getSide(),

                supportFoot,

                ideal,

                ideal.add(prediction)

        );

        if (target == null) {

            return fail("No valid step target");

        }

        double actualStepLength =
                steppingFoot.horizontalDistanceTo(target);

        // При повороте разрешаем поднять ногу
        // даже без заметного перемещения её центра.

        if (actualStepLength < 0.015 && !turnStep) {

            return true;

        }

        double heightFactor = Math.clamp(

                actualStepLength

                        / StepParameters.SHORT_STEP_LENGTH,

                0.30,

                1.0

        );

        double height = turnStep

                ? TurningParameters.TURN_STEP_HEIGHT

                : currentProfile.stepHeight() * heightFactor;

        steppingFoot.startStep(

                target,

                duration,

                height

        );

        turning.onStepStarted(

                steppingFoot.getSide()

        );

        lastStepSide = steppingFoot.getSide();

        return true;

    }

    private boolean initialize(

            Player player,

            RigSnapshot rig,

            Vec3 leftIdeal,

            Vec3 rightIdeal

    ) {

        Vec3 leftGround =
                findGround(player, rig, leftIdeal);

        Vec3 rightGround =
                findGround(player, rig, rightIdeal);

        if (leftGround == null || rightGround == null) {

            return false;

        }

        leftFoot.plant(leftGround);

        rightFoot.plant(rightGround);

        previousRoot = rig.root();

        turning.initialize(player.yBodyRot);

        initialized = true;

        return true;

    }

    private FootState chooseTurningFoot(

            boolean leftTurn,

            boolean rightTurn

    ) {

        if (leftTurn && !rightTurn) {

            return leftFoot;

        }

        if (rightTurn && !leftTurn) {

            return rightFoot;

        }

        double leftError =

                turning.getTurnError(FootSide.LEFT);

        double rightError =

                turning.getTurnError(FootSide.RIGHT);

        if (Math.abs(leftError - rightError) > 3.0) {

            return leftError > rightError

                    ? leftFoot

                    : rightFoot;

        }

        // При одинаковом скручивании
        // первой переставляется внешняя нога.

        double velocity =
                turning.getAngularVelocity();

        if (Math.abs(velocity) > 0.5) {

            return velocity > 0.0

                    ? rightFoot

                    : leftFoot;

        }

        return lastStepSide == FootSide.LEFT

                ? rightFoot

                : leftFoot;

    }

    private FootState chooseSteppingFoot(

            boolean leftNeedsStep,

            boolean rightNeedsStep,

            double leftNeed,

            double rightNeed,

            double lateralSpeed,

            Vec3 movement,

            Vec3 leftIdeal,

            Vec3 rightIdeal

    ) {

        if (leftNeedsStep && !rightNeedsStep) {

            return leftFoot;

        }

        if (rightNeedsStep && !leftNeedsStep) {

            return rightFoot;

        }

        if (movement.lengthSqr() > 0.00001) {

            Vec3 direction = movement.normalize();

            double leftLag = leftIdeal

                    .subtract(leftFoot.getPosition())

                    .dot(direction);

            double rightLag = rightIdeal

                    .subtract(rightFoot.getPosition())

                    .dot(direction);

            if (Math.abs(leftLag - rightLag) > 0.045) {

                return leftLag > rightLag

                        ? leftFoot

                        : rightFoot;

            }

        }

        if (Math.abs(lateralSpeed) > 0.02) {

            return lateralSpeed > 0.0

                    ? leftFoot

                    : rightFoot;

        }

        if (Math.abs(leftNeed - rightNeed) > 0.055) {

            return leftNeed > rightNeed

                    ? leftFoot

                    : rightFoot;

        }

        return lastStepSide == FootSide.LEFT

                ? rightFoot

                : leftFoot;

    }

    private boolean updateSwingingFoot(

            Player player,

            RigSnapshot rig,

            FootState swingingFoot,

            FootState supportFoot,

            Vec3 ideal,

            Vec3 supportIdeal,

            Vec3 movement

    ) {

        int remainingTicks =
                swingingFoot.getRemainingTicks();

        int duration =
                swingingFoot.getStepDuration();

        double speed = movement.length();

        boolean moving =
                speed >= StepParameters.STOP_SPEED;

        Vec3 nextSupportIdeal =

                supportIdeal.add(movement);

        Vec3 supportDifference =

                supportFoot.getPosition()

                        .subtract(nextSupportIdeal);

        double supportDistance = Math.sqrt(

                supportDifference.x * supportDifference.x

                        + supportDifference.z

                        * supportDifference.z

        );

        double supportLateralError = Math.abs(

                supportDifference.dot(rig.left())

        );

        boolean finishEarly =

                supportDistance > 0.49

                        || supportLateralError > 0.275;

        if (turning.needsUrgentStep(

                supportFoot.getSide()

        ) && swingingFoot.getProgress() >= 0.55) {

            finishEarly = true;

        }

        int futureTicks = finishEarly

                ? 0

                : Math.max(0, remainingTicks - 1);

        Vec3 landingIdeal = ideal.add(

                movement.scale(futureTicks)

        );

        double leadTicks = Math.min(

                duration * 0.5,

                currentProfile.stepDuration() * 0.5

        );

        Vec3 lead = moving

                ? movement.scale(leadTicks)

                : Vec3.ZERO;

        lead = limitLength(lead, 0.45);

        Vec3 desiredTarget = landingIdeal.add(lead);

        // Сокращаем всю прогнозируемую
        // траекторию относительно текущего
        // положения крепления ноги.

        Vec3 target = findWalkingTarget(

                player,

                rig,

                swingingFoot.getSide(),

                supportFoot,

                ideal,

                desiredTarget

        );

        if (target == null) {

            return false;

        }

        swingingFoot.tickAdaptive(

                target,

                finishEarly

        );

        constrainSwingNearWall(

                player,

                rig,

                swingingFoot

        );

        return true;

    }

    private int calculateSafeDuration(

            FootState supportFoot,

            Vec3 supportIdeal,

            Vec3 movement,

            RigSnapshot rig

    ) {

        int duration = currentProfile.stepDuration();

        while (duration > 1) {

            Vec3 predictedIdeal = supportIdeal.add(

                    movement.scale(duration)

            );

            Vec3 difference = supportFoot.getPosition()

                    .subtract(predictedIdeal);

            double lateralError = Math.abs(

                    difference.dot(rig.left())

            );

            double horizontalDistance = Math.sqrt(

                    difference.x * difference.x

                            + difference.z * difference.z

            );

            if (horizontalDistance < 0.50

                    && lateralError < 0.28) {

                break;

            }

            duration--;

        }

        return duration;

    }

    private Vec3 enforceStanceWidth(

            Vec3 target,

            FootState otherFoot,

            FootSide side,

            RigSnapshot rig

    ) {

        Vec3 difference =
                target.subtract(otherFoot.getPosition());

        double lateralDistance =

                difference.dot(rig.left())

                        * side.sign();

        if (lateralDistance

                < StepParameters.MIN_STANCE_WIDTH) {

            double correction =

                    StepParameters.MIN_STANCE_WIDTH

                            - lateralDistance;

            target = target.add(

                    rig.left().scale(

                            correction * side.sign()

                    )

            );

        }

        return target;

    }

    private boolean isFootReachable(

            FootState foot,

            RigSnapshot rig

    ) {

        Vec3 nominalHip = rig.root().add(

                rig.left().scale(

                        foot.getSide().sign()

                                * LegGeometry.HIP_OFFSET

                )

        );

        Vec3 difference =

                foot.getPosition().subtract(nominalHip);

        double horizontalDistance = Math.sqrt(

                difference.x * difference.x

                        + difference.z * difference.z

        );

        double lateralError = Math.abs(

                difference.dot(rig.left())

        );

        double maxDistance = Math.max(

                currentProfile.maxFootDistance(),

                0.50

        );

        return horizontalDistance <= maxDistance

                && lateralError

                <= StepParameters.MAX_LATERAL_ERROR;

    }

    private Vec3 getIdealPosition(

            RigSnapshot rig,

            FootSide side,

            double stanceOffset

    ) {

        return rig.root().add(

                rig.left().scale(

                        side.sign() * stanceOffset

                )

        );

    }

    private boolean validateFoot(

            Player player,

            RigSnapshot rig,

            FootState foot

    ) {

        Vec3 checkPosition = foot.isSwinging()

                ? foot.getStepTarget()

                : foot.getPlantedPosition();

        Vec3 ground = findGround(

                player,

                rig,

                checkPosition

        );

        return ground != null

                && Math.abs(

                ground.y - checkPosition.y

        ) <= StepParameters.SURFACE_TOLERANCE;

    }

    private Vec3 findGround(

            Player player,

            RigSnapshot rig,

            Vec3 desiredPosition

    ) {

        FootContact contact = FootContactSolver.solve(

                player,

                desiredPosition,

                rig.forward(),

                rig.left()

        );

        if (!contact.hasSupport()) {

            return null;

        }

        if (contact.supportRatio() < 0.99) {

            return null;

        }

        double heightDifference =

                contact.supportHeight()

                        - rig.root().y;

        if (Math.abs(heightDifference)

                > StepParameters.SURFACE_TOLERANCE) {

            return null;

        }

        return new Vec3(

                desiredPosition.x,

                contact.supportHeight(),

                desiredPosition.z

        );

    }

    private Vec3 limitLength(

            Vec3 vector,

            double maximum

    ) {

        if (vector.lengthSqr() <= maximum * maximum) {

            return vector;

        }

        return vector.normalize().scale(maximum);

    }

    // Адаптивный поиск поверхности для ходьбы.
    // Сохраняем минимальную ширину стойки.

    private Vec3 findWalkingTarget(

            Player player,

            RigSnapshot rig,

            FootSide side,

            FootState supportFoot,

            Vec3 ideal,

            Vec3 desired

    ) {

        Vec3 anchor = enforceStanceWidth(

                ideal,

                supportFoot,

                side,

                rig

        );

        Vec3 target = enforceStanceWidth(

                desired,

                supportFoot,

                side,

                rig

        );

        return FootPlacementSolver.find(

                player,

                rig,

                anchor,

                target,

                candidate -> {

                    Vec3 corrected = enforceStanceWidth(

                            candidate,

                            supportFoot,

                            side,

                            rig

                    );

                    return findGround(

                            player,

                            rig,

                            corrected

                    );

                }

        );

    }

    // Адаптивный поиск поверхности для бега.

    private Vec3 findRunningTarget(

            Player player,

            RigSnapshot rig,

            FootSide side,

            Vec3 desired

    ) {

        Vec3 anchor = getIdealPosition(

                rig,

                side,

                LegGeometry.HIP_OFFSET

        );

        return FootPlacementSolver.find(

                player,

                rig,

                anchor,

                desired,

                candidate -> findGround(

                        player,

                        rig,

                        candidate

                )

        );

    }

    // Поиск подходящего места
    // для тормозящего шага.

    private Vec3 findBrakingTarget(

            Player player,

            RigSnapshot rig,

            FootSide side,

            Vec3 desired

    ) {

        Vec3 anchor = getIdealPosition(

                rig,

                side,

                StanceParameters.IDLE_FOOT_OFFSET

        );

        FootState other = side == FootSide.LEFT

                ? rightFoot

                : leftFoot;

        return findWalkingTarget(

                player,

                rig,

                side,

                other,

                anchor,

                desired

        );

    }

    // Дополнительное ограничение фактической
    // позиции переносимой ноги возле стены.

    private void constrainSwingNearWall(

            Player player,

            RigSnapshot rig,

            FootState foot

    ) {

        if (!foot.isSwinging()) {

            return;

        }

        Vec3 position = foot.getPosition();

        Vec3 limited = FootPlacementSolver.limitByWall(

                player,

                rig,

                position

        );

        foot.setSwingPosition(limited);

    }

    private boolean fail(String reason) {

        Kinetica.LOGGER.info(

                "[StepPlanner] Reset: {}",

                reason

        );

        reset();

        return false;

    }

    public double getFootYaw(

            FootSide side,

            float partialTick

    ) {

        return turning.getWorldYaw(

                side,

                partialTick

        );

    }

    public double getAngularVelocity() {

        return turning.getAngularVelocity();

    }

    public GaitProfile getCurrentProfile() {

        return currentProfile;

    }

    public WalkingFrame snapshot() {

        return new WalkingFrame(

                leftFoot.snapshot(),

                rightFoot.snapshot()

        );

    }

    public void reset() {

        initialized = false;

        previousRoot = Vec3.ZERO;

        leftFoot.reset();

        rightFoot.reset();

        turning.reset();

        running.reset();

        braking.reset();

        previousMovement = Vec3.ZERO;

        recoveryInterpolation = false;

        brakingEventLatched = false;

        lastStepSide = FootSide.RIGHT;

        currentProfile =
                GaitAnalyzer.analyze(0.0, 0.0);

    }

    public boolean isRunningActive() {

        return running.isActive();

    }

    public RunningPhase getRunningPhase() {

        return running.getPhase();

    }

    public int getRunningSupportTicks() {

        return running.getSupportTicks();

    }

    public boolean isBrakingActive() {

        return braking.isActive();

    }

    public BrakingPhase getBrakingPhase() {

        return braking.getPhase();

    }

    public boolean usesRecoveryInterpolation() {

        return recoveryInterpolation;

    }

}