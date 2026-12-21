package com.kinetica;

import com.mojang.logging.LogUtils;

import net.neoforged.fml.common.Mod;

import org.slf4j.Logger;

@Mod(Kinetica.MOD_ID)
public final class Kinetica {

    public static final String MOD_ID = "kinetica";

    public static final Logger LOGGER = LogUtils.getLogger();

    public Kinetica() {

        LOGGER.info("===================================");

        LOGGER.info("Initializing Kinetica");

        LOGGER.info("Procedural Locomotion System");

        LOGGER.info("===================================");

    }
}