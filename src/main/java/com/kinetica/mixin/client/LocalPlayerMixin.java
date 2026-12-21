package com.kinetica.mixin.client;

import net.minecraft.client.Minecraft;

import net.minecraft.client.player.LocalPlayer;

import org.spongepowered.asm.mixin.Mixin;

import org.spongepowered.asm.mixin.injection.At;

import org.spongepowered.asm.mixin.injection.Inject;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {

    @Inject(
            method = "aiStep()V",
            at = @At("TAIL")
    )
    private void kinetica$updateSprintState(
            CallbackInfo ci
    ) {

        LocalPlayer player =
                (LocalPlayer) (Object) this;

        Minecraft minecraft =
                Minecraft.getInstance();

        if (minecraft.player != player) {
            return;
        }

        if (!player.isAlive()) {
            return;
        }

        if (player.isSpectator()) {
            return;
        }

        if (player.isPassenger()) {
            return;
        }

        if (player.getAbilities().flying) {
            return;
        }

        if (player.isFallFlying()) {
            return;
        }

        if (player.isInWater()) {
            return;
        }

        if (player.isInLava()) {
            return;
        }

        boolean sprintHeld =
                minecraft.options.keySprint.isDown();

        boolean movingForward =
                player.input.forwardImpulse > 0.0F;

        // Запрещаем продолжать спринт,
        // если клавиша больше не удерживается
        // или игрок перестал двигаться вперёд.

        if (!sprintHeld || !movingForward) {

            if (player.isSprinting()) {

                player.setSprinting(false);

            }

        }

    }

}