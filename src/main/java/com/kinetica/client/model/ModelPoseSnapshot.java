package com.kinetica.client.model;

import net.minecraft.client.model.PlayerModel;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;

public final class ModelPoseSnapshot {

    private PartPose head;

    private PartPose body;

    private PartPose leftArm;

    private PartPose rightArm;

    private PartPose leftLeg;

    private PartPose rightLeg;

    private boolean captured;

    public void capture(PlayerModel<?> model) {

        head = model.head.storePose();

        body = model.body.storePose();

        leftArm = model.leftArm.storePose();

        rightArm = model.rightArm.storePose();

        leftLeg = model.leftLeg.storePose();

        rightLeg = model.rightLeg.storePose();

        captured = true;

    }

    public void restore(PlayerModel<?> model) {

        if (!captured) {

            return;

        }

        restorePart(model.head, head);

        restorePart(model.body, body);

        restorePart(model.leftArm, leftArm);

        restorePart(model.rightArm, rightArm);

        restorePart(model.leftLeg, leftLeg);

        restorePart(model.rightLeg, rightLeg);

        model.hat.copyFrom(model.head);

        model.jacket.copyFrom(model.body);

        model.leftSleeve.copyFrom(model.leftArm);

        model.rightSleeve.copyFrom(model.rightArm);

        model.leftPants.copyFrom(model.leftLeg);

        model.rightPants.copyFrom(model.rightLeg);

        captured = false;

    }

    private static void restorePart(
            ModelPart part,
            PartPose pose
    ) {

        part.loadPose(pose);

    }

}