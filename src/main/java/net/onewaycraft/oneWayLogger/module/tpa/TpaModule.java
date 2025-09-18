package net.onewaycraft.oneWayLogger.module.tpa;

import net.onewaycraft.oneWayLogger.OneWayLogger;
import net.onewaycraft.oneWayLogger.module.AbstractLogModule;
import net.onewaycraft.oneWayLogger.storage.AsyncStorageWriter;
import net.onewaycraft.oneWayLogger.storage.LogType;
import net.onewaycraft.oneWayLogger.util.JsonUtil;
import net.onewaycraft.oneWayTPA.api.event.TpaTeleportCompleteEvent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;

import java.util.List;
import java.util.UUID;

public class TpaModule extends AbstractLogModule {

    public TpaModule(OneWayLogger plugin, AsyncStorageWriter writer) {
        super(plugin, writer);
    }

    @Override
    public String getName() {
        return "tpa";
    }

    @Override
    public List<LogType> getLogTypes() {
        return List.of(LogType.TPA_TELEPORT);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onTeleportComplete(TpaTeleportCompleteEvent event) {
        Player teleported = event.getTeleportedPlayer();
        Location dest = event.getDestination();

        String requesterName = resolvePlayerName(event.getRequesterId());
        String receiverName = resolvePlayerName(event.getReceiverId());

        JsonUtil.Builder extra = JsonUtil.builder()
                .put("teleported_player", teleported.getName())
                .put("teleported_uuid", teleported.getUniqueId().toString())
                .put("requester_uuid", event.getRequesterId().toString())
                .put("requester_name", requesterName)
                .put("receiver_uuid", event.getReceiverId().toString())
                .put("receiver_name", receiverName)
                .put("dest_world", dest.getWorld() != null ? dest.getWorld().getName() : "unknown")
                .put("dest_x", String.valueOf(dest.getBlockX()))
                .put("dest_y", String.valueOf(dest.getBlockY()))
                .put("dest_z", String.valueOf(dest.getBlockZ()));

        log(LogType.TPA_TELEPORT, teleported, teleported.getLocation(), extra);
    }

    private String resolvePlayerName(UUID uuid) {
        Player online = Bukkit.getPlayer(uuid);
        if (online != null) {
            return online.getName();
        }
        return Bukkit.getOfflinePlayer(uuid).getName();
    }
}
