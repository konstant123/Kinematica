package com.kinetica.client.model;

import com.kinetica.client.animation.LegsIKController;

import com.kinetica.rig.ik.LegIKResult;

import com.kinetica.rig.pose.BalancePose;
import com.kinetica.rig.pose.LegsPose;
import com.kinetica.rig.pose.TerrainPose;

import net.minecraft.client.model.PlayerModel;

import net.minecraft.client.model.geom.ModelPart;

import com.kinetica.client.animation.AnimationManager;

import com.kinetica.client.animation.contact.SoftGroundContact;

import com.kinetica.locomotion.balance.BalanceState;

import com.kinetica.rig.RigSnapshot;

import net.minecraft.client.Minecraft;

import net.minecraft.client.player.LocalPlayer;

import com.kinetica.locomotion.stepping.WalkingFrame;

import com.kinetica.rig.pose.FullBodyPose;

public final class PlayerPoseApplier {

    private PlayerPoseApplier() {}

    private static final float TORSO_LENGTH =
            12.0f;

    public static void apply(

            PlayerModel<?> model,

            TerrainPose terrain,

            BalancePose balance

    ) {

        LegsPose legs = LegsIKController.solve(

                terrain,

                balance

        );

        Minecraft minecraft = Minecraft.getInstance();

        LocalPlayer player = minecraft.player;

        float partialTick = minecraft.getTimer()
                .getGameTimeDeltaPartialTick(false);

        WalkingFrame walking =
                AnimationManager.getWalkingFrame(partialTick);

        boolean proceduralWalking = walking != null;

        RigSnapshot rig =
                AnimationManager.getCurrentRig();

        BalanceState balanceState =
                AnimationManager.getBalanceState();

        double leftContactWeight;

        double rightContactWeight;

        if (proceduralWalking) {

            // Теперь реальный контакт определяется
            // состоянием конкретной ноги

            leftContactWeight =
                    walking.leftFoot().contactWeight();

            rightContactWeight =
                    walking.rightFoot().contactWeight();

        } else {

            // Предыдущая система контакта

            leftContactWeight =
                    SoftGroundContact.getContactWeight(

                            player,

                            rig,

                            balanceState,

                            legs.leftLeg(),

                            true

                    );

            rightContactWeight =
                    SoftGroundContact.getContactWeight(

                            player,

                            rig,

                            balanceState,

                            legs.rightLeg(),

                            false

                    );

        }

        applyUpperBody(

                model,

                terrain,

                balance

        );

        applyLeg(

                model.leftLeg,

                legs.leftLeg(),

                leftContactWeight,

                proceduralWalking

        );

        applyLeg(

                model.rightLeg,

                legs.rightLeg(),

                rightContactWeight,

                proceduralWalking

        );

        if (walking != null) {

            FullBodyPose fullBodyPose =

                    AnimationManager.getFullBodyPose(
                            partialTick
                    );

            FullBodyModelApplier.apply(

                    model,

                    fullBodyPose

            );

        }

        synchronizeClothing(model);

    }

    private static void applyUpperBody(

            PlayerModel<?> model,

            TerrainPose terrain,

            BalancePose balance

    ) {

        float bodyOffsetY =
                ModelSpace.worldYToModelY(

                        terrain.pelvisOffsetY()

                );

        float pelvisOffsetX =
                ModelSpace.sideToModelX(

                        balance.pelvisOffsetX()

                );

        float roll =
                (float) balance.torsoRoll();

        float sin =
                (float) Math.sin(roll);

        float cos =
                (float) Math.cos(roll);

        // Вращение позвоночника вокруг таза

        float torsoOffsetX =
                pelvisOffsetX
                        + TORSO_LENGTH * sin;

        float torsoOffsetY =
                bodyOffsetY
                        + TORSO_LENGTH * (1.0f - cos);

        // Туловище

        model.body.x += torsoOffsetX;

        model.body.y += torsoOffsetY;

        model.body.zRot += roll;

        // Голова

        model.head.x += torsoOffsetX;

        model.head.y += torsoOffsetY;

        model.head.zRot +=
                (float) balance.headRoll();

        // Точки крепления рук

        transformShoulder(

                model.leftArm,

                torsoOffsetX,

                torsoOffsetY,

                sin,

                cos

        );

        transformShoulder(

                model.rightArm,

                torsoOffsetX,

                torsoOffsetY,

                sin,

                cos

        );

        // Балансировка руками

        model.leftArm.zRot -=
                (float) balance.leftArmRoll();

        model.rightArm.zRot +=
                (float) balance.rightArmRoll();

    }

    private static void applyLeg(

            ModelPart leg,

            LegIKResult result,

            double contactWeight,

            boolean proceduralWalking

    ) {

        // Смещение точки крепления

        leg.x += ModelSpace.sideToModelX(

                result.pivotOffsetX()

        );

        leg.y += ModelSpace.worldYToModelY(

                result.pivotOffsetY()

        );

        leg.z += ModelSpace.forwardToModelZ(

                result.pivotOffsetForward()

        );

        if (proceduralWalking) {

            // Полная замена ванильной анимации ног

            leg.xRot = (float) result.pitch();

            leg.yRot = 0.0f;

            leg.zRot = (float) result.roll();

        } else {

            // Старый режим адаптации

            leg.xRot += (float) result.pitch();

            leg.zRot += (float) result.roll();

        }

        // Визуальное погружение опорной ноги

        double penetration =
                SoftGroundContact.calculatePenetration(

                        result,

                        contactWeight

                );

        leg.y += ModelSpace.blocksToPixels(

                penetration

        );

    }

    private static void transformShoulder(

            ModelPart arm,

            float torsoOffsetX,

            float torsoOffsetY,

            float sin,

            float cos

    ) {

        float originalX = arm.x;

        float originalY = arm.y;

        arm.x = torsoOffsetX
                + originalX * cos
                - originalY * sin;

        arm.y = torsoOffsetY
                + originalX * sin
                + originalY * cos;

    }

    private static void synchronizeClothing(
            PlayerModel<?> model
    ) {

        model.hat.copyFrom(model.head);

        model.jacket.copyFrom(model.body);

        model.leftSleeve.copyFrom(model.leftArm);

        model.rightSleeve.copyFrom(model.rightArm);

        model.leftPants.copyFrom(model.leftLeg);

        model.rightPants.copyFrom(model.rightLeg);

    }

}