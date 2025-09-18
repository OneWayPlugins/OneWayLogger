package net.onewaycraft.oneWayLogger.command;

import net.onewaycraft.oneWayLogger.OneWayLogger;
import net.onewaycraft.oneWayLogger.config.LangManager;
import net.onewaycraft.oneWayLogger.module.ModuleRegistry;
import net.onewaycraft.oneWayLogger.storage.LogStorage;
import org.bukkit.command.PluginCommand;

public class CommandManager {

    private final OneWayLogger plugin;
    private final LogStorage storage;
    private final LangManager lang;
    private final ModuleRegistry moduleRegistry;

    public CommandManager(OneWayLogger plugin, LogStorage storage, LangManager lang, ModuleRegistry moduleRegistry) {
        this.plugin = plugin;
        this.storage = storage;
        this.lang = lang;
        this.moduleRegistry = moduleRegistry;
    }

    public void register() {
        PluginCommand command = plugin.getCommand("owlog");
        if (command == null) return;

        OwlogCommand owlogCommand = new OwlogCommand(plugin, storage, lang, moduleRegistry);
        command.setExecutor(owlogCommand);
        command.setTabCompleter(owlogCommand);
    }
}
