package com.kinetica.mixin.client;

import com.kinetica.client.physics.ClientMomentum;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerTravelMixin {

    @ModifyVariable(

            method = "travel(Lnet/minecraft/world/phys/Vec3;)V",

            at = @At("HEAD"),

            argsOnly = true,

            ordinal = 0

    )
    private Vec3 kinetica$modifyTravelInput(

            Vec3 travelVector

    ) {

        Object self = this;

        if (!(self instanceof LocalPlayer player)) {

            return travelVector;

        }

        if (Minecraft.getInstance().player != player) {

            return travelVector;

        }

        return ClientMomentum.beforeTravel(

                player,

                travelVector

        );

    }

    @Inject(

            method = "travel(Lnet/minecraft/world/phys/Vec3;)V",

            at = @At("RETURN")

    )
    private void kinetica$afterTravel(

            Vec3 travelVector,

            CallbackInfo ci

    ) {

        Object self = this;

        if (!(self instanceof LocalPlayer player)) {

            return;

        }

        if (Minecraft.getInstance().player != player) {

            return;

        }

        ClientMomentum.afterTravel(player);

    }

}