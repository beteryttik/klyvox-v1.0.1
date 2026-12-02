package com.klyvox.afk;

import com.klyvox.Klyvox;
import com.klyvox.KlyvoxConfig;
import net.minecraft.client.Minecraft;

/**
 * AFK-режим: если ввода нет afkTimeout секунд — понижаем лимит кадров и
 * глушим частицы. Любое движение мыши или клавиша возвращает всё как было.
 *
 * События ввода отмечаются в MouseMixin и KeyboardMixin. Лимит кадров меняется
 * через OptionInstance лимита частоты кадров; имя аксессора ищем по официальным
 * именам Mojang (framerateLimit / getFramerateLimit), при промахе — тихо
 * пропускаем: мод продолжит работать без throttle FPS.
 */
public final class AfkManager {
    private AfkManager() {}

    private static long lastInputMillis = System.currentTimeMillis();
    private static boolean throttled = false;
    private static int restoredLimit = 260;

    public static void onInput() {
        lastInputMillis = System.currentTimeMillis();
    }

    public static boolean isThrottled() {
        return throttled;
    }

    public static void tick(Minecraft client) {
        KlyvoxConfig cfg = KlyvoxConfig.get();
        if (client.player == null || client.level == null) {
            setThrottled(client, false);
            return;
        }
        long idle = System.currentTimeMillis() - lastInputMillis;
        boolean shouldThrottle = cfg.afkEnabled && idle > cfg.afkTimeout * 1000L;
        if (shouldThrottle != throttled) {
            setThrottled(client, shouldThrottle);
        }
    }

    private static void setThrottled(Minecraft client, boolean value) {
        throttled = value;
        KlyvoxConfig cfg = KlyvoxConfig.get();
        try {
            setFpsLimit(client, value ? cfg.afkFps : restoredLimit);
        } catch (Exception e) {
            Klyvox.LOGGER.debug("Framerate limit switch failed", e);
        }
    }

    /** Меняет лимит кадров через options.framerateLimit().setValue(...). */
    private static void setFpsLimit(Minecraft client, int fps) {
        Object opts = client.options;
        for (java.lang.reflect.Method m : opts.getClass().getMethods()) {
            if (m.getParameterCount() != 0) continue;
            String name = m.getName();
            if (!name.equals("framerateLimit") && !name.equals("getFramerateLimit")) continue;
            try {
                Object optionInstance = m.invoke(opts);
                optionInstance.getClass().getMethod("setValue", Object.class).invoke(optionInstance, fps);
                return;
            } catch (Exception e) {
                Klyvox.LOGGER.debug("framerateLimit accessor failed", e);
            }
        }
    }
}
