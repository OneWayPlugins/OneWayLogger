package net.onewaycraft.oneWayLogger.storage;

public record LogEntry(
        long id,
        LogType logType,
        long timestamp,
        String playerUuid,
        String playerName,
        String world,
        Integer x,
        Integer y,
        Integer z,
        String extraData
) {

    public LogEntry(LogType logType, long timestamp, String playerUuid,
                    String playerName, String world, Integer x, Integer y,
                    Integer z, String extraData) {
        this(0, logType, timestamp, playerUuid, playerName, world, x, y, z, extraData);
    }
}
