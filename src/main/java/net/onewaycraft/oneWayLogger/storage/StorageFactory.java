package net.onewaycraft.oneWayLogger.storage;

import net.onewaycraft.oneWayLogger.config.StorageConfig;

import java.io.File;

public final class StorageFactory {

    private StorageFactory() {
    }

    public static LogStorage create(StorageConfig config, File dataFolder) {
        if (config.isMysql()) {
            return new MysqlStorage(config);
        }
        return new SqliteStorage(new File(dataFolder, config.sqliteFile()));
    }
}
