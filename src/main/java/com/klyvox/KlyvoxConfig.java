package com.klyvox;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * JSON-конфиг Klyvox. Экран настроек (Cloth Config) читает и пишет значения
 * через этот класс.
 */
public class KlyvoxConfig {
    // General
    public boolean fpsCounter = true;
    public float fpsScale = 0.7f;
    public int fpsX = 5;
    public int fpsY = 5;

    // Particles
    public int particleLimit = 800;      // частиц за тик
    public boolean stormMode = true;

    // Entities
    public int entityCullDistance = 0;   // в блоках, 0 = выкл

    // Performance
    public boolean afkEnabled = true;
    public int afkTimeout = 180;         // секунд
    public int afkFps = 30;

    // Server
    public boolean serverQueue = true;
    public int blocksPerTick = 4096;

    private static final Path FILE = Path.of("config", "klyvox.json");

    private static KlyvoxConfig INSTANCE = new KlyvoxConfig();

    public static KlyvoxConfig get() {
        return INSTANCE;
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                JsonObject root = com.google.gson.JsonParser.parseReader(
                        Files.newBufferedReader(FILE)).getAsJsonObject();
                INSTANCE = com.klyvox.config.ConfigCodec.decode(root);
            }
        } catch (Exception e) {
            Klyvox.LOGGER.warn("Failed to load klyvox config, using defaults", e);
            INSTANCE = new KlyvoxConfig();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, com.klyvox.config.ConfigCodec.encode(INSTANCE));
        } catch (Exception e) {
            Klyvox.LOGGER.warn("Failed to save klyvox config", e);
        }
    }
}
