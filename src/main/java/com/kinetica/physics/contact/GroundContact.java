package com.kinetica.physics.contact;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public record GroundContact(

        Vec3 position,

        Vec3 normal,

        BlockPos blockPosition,

        double distance

) {}