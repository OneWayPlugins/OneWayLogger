package net.onewaycraft.oneWayLogger;

import net.onewaycraft.oneWayLogger.command.CommandManager;
import net.onewaycraft.oneWayLogger.config.ConfigManager;
import net.onewaycraft.oneWayLogger.config.LangManager;
import net.onewaycraft.oneWayLogger.module.ModuleRegistry;
import net.onewaycraft.oneWayLogger.module.advancement.AdvancementModule;
import net.onewaycraft.oneWayLogger.module.block.BlockModule;
import net.onewaycraft.oneWayLogger.module.chat.ChatModule;
import net.onewaycraft.oneWayLogger.module.command.CommandModule;
import net.onewaycraft.oneWayLogger.module.connection.ConnectionModule;
import net.onewaycraft.oneWayLogger.module.container.ContainerModule;
import net.onewaycraft.oneWayLogger.module.death.DeathModule;
import net.onewaycraft.oneWayLogger.module.privatemessage.PrivateMessageModule;
import net.onewaycraft.oneWayLogger.module.sign.SignModule;
import net.onewaycraft.oneWayLogger.module.tpa.TpaModule;
import net.onewaycraft.oneWayLogger.storage.*;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.TimeUnit;

public final class OneWayLogger extends JavaPlugin {

    private ConfigManager configManager;
    private LangManager langManager;
    private LogStorage storage;
    private AsyncStorageWriter writer;
    private ModuleRegistry moduleRegistry;

    @Override
    public void onEnable() {
        configManager = new ConfigManager(this);
        configManager.load();

        langManager = new LangManager(this);
        langManager.load();

        storage = StorageFactory.create(configManager.getStorageConfig(), getDataFolder());
        try {
            storage.initialize();
        } catch (Exception e) {
            getLogger().severe("Failed to initialize storage: " + e.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        writer = new AsyncStorageWriter(this, storage,
                configManager.getBufferBatchSize(),
                configManager.getBufferFlushInterval());
        writer.start();

        moduleRegistry = new ModuleRegistry();
        moduleRegistry.register(new ChatModule(this, writer));
        moduleRegistry.register(new CommandModule(this, writer));
        moduleRegistry.register(new ConnectionModule(this, writer));
        moduleRegistry.register(new DeathModule(this, writer));
        moduleRegistry.register(new BlockModule(this, writer));
        moduleRegistry.register(new ContainerModule(this, writer));
        moduleRegistry.register(new PrivateMessageModule(this, writer));
        moduleRegistry.register(new SignModule(this, writer));
        moduleRegistry.register(new AdvancementModule(this, writer));
        if (getServer().getPluginManager().getPlugin("OneWayTPA") != null) {
            moduleRegistry.register(new TpaModule(this, writer));
            getLogger().info("OneWayTPA detected — TPA logging module enabled.");
        }
        moduleRegistry.enableAll();

        CommandManager cmdManager = new CommandManager(this, storage, langManager, moduleRegistry);
        cmdManager.register();

        if (configManager.isAutoPurgeEnabled()) {
            scheduleAutoPurge();
        }
    }

    @Override
    public void onDisable() {
        if (moduleRegistry != null) {
            moduleRegistry.disableAll();
        }
        if (writer != null) {
            writer.shutdown();
        }
        if (storage != null) {
            storage.shutdown();
        }
    }

    private void scheduleAutoPurge() {
        long intervalMs = configManager.getAutoPurgeIntervalMinutes() * 60_000L;
        getServer().getAsyncScheduler().runAtFixedRate(this, task -> {
            long now = System.currentTimeMillis();
            for (LogType type : LogType.values()) {
                int retentionDays = configManager.getAutoPurgeRetention(type.getKey());
                if (retentionDays > 0) {
                    long cutoff = now - (retentionDays * 86_400_000L);
                    storage.purge(type, cutoff);
                }
            }
        }, intervalMs, intervalMs, TimeUnit.MILLISECONDS);
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public LangManager getLangManager() {
        return langManager;
    }
}
