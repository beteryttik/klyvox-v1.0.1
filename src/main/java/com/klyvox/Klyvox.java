package com.klyvox;

import com.klyvox.server.BlockCascadeQueue;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Klyvox implements ModInitializer {
    public static final String MOD_ID = "klyvox";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        KlyvoxConfig.load();
        BlockCascadeQueue.register();
        LOGGER.info("Klyvox loaded. Hold the cascade under control.");
    }
}
