package net.onewaycraft.oneWayLogger.module.command;

import net.onewaycraft.oneWayLogger.OneWayLogger;
import net.onewaycraft.oneWayLogger.module.AbstractLogModule;
import net.onewaycraft.oneWayLogger.storage.AsyncStorageWriter;
import net.onewaycraft.oneWayLogger.storage.LogType;
import net.onewaycraft.oneWayLogger.util.JsonUtil;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class CommandModule extends AbstractLogModule {

    private Set<String> ignoredCommands;

    public CommandModule(OneWayLogger plugin, AsyncStorageWriter writer) {
        super(plugin, writer);
    }

    @Override
    public void register() {
        ignoredCommands = plugin.getConfigManager().getModuleConfig()
                .getStringList("command", "ignored-commands")
                .stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
        super.register();
    }

    @Override
    public String getName() {
        return "command";
    }

    @Override
    public List<LogType> getLogTypes() {
        return List.of(LogType.COMMAND);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        String command = event.getMessage();
        String cmdRoot = command.split(" ")[0].toLowerCase();
        if (ignoredCommands.contains(cmdRoot)) return;

        JsonUtil.Builder extra = JsonUtil.builder()
                .put("command", command);

        log(LogType.COMMAND, event.getPlayer(), event.getPlayer().getLocation(), extra);
    }
}
