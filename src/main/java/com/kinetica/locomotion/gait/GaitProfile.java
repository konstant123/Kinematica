package com.kinetica.locomotion.gait;

public record GaitProfile(

        GaitType type,

        double speed,

        int stepDuration,

        double stepHeight,

        double stepThreshold,

        double predictionTicks,

        double maxPrediction,

        double maxFootDistance

) {}