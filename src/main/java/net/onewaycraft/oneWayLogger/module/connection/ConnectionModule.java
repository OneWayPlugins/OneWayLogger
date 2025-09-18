package net.onewaycraft.oneWayLogger.module.connection;

import net.onewaycraft.oneWayLogger.OneWayLogger;
import net.onewaycraft.oneWayLogger.module.AbstractLogModule;
import net.onewaycraft.oneWayLogger.storage.AsyncStorageWriter;
import net.onewaycraft.oneWayLogger.storage.LogType;
import net.onewaycraft.oneWayLogger.util.JsonUtil;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.net.InetSocketAddress;
import java.util.List;

public class ConnectionModule extends AbstractLogModule {

    public ConnectionModule(OneWayLogger plugin, AsyncStorageWriter writer) {
        super(plugin, writer);
    }

    @Override
    public String getName() {
        return "connection";
    }

    @Override
    public List<LogType> getLogTypes() {
        return List.of(LogType.JOIN, LogType.QUIT);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        boolean logIp = plugin.getConfigManager().getModuleConfig().getBoolean("connection", "log-ip", false);

        JsonUtil.Builder extra = JsonUtil.builder()
                .put("first_join", String.valueOf(!player.hasPlayedBefore()));

        if (logIp) {
            InetSocketAddress address = player.getAddress();
            String ip = address != null ? address.getAddress().getHostAddress() : "unknown";
            extra.put("ip", ip);
        }

        log(LogType.JOIN, player, player.getLocation(), extra);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        long playTimeTicks = player.getStatistic(Statistic.PLAY_ONE_MINUTE);
        long playTimeHours = (playTimeTicks * 50L) / 3_600_000L;

        JsonUtil.Builder extra = JsonUtil.builder()
                .put("play_time_hours", String.valueOf(playTimeHours));

        log(LogType.QUIT, player, player.getLocation(), extra);
    }
}
