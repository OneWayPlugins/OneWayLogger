package net.onewaycraft.oneWayLogger.config;

import org.bukkit.configuration.file.FileConfiguration;
import net.onewaycraft.oneWayLogger.OneWayLogger;

public class ConfigManager {

    private final OneWayLogger plugin;
    private StorageConfig storageConfig;
    private ModuleConfig moduleConfig;

    public ConfigManager(OneWayLogger plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();

        FileConfiguration config = plugin.getConfig();

        storageConfig = new StorageConfig(
                config.getString("storage.type", "sqlite"),
                config.getString("storage.sqlite.file", "logs.db"),
                config.getString("storage.mysql.host", "localhost"),
                config.getInt("storage.mysql.port", 3306),
                config.getString("storage.mysql.database", "oneWayLogger"),
                config.getString("storage.mysql.username", "root"),
                config.getString("storage.mysql.password", "password"),
                config.getInt("storage.mysql.pool.maximum-pool-size", 10),
                config.getInt("storage.mysql.pool.minimum-idle", 2),
                config.getLong("storage.mysql.pool.connection-timeout", 30000),
                config.getLong("storage.mysql.pool.idle-timeout", 600000),
                config.getLong("storage.mysql.pool.max-lifetime", 1800000)
        );

        moduleConfig = new ModuleConfig(config.getConfigurationSection("modules"));
    }

    public StorageConfig getStorageConfig() {
        return storageConfig;
    }

    public ModuleConfig getModuleConfig() {
        return moduleConfig;
    }

    public int getBufferBatchSize() {
        return plugin.getConfig().getInt("buffer.batch-size", 50);
    }

    public long getBufferFlushInterval() {
        return plugin.getConfig().getLong("buffer.flush-interval", 5000);
    }

    public boolean isAutoPurgeEnabled() {
        return plugin.getConfig().getBoolean("auto-purge.enabled", false);
    }

    public long getAutoPurgeIntervalMinutes() {
        return plugin.getConfig().getLong("auto-purge.interval-minutes", 1440);
    }

    public int getAutoPurgeRetention(String logTypeKey) {
        return plugin.getConfig().getInt("auto-purge.retention." + logTypeKey, 0);
    }

    public int getPageSize() {
        return plugin.getConfig().getInt("pagination.page-size", 10);
    }
}
