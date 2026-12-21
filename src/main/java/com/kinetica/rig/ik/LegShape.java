package com.kinetica.rig.ik;

import net.minecraft.world.phys.Vec3;

public record LegShape(

        Vec3 pivot,

        Vec3 bottomCenter,

        Vec3[] corners,

        Vec3 lowestCorner

) {}