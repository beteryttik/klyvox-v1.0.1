package com.klyvox.mixin;

import com.klyvox.afk.AfkManager;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Отмечаем клики мышью как активность (сброс AFK).
 * Официальные имена Mojang: MouseHandler.mouseButtonCallback.
 */
@Mixin(MouseHandler.class)
public class MouseMixin {
    @Inject(method = "mouseButtonCallback*", at = @At("HEAD"))
    private void klyvox$onButton(long window, int button, int action, int mods, CallbackInfo ci) {
        AfkManager.onInput();
    }
}
