package com.kinetica.client.physics;

import com.kinetica.physics.movement.AccelerationController;
import com.kinetica.physics.movement.AccelerationState;

import com.kinetica.physics.movement.MomentumController;
import com.kinetica.physics.movement.MomentumParameters;
import com.kinetica.physics.movement.MomentumState;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import net.minecraft.world.phys.Vec3;

public final class ClientMomentum {

    private static final MomentumController controller =
            new MomentumController();

    private static final AccelerationController acceleration =
            new AccelerationController();

    private static LocalPlayer trackedPlayer;

    private static Vec3 travelStart = Vec3.ZERO;

    private static boolean processing;

    private ClientMomentum() {

    }

    public static Vec3 beforeTravel(

            LocalPlayer player,

            Vec3 travelVector

    ) {

        if (Minecraft.getInstance().player != player) {

            return travelVector;

        }

        if (trackedPlayer != player) {

            reset();

            trackedPlayer = player;

        }

        processing = true;

        travelStart = player.position();

        boolean hasInput =

                Math.abs(player.input.forwardImpulse)

                        > MomentumParameters.INPUT_THRESHOLD

                        || Math.abs(player.input.leftImpulse)

                        > MomentumParameters.INPUT_THRESHOLD;

        boolean crouching =

                player.isCrouching()

                        || player.isShiftKeyDown();

        boolean allowed = canControl(player);

        // Сохраняем фактическую скорость
        // до обновления контроллера торможения.

        double actualSpeed = controller

                .getState()

                .getActualSpeed();

        Vec3 originalVelocity =

                player.getDeltaMovement();

        // Физическое торможение.

        Vec3 newVelocity = controller.beforeTravel(

                originalVelocity,

                hasInput,

                crouching,

                allowed

        );

        if (!newVelocity.equals(originalVelocity)) {

            player.setDeltaMovement(newVelocity);

        }

        // Физическое управление начальным разгоном.
        // При приседании пока оставляем
        // стандартную механику Minecraft.

        boolean canAccelerate = allowed

                && !crouching;

        return acceleration.beforeTravel(

                travelVector,

                hasInput,

                actualSpeed,

                canAccelerate

        );

    }

    public static void afterTravel(LocalPlayer player) {

        if (!processing || trackedPlayer != player) {

            return;

        }

        processing = false;

        Vec3 actualMovement = player.position()

                .subtract(travelStart);

        Vec3 originalVelocity =

                player.getDeltaMovement();

        boolean allowed = canControl(player);

        Vec3 resultVelocity = controller.afterTravel(

                actualMovement,

                originalVelocity,

                allowed

        );

        if (!resultVelocity.equals(originalVelocity)) {

            player.setDeltaMovement(resultVelocity);

        }

        boolean crouching =

                player.isCrouching()

                        || player.isShiftKeyDown();

        acceleration.afterTravel(

                actualMovement,

                allowed && !crouching

        );

    }

    private static boolean canControl(LocalPlayer player) {

        if (!player.isAlive()) {

            return false;

        }

        if (!player.onGround()) {

            return false;

        }

        if (player.isSpectator()) {

            return false;

        }

        if (player.isPassenger()) {

            return false;

        }

        if (player.isSleeping()) {

            return false;

        }

        if (player.isSwimming()) {

            return false;

        }

        if (player.isInWater()) {

            return false;

        }

        if (player.isInLava()) {

            return false;

        }

        if (player.isFallFlying()) {

            return false;

        }

        if (player.getAbilities().flying) {

            return false;

        }

        if (player.onClimbable()) {

            return false;

        }

        if (player.input.jumping) {

            return false;

        }

        if (player.hurtTime > 0) {

            return false;

        }

        return true;

    }

    public static MomentumState getState() {

        if (trackedPlayer

                != Minecraft.getInstance().player) {

            return MomentumState.ZERO;

        }

        return controller.getState();

    }

    public static AccelerationState getAccelerationState() {

        if (trackedPlayer

                != Minecraft.getInstance().player) {

            return AccelerationState.ZERO;

        }

        return acceleration.getState();

    }

    public static void reset() {

        controller.reset();

        acceleration.reset();

        trackedPlayer = null;

        travelStart = Vec3.ZERO;

        processing = false;

    }

}