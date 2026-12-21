package com.kinetica.client.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.LevelRenderer;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class DebugDraw {

    private DebugDraw() {}

    public record Color(
            float red,
            float green,
            float blue,
            float alpha
    ) {}

    public static final Color RED =
            new Color(1.0f, 0.1f, 0.1f, 1.0f);

    public static final Color GREEN =
            new Color(0.1f, 1.0f, 0.1f, 1.0f);

    public static final Color BLUE =
            new Color(0.2f, 0.4f, 1.0f, 1.0f);

    public static final Color CYAN =
            new Color(0.0f, 1.0f, 1.0f, 1.0f);

    public static final Color YELLOW =
            new Color(1.0f, 1.0f, 0.0f, 1.0f);

    public static final Color ORANGE =
            new Color(1.0f, 0.5f, 0.0f, 1.0f);

    public static final Color PURPLE =
            new Color(0.8f, 0.1f, 1.0f, 1.0f);

    public static final Color WHITE =
            new Color(1.0f, 1.0f, 1.0f, 1.0f);

    public static final Color PINK =
            new Color(1.0f, 0.15f, 0.65f, 1.0f);

    public static final Color LIME =
            new Color(0.55f, 1.0f, 0.1f, 1.0f);

    public static final Color MAGENTA =
            new Color(1.0f, 0.0f, 1.0f, 1.0f);

    public static final Color LIGHT_BLUE =
            new Color(0.35f, 0.75f, 1.0f, 1.0f);

    public static void point(
            PoseStack poseStack,
            VertexConsumer consumer,
            Vec3 position,
            double size,
            Color color
    ) {

        double halfSize = size * 0.5;

        AABB box = new AABB(
                position.x - halfSize,
                position.y - halfSize,
                position.z - halfSize,

                position.x + halfSize,
                position.y + halfSize,
                position.z + halfSize
        );

        LevelRenderer.renderLineBox(
                poseStack,
                consumer,
                box,
                color.red(),
                color.green(),
                color.blue(),
                color.alpha()
        );
    }

    public static void line(
            PoseStack poseStack,
            VertexConsumer consumer,
            Vec3 start,
            Vec3 end,
            Color color
    ) {

        Vec3 delta = end.subtract(start);

        if (delta.lengthSqr() < 1.0E-10) {
            return;
        }

        Vec3 direction = delta.normalize();

        PoseStack.Pose pose = poseStack.last();

        consumer.addVertex(
                        pose,
                        (float) start.x,
                        (float) start.y,
                        (float) start.z
                )
                .setColor(
                        color.red(),
                        color.green(),
                        color.blue(),
                        color.alpha()
                )
                .setNormal(
                        pose,
                        (float) direction.x,
                        (float) direction.y,
                        (float) direction.z
                );

        consumer.addVertex(
                        pose,
                        (float) end.x,
                        (float) end.y,
                        (float) end.z
                )
                .setColor(
                        color.red(),
                        color.green(),
                        color.blue(),
                        color.alpha()
                )
                .setNormal(
                        pose,
                        (float) direction.x,
                        (float) direction.y,
                        (float) direction.z
                );
    }

    public static void rectangle(
            PoseStack poseStack,
            VertexConsumer consumer,
            Vec3 center,
            Vec3 forward,
            Vec3 left,
            double width,
            double depth,
            Color color
    ) {

        Vec3 side = left.scale(width * 0.5);

        Vec3 direction = forward.scale(depth * 0.5);

        Vec3 a = center.add(side).add(direction);

        Vec3 b = center.subtract(side).add(direction);

        Vec3 c = center.subtract(side).subtract(direction);

        Vec3 d = center.add(side).subtract(direction);

        line(poseStack, consumer, a, b, color);
        line(poseStack, consumer, b, c, color);
        line(poseStack, consumer, c, d, color);
        line(poseStack, consumer, d, a, color);

    }

}