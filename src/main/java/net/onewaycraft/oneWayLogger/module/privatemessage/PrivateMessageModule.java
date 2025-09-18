package net.onewaycraft.oneWayLogger.module.privatemessage;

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

public class PrivateMessageModule extends AbstractLogModule {

    private Set<String> triggerCommands;

    public PrivateMessageModule(OneWayLogger plugin, AsyncStorageWriter writer) {
        super(plugin, writer);
    }

    @Override
    public void register() {
        triggerCommands = plugin.getConfigManager().getModuleConfig()
                .getStringList("private-message", "trigger-commands")
                .stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
        super.register();
    }

    @Override
    public String getName() {
        return "private-message";
    }

    @Override
    public List<LogType> getLogTypes() {
        return List.of(LogType.PRIVATE_MESSAGE);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        String msg = event.getMessage();
        String[] parts = msg.split(" ", 3);
        String cmd = parts[0].toLowerCase();

        if (!triggerCommands.contains(cmd)) return;

        String recipient = parts.length > 1 ? parts[1] : "";
        String message = parts.length > 2 ? parts[2] : "";

        JsonUtil.Builder extra = JsonUtil.builder()
                .put("trigger_command", cmd)
                .put("recipient", recipient)
                .put("message", message);

        log(LogType.PRIVATE_MESSAGE, event.getPlayer(), event.getPlayer().getLocation(), extra);
    }
}
