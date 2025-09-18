package net.onewaycraft.oneWayLogger.module.block;

import net.onewaycraft.oneWayLogger.OneWayLogger;
import net.onewaycraft.oneWayLogger.module.AbstractLogModule;
import net.onewaycraft.oneWayLogger.storage.AsyncStorageWriter;
import net.onewaycraft.oneWayLogger.storage.LogType;
import net.onewaycraft.oneWayLogger.util.JsonUtil;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class BlockModule extends AbstractLogModule {

    private Set<String> whitelist;
    private Set<String> blacklist;

    public BlockModule(OneWayLogger plugin, AsyncStorageWriter writer) {
        super(plugin, writer);
    }

    @Override
    public void register() {
        whitelist = toUpperSet(plugin.getConfigManager().getModuleConfig().getStringList("block", "whitelist"));
        blacklist = toUpperSet(plugin.getConfigManager().getModuleConfig().getStringList("block", "blacklist"));
        super.register();
    }

    @Override
    public String getName() {
        return "block";
    }

    @Override
    public List<LogType> getLogTypes() {
        return List.of(LogType.BLOCK_BREAK, LogType.BLOCK_PLACE);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        String material = block.getType().name();
        if (isFiltered(material)) return;

        ItemStack tool = event.getPlayer().getInventory().getItemInMainHand();
        String toolName = tool.getType().isAir() ? "HAND" : tool.getType().name();

        JsonUtil.Builder extra = JsonUtil.builder()
                .put("block", material)
                .put("tool", toolName)
                .put("exp_drop", String.valueOf(event.getExpToDrop()));

        log(LogType.BLOCK_BREAK, event.getPlayer(), block.getLocation(), extra);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        Block block = event.getBlock();
        String material = block.getType().name();
        if (isFiltered(material)) return;

        Block against = event.getBlockAgainst();

        JsonUtil.Builder extra = JsonUtil.builder()
                .put("block", material)
                .put("placed_against", against.getType().name());

        log(LogType.BLOCK_PLACE, event.getPlayer(), block.getLocation(), extra);
    }

    private boolean isFiltered(String material) {
        if (!whitelist.isEmpty() && !whitelist.contains(material)) return true;
        return blacklist.contains(material);
    }

    private Set<String> toUpperSet(List<String> list) {
        return list.stream()
                .map(String::toUpperCase)
                .collect(Collectors.toSet());
    }
}
