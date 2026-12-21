package com.kinetica.locomotion.stepping;

import com.kinetica.rig.RigSnapshot;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.Function;

public final class FootPlacementSolver {

    // Количество попыток сокращения шага.

    private static final int SEARCH_STEPS = 8;

    // Высота горизонтальной проверки препятствий.

    private static final double PROBE_HEIGHT = 0.12;

    // Запас до поверхности стены.
    // Учитывает примерную половину толщины ноги.

    private static final double WALL_MARGIN = 0.18;

    private FootPlacementSolver() {

    }

    public static Vec3 find(

            Player player,

            RigSnapshot rig,

            Vec3 anchor,

            Vec3 desired,

            Function<Vec3, Vec3> ground

    ) {

        // Сначала ограничиваем предполагаемый
        // шаг ближайшим препятствием.

        Vec3 limited = limitByWall(

                player,

                rig,

                desired

        );

        // Ищем максимально близкую
        // к желаемой доступную опору.

        for (int i = SEARCH_STEPS; i >= 0; i--) {

            double fraction =

                    i / (double) SEARCH_STEPS;

            Vec3 candidate = anchor.lerp(

                    limited,

                    fraction

            );

            Vec3 result = ground.apply(candidate);

            if (result != null) {

                return result;

            }

        }

        return null;

    }

    public static Vec3 limitByWall(

            Player player,

            RigSnapshot rig,

            Vec3 desired

    ) {

        Vec3 root = rig.root();

        Vec3 start = root.add(

                0.0,

                PROBE_HEIGHT,

                0.0

        );

        Vec3 end = new Vec3(

                desired.x,

                root.y + PROBE_HEIGHT,

                desired.z

        );

        Vec3 direction = end.subtract(start);

        double distance = direction.length();

        if (distance < 0.00001) {

            return desired;

        }

        BlockHitResult hit = player.level().clip(

                new ClipContext(

                        start,

                        end,

                        ClipContext.Block.COLLIDER,

                        ClipContext.Fluid.NONE,

                        player

                )

        );

        if (hit.getType() == HitResult.Type.MISS) {

            return desired;

        }

        double hitDistance =

                hit.getLocation().distanceTo(start);

        double safeDistance = Math.max(

                0.0,

                hitDistance - WALL_MARGIN

        );

        Vec3 safe = start.add(

                direction.normalize().scale(safeDistance)

        );

        return new Vec3(

                safe.x,

                desired.y,

                safe.z

        );

    }

}