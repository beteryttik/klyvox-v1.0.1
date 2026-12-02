package com.klyvox.server;

import com.klyvox.Klyvox;
import com.klyvox.KlyvoxConfig;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Серверная очередь разрушений.
 *
 * Моды вида "every block breaks" генерируют лавину обновлений блоков за один
 * тик. Klyvox позволяет вынести такую лавину в очередь и обрабатывать её
 * частями: максимум blocksPerTick позиций за тик — TPS не проседает.
 *
 * Public API для других модов:
 *   BlockCascadeQueue.enqueue(level, pos) — поставить блок в очередь разрушения.
 */
public final class BlockCascadeQueue {
    private BlockCascadeQueue() {}

    private record Entry(ServerLevel level, BlockPos pos) {}

    private static final Deque<Entry> QUEUE = new ArrayDeque<>();
    private static int processedLastTick = 0;

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            KlyvoxConfig cfg = KlyvoxConfig.get();
            if (!cfg.serverQueue) return;

            int budget = cfg.blocksPerTick;
            int processed = 0;
            while (processed < budget && !QUEUE.isEmpty()) {
                Entry e = QUEUE.poll();
                if (e == null) break;
                try {
                    applyDestruction(e.level, e.pos);
                    processed++;
                } catch (Exception ex) {
                    Klyvox.LOGGER.warn("Queued destruction failed at {}", e.pos, ex);
                }
            }
            processedLastTick = processed;
        });
    }

    /** Поставить позицию блока в очередь разрушения (вызывается серверной логикой). */
    public static void enqueue(ServerLevel level, BlockPos pos) {
        if (QUEUE.size() < 200_000) { // жёсткий потолок очереди — защита от OOM
            QUEUE.add(new Entry(level, new BlockPos(pos)));
        }
    }

    /** Прямое разрушение одного блока без дропов — самая дешёвая операция. */
    private static void applyDestruction(ServerLevel level, BlockPos pos) {
        // UPDATE_ALL (соседи + клиент) и UPDATE_SUPPRESS_DROPS — лавина не спавнит
        // тысячи item-сущностей, что и спасает сервер от перегруза.
        level.setBlock(pos, Blocks.AIR.defaultBlockState(),
                Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
    }

    public static int lastTickProcessed() {
        return processedLastTick;
    }

    public static int queued() {
        return QUEUE.size();
    }
}
