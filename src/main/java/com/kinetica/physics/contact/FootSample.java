package com.kinetica.physics.contact;

import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public record FootSample(

        Vec3 position,

        Optional<GroundContact> contact

) {

    public boolean hasGround() {
        return contact.isPresent();
    }

}