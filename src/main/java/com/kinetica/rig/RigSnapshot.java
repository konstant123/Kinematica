package com.kinetica.rig;

import com.kinetica.physics.contact.FootContact;

import net.minecraft.world.phys.Vec3;

public record RigSnapshot(

        Vec3 root,

        Vec3 pelvis,

        Vec3 centerOfMass,

        Vec3 neck,

        Vec3 head,

        Vec3 leftHip,

        Vec3 rightHip,

        Vec3 leftShoulder,

        Vec3 rightShoulder,

        Vec3 leftHand,

        Vec3 rightHand,

        Vec3 forward,

        Vec3 left,

        FootContact leftFoot,

        FootContact rightFoot

) {}