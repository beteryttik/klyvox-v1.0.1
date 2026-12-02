package com.klyvox;

import com.klyvox.afk.AfkManager;
import com.klyvox.particles.ParticleLimiter;
import com.klyvox.hud.FpsHud;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class KlyvoxClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KlyvoxConfig.load();
        FpsHud.register();
        AfkManager.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ParticleLimiter.startTick();
            AfkManager.tick(client);
        });
    }
}
