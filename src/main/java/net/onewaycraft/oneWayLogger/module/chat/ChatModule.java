package net.onewaycraft.oneWayLogger.module.chat;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.onewaycraft.oneWayLogger.OneWayLogger;
import net.onewaycraft.oneWayLogger.module.AbstractLogModule;
import net.onewaycraft.oneWayLogger.storage.AsyncStorageWriter;
import net.onewaycraft.oneWayLogger.storage.LogType;
import net.onewaycraft.oneWayLogger.util.ComponentUtil;
import net.onewaycraft.oneWayLogger.util.JsonUtil;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;

import java.util.List;

public class ChatModule extends AbstractLogModule {

    public ChatModule(OneWayLogger plugin, AsyncStorageWriter writer) {
        super(plugin, writer);
    }

    @Override
    public String getName() {
        return "chat";
    }

    @Override
    public List<LogType> getLogTypes() {
        return List.of(LogType.CHAT);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        String message = ComponentUtil.toPlainText(event.message());

        JsonUtil.Builder extra = JsonUtil.builder()
                .put("message", message);

        log(LogType.CHAT, event.getPlayer(), event.getPlayer().getLocation(), extra);
    }
}
