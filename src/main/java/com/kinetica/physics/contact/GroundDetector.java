package com.kinetica.physics.contact;

import net.minecraft.core.Direction;

import net.minecraft.world.entity.player.Player;

import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;

import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public final class GroundDetector {

    private GroundDetector() {}

    public static Optional<GroundContact> detect(
            Player player,
            Vec3 footPosition,
            double searchUp,
            double searchDown
    ) {

        Level level = player.level();

        Vec3 start = footPosition.add(
                0.0,
                searchUp,
                0.0
        );

        Vec3 end = footPosition.add(
                0.0,
                -searchDown,
                0.0
        );

        ClipContext context = new ClipContext(
                start,
                end,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                player
        );

        BlockHitResult hit = level.clip(context);

        if (hit.getType() == HitResult.Type.MISS) {
            return Optional.empty();
        }

        if (hit.isInside()) {
            return Optional.empty();
        }

        if (hit.getDirection() != Direction.UP) {
            return Optional.empty();
        }

        Vec3 contactPosition = hit.getLocation();

        Vec3 normal = new Vec3(
                0.0,
                1.0,
                0.0
        );

        double distance =
                footPosition.y - contactPosition.y;

        return Optional.of(
                new GroundContact(
                        contactPosition,
                        normal,
                        hit.getBlockPos(),
                        distance
                )
        );
    }
}