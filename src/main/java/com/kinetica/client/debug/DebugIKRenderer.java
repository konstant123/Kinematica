package com.kinetica.client.debug;

import com.kinetica.client.animation.AnimationManager;
import com.kinetica.client.animation.LegsIKController;

import com.kinetica.rig.RigSnapshot;

import com.kinetica.rig.ik.LegGeometry;
import com.kinetica.rig.ik.LegIKResult;
import com.kinetica.rig.ik.LegShape;
import com.kinetica.rig.ik.LegShapeSolver;

import com.kinetica.rig.pose.BalancePose;
import com.kinetica.rig.pose.LegsPose;
import com.kinetica.rig.pose.TerrainPose;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;

import net.minecraft.world.phys.Vec3;

import net.minecraft.util.Mth;

import com.kinetica.client.animation.FootOrientationController;
import com.kinetica.locomotion.stepping.FootSide;

public final class DebugIKRenderer {

    private DebugIKRenderer() {}

    // Рёбра кубоида

    private static final int[][] EDGES = {

            {0, 1},
            {0, 2},
            {1, 3},
            {2, 3},

            {4, 5},
            {4, 6},
            {5, 7},
            {6, 7},

            {0, 4},
            {1, 5},
            {2, 6},
            {3, 7}

    };

    public static void render(

            PoseStack poseStack,

            VertexConsumer consumer,

            RigSnapshot rig

    ) {

        Minecraft minecraft = Minecraft.getInstance();

        float partialTick = minecraft.getTimer()
                .getGameTimeDeltaPartialTick(false);

        TerrainPose terrain =
                AnimationManager.getPose(partialTick);

        BalancePose balance =
                AnimationManager.getBalancePose(partialTick);

        LegsPose legs = LegsIKController.solve(

                terrain,

                balance

        );

        if (minecraft.player == null) {

            return;

        }

        Vec3 root = minecraft.player
                .getPosition(partialTick);

        float bodyYaw = Mth.rotLerp(

                partialTick,

                minecraft.player.yBodyRotO,

                minecraft.player.yBodyRot

        );

        double yaw = Math.toRadians(bodyYaw);

        Vec3 left = new Vec3(

                Math.cos(yaw),

                0.0,

                Math.sin(yaw)

        );

        Vec3 forward = new Vec3(

                -Math.sin(yaw),

                0.0,

                Math.cos(yaw)

        );

        Vec3 leftFootCenter = root.add(

                left.scale(LegGeometry.HIP_OFFSET)

        );

        Vec3 rightFootCenter = root.add(

                left.scale(-LegGeometry.HIP_OFFSET)

        );

        renderLeg(

                poseStack,

                consumer,

                left,

                forward,

                leftFootCenter,

                legs.leftLeg()

        );

        renderLeg(

                poseStack,

                consumer,

                left,

                forward,

                rightFootCenter,

                legs.rightLeg()

        );

    }

    private static void renderLeg(

            PoseStack poseStack,

            VertexConsumer consumer,

            Vec3 left,

            Vec3 forward,

            Vec3 nominalFootCenter,

            LegIKResult result

    ) {

        LegShape shape = LegShapeSolver.calculate(

                nominalFootCenter,

                left,

                forward,

                result

        );

        DebugDraw.Color color = result.reachable()

                ? DebugDraw.LIME

                : DebugDraw.RED;

        // Каркас кубоида

        for (int[] edge : EDGES) {

            Vec3 start = shape.corners()[edge[0]];

            Vec3 end = shape.corners()[edge[1]];

            DebugDraw.line(

                    poseStack,

                    consumer,

                    start,

                    end,

                    color

            );

        }

        // Центральная ось ноги

        DebugDraw.line(

                poseStack,

                consumer,

                shape.pivot(),

                shape.bottomCenter(),

                DebugDraw.LIGHT_BLUE

        );

        // Сустав

        DebugDraw.point(

                poseStack,

                consumer,

                shape.pivot(),

                0.065,

                DebugDraw.LIGHT_BLUE

        );

        // Центр подошвы

        DebugDraw.point(

                poseStack,

                consumer,

                shape.bottomCenter(),

                0.035,

                DebugDraw.YELLOW

        );

        // Самый низкий угол

        DebugDraw.point(

                poseStack,

                consumer,

                shape.lowestCorner(),

                0.04,

                DebugDraw.MAGENTA

        );

    }

}