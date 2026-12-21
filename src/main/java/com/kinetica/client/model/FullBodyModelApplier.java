package com.kinetica.client.model;

import com.kinetica.rig.pose.FullBodyPose;

import com.kinetica.rig.stance.StanceParameters;

import net.minecraft.client.Minecraft;

import net.minecraft.client.model.PlayerModel;

import net.minecraft.client.model.geom.ModelPart;

import net.minecraft.world.entity.player.Player;

import org.joml.Vector3f;

import com.kinetica.locomotion.stepping.FootSide;

import com.kinetica.rig.ik.LegRotationSolver;

import com.kinetica.client.animation.FootOrientationController;

public final class FullBodyModelApplier {

    private FullBodyModelApplier() {

    }

    public static void apply(

            PlayerModel<?> model,

            FullBodyPose pose

    ) {

        Player player =
                Minecraft.getInstance().player;

        if (player == null) {

            return;

        }

        float pitch =
                (float) pose.bodyPitch();

        float yaw =
                (float) pose.shoulderYaw();

        float roll =
                (float) pose.bodyRoll();

        float pelvisX =

                ModelSpace.sideToModelX(

                        pose.pelvisSide()

                );

        float pelvisY =

                ModelSpace.worldYToModelY(

                        pose.bodyHeight()

                );

        // Вычисляем положение верхней части тела
        // при вращении относительно таза.

        Vector3f torsoVector = new Vector3f(

                0.0F,

                12.0F,

                0.0F

        );

        torsoVector

                .rotateX(pitch)

                .rotateY(yaw)

                .rotateZ(roll);

        float offsetX =
                pelvisX - torsoVector.x;

        float offsetY =
                pelvisY + 12.0F - torsoVector.y;

        float offsetZ =
                -torsoVector.z;

        // Корпус.

        model.body.x += offsetX;

        model.body.y += offsetY;

        model.body.z += offsetZ;

        model.body.xRot += pitch;

        model.body.yRot += yaw;

        model.body.zRot += roll;

        // Голова перемещается вместе с шеей,
        // но сохраняет собственную ориентацию.

        model.head.x += offsetX;

        model.head.y += offsetY;

        model.head.z += offsetZ;

        model.head.xRot +=
                (float) pose.headPitch();

        model.head.zRot +=
                (float) pose.headRoll();

        // Точки крепления рук должны следовать
        // за вращением плеч.

        transformShoulder(

                model.leftArm,

                offsetX,

                offsetY,

                offsetZ,

                pitch,

                yaw,

                roll

        );

        transformShoulder(

                model.rightArm,

                offsetX,

                offsetY,

                offsetZ,

                pitch,

                yaw,

                roll

        );

        // Не заменяем анимацию использования
        // предметов и активной атаки.

        boolean canAnimateArms =

                !player.isUsingItem()

                        && !player.swinging;

        if (canAnimateArms) {

            applyArms(model, pose);

        }

        // Разворот ног наружу
        // в расслабленной стойке.

        float partialTick = Minecraft.getInstance()

                .getTimer()

                .getGameTimeDeltaPartialTick(false);

        double leftTwist =

                FootOrientationController.getTwist(

                        FootSide.LEFT,

                        partialTick

                );

        double rightTwist =

                FootOrientationController.getTwist(

                        FootSide.RIGHT,

                        partialTick

                );

        applyFootYaw(

                model.leftLeg,

                leftTwist

        );

        applyFootYaw(

                model.rightLeg,

                rightTwist

        );

    }

    private static void applyArms(

            PlayerModel<?> model,

            FullBodyPose pose

    ) {

        double stance =
                pose.stanceWeight();

        double run =
                pose.runWeight();

        float spread =
                (float) pose.armSpread();

        float armYaw =

                (float) (

                        StanceParameters.ARM_YAW

                                * stance

                );

        double idleWeight = Math.clamp(

                pose.pelvisSide()

                        / StanceParameters.IDLE_WEIGHT_SHIFT,

                -1.0,

                1.0

        ) * stance;

        float asymmetry =

                (float) (

                        Math.toRadians(2.0)

                                * idleWeight

                );

        // Левая рука.

        model.leftArm.xRot =

                (float) pose.leftArmPitch();

        model.leftArm.zRot =

                -spread + asymmetry;

        model.leftArm.yRot = -armYaw;

        // Правая рука.

        model.rightArm.xRot =

                (float) pose.rightArmPitch();

        model.rightArm.zRot =

                spread + asymmetry;

        model.rightArm.yRot = armYaw;

        // Динамические точки крепления рук.

        applyArmTranslation(

                model.leftArm,

                pose.leftArmPitch(),

                1.0,

                run,

                stance,

                idleWeight,

                pose

        );

        applyArmTranslation(

                model.rightArm,

                pose.rightArmPitch(),

                -1.0,

                run,

                stance,

                idleWeight,

                pose

        );

    }

    private static void applyArmTranslation(

            ModelPart arm,

            double pitch,

            double side,

            double run,

            double stance,

            double idleWeight,

            FullBodyPose pose

    ) {

        // Отделяем базовое положение руки
        // от активного махового движения.

        double swing =

                pitch - StanceParameters.ARM_PITCH;

        double forward = -Math.sin(swing);

        double forwardAmount = Math.max(

                0.0,

                forward

        );

        double backwardAmount = Math.max(

                0.0,

                -forward

        );

        double swingAmount =
                Math.abs(forward);

        // Продольное движение плеча.

        double forwardTravel =

                0.80 + 0.80 * run;

        double offsetZ =

                -forward * forwardTravel;

        // Подъём плеча при выносе руки вперёд.

        double offsetY =

                -forwardAmount

                        * (0.45 + 0.70 * run)

                        + backwardAmount

                        * (0.15 + 0.15 * run);

        // Боковое движение плеча.

        double offsetX =

                side

                        * (

                        backwardAmount

                                * (0.20 + 0.15 * run)

                                - forwardAmount

                                * (0.15 + 0.10 * run)

                );

        // В состоянии покоя плечи немного ниже.

        offsetY += 0.40 * stance;

        // Асимметрия положения плеч.

        offsetY +=

                side

                        * idleWeight

                        * 0.28;

        offsetZ +=

                side

                        * idleWeight

                        * 0.22;

        // Небольшая дополнительная динамика.

        offsetX +=

                side

                        * swingAmount

                        * run

                        * 0.08;

        // Немного погружаем плечо внутрь
        // туловища при активном беге.

        offsetX -=

                side * run * 0.25;

        // Дополнительное удержание плеч
        // при наклоне тела в сторону.

        double cornerWeight = Math.clamp(

                Math.abs(pose.bodyRoll())

                        / Math.toRadians(15.0),

                0.0,

                1.0

        );

        offsetX -=

                side

                        * cornerWeight

                        * run

                        * 0.18;

        // Смещение рассчитывается в локальных
        // координатах туловища.

        Vector3f translation = new Vector3f(

                (float) offsetX,

                (float) offsetY,

                (float) offsetZ

        );

        translation

                .rotateX((float) pose.bodyPitch())

                .rotateY((float) pose.shoulderYaw())

                .rotateZ((float) pose.bodyRoll());

        arm.x += translation.x;

        arm.y += translation.y;

        arm.z += translation.z;

    }

    private static void transformShoulder(

            ModelPart arm,

            float offsetX,

            float offsetY,

            float offsetZ,

            float pitch,

            float yaw,

            float roll

    ) {

        Vector3f position = new Vector3f(

                arm.x,

                arm.y,

                arm.z

        );

        position

                .rotateX(pitch)

                .rotateY(yaw)

                .rotateZ(roll);

        arm.x = position.x + offsetX;

        arm.y = position.y + offsetY;

        arm.z = position.z + offsetZ;

    }

    private static void applyFootYaw(

            ModelPart leg,

            double yaw

    ) {

        if (Math.abs(yaw) < 0.00001) {

            return;

        }

        // Сохраняем исходные углы,
        // рассчитанные SingleBoneIK.

        double originalPitch = leg.xRot;

        double originalRoll = leg.zRot;

        // Вращаем ногу вокруг её собственной
        // продольной оси.

        Vector3f rotation =

                LegRotationSolver.calculateEulerAngles(

                        originalPitch,

                        originalRoll,

                        yaw

                );

        // Компенсируем только изменение
        // высоты нижнего ребра ноги.

        double heightCorrection =

                LegRotationSolver.calculateHeightCorrection(

                        originalPitch,

                        originalRoll,

                        yaw

                );

        // Применяем итоговую ориентацию.

        leg.xRot = rotation.x;

        leg.yRot = rotation.y;

        leg.zRot = rotation.z;

        // В системе координат модели Minecraft
        // положительная ось Y направлена вниз.

        leg.y += ModelSpace.worldYToModelY(

                heightCorrection

        );

    }

}