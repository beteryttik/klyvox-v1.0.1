package com.klyvox.mixin;

import com.klyvox.particles.ParticleLimiter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Гейт на спавн частиц на клиенте. Точка входа — ClientLevel.addParticle:
 * все клиентские частицы проходят через этот вызов, поэтому лимит и режим
 * «буря» работают для любых источников (разрушения, взрывы, погода).
 * Официальные имена Mojang: net.minecraft.client.multiplayer.ClientLevel.
 */
@Mixin(targets = "net.minecraft.client.multiplayer.ClientLevel")
public class ParticleLevelMixin {
    @Inject(method = "addParticle*", at = @At("HEAD"), cancellable = true)
    private void klyvox$gate(CallbackInfo ci) {
        if (!ParticleLimiter.allowSpawn()) {
            ci.cancel();
        }
    }
}
