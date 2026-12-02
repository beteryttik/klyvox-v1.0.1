package com.klyvox.mixin;

import com.klyvox.afk.AfkManager;
import net.minecraft.client.KeyboardHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Отмечаем любой ввод с клавиатуры как активность (сброс AFK).
 * Официальные имена Mojang: KeyboardHandler.keyPress.
 */
@Mixin(KeyboardHandler.class)
public class KeyboardMixin {
    @Inject(method = "keyPress*", at = @At("HEAD"))
    private void klyvox$onKey(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
        AfkManager.onInput();
    }
}
