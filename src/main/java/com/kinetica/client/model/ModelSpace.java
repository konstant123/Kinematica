package com.kinetica.client.model;

import com.kinetica.rig.ik.LegGeometry;

public final class ModelSpace {

    private ModelSpace() {}

    public static final float PIXELS_PER_BLOCK =
            16.0f;

    public static final float PLAYER_MODEL_SCALE =
            (float) LegGeometry.MODEL_SCALE;

    public static float blocksToPixels(
            double blocks
    ) {

        return (float) (

                blocks
                        * PIXELS_PER_BLOCK
                        / PLAYER_MODEL_SCALE

        );

    }

    public static float worldYToModelY(
            double worldY
    ) {

        return -blocksToPixels(worldY);

    }

    public static float sideToModelX(
            double side
    ) {

        return blocksToPixels(side);

    }

    public static float forwardToModelZ(
            double forward
    ) {

        return -blocksToPixels(forward);

    }

    public static double pixelsToBlocks(
            float pixels
    ) {

        return pixels
                * PLAYER_MODEL_SCALE
                / PIXELS_PER_BLOCK;

    }

}