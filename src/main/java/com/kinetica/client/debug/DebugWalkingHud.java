package com.kinetica.client.debug;

import com.kinetica.Kinetica;

import com.kinetica.client.animation.AnimationManager;
import com.kinetica.client.animation.LegsIKController;

import com.kinetica.locomotion.gait.GaitProfile;

import com.kinetica.locomotion.stepping.FootFrame;
import com.kinetica.locomotion.stepping.FootPhase;
import com.kinetica.locomotion.stepping.WalkingFrame;

import com.kinetica.rig.ik.LegIKResult;

import com.kinetica.rig.pose.LegsPose;

import net.minecraft.client.Minecraft;

import net.minecraft.client.gui.GuiGraphics;

import net.minecraft.world.item.Items;

import net.neoforged.api.distmarker.Dist;

import net.neoforged.bus.api.SubscribeEvent;

import net.neoforged.fml.common.EventBusSubscriber;

import net.neoforged.neoforge.client.event.RenderGuiEvent;

import java.util.Locale;

import com.kinetica.locomotion.stepping.FootSide;

import net.minecraft.util.Mth;

import com.kinetica.client.physics.ClientMomentum;

import com.kinetica.physics.movement.MomentumState;
import com.kinetica.physics.movement.AccelerationState;
import com.kinetica.physics.movement.DirectionalState;


@EventBusSubscriber(
        modid = Kinetica.MOD_ID,
        value = Dist.CLIENT
)
public final class DebugWalkingHud {

    private DebugWalkingHud() {}

    private static final int WHITE = 0xFFFFFFFF;

    private static final int GREEN = 0xFF55FF55;

    private static final int RED = 0xFFFF5555;

    private static final int YELLOW = 0xFFFFFF55;

    private static final int CYAN = 0xFF55FFFF;

    private static final int GRAY = 0xFFAAAAAA;

    @SubscribeEvent
    public static void onRenderGui(
            RenderGuiEvent.Post event
    ) {

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null) {

            return;

        }

        if (minecraft.options.hideGui) {

            return;

        }

        if (!minecraft.player
                .getMainHandItem()
                .is(Items.STICK)) {

            return;

        }


        GuiGraphics graphics =
                event.getGuiGraphics();

        renderPhysics(graphics);

        renderAcceleration(graphics);


        float partialTick = minecraft.getTimer()
                .getGameTimeDeltaPartialTick(false);

        WalkingFrame frame =
                AnimationManager.getWalkingFrame(partialTick);

        int x = 10;

        int y = 10;

        graphics.fill(
                5,
                5,
                185,
                frame == null ? 49 : 332,
                0x99000000
        );

        draw(

                graphics,

                "KINETICA | LOCOMOTION",

                x,

                y,

                CYAN

        );

        y += 14;

        boolean active = frame != null;

        draw(

                graphics,

                active
                        ? "System: ACTIVE"
                        : "System: INACTIVE",

                x,

                y,

                active ? GREEN : RED

        );

        y += 11;

        draw(

                graphics,

                "Resets: "
                        + AnimationManager.getWalkingResetCount(),

                x,

                y,

                GRAY

        );

        if (!active) {

            return;

        }

        GaitProfile gait =
                AnimationManager.getGaitProfile();

        LegsPose legs = LegsIKController.solve(

                AnimationManager.getPose(partialTick),

                AnimationManager.getBalancePose(partialTick)

        );

        y += 11;

        draw(

                graphics,

                "Gait: " + gait.type().name(),

                x,

                y,

                WHITE

        );

        y += 11;

        draw(

                graphics,

                format(

                        "Speed: %.2f b/s",

                        gait.speed() * 20.0

                ),

                x,

                y,

                WHITE

        );

        y += 11;

        draw(

                graphics,

                "Duration: "
                        + gait.stepDuration()
                        + " ticks",

                x,

                y,

                WHITE

        );

        y += 11;

        draw(

                graphics,

                format(

                        "Height: %.3f",

                        gait.stepHeight()

                ),

                x,

                y,

                WHITE

        );

        y += 11;

        draw(

                graphics,

                format(

                        "Prediction: %.2f ticks",

                        gait.predictionTicks()

                ),

                x,

                y,

                WHITE

        );

        y += 16;

        renderFoot(

                graphics,

                "LEFT FOOT",

                frame.leftFoot(),

                legs.leftLeg(),

                x,

                y

        );

        y += 47;

        renderFoot(

                graphics,

                "RIGHT FOOT",

                frame.rightFoot(),

                legs.rightLeg(),

                x,

                y

        );

        if (frame != null
                && Minecraft.getInstance().player != null) {

            Minecraft mc = Minecraft.getInstance();

            float turnPartialTick =

                    mc.getTimer()

                            .getGameTimeDeltaPartialTick(false);

            float debugBodyYaw = Mth.rotLerp(

                    turnPartialTick,

                    mc.player.yBodyRotO,

                    mc.player.yBodyRot

            );

            double debugLeftYaw =

                    AnimationManager.getFootYaw(

                            FootSide.LEFT,

                            turnPartialTick

                    );

            double debugRightYaw =

                    AnimationManager.getFootYaw(

                            FootSide.RIGHT,

                            turnPartialTick

                    );

            double leftTwist = Mth.wrapDegrees(

                    debugBodyYaw - debugLeftYaw

            );

            double rightTwist = Mth.wrapDegrees(

                    debugBodyYaw - debugRightYaw

            );

            double turnSpeed =

                    AnimationManager.getAngularVelocity();

            graphics.drawString(

                    mc.font,

                    "TURNING",

                    10,

                    202,

                    0xFFFFCC55,

                    true

            );

            graphics.drawString(

                    mc.font,

                    String.format(

                            Locale.ROOT,

                            "Left twist: %.1f deg",

                            leftTwist

                    ),

                    10,

                    213,

                    0xFFFFFFFF,

                    true

            );

            graphics.drawString(

                    mc.font,

                    String.format(

                            Locale.ROOT,

                            "Right twist: %.1f deg",

                            rightTwist

                    ),

                    10,

                    224,

                    0xFFFFFFFF,

                    true

            );

            graphics.drawString(

                    mc.font,

                    String.format(

                            Locale.ROOT,

                            "Turn: %.1f deg/t",

                            turnSpeed

                    ),

                    10,

                    235,

                    0xFF55FFFF,

                    true

            );

        }

        if (frame != null) {

            boolean runningActive =

                    AnimationManager.isRunningActive();

            String runningPhase =

                    AnimationManager.getRunningPhase().name();

            int supportTicks =

                    AnimationManager.getRunningSupportTicks();

            int runningColor = runningActive

                    ? 0xFF55FF55

                    : 0xFFAAAAAA;

            graphics.drawString(

                    Minecraft.getInstance().font,

                    "RUNNING",

                    10,

                    250,

                    0xFFFFAA55,

                    true

            );

            graphics.drawString(

                    Minecraft.getInstance().font,

                    "Planner: "

                            + (runningActive ? "ACTIVE" : "INACTIVE"),

                    10,

                    261,

                    runningColor,

                    true

            );

            graphics.drawString(

                    Minecraft.getInstance().font,

                    "Phase: " + runningPhase,

                    10,

                    272,

                    0xFFFFFFFF,

                    true

            );

            graphics.drawString(

                    Minecraft.getInstance().font,

                    "Contact ticks: " + supportTicks,

                    10,

                    283,

                    0xFF55FFFF,

                    true

            );

        }

        graphics.drawString(

                Minecraft.getInstance().font,

                "BRAKING",

                10,

                298,

                0xFFFFAA00,

                true

        );

        graphics.drawString(

                Minecraft.getInstance().font,

                "Active: "

                        + AnimationManager.isBrakingActive(),

                10,

                309,

                AnimationManager.isBrakingActive()

                        ? 0xFF55FF55

                        : 0xFFAAAAAA,

                true

        );

        graphics.drawString(

                Minecraft.getInstance().font,

                "Phase: "

                        + AnimationManager.getBrakingPhase(),

                10,

                320,

                0xFFFFFFFF,

                true

        );

    }

    private static void renderPhysics(

            GuiGraphics graphics

    ) {

        MomentumState state =

                ClientMomentum.getState();
        DirectionalState directional =
                ClientMomentum.getDirectionalState();

        int x = 200;

        int y = 10;

        graphics.fill(

                195,

                5,

                395,

                205,

                0x99000000

        );

        draw(

                graphics,

                "KINETICA | PHYSICS",

                x,

                y,

                CYAN

        );

        y += 15;

        String mode;

        int modeColor;

        if (state.braking()) {

            mode = "BRAKING";

            modeColor = YELLOW;

        } else if (state.getActualSpeed() > 0.05) {

            mode = "MOVING";

            modeColor = GREEN;

        } else {

            mode = "IDLE";

            modeColor = GRAY;

        }

        draw(

                graphics,

                "Mode: " + mode,

                x,

                y,

                modeColor

        );

        y += 12;

        draw(

                graphics,

                format(

                        "Actual speed: %.3f b/s",

                        state.getActualSpeed()

                ),

                x,

                y,

                WHITE

        );

        y += 12;

        draw(

                graphics,

                format(

                        "Initial speed: %.3f b/s",

                        state.initialSpeed()

                ),

                x,

                y,

                WHITE

        );

        y += 12;

        draw(

                graphics,

                format(

                        "Brake velocity: %.3f b/s",

                        state.currentSpeed()

                ),

                x,

                y,

                WHITE

        );

        y += 12;

        draw(

                graphics,

                format(

                        "Deceleration: %.2f b/s2",

                        state.deceleration()

                ),

                x,

                y,

                WHITE

        );

        y += 12;

        draw(

                graphics,

                format(

                        "Travelled: %.3f blocks",

                        state.travelledDistance()

                ),

                x,

                y,

                GREEN

        );

        y += 12;

        draw(

                graphics,

                format(

                        "Remaining: %.3f blocks",

                        state.remainingDistance()

                ),

                x,

                y,

                YELLOW

        );

        y += 12;

        draw(

                graphics,

                format(

                        "Progress: %.1f%%",

                        state.getProgress() * 100.0

                ),

                x,

                y,

                WHITE

        );

        y += 12;

        draw(

                graphics,

                "Brake ticks: " + state.brakingTicks(),

                x,

                y,

                WHITE

        );

        y += 12;

        draw(

                graphics,

                "Crouching: " + state.crouching(),

                x,

                y,

                state.crouching() ? YELLOW : GRAY

        );

        y += 12;

        draw(

                graphics,

                "Last collision: " + state.collision(),

                x,

                y,

                state.collision() ? RED : GRAY

        );

        y += 12;
        draw(
                graphics,
                format("Turn angle: %.1f deg", directional.angleDegrees()),
                x,
                y,
                directional.active() ? YELLOW : GRAY
        );

        y += 12;
        String steeringMode = !directional.active()
                ? "INACTIVE"
                : directional.activeBraking() ? "ACTIVE BRAKE" : "STEERING";
        draw(
                graphics,
                "Direction: " + steeringMode
                        + (directional.collision() ? " | COLLISION" : ""),
                x,
                y,
                directional.activeBraking() ? RED
                        : directional.active() ? GREEN : GRAY
        );

        y += 12;
        draw(
                graphics,
                format("Steering accel: %.2f b/s2", directional.appliedAcceleration()),
                x,
                y,
                WHITE
        );

    }

    private static void renderAcceleration(

            GuiGraphics graphics

    ) {

        AccelerationState state =

                ClientMomentum.getAccelerationState();

        int x = 200;

        int y = 225;

        graphics.fill(

                195,

                220,

                395,

                332,

                0x99000000

        );

        draw(

                graphics,

                "KINETICA | ACCELERATION",

                x,

                y,

                CYAN

        );

        y += 15;

        draw(

                graphics,

                "Active: " + state.active(),

                x,

                y,

                state.active() ? GREEN : GRAY

        );

        y += 12;

        draw(

                graphics,

                "Input: " + state.hasInput(),

                x,

                y,

                state.hasInput() ? GREEN : GRAY

        );

        y += 12;

        draw(

                graphics,

                format(

                        "Drive: %.1f%%",

                        state.drive() * 100.0

                ),

                x,

                y,

                WHITE

        );

        y += 12;

        draw(

                graphics,

                format(

                        "Progress: %.1f%%",

                        state.progress() * 100.0

                ),

                x,

                y,

                WHITE

        );

        y += 12;

        draw(

                graphics,

                format(

                        "Initial speed: %.3f",

                        state.initialSpeed()

                ),

                x,

                y,

                WHITE

        );

        y += 12;

        int accelerationColor =

                state.acceleration() > 0.1

                        ? GREEN

                        : state.acceleration() < -0.1

                          ? YELLOW

                          : WHITE;

        draw(

                graphics,

                format(

                        "Acceleration: %.2f b/s2",

                        state.acceleration()

                ),

                x,

                y,

                accelerationColor

        );

        y += 12;

        draw(

                graphics,

                "Ticks: " + state.elapsedTicks(),

                x,

                y,

                GRAY

        );

    }

    private static void renderFoot(

            GuiGraphics graphics,

            String name,

            FootFrame foot,

            LegIKResult leg,

            int x,

            int y

    ) {

        draw(

                graphics,

                name,

                x,

                y,

                CYAN

        );

        y += 11;

        int phaseColor =

                foot.phase() == FootPhase.PLANTED

                        ? GREEN

                        : YELLOW;

        draw(

                graphics,

                "State: " + foot.phase().name(),

                x,

                y,

                phaseColor

        );

        y += 11;

        double progress =

                foot.phase() == FootPhase.PLANTED

                        ? 1.0

                        : foot.progress();

        draw(

                graphics,

                format(

                        "Progress: %.0f%%",

                        progress * 100.0

                ),

                x,

                y,

                WHITE

        );

        y += 11;

        draw(

                graphics,

                format(

                        "IK error: %.4f",

                        leg.horizontalError()

                ),

                x,

                y,

                leg.reachable() ? GREEN : RED

        );

    }

    private static String format(

            String pattern,

            Object... values

    ) {

        return String.format(

                Locale.ROOT,

                pattern,

                values

        );

    }

    private static void draw(

            GuiGraphics graphics,

            String text,

            int x,

            int y,

            int color

    ) {

        graphics.drawString(

                Minecraft.getInstance().font,

                text,

                x,

                y,

                color,

                true

        );

    }

}