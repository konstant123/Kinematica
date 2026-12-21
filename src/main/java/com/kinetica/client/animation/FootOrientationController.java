package com.kinetica.client.animation;

import com.kinetica.locomotion.stepping.FootSide;

import com.kinetica.locomotion.turning.TurningParameters;

import com.kinetica.rig.pose.FullBodyPose;

import com.kinetica.rig.stance.StanceParameters;

import net.minecraft.client.Minecraft;

import net.minecraft.util.Mth;

import net.minecraft.world.entity.player.Player;

public final class FootOrientationController {

    private FootOrientationController() {

    }

    public static double getTwist(

            FootSide side,

            float partialTick

    ) {

        Player player =
                Minecraft.getInstance().player;

        if (player == null) {

            return 0.0;

        }

        if (!AnimationManager.isWalkingActive()) {

            return 0.0;

        }

        FullBodyPose pose =

                AnimationManager.getFullBodyPose(

                        partialTick

                );

        double stanceWeight =
                pose.stanceWeight();

        double idleWeight = Math.clamp(

                pose.pelvisSide()

                        / StanceParameters.IDLE_WEIGHT_SHIFT,

                -1.0,

                1.0

        ) * stanceWeight;

        // Расслабленный разворот
        // с учётом переноса веса.

        double relaxedYaw =

                StanceParameters.FOOT_YAW

                        - side.sign()

                        * idleWeight

                        * StanceParameters.FOOT_YAW_VARIATION;

        // Интерполированное направление тела.

        float bodyYaw = Mth.rotLerp(

                partialTick,

                player.yBodyRotO,

                player.yBodyRot

        );

        // Мировое направление ноги.

        double worldYaw =

                AnimationManager.getFootYaw(

                        side,

                        partialTick

                );

        double relativeYaw = Mth.wrapDegrees(

                bodyYaw - worldYaw

        );

        // Защита от чрезмерного скручивания.

        relativeYaw = Math.clamp(

                relativeYaw,

                -TurningParameters.MAX_VISUAL_TWIST,

                TurningParameters.MAX_VISUAL_TWIST

        );

        // Итоговый угол в радианах.

        return Math.toRadians(relativeYaw)

                - side.sign()

                * relaxedYaw

                * stanceWeight;

    }

}