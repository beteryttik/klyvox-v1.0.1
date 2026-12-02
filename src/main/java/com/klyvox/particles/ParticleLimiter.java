package com.klyvox.particles;

import com.klyvox.Klyvox;
import com.klyvox.KlyvoxConfig;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Счётчик частиц за тик. ParticleLevelMixin дергает allowSpawn() перед
 * добавлением частицы; сверх лимита частицы отбрасываются.
 *
 * Режим «буря»: когда за тик приходит аномально много частиц (лавина
 * разрушений), лимит временно ужимается, а затем плавно возвращается.
 */
public final class ParticleLimiter {
    private ParticleLimiter() {}

    private static final AtomicInteger thisTick = new AtomicInteger();
    private static int stormBudget = -1; // <0 — не в буре
    private static int stormCooldown = 0;

    /** Вызывается раз в клиентский тик (из ClientTickEvents). */
    public static void startTick() {
        thisTick.set(0);
        if (stormCooldown > 0) stormCooldown--;
        if (stormCooldown == 0 && stormBudget >= 0) {
            stormBudget = -1; // плавный выход из «бури»
        }
    }

    public static boolean allowSpawn() {
        KlyvoxConfig cfg = KlyvoxConfig.get();
        int limit = effectiveLimit(cfg);
        int current = thisTick.incrementAndGet();

        // Детекция «бури»: если частиц в разы больше лимита — ужесточаем.
        if (cfg.stormMode && current > limit * 4 && stormBudget < 0) {
            stormBudget = Math.max(64, limit / 4);
            stormCooldown = 40; // тики
            Klyvox.LOGGER.debug("Particle storm detected, emergency budget: {}", stormBudget);
        }

        return current <= (stormBudget >= 0 ? stormBudget : limit);
    }

    private static int effectiveLimit(KlyvoxConfig cfg) {
        if (com.klyvox.afk.AfkManager.isThrottled()) {
            return Math.max(32, cfg.particleLimit / 10);
        }
        return cfg.particleLimit;
    }
}
