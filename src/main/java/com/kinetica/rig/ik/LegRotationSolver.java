package com.kinetica.rig.ik;

import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class LegRotationSolver {

    private LegRotationSolver() {

    }

    /**
     * Создаёт вращение ноги с сохранением
     * направления, рассчитанного IK.
     *
     * Сначала применяется локальное вращение
     * вокруг продольной оси ноги.
     *
     * Затем применяется наклон ноги.
     */
    public static Quaternionf calculateRotation(

            double pitch,

            double roll,

            double twist

    ) {

        return new Quaternionf()

                .rotationZYX(

                        (float) roll,

                        0.0F,

                        (float) pitch

                )

                .rotateY((float) twist)

                .normalize();

    }

    /**
     * Преобразует кватернион в углы Эйлера,
     * используемые Minecraft ModelPart.
     */
    public static Vector3f calculateEulerAngles(

            double pitch,

            double roll,

            double twist

    ) {

        Quaternionf rotation = calculateRotation(

                pitch,

                roll,

                twist

        );

        return rotation.getEulerAnglesZYX(

                new Vector3f()

        );

    }

    /**
     * Рассчитывает вертикальное расстояние
     * от центра нижней грани ноги
     * до её самого низкого угла.
     */
    public static double calculateBottomExtent(

            Quaternionf rotation

    ) {

        Vector3f rightAxis = new Vector3f(

                1.0F,

                0.0F,

                0.0F

        );

        Vector3f depthAxis = new Vector3f(

                0.0F,

                0.0F,

                1.0F

        );

        rotation.transform(rightAxis);

        rotation.transform(depthAxis);

        return

                LegGeometry.HALF_WIDTH

                        * Math.abs(rightAxis.y)

                        +

                        LegGeometry.HALF_DEPTH

                                * Math.abs(depthAxis.y);

    }

    /**
     * Изменение высоты нижнего ребра
     * при дополнительном вращении ноги.
     */
    public static double calculateHeightCorrection(

            double pitch,

            double roll,

            double twist

    ) {

        Quaternionf originalRotation =

                calculateRotation(

                        pitch,

                        roll,

                        0.0

                );

        Quaternionf twistedRotation =

                calculateRotation(

                        pitch,

                        roll,

                        twist

                );

        double originalExtent =

                calculateBottomExtent(

                        originalRotation

                );

        double twistedExtent =

                calculateBottomExtent(

                        twistedRotation

                );

        return twistedExtent - originalExtent;

    }

}