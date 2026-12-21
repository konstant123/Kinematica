package com.kinetica.client.animation;

import com.kinetica.locomotion.stepping.FootFrame;
import com.kinetica.locomotion.stepping.FootPhase;
import com.kinetica.locomotion.stepping.WalkingFrame;

import com.kinetica.math.DampedSpring;

import com.kinetica.rig.RigSnapshot;

import com.kinetica.rig.pose.FullBodyPose;

import com.kinetica.rig.stance.StanceParameters;

import net.minecraft.world.entity.player.Player;

import net.minecraft.world.phys.Vec3;

import com.kinetica.locomotion.running.RunningPhase;

public final class FullBodyController {

    private static final double DT = 1.0 / 20.0;

    private final IdleMotionController idleMotion =
            new IdleMotionController();

    private final CorneringController cornering =
            new CorneringController();

    private final BrakingInertiaController braking =
            new BrakingInertiaController();

    // Положение персонажа в предыдущем тике.

    private Vec3 previousPosition;

    private double previousForwardSpeed;

    private boolean initialized;

    private FullBodyPose previousPose =
            FullBodyPose.ZERO;

    private FullBodyPose currentPose =
            FullBodyPose.ZERO;

    // Пружины различных частей тела.

    private final DampedSpring stanceSpring =
            new DampedSpring();

    private final DampedSpring pelvisSpring =
            new DampedSpring();

    private final DampedSpring heightSpring =
            new DampedSpring();

    private final DampedSpring pitchSpring =
            new DampedSpring();

    private final DampedSpring rollSpring =
            new DampedSpring();

    private final DampedSpring shoulderSpring =
            new DampedSpring();

    private final DampedSpring leftArmSpring =
            new DampedSpring();

    private final DampedSpring rightArmSpring =
            new DampedSpring();

    private final DampedSpring armSpreadSpring =
            new DampedSpring();

    private final DampedSpring runSpring =
            new DampedSpring();

    public void tick(

            Player player,

            RigSnapshot rig,

            WalkingFrame walking

    ) {

        if (walking == null) {

            reset();

            return;

        }

        Vec3 position = player.position();

        if (previousPosition == null) {

            previousPosition = position;

        }

        Vec3 movement =
                position.subtract(previousPosition);

        previousPosition = position;

        double speed = Math.sqrt(

                movement.x * movement.x

                        + movement.z * movement.z

        );

        double forwardSpeed =
                movement.dot(rig.forward());

        double acceleration =

                forwardSpeed
                        - previousForwardSpeed;

        previousForwardSpeed = forwardSpeed;

        FootFrame leftFoot =
                walking.leftFoot();

        FootFrame rightFoot =
                walking.rightFoot();

        boolean leftSwinging =

                leftFoot.phase()
                        == FootPhase.SWINGING;

        boolean rightSwinging =

                rightFoot.phase()
                        == FootPhase.SWINGING;

        boolean stationary =
                speed < 0.003;

        boolean standing =

                stationary

                        && !leftSwinging

                        && !rightSwinging;

        idleMotion.tick(stationary);

        double idleWeight =
                idleMotion.getWeight();

        double breathing =
                idleMotion.getBreathing();

        // Интенсивность движения.

        double moveWeight = clamp(

                speed / 0.10,

                0.0,

                1.0

        );

        // Переход к бегу.

        double runWeight = clamp(

                (speed - 0.10) / 0.125,

                0.0,

                1.0

        );

        cornering.tick(

                movement,

                rig.left(),

                runWeight

        );

        braking.tick(

                movement,

                rig.forward()

        );

        double cornerLean =
                cornering.getLean();

        // Расслабленная стойка.

        double stanceTarget =
                stationary ? 1.0 : 0.0;

        // Положение ног относительно тела.

        double leftForward =

                leftFoot.position()

                        .subtract(rig.root())

                        .dot(rig.forward());

        double rightForward =

                rightFoot.position()

                        .subtract(rig.root())

                        .dot(rig.forward());

        // Разница между положениями ног.

        double stride = clamp(

                (leftForward - rightForward)
                        / 0.70,

                -1.0,

                1.0

        );

        // Определяем, какая нога сейчас
        // принимает на себя вес тела.

        double supportSide = 0.0;

        double swingProgress = 0.0;

        if (leftSwinging && !rightSwinging) {

            supportSide = -1.0;

            swingProgress = leftFoot.progress();

        } else if (rightSwinging && !leftSwinging) {

            supportSide = 1.0;

            swingProgress = rightFoot.progress();

        }

        // Максимальный перенос веса
        // приходится на середину шага.

        double supportCurve =

                Math.sin(Math.PI * swingProgress);

        supportCurve *= supportCurve;

        // Боковое смещение таза.

        double sideAmplitude = lerp(

                0.037,

                0.022,

                runWeight

        );

        double pelvisTarget =

                supportSide

                        * supportCurve

                        * sideAmplitude

                        + idleWeight

                        * StanceParameters.IDLE_WEIGHT_SHIFT;

        // Вертикальное движение тела.

        double verticalAmplitude = lerp(

                0.035,

                0.060,

                runWeight

        );

        double heightTarget =

                -verticalAmplitude

                        * (1.0 - supportCurve)

                        * moveWeight

                        + breathing

                        * StanceParameters.BREATH_HEIGHT;

        // Дополнительная амортизация
        // в начале переноса веса.

        if (leftSwinging || rightSwinging) {

            double impact = Math.exp(

                    -swingProgress * 12.0

            );

            heightTarget -=

                    impact

                            * 0.018

                            * moveWeight;

        }

        // Отдельная вертикальная динамика бега.

        if (AnimationManager.isRunningActive()) {

            RunningPhase runningPhase =

                    AnimationManager.getRunningPhase();

            int contactTicks =

                    AnimationManager.getRunningSupportTicks();

            if (runningPhase == RunningPhase.FLIGHT) {

                // Прогресс более позднего
                // из двух переносов ноги.

                double flightProgress = Math.min(

                        leftFoot.progress(),

                        rightFoot.progress()

                );

                // При стандартном цикле полёт
                // продолжается первую треть переноса.

                double flightT = clamp(

                        flightProgress * 3.0,

                        0.0,

                        1.0

                );

                double flightArc =

                        4.0 * flightT * (1.0 - flightT);

                // Тело приподнимается над поверхностью.

                heightTarget =

                        0.015 + flightArc * 0.090;

                // В полёте нет опорной ноги.

                pelvisTarget = 0.0;

            } else if (

                    runningPhase == RunningPhase.LEFT_SUPPORT

                            || runningPhase
                            == RunningPhase.RIGHT_SUPPORT

            ) {

                // Амортизация постановки ноги.

                double compression = switch (contactTicks) {

                    case 0 -> 0.45;

                    case 1 -> 1.0;

                    case 2 -> 0.55;

                    default -> 0.0;

                };

                heightTarget =

                        -0.065 * compression;

                double runningSupport =

                        runningPhase == RunningPhase.LEFT_SUPPORT

                                ? 1.0

                                : -1.0;

                pelvisTarget =

                        runningSupport

                                * 0.022

                                * compression;

            }

        }

        // Наклон корпуса.

        double forwardDirection = clamp(

                forwardSpeed / 0.10,

                -1.0,

                1.0

        );

        double locomotionPitch =

                Math.toRadians(

                        lerp(3.5, 18.0, runWeight)

                ) * forwardDirection;

        // Реакция корпуса на ускорение
        // и торможение.

        // Наклон при разгоне.
        // Торможением теперь управляет
        // отдельная система инерции.

        double accelerationPitch =

                Math.toRadians(8.0)

                        * clamp(

                        acceleration / 0.045,

                        0.0,

                        1.0

                );

        double bodyPitchTarget =

                locomotionPitch
                        + accelerationPitch;

        // Боковой наклон корпуса.

        double bodyRollTarget =

                supportSide

                        * supportCurve

                        * Math.toRadians(3.0)

                        - idleWeight

                        * Math.toRadians(2.5)

                        + cornerLean;

        // Плечи поворачиваются
        // в противофазе относительно ног.

        double turnVelocity =

                AnimationManager.getAngularVelocity();

        double turnIntensity = clamp(

                turnVelocity / 12.0,

                -1.0,

                1.0

        );

// Плечи слегка запаздывают
// относительно поворачивающегося тела.

        double turningShoulderYaw =

                turnIntensity

                        * Math.toRadians(7.0);

        double shoulderYawTarget =

                -stride

                        * Math.toRadians(

                        lerp(7.0, 15.0, runWeight)

                )

                        + idleWeight

                        * Math.toRadians(3.5)

                        + turningShoulderYaw;

        // Амплитуда движения рук.

        double armAmplitude =

                Math.toRadians(

                        lerp(31.0, 72.0, runWeight)

                );

        double armDrive = stride;

        double exaggeratedDrive = Math.sin(

                stride * Math.PI * 0.5

        );

// При беге делаем движение
// рук более размашистым.

        armDrive = lerp(

                armDrive,

                exaggeratedDrive,

                runWeight * 0.65

        );

        double leftArmSwing =

                armDrive * armAmplitude;

        double rightArmSwing =

                -armDrive * armAmplitude;

// Передняя и задняя фазы взмаха
// получают разную амплитуду.

        if (leftArmSwing < 0.0) {

            leftArmSwing *=

                    1.0 + 0.10 * runWeight;

        } else {

            leftArmSwing *=

                    1.0 - 0.10 * runWeight;

        }

        if (rightArmSwing < 0.0) {

            rightArmSwing *=

                    1.0 + 0.10 * runWeight;

        } else {

            rightArmSwing *=

                    1.0 - 0.10 * runWeight;

        }

        double leftArmTarget =

                leftArmSwing

                        + StanceParameters.ARM_PITCH

                        + idleWeight * Math.toRadians(4.0)

                        + breathing * Math.toRadians(0.6);

        double rightArmTarget =

                rightArmSwing

                        + StanceParameters.ARM_PITCH

                        - idleWeight * Math.toRadians(4.0)

                        + breathing * Math.toRadians(0.6);

        // Руки слегка расходятся
        // при увеличении скорости.

        double spreadTarget =

                StanceParameters.ARM_ROLL

                        + Math.toRadians(3.0)
                        * moveWeight

                        + Math.toRadians(1.5)
                        * runWeight;

        // Небольшое перемещение таза
        // внутрь поворота.

        double cornerPelvisOffset =

                Math.sin(cornerLean) * 0.085;

        pelvisTarget += cornerPelvisOffset;

        // Амортизация при резком торможении.

        heightTarget -= braking.getCompression();

        previousPose = currentPose;

        if (!initialized) {

            initialized = true;

            stanceSpring.reset(stanceTarget);

            leftArmSpring.reset(leftArmTarget);

            rightArmSpring.reset(rightArmTarget);

            armSpreadSpring.reset(spreadTarget);

        }



        // Обновляем систему пружин.

        stanceSpring.update(

                stanceTarget,
                3.5,
                DT

        );

        pelvisSpring.update(

                pelvisTarget,
                5.5,
                DT

        );

        heightSpring.update(

                heightTarget,
                6.0,
                DT

        );

        pitchSpring.update(

                bodyPitchTarget,
                3.6,
                DT

        );

        rollSpring.update(

                bodyRollTarget,
                4.5,
                DT

        );

        shoulderSpring.update(

                shoulderYawTarget,
                5.0,
                DT

        );

        double armFrequency = lerp(

                4.2,

                4.4,

                runWeight

        );

        leftArmSpring.update(

                leftArmTarget,

                armFrequency,

                DT

        );

        rightArmSpring.update(

                rightArmTarget,

                armFrequency,

                DT

        );

        armSpreadSpring.update(

                spreadTarget,
                3.5,
                DT

        );

        runSpring.update(

                runWeight,
                4.0,
                DT

        );

        // Голова сохраняет лишь небольшую
        // часть наклона туловища.

        // Итоговый наклон тела
        // с учётом остаточной инерции.

        double finalBodyPitch = clamp(

                pitchSpring.getValue()

                        + braking.getBodyPitch(),

                Math.toRadians(-20.0),

                Math.toRadians(32.0)

        );

        // Руки продолжают двигаться вперёд,
        // когда корпус уже тормозит.

        double finalLeftArmPitch = clamp(

                leftArmSpring.getValue()

                        - braking.getArmPitch(),

                Math.toRadians(-88.0),

                Math.toRadians(78.0)

        );

        double finalRightArmPitch = clamp(

                rightArmSpring.getValue()

                        - braking.getArmPitch(),

                Math.toRadians(-88.0),

                Math.toRadians(78.0)

        );

        // Голова компенсирует большую часть
        // инерционного наклона корпуса.

        double headPitch =

                pitchSpring.getValue() * 0.14

                        + braking.getBodyPitch() * 0.20;

        double headRoll =

                rollSpring.getValue() * 0.12;

        // Сохраняем итоговую позу текущего тика.

        currentPose = new FullBodyPose(

                stanceSpring.getValue(),

                pelvisSpring.getValue(),

                heightSpring.getValue(),

                finalBodyPitch,

                rollSpring.getValue(),

                shoulderSpring.getValue(),

                headPitch,

                headRoll,

                finalLeftArmPitch,

                finalRightArmPitch,

                armSpreadSpring.getValue(),

                runSpring.getValue()

        );

    }

    public FullBodyPose getInterpolatedPose(
            float partialTick
    ) {

        return previousPose.interpolate(

                currentPose,

                partialTick

        );

    }

    public void reset() {

        previousPosition = null;

        previousForwardSpeed = 0.0;

        initialized = false;

        previousPose = FullBodyPose.ZERO;

        currentPose = FullBodyPose.ZERO;

        stanceSpring.reset(0.0);

        pelvisSpring.reset(0.0);

        heightSpring.reset(0.0);

        pitchSpring.reset(0.0);

        rollSpring.reset(0.0);

        shoulderSpring.reset(0.0);

        leftArmSpring.reset(0.0);

        rightArmSpring.reset(0.0);

        armSpreadSpring.reset(0.0);

        runSpring.reset(0.0);

        idleMotion.reset();

        cornering.reset();

        braking.reset();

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

    private static double lerp(

            double start,

            double end,

            double alpha

    ) {

        return start + (end - start) * alpha;

    }

}