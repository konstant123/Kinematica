package com.kinetica.locomotion.balance;

import com.kinetica.physics.contact.FootContact;

import com.kinetica.rig.PlayerDimensions;
import com.kinetica.rig.RigSnapshot;

import com.kinetica.rig.constraints.PelvisSolver;

import net.minecraft.world.phys.Vec3;

public final class BalanceSolver {

    private BalanceSolver() {}

    public static BalanceState solve(
            RigSnapshot rig
    ) {

        FootContact leftFoot = rig.leftFoot();

        FootContact rightFoot = rig.rightFoot();

        double leftSupport = calculateSupport(
                leftFoot,
                rig.root().y
        );

        double rightSupport = calculateSupport(
                rightFoot,
                rig.root().y
        );

        // Не считаем одновременно достижимыми
        // слишком разные по высоте поверхности

        if (leftSupport > 0.0 && rightSupport > 0.0) {

            double difference = Math.abs(
                    leftFoot.supportHeight()
                            - rightFoot.supportHeight()
            );

            if (difference
                    > PelvisSolver.MAX_HEIGHT_DIFFERENCE) {

                double leftDistance = Math.abs(
                        leftFoot.supportHeight()
                                - rig.root().y
                );

                double rightDistance = Math.abs(
                        rightFoot.supportHeight()
                                - rig.root().y
                );

                if (leftDistance > rightDistance) {

                    leftSupport = 0.0;

                } else {

                    rightSupport = 0.0;

                }
            }
        }

        double totalSupport =
                leftSupport + rightSupport;

        if (totalSupport < 0.0001) {

            return BalanceState.neutral(
                    rig.root()
            );
        }

        Vec3 leftCenter = leftFoot.supportCenter()
                .orElse(rig.root());

        Vec3 rightCenter = rightFoot.supportCenter()
                .orElse(rig.root());

        // Приблизительный центр доступной опоры

        Vec3 supportCenter = leftCenter
                .scale(leftSupport)
                .add(
                        rightCenter.scale(rightSupport)
                )
                .scale(1.0 / totalSupport);

        // Смещение центра опоры относительно игрока

        Vec3 supportOffset =
                supportCenter.subtract(rig.root());

        double lateralOffset =
                supportOffset.dot(rig.left());

        double lateralBalance = Math.clamp(
                lateralOffset / PlayerDimensions.HIP_OFFSET,
                -1.0,
                1.0
        );

        // Учитываем разницу качества опоры

        double supportDifference =
                (leftSupport - rightSupport)
                        / totalSupport;

        lateralBalance =
                lateralBalance * 0.6
                        + supportDifference * 0.4;

        double heightDifference = 0.0;

        if (leftSupport > 0.0
                && rightSupport > 0.0) {

            heightDifference =
                    leftFoot.supportHeight()
                            - rightFoot.supportHeight();

        }

        // Слабый перенос веса к верхней ноге.
        // Это художественный параметр позы.

        double heightBalance = Math.clamp(
                heightDifference / 0.5,
                -1.0,
                1.0
        );

        lateralBalance += heightBalance * 0.18;

        lateralBalance = Math.clamp(
                lateralBalance,
                -1.0,
                1.0
        );

        // Общая интенсивность балансировки

        double supportLoss =
                1.0 - Math.min(
                        leftSupport,
                        rightSupport
                );

        double heightInstability = Math.clamp(
                Math.abs(heightDifference) / 0.5,
                0.0,
                1.0
        );

        double instability = Math.max(
                supportLoss * 0.75
                        + Math.abs(lateralBalance) * 0.25,
                heightInstability * 0.28
        );

        instability = Math.clamp(
                instability,
                0.0,
                1.0
        );

        return new BalanceState(

                leftSupport,

                rightSupport,

                lateralBalance,

                instability,

                heightDifference,

                supportCenter
        );

    }

    private static double calculateSupport(
            FootContact foot,
            double rootY
    ) {

        if (!foot.hasSupport()) {

            return 0.0;

        }

        double heightOffset =
                foot.supportHeight() - rootY;

        if (heightOffset
                < -PelvisSolver.MAX_STEP_DOWN) {

            return 0.0;

        }

        if (heightOffset
                > PelvisSolver.MAX_STEP_UP) {

            return 0.0;

        }

        if (foot.supportRatio()
                < PelvisSolver.MIN_SUPPORT_RATIO) {

            return 0.0;

        }

        return foot.supportRatio();

    }

}