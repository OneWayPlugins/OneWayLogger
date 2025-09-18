package net.onewaycraft.oneWayLogger.storage;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public interface LogStorage {

    void initialize() throws Exception;

    void shutdown();

    void insertBatch(List<LogEntry> entries);

    CompletableFuture<List<LogEntry>> search(LogType type, String playerUuid,
                                             Long fromTimestamp, Long toTimestamp,
                                             int page, int pageSize);

    CompletableFuture<Integer> searchCount(LogType type, String playerUuid,
                                           Long fromTimestamp, Long toTimestamp);

    CompletableFuture<Map<LogType, Long>> getStats(String playerUuid);

    CompletableFuture<Integer> purge(LogType type, long olderThanTimestamp);
}
