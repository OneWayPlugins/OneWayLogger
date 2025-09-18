package net.onewaycraft.oneWayLogger.module.container;

import net.onewaycraft.oneWayLogger.OneWayLogger;
import net.onewaycraft.oneWayLogger.module.AbstractLogModule;
import net.onewaycraft.oneWayLogger.storage.AsyncStorageWriter;
import net.onewaycraft.oneWayLogger.storage.LogType;
import net.onewaycraft.oneWayLogger.util.ComponentUtil;
import net.onewaycraft.oneWayLogger.util.JsonUtil;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ContainerModule extends AbstractLogModule {

    private Set<InventoryType> trackedTypes;

    public ContainerModule(OneWayLogger plugin, AsyncStorageWriter writer) {
        super(plugin, writer);
    }

    @Override
    public void register() {
        trackedTypes = plugin.getConfigManager().getModuleConfig()
                .getStringList("container", "tracked-types")
                .stream()
                .map(s -> {
                    try {
                        return InventoryType.valueOf(s.toUpperCase());
                    } catch (IllegalArgumentException e) {
                        return null;
                    }
                })
                .filter(t -> t != null)
                .collect(Collectors.toSet());
        super.register();
    }

    @Override
    public String getName() {
        return "container";
    }

    @Override
    public List<LogType> getLogTypes() {
        return List.of(LogType.CONTAINER_OPEN, LogType.CONTAINER_CLOSE);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onOpen(InventoryOpenEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;
        Inventory inventory = event.getInventory();
        InventoryType type = inventory.getType();
        if (!trackedTypes.isEmpty() && !trackedTypes.contains(type)) return;

        Location loc = inventory.getLocation();
        int size = inventory.getSize();
        int itemCount = countItems(inventory);

        String title = ComponentUtil.toPlainText(event.getView().title());

        JsonUtil.Builder extra = JsonUtil.builder()
                .put("container", type.name())
                .put("container_title", title)
                .put("container_size", String.valueOf(size))
                .put("item_count", String.valueOf(itemCount));

        log(LogType.CONTAINER_OPEN, player, loc != null ? loc : player.getLocation(), extra);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;
        Inventory inventory = event.getInventory();
        InventoryType type = inventory.getType();
        if (!trackedTypes.isEmpty() && !trackedTypes.contains(type)) return;

        Location loc = inventory.getLocation();
        int itemCount = countItems(inventory);

        JsonUtil.Builder extra = JsonUtil.builder()
                .put("container", type.name())
                .put("item_count", String.valueOf(itemCount));

        log(LogType.CONTAINER_CLOSE, player, loc != null ? loc : player.getLocation(), extra);
    }

    private int countItems(Inventory inventory) {
        int count = 0;
        for (var item : inventory.getContents()) {
            if (item != null && !item.getType().isAir()) {
                count++;
            }
        }
        return count;
    }
}
