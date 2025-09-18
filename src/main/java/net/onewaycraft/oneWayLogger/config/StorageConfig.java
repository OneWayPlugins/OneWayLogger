package net.onewaycraft.oneWayLogger.config;

public record StorageConfig(
        String type,
        String sqliteFile,
        String mysqlHost,
        int mysqlPort,
        String mysqlDatabase,
        String mysqlUsername,
        String mysqlPassword,
        int maxPoolSize,
        int minIdle,
        long connectionTimeout,
        long idleTimeout,
        long maxLifetime
) {

    public boolean isMysql() {
        return "mysql".equalsIgnoreCase(type);
    }
}
