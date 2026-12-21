package com.kinetica.client.animation.contact;

import com.kinetica.rig.ik.LegGeometry;
import com.kinetica.rig.ik.LegIKResult;

import com.kinetica.locomotion.balance.BalanceState;

import com.kinetica.physics.contact.FootContact;

import com.kinetica.rig.RigSnapshot;

import net.minecraft.world.entity.player.Player;

public final class SoftGroundContact {

    private SoftGroundContact() {}

    // Интенсивность визуального погружения
    //
    // 0.0 — идеальный геометрический контакт
    // 1.0 — центр подошвы находится на поверхности
    //
    // Ограничение MAX_PENETRATION применяется отдельно

    public static final double CONTACT_SOFTNESS = 0.80;

    // Максимальная глубина погружения в блоках

    public static final double MAX_PENETRATION = 0.035;

    public static double calculatePenetration(

            LegIKResult leg,

            double contactWeight

    ) {

        if (contactWeight <= 0.0) {

            return 0.0;

        }

        double pitch = leg.pitch();

        double roll = leg.roll();

        double sinPitch = Math.sin(pitch);

        double sinRoll = Math.sin(roll);

        double cosRoll = Math.cos(roll);

        // Вертикальное отклонение нижнего угла
        // относительно центра подошвы

        double widthContribution =
                LegGeometry.HALF_WIDTH
                        * Math.abs(sinRoll);

        double depthContribution =
                LegGeometry.HALF_DEPTH
                        * Math.abs(sinPitch * cosRoll);

        double cornerExtension =

                widthContribution
                        + depthContribution;

        // Рассчитываем художественную глубину контакта

        double penetration =

                cornerExtension
                        * CONTACT_SOFTNESS;

        // Ограничиваем максимальное погружение

        penetration = Math.clamp(

                penetration,

                0.0,

                MAX_PENETRATION

        );

        // Учитываем степень фактического контакта ноги

        return penetration * Math.clamp(

                contactWeight,

                0.0,

                1.0

        );

    }

    public static double getContactWeight(

            Player player,

            RigSnapshot rig,

            BalanceState balance,

            LegIKResult leg,

            boolean leftLeg

    ) {

        if (player == null
                || rig == null
                || balance == null) {

            return 0.0;

        }

        if (!player.onGround()) {

            return 0.0;

        }

        double support = leftLeg

                ? balance.leftSupport()

                : balance.rightSupport();

        if (support <= 0.0) {

            return 0.0;

        }

        FootContact foot = leftLeg

                ? rig.leftFoot()

                : rig.rightFoot();

        if (!foot.hasSupport()) {

            return 0.0;

        }

        // Восстанавливаем высоту нижней точки
        // до визуальной коррекции

        double physicalBottomY =

                rig.root().y

                        + leg.pivotOffsetY()

                        - leg.contactCorrection();

        double distance = Math.abs(

                physicalBottomY

                        - foot.supportHeight()

        );

        // Полный визуальный контакт вблизи поверхности.
        // При удалении эффект плавно исчезает.

        double weight = Math.clamp(

                1.0 - distance / 0.05,

                0.0,

                1.0

        );

        return weight;

    }

}