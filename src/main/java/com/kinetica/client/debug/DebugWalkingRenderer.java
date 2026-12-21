package com.kinetica.client.debug;

import com.kinetica.client.animation.AnimationManager;

import com.kinetica.locomotion.stepping.FootFrame;
import com.kinetica.locomotion.stepping.FootPhase;
import com.kinetica.locomotion.stepping.WalkingFrame;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;

import net.minecraft.world.phys.Vec3;

public final class DebugWalkingRenderer {

    private DebugWalkingRenderer() {}

    public static void render(

            PoseStack poseStack,

            VertexConsumer consumer

    ) {

        Minecraft minecraft = Minecraft.getInstance();

        float partialTick = minecraft.getTimer()
                .getGameTimeDeltaPartialTick(false);

        WalkingFrame frame =
                AnimationManager.getWalkingFrame(partialTick);

        if (frame == null) {

            return;

        }

        renderFoot(

                poseStack,

                consumer,

                frame.leftFoot()

        );

        renderFoot(

                poseStack,

                consumer,

                frame.rightFoot()

        );

    }



    private static void renderFoot(

            PoseStack poseStack,

            VertexConsumer consumer,

            FootFrame foot

    ) {

        Vec3 position = foot.position()
                .add(0.0, 0.035, 0.0);

        if (foot.phase() == FootPhase.PLANTED) {

            DebugDraw.point(

                    poseStack,

                    consumer,

                    position,

                    0.075,

                    DebugDraw.GREEN

            );

            // Вертикальный индикатор фиксации

            DebugDraw.line(

                    poseStack,

                    consumer,

                    position,

                    position.add(0.0, 0.20, 0.0),

                    DebugDraw.GREEN

            );

            return;

        }

        if (foot.phase() != FootPhase.SWINGING) {

            return;

        }

        // Текущее положение переносимой ноги

        DebugDraw.point(

                poseStack,

                consumer,

                position,

                0.075,

                DebugDraw.ORANGE

        );

        // Начальная точка шага

        DebugDraw.point(

                poseStack,

                consumer,

                foot.stepStart().add(
                        0.0,
                        0.025,
                        0.0
                ),

                0.065,

                DebugDraw.WHITE

        );

        // Целевая позиция

        DebugDraw.point(

                poseStack,

                consumer,

                foot.stepTarget().add(
                        0.0,
                        0.025,
                        0.0
                ),

                0.10,

                DebugDraw.CYAN

        );

        // Отображение траектории

        int segments = 16;

        Vec3 previous = foot.stepStart()
                .add(0.0, 0.02, 0.0);

        for (int i = 1; i <= segments; i++) {

            double progress =
                    i / (double) segments;

            Vec3 next = FootFrame.calculateStepPosition(

                    foot.stepStart(),

                    foot.stepTarget(),

                    progress,

                    foot.stepHeight()

            ).add(0.0, 0.02, 0.0);

            DebugDraw.line(

                    poseStack,

                    consumer,

                    previous,

                    next,

                    DebugDraw.PURPLE

            );

            previous = next;

        }

    }

}