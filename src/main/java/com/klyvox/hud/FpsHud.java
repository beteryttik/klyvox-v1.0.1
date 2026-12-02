package com.klyvox.hud;

import com.klyvox.KlyvoxConfig;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Встроенный счётчик FPS: компактный полупрозрачный бейдж с настраиваемым
 * масштабом и позицией. Не зависит от сторонних HUD-модов.
 */
public final class FpsHud {
    private FpsHud() {}

    public static void register() {
        HudRenderCallback.EVENT.register((GuiGraphics gfx, float tickDelta) -> {
            KlyvoxConfig cfg = KlyvoxConfig.get();
            if (!cfg.fpsCounter) return;

            Minecraft client = Minecraft.getInstance();
            // Счётчик «для игры»: в главном меню и на экранах не показываем.
            if (client.level == null) return;

            int fps = client.getFps();
            String text = "FPS: " + fps;

            float scale = Math.max(0.5f, Math.min(1.5f, cfg.fpsScale));
            gfx.pose().pushPose();
            gfx.pose().translate(cfg.fpsX, cfg.fpsY, 0);
            gfx.pose().scale(scale, scale, 1.0f);

            int w = client.font.width(text) + 8;
            int h = 14;
            gfx.fill(0, 0, w, h, 0x90000000);
            gfx.drawString(client.font, text, 4, 4, 0x55FF55, true);

            gfx.pose().popPose();
        });
    }
}
