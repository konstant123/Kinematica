package com.kinetica.locomotion.movement;

import com.kinetica.Kinetica;

import net.minecraft.resources.ResourceLocation;

import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import net.minecraft.world.entity.player.Player;

public final class MovementController {

    private static final ResourceLocation SPEED_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(

                    Kinetica.MOD_ID,

                    "movement_speed"

            );

    // 0.0 — обычная ходьба.
    // 1.0 — полноценный бег.

    private double runProgress;

    // Текущая расчётная скорость.

    private double currentSpeed =
            MovementParameters.WALK_SPEED;

    public void tick(Player player) {

        AttributeInstance movementSpeed =
                player.getAttribute(Attributes.MOVEMENT_SPEED);

        if (movementSpeed == null) {

            return;

        }

        if (!canControlMovement(player)) {

            reset(player);

            return;

        }

        boolean running = player.isSprinting();

        updateRunProgress(running);

        updateCurrentSpeed();

        applyMovementSpeed(

                movementSpeed,

                running

        );

    }

    private void updateRunProgress(boolean running) {

        double deltaTime =
                MovementParameters.DELTA_TIME;

        if (running) {

            runProgress += deltaTime
                    / MovementParameters.ACCELERATION_TIME;

        } else {

            runProgress -= deltaTime
                    / MovementParameters.DECELERATION_TIME;

        }

        runProgress = Math.max(

                0.0,

                Math.min(1.0, runProgress)

        );

    }

    private void updateCurrentSpeed() {

        // Smoothstep.
        // Плавный разгон и замедление.

        double t = runProgress;

        double smoothProgress =
                t * t * (3.0 - 2.0 * t);

        currentSpeed =

                MovementParameters.WALK_SPEED

                        + (

                        MovementParameters.RUN_SPEED

                                - MovementParameters.WALK_SPEED

                ) * smoothProgress;

    }

    private void applyMovementSpeed(

            AttributeInstance attribute,

            boolean running

    ) {

        // Minecraft автоматически добавляет
        // собственный множитель при спринте.

        double vanillaMultiplier = running

                ? MovementParameters.VANILLA_SPRINT_MULTIPLIER

                : 1.0;

        // Компенсируем ванильный множитель,
        // чтобы управлять скоростью самостоятельно.

        double requiredMultiplier =

                currentSpeed

                        / (

                        MovementParameters.VANILLA_WALK_SPEED

                                * vanillaMultiplier

                );

        double modifierAmount =
                requiredMultiplier - 1.0;

        AttributeModifier existingModifier =
                attribute.getModifier(SPEED_MODIFIER_ID);

        // Не обновляем атрибут без необходимости.

        if (existingModifier != null) {

            double difference = Math.abs(

                    existingModifier.amount()

                            - modifierAmount

            );

            if (difference
                    < MovementParameters.MODIFIER_EPSILON) {

                return;

            }

            attribute.removeModifier(SPEED_MODIFIER_ID);

        }

        AttributeModifier modifier =
                new AttributeModifier(

                        SPEED_MODIFIER_ID,

                        modifierAmount,

                        AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL

                );

        attribute.addTransientModifier(modifier);

    }

    private boolean canControlMovement(Player player) {

        if (!player.isAlive()) {
            return false;
        }

        if (player.isSpectator()) {
            return false;
        }

        if (player.isPassenger()) {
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

        return true;

    }

    public void reset(Player player) {

        AttributeInstance movementSpeed =
                player.getAttribute(Attributes.MOVEMENT_SPEED);

        if (movementSpeed != null) {

            movementSpeed.removeModifier(SPEED_MODIFIER_ID);

        }

        runProgress = 0.0;

        currentSpeed =
                MovementParameters.WALK_SPEED;

    }

    public double getCurrentSpeed() {

        return currentSpeed;

    }

    public double getRunProgress() {

        return runProgress;

    }

}