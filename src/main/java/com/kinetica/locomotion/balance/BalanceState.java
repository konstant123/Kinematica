package com.kinetica.locomotion.balance;

import net.minecraft.world.phys.Vec3;

public record BalanceState(

        double leftSupport,

        double rightSupport,

        double lateralBalance,

        double instability,

        double heightDifference,

        Vec3 supportCenter

) {

    public static BalanceState neutral(Vec3 position) {

        return new BalanceState(

                0.0,

                0.0,

                0.0,

                0.0,

                0.0,

                position
        );

    }

}