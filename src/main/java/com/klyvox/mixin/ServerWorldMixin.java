package com.klyvox.mixin;

import com.klyvox.server.BlockCascadeQueue;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Точка входа серверного модуля: сюда подключается перехват массовых
 * разрушений (например, из событий лавины блоков) с перенаправлением
 * в BlockCascadeQueue. Актуальные цели сверяются по коду 26.2.
 */
@Mixin(ServerLevel.class)
public class ServerWorldMixin {
}
