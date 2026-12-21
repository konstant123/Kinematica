package com.kinetica.physics.contact;

import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

public record FootContact(

        Vec3 footPosition,

        List<FootSample> samples,

        Optional<Vec3> supportCenter,

        double supportHeight,

        double supportRatio,

        int supportedSamples

) {

    public boolean hasSupport() {

        return supportCenter.isPresent();

    }

    public boolean hasFullSupport() {

        return supportRatio >= 0.999;

    }

    public boolean hasPartialSupport() {

        return supportRatio > 0.0
                && supportRatio < 0.999;

    }

    public double getVerticalDistance() {

        if (!hasSupport()) {
            return Double.POSITIVE_INFINITY;
        }

        return footPosition.y - supportHeight;

    }

}