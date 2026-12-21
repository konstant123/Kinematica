package com.kinetica.mixin.client;

import com.kinetica.client.animation.AnimationManager;

import com.kinetica.client.model.ModelPoseSnapshot;
import com.kinetica.client.model.PlayerPoseApplier;

import com.kinetica.rig.pose.BalancePose;
import com.kinetica.rig.pose.TerrainPose;

import net.minecraft.client.Minecraft;

import net.minecraft.client.model.PlayerModel;

import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {

    @Unique
    private final ModelPoseSnapshot kinetica$originalPose =
            new ModelPoseSnapshot();

    @Inject(
            method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V",
            at = @At("HEAD")
    )
    private void kinetica$restorePreviousPose(

            LivingEntity entity,

            float limbSwing,

            float limbSwingAmount,

            float ageInTicks,

            float netHeadYaw,

            float headPitch,

            CallbackInfo ci

    ) {

        PlayerModel<?> model =
                (PlayerModel<?>) (Object) this;

        kinetica$originalPose.restore(model);

    }

    @Inject(
            method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V",
            at = @At("TAIL")
    )
    private void kinetica$applyProceduralPose(

            LivingEntity entity,

            float limbSwing,

            float limbSwingAmount,

            float ageInTicks,

            float netHeadYaw,

            float headPitch,

            CallbackInfo ci

    ) {

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null) {
            return;
        }

        if (entity != minecraft.player) {
            return;
        }

        if (minecraft.options
                .getCameraType()
                .isFirstPerson()) {

            return;
        }

        if (entity.isSleeping()
                || entity.isPassenger()
                || entity.isSwimming()
                || entity.isFallFlying()
                || entity.isCrouching()) {

            return;
        }

        float partialTick =
                minecraft.getTimer()
                        .getGameTimeDeltaPartialTick(false);

        TerrainPose terrainPose =
                AnimationManager.getPose(partialTick);

        BalancePose balancePose =
                AnimationManager.getBalancePose(partialTick);

        PlayerModel<?> model =
                (PlayerModel<?>) (Object) this;

        // Запоминаем полностью рассчитанную ванильную позу

        kinetica$originalPose.capture(model);

        // Применяем собственные процедурные слои

        PlayerPoseApplier.apply(
                model,
                terrainPose,
                balancePose
        );

    }

}