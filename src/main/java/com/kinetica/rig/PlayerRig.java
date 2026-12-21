package com.kinetica.rig;

import com.kinetica.physics.contact.FootContact;
import com.kinetica.physics.contact.FootContactSolver;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class PlayerRig {

    private PlayerRig() {
    }

    public static RigSnapshot calculate(Player player) {

        Vec3 root = player.position();

        Vec3 forward = getForwardDirection(player);

        Vec3 left = getLeftDirection(player);

        // Таз

        Vec3 pelvis = root.add(
                0.0,
                PlayerDimensions.PELVIS_HEIGHT,
                0.0
        );

        // Позвоночник и голова

        Vec3 neck = root.add(
                0.0,
                PlayerDimensions.NECK_HEIGHT,
                0.0
        );

        Vec3 head = root.add(
                0.0,
                PlayerDimensions.HEAD_CENTER_HEIGHT,
                0.0
        );

        // Начальная оценка центра масс

        Vec3 centerOfMass = root.add(
                0.0,
                PlayerDimensions.INITIAL_COM_HEIGHT,
                0.0
        );

        // Точки крепления ног

        Vec3 leftHip = pelvis.add(
                left.scale(PlayerDimensions.HIP_OFFSET)
        );

        Vec3 rightHip = pelvis.add(
                left.scale(-PlayerDimensions.HIP_OFFSET)
        );

        // Плечи

        Vec3 shoulderCenter = neck.add(
                0.0,
                -PlayerDimensions.SHOULDER_DROP,
                0.0
        );

        Vec3 leftShoulder = shoulderCenter.add(
                left.scale(PlayerDimensions.SHOULDER_OFFSET)
        );

        Vec3 rightShoulder = shoulderCenter.add(
                left.scale(-PlayerDimensions.SHOULDER_OFFSET)
        );

        // Руки

        Vec3 leftHand = leftShoulder.add(
                0.0,
                -PlayerDimensions.ARM_LENGTH,
                0.0
        );

        Vec3 rightHand = rightShoulder.add(
                0.0,
                -PlayerDimensions.ARM_LENGTH,
                0.0
        );

        // Номинальное положение ног

        Vec3 leftFootPosition =
                getLeftFootPosition(player);

        Vec3 rightFootPosition =
                getRightFootPosition(player);

        // Анализ поверхности

        FootContact leftFoot = FootContactSolver.solve(
                player,
                leftFootPosition,
                forward,
                left
        );

        FootContact rightFoot = FootContactSolver.solve(
                player,
                rightFootPosition,
                forward,
                left
        );

        return new RigSnapshot(
                root,
                pelvis,
                centerOfMass,
                neck,
                head,
                leftHip,
                rightHip,
                leftShoulder,
                rightShoulder,
                leftHand,
                rightHand,
                forward,
                left,
                leftFoot,
                rightFoot
        );
    }

    public static Vec3 getLeftFootPosition(
            Player player
    ) {

        return player.position().add(
                getLeftDirection(player)
                        .scale(PlayerDimensions.HIP_OFFSET)
        );
    }

    public static Vec3 getRightFootPosition(
            Player player
    ) {

        return player.position().add(
                getLeftDirection(player)
                        .scale(-PlayerDimensions.HIP_OFFSET)
        );
    }

    public static Vec3 getLeftDirection(
            Player player
    ) {

        double yaw = Math.toRadians(
                player.yBodyRot
        );

        return new Vec3(
                Math.cos(yaw),
                0.0,
                Math.sin(yaw)
        );
    }

    public static Vec3 getForwardDirection(
            Player player
    ) {

        double yaw = Math.toRadians(
                player.yBodyRot
        );

        return new Vec3(
                -Math.sin(yaw),
                0.0,
                Math.cos(yaw)
        );
    }
}