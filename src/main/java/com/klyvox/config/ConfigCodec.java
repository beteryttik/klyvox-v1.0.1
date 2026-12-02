package com.klyvox.config;

import com.google.gson.JsonObject;
import com.klyvox.KlyvoxConfig;

/** Сериализация конфига в JSON и обратно. */
public final class ConfigCodec {
    private ConfigCodec() {}

    public static String encode(KlyvoxConfig c) {
        JsonObject o = new JsonObject();
        o.addProperty("fpsCounter", c.fpsCounter);
        o.addProperty("fpsScale", c.fpsScale);
        o.addProperty("fpsX", c.fpsX);
        o.addProperty("fpsY", c.fpsY);
        o.addProperty("particleLimit", c.particleLimit);
        o.addProperty("stormMode", c.stormMode);
        o.addProperty("entityCullDistance", c.entityCullDistance);
        o.addProperty("afkEnabled", c.afkEnabled);
        o.addProperty("afkTimeout", c.afkTimeout);
        o.addProperty("afkFps", c.afkFps);
        o.addProperty("serverQueue", c.serverQueue);
        o.addProperty("blocksPerTick", c.blocksPerTick);
        JsonObject root = new JsonObject();
        root.add("klyvox", o);
        return root.toString();
    }

    public static KlyvoxConfig decode(JsonObject root) {
        KlyvoxConfig c = new KlyvoxConfig();
        JsonObject o = root.has("klyvox") ? root.getAsJsonObject("klyvox") : root;
        c.fpsCounter = getBool(o, "fpsCounter", c.fpsCounter);
        c.fpsScale = getFloat(o, "fpsScale", c.fpsScale);
        c.fpsX = getInt(o, "fpsX", c.fpsX);
        c.fpsY = getInt(o, "fpsY", c.fpsY);
        c.particleLimit = getInt(o, "particleLimit", c.particleLimit);
        c.stormMode = getBool(o, "stormMode", c.stormMode);
        c.entityCullDistance = getInt(o, "entityCullDistance", c.entityCullDistance);
        c.afkEnabled = getBool(o, "afkEnabled", c.afkEnabled);
        c.afkTimeout = getInt(o, "afkTimeout", c.afkTimeout);
        c.afkFps = getInt(o, "afkFps", c.afkFps);
        c.serverQueue = getBool(o, "serverQueue", c.serverQueue);
        c.blocksPerTick = getInt(o, "blocksPerTick", c.blocksPerTick);
        return c;
    }

    private static boolean getBool(JsonObject o, String k, boolean def) {
        return o.has(k) ? o.get(k).getAsBoolean() : def;
    }

    private static int getInt(JsonObject o, String k, int def) {
        return o.has(k) ? o.get(k).getAsInt() : def;
    }

    private static float getFloat(JsonObject o, String k, float def) {
        return o.has(k) ? o.get(k).getAsFloat() : def;
    }
}
