package net.onewaycraft.oneWayLogger.storage;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import net.onewaycraft.oneWayLogger.OneWayLogger;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;

public class AsyncStorageWriter {

    private final OneWayLogger plugin;
    private final LogStorage storage;
    private final int batchSize;
    private final long flushIntervalMs;
    private final ConcurrentLinkedQueue<LogEntry> buffer = new ConcurrentLinkedQueue<>();
    private ScheduledTask flushTask;

    public AsyncStorageWriter(OneWayLogger plugin, LogStorage storage, int batchSize, long flushIntervalMs) {
        this.plugin = plugin;
        this.storage = storage;
        this.batchSize = batchSize;
        this.flushIntervalMs = flushIntervalMs;
    }

    public void submit(LogEntry entry) {
        buffer.add(entry);
    }

    public void start() {
        flushTask = plugin.getServer().getAsyncScheduler().runAtFixedRate(
                plugin,
                task -> flush(),
                flushIntervalMs, flushIntervalMs,
                TimeUnit.MILLISECONDS
        );
    }

    public void shutdown() {
        if (flushTask != null) {
            flushTask.cancel();
        }
        flush();
    }

    private void flush() {
        List<LogEntry> batch = new ArrayList<>();
        LogEntry entry;
        while ((entry = buffer.poll()) != null) {
            batch.add(entry);
            if (batch.size() >= batchSize) {
                storage.insertBatch(batch);
                batch = new ArrayList<>();
            }
        }
        if (!batch.isEmpty()) {
            storage.insertBatch(batch);
        }
    }
}
