package com.kinetica.physics.contact;

import com.kinetica.rig.PlayerDimensions;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class FootContactSolver {

    private FootContactSolver() {}

    public static FootContact solve(
            Player player,
            Vec3 footPosition,
            Vec3 forward,
            Vec3 left
    ) {

        List<FootSample> samples = new ArrayList<>(9);

        double halfWidth =
                PlayerDimensions.LEG_WIDTH * 0.5
                        - PlayerDimensions.FOOT_SAMPLE_MARGIN;

        double halfDepth =
                PlayerDimensions.LEG_DEPTH * 0.5
                        - PlayerDimensions.FOOT_SAMPLE_MARGIN;

        double highestSurface =
                Double.NEGATIVE_INFINITY;

        // Создаём матрицу контактных точек 3x3

        for (int x = -1; x <= 1; x++) {

            for (int z = -1; z <= 1; z++) {

                Vec3 samplePosition = footPosition
                        .add(left.scale(x * halfWidth))
                        .add(forward.scale(z * halfDepth));

                Optional<GroundContact> contact =
                        GroundDetector.detect(
                                player,
                                samplePosition,
                                PlayerDimensions.GROUND_SEARCH_UP,
                                PlayerDimensions.GROUND_SEARCH_DOWN
                        );

                samples.add(
                        new FootSample(
                                samplePosition,
                                contact
                        )
                );

                if (contact.isPresent()) {

                    highestSurface = Math.max(
                            highestSurface,
                            contact.get().position().y
                    );

                }
            }
        }

        // Если поверхность отсутствует полностью

        if (highestSurface == Double.NEGATIVE_INFINITY) {

            return new FootContact(
                    footPosition,
                    List.copyOf(samples),
                    Optional.empty(),
                    Double.NaN,
                    0.0,
                    0
            );
        }

        // Вычисляем центр доступной опоры

        Vec3 supportSum = Vec3.ZERO;

        int supportedSamples = 0;

        for (FootSample sample : samples) {

            if (sample.contact().isEmpty()) {
                continue;
            }

            GroundContact contact =
                    sample.contact().get();

            double heightDifference =
                    highestSurface - contact.position().y;

            if (heightDifference
                    <= PlayerDimensions.CONTACT_TOLERANCE) {

                supportSum = supportSum.add(
                        contact.position()
                );

                supportedSamples++;
            }
        }

        Vec3 supportCenter =
                supportSum.scale(1.0 / supportedSamples);

        double supportRatio =
                supportedSamples / (double) samples.size();

        return new FootContact(
                footPosition,
                List.copyOf(samples),
                Optional.of(supportCenter),
                highestSurface,
                supportRatio,
                supportedSamples
        );
    }
}