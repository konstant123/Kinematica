package com.kinetica.client.animation;

import com.kinetica.locomotion.stepping.FootFrame;
import com.kinetica.locomotion.stepping.FootSide;
import com.kinetica.locomotion.stepping.WalkingFrame;

import com.kinetica.rig.ik.LegGeometry;
import com.kinetica.rig.ik.LegIKResult;
import com.kinetica.rig.ik.SingleBoneIK;

import com.kinetica.rig.pose.BalancePose;
import com.kinetica.rig.pose.FullBodyPose;
import com.kinetica.rig.pose.LegsPose;
import com.kinetica.rig.pose.TerrainPose;

import com.kinetica.rig.stance.StanceParameters;

import net.minecraft.client.Minecraft;

import net.minecraft.util.Mth;

import net.minecraft.world.entity.player.Player;

import net.minecraft.world.phys.Vec3;

import com.kinetica.locomotion.running.RunningHipSolver;

public final class LegsIKController {

    private LegsIKController() {

    }

    public static LegsPose solve(

            TerrainPose terrain,

            BalancePose balance

    ) {

        Minecraft minecraft =
                Minecraft.getInstance();

        Player player = minecraft.player;

        float partialTick =

                minecraft.getTimer()

                        .getGameTimeDeltaPartialTick(false);

        WalkingFrame walking =

                AnimationManager.getWalkingFrame(
                        partialTick
                );

        FullBodyPose body =

                AnimationManager.getFullBodyPose(
                        partialTick
                );

        if (player == null || walking == null) {

            return solveTerrain(

                    terrain,

                    balance

            );

        }

        Vec3 root =
                player.getPosition(partialTick);

        float yaw = Mth.rotLerp(

                partialTick,

                player.yBodyRotO,

                player.yBodyRot

        );

        double radians =
                Math.toRadians(yaw);

        Vec3 left = new Vec3(

                Math.cos(radians),

                0.0,

                Math.sin(radians)

        );

        Vec3 forward = new Vec3(

                -Math.sin(radians),

                0.0,

                Math.cos(radians)

        );

        LegIKResult leftLeg = solveWalkingLeg(

                FootSide.LEFT,

                walking.leftFoot(),

                root,

                left,

                forward,

                balance,

                body

        );

        LegIKResult rightLeg = solveWalkingLeg(

                FootSide.RIGHT,

                walking.rightFoot(),

                root,

                left,

                forward,

                balance,

                body

        );

        return new LegsPose(

                leftLeg,

                rightLeg

        );

    }

    private static LegsPose solveTerrain(

            TerrainPose terrain,

            BalancePose balance

    ) {

        LegIKResult leftResult =

                SingleBoneIK.solve(

                        balance.pelvisOffsetX(),

                        0.0,

                        0.0,

                        0.0,

                        terrain.leftLegOffsetY()

                );

        LegIKResult rightResult =

                SingleBoneIK.solve(

                        balance.pelvisOffsetX(),

                        0.0,

                        0.0,

                        0.0,

                        terrain.rightLegOffsetY()

                );

        return new LegsPose(

                leftResult,

                rightResult

        );

    }

    private static LegIKResult solveWalkingLeg(

            FootSide side,

            FootFrame foot,

            Vec3 root,

            Vec3 left,

            Vec3 forward,

            BalancePose balance,

            FullBodyPose body

    ) {

        Vec3 nominalFoot = root.add(

                left.scale(

                        side.sign()

                                * LegGeometry.HIP_OFFSET

                )

        );

        Vec3 difference =

                foot.position().subtract(nominalFoot);

        // Дополнительное разведение креплений
        // ног в расслабленной стойке.

        double stanceHipOffset =

                side.sign()

                        * StanceParameters.HIP_ADJUSTMENT

                        * body.stanceWeight();

        // Реальное боковое смещение таза.

        double hipSideOffset =

                balance.pelvisOffsetX()

                        + body.pelvisSide()

                        + stanceHipOffset;

        // Динамическое продольное движение
        // крепления ноги при беге.

        double hipForwardOffset =

                RunningHipSolver.calculateForwardOffset(

                        foot,

                        body.runWeight()

                );

        return SingleBoneIK.solve(

                hipSideOffset,

                hipForwardOffset,

                difference.dot(left),

                difference.dot(forward),

                difference.y

        );

    }

}