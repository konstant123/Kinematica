package com.kinetica.client.debug;

import com.kinetica.Kinetica;

import com.kinetica.physics.contact.FootContact;
import com.kinetica.physics.contact.FootSample;
import com.kinetica.physics.contact.GroundContact;

import com.kinetica.rig.PlayerDimensions;
import com.kinetica.rig.RigSnapshot;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

import net.minecraft.world.phys.Vec3;

import net.neoforged.api.distmarker.Dist;

import net.neoforged.bus.api.SubscribeEvent;

import net.neoforged.fml.common.EventBusSubscriber;

import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import com.kinetica.client.animation.AnimationManager;

import com.kinetica.locomotion.balance.BalanceState;

@EventBusSubscriber(
        modid = Kinetica.MOD_ID,
        value = Dist.CLIENT
)
public final class DebugRigRenderer {

    private DebugRigRenderer() {}

    @SubscribeEvent
    public static void onRenderLevel(
            RenderLevelStageEvent event
    ) {

        if (event.getStage()
                != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {

            return;
        }

        RigSnapshot rig = DebugRigManager.getCurrentRig();

        if (rig == null) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null
                || minecraft.level == null) {

            return;
        }

        Vec3 camera = event.getCamera().getPosition();

        PoseStack poseStack = event.getPoseStack();

        MultiBufferSource.BufferSource buffers =
                minecraft.renderBuffers().bufferSource();

        VertexConsumer consumer =
                buffers.getBuffer(RenderType.lines());

        poseStack.pushPose();

        poseStack.translate(
                -camera.x,
                -camera.y,
                -camera.z
        );

        if (AnimationManager.isWalkingActive()) {

            // Режим отладки процедурной ходьбы

            DebugIKRenderer.render(

                    poseStack,

                    consumer,

                    rig

            );

            DebugWalkingRenderer.render(

                    poseStack,

                    consumer

            );

        } else {

            // Обычный режим отладки рига

            renderSkeleton(

                    poseStack,

                    consumer,

                    rig

            );

            renderFoot(

                    poseStack,

                    consumer,

                    rig.leftFoot(),

                    rig

            );

            renderFoot(

                    poseStack,

                    consumer,

                    rig.rightFoot(),

                    rig

            );

            renderCenterOfMass(

                    poseStack,

                    consumer,

                    rig

            );

            renderBalance(

                    poseStack,

                    consumer,

                    rig

            );

            DebugIKRenderer.render(

                    poseStack,

                    consumer,

                    rig

            );

        }

        poseStack.popPose();

        buffers.endBatch(RenderType.lines());

    }

    private static void renderSkeleton(
            PoseStack poseStack,
            VertexConsumer consumer,
            RigSnapshot rig
    ) {

        // Позвоночник

        bone(
                poseStack,
                consumer,
                rig.pelvis(),
                rig.neck()
        );

        bone(
                poseStack,
                consumer,
                rig.neck(),
                rig.head()
        );

        // Таз

        bone(
                poseStack,
                consumer,
                rig.leftHip(),
                rig.rightHip()
        );

        // Плечи

        bone(
                poseStack,
                consumer,
                rig.leftShoulder(),
                rig.rightShoulder()
        );

        // Левая рука

        bone(
                poseStack,
                consumer,
                rig.leftShoulder(),
                rig.leftHand()
        );

        // Правая рука

        bone(
                poseStack,
                consumer,
                rig.rightShoulder(),
                rig.rightHand()
        );

        // Левая нога

        bone(
                poseStack,
                consumer,
                rig.leftHip(),
                rig.leftFoot().footPosition()
        );

        // Правая нога

        bone(
                poseStack,
                consumer,
                rig.rightHip(),
                rig.rightFoot().footPosition()
        );

        // Суставы

        joint(poseStack, consumer, rig.head());
        joint(poseStack, consumer, rig.neck());

        joint(poseStack, consumer, rig.leftShoulder());
        joint(poseStack, consumer, rig.rightShoulder());

        joint(poseStack, consumer, rig.leftHand());
        joint(poseStack, consumer, rig.rightHand());

        joint(poseStack, consumer, rig.leftHip());
        joint(poseStack, consumer, rig.rightHip());

        // Таз выделяем отдельно

        DebugDraw.point(
                poseStack,
                consumer,
                rig.pelvis(),
                0.095,
                DebugDraw.PURPLE
        );

        // Направление тела

        DebugDraw.line(
                poseStack,
                consumer,
                rig.pelvis(),
                rig.pelvis().add(
                        rig.forward().scale(0.55)
                ),
                DebugDraw.YELLOW
        );

    }


    private static void renderFoot(
            PoseStack poseStack,
            VertexConsumer consumer,
            FootContact foot,
            RigSnapshot rig
    ) {

        Vec3 footPosition = foot.footPosition();

        // Номинальная геометрия подошвы

        DebugDraw.rectangle(
                poseStack,
                consumer,
                footPosition.add(0.0, 0.012, 0.0),
                rig.forward(),
                rig.left(),
                PlayerDimensions.LEG_WIDTH,
                PlayerDimensions.LEG_DEPTH,
                DebugDraw.YELLOW
        );

        for (FootSample sample : foot.samples()) {

            if (sample.contact().isPresent()) {

                GroundContact contact =
                        sample.contact().get();

                double heightDifference =
                        foot.supportHeight()
                                - contact.position().y;

                boolean supporting =
                        heightDifference
                                <= PlayerDimensions.CONTACT_TOLERANCE;

                DebugDraw.Color color =
                        supporting
                                ? DebugDraw.GREEN
                                : DebugDraw.WHITE;

                Vec3 hitPosition =
                        contact.position().add(
                                0.0,
                                0.008,
                                0.0
                        );

                // Точка пересечения с поверхностью

                DebugDraw.point(
                        poseStack,
                        consumer,
                        hitPosition,
                        0.024,
                        color
                );

                // Расстояние от ноги до поверхности

                DebugDraw.line(
                        poseStack,
                        consumer,
                        sample.position(),
                        hitPosition,
                        color
                );

            } else {

                Vec3 end = sample.position().add(
                        0.0,
                        -0.55,
                        0.0
                );

                DebugDraw.line(
                        poseStack,
                        consumer,
                        sample.position(),
                        end,
                        DebugDraw.RED
                );

                DebugDraw.point(
                        poseStack,
                        consumer,
                        end,
                        0.024,
                        DebugDraw.RED
                );

            }
        }

        // Центр доступной опоры

        foot.supportCenter().ifPresent(center -> {

            DebugDraw.point(
                    poseStack,
                    consumer,
                    center.add(0.0, 0.025, 0.0),
                    0.045,
                    DebugDraw.GREEN
            );

        });

    }

    private static void renderCenterOfMass(
            PoseStack poseStack,
            VertexConsumer consumer,
            RigSnapshot rig
    ) {

        Vec3 center = rig.centerOfMass();

        DebugDraw.point(
                poseStack,
                consumer,
                center,
                0.13,
                DebugDraw.ORANGE
        );

        // Вертикальная проекция центра масс

        Vec3 projection = new Vec3(
                center.x,
                rig.root().y + 0.025,
                center.z
        );

        DebugDraw.line(
                poseStack,
                consumer,
                center,
                projection,
                DebugDraw.ORANGE
        );

        DebugDraw.point(
                poseStack,
                consumer,
                projection,
                0.055,
                DebugDraw.ORANGE
        );

    }

    private static void joint(
            PoseStack poseStack,
            VertexConsumer consumer,
            Vec3 position
    ) {

        DebugDraw.point(
                poseStack,
                consumer,
                position,
                0.065,
                DebugDraw.BLUE
        );

    }

    private static void bone(
            PoseStack poseStack,
            VertexConsumer consumer,
            Vec3 start,
            Vec3 end
    ) {

        DebugDraw.line(
                poseStack,
                consumer,
                start,
                end,
                DebugDraw.CYAN
        );

    }

    private static void renderBalance(
            PoseStack poseStack,
            VertexConsumer consumer,
            RigSnapshot rig
    ) {

        BalanceState balance =
                AnimationManager.getBalanceState();

        if (balance == null) {
            return;
        }

        if (balance.leftSupport()
                + balance.rightSupport() < 0.0001) {

            return;

        }

        Vec3 supportCenter =
                balance.supportCenter()
                        .add(0.0, 0.055, 0.0);

        // Приблизительный центр опоры

        DebugDraw.point(
                poseStack,
                consumer,
                supportCenter,
                0.075,
                DebugDraw.PINK
        );

        // Направление переноса веса

        Vec3 start = rig.pelvis();

        Vec3 end = start.add(
                rig.left().scale(
                        balance.lateralBalance() * 0.42
                )
        );

        DebugDraw.line(
                poseStack,
                consumer,
                start,
                end,
                DebugDraw.WHITE
        );

        DebugDraw.point(
                poseStack,
                consumer,
                end,
                0.05,
                DebugDraw.WHITE
        );

        // Связь между исходным центром масс и опорой

        DebugDraw.line(
                poseStack,
                consumer,
                rig.centerOfMass(),
                supportCenter,
                DebugDraw.PINK
        );

    }
}