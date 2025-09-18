package net.onewaycraft.oneWayLogger.module.advancement;

import net.onewaycraft.oneWayLogger.OneWayLogger;
import net.onewaycraft.oneWayLogger.module.AbstractLogModule;
import net.onewaycraft.oneWayLogger.storage.AsyncStorageWriter;
import net.onewaycraft.oneWayLogger.storage.LogType;
import net.onewaycraft.oneWayLogger.util.JsonUtil;
import org.bukkit.advancement.Advancement;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;

import java.util.List;

public class AdvancementModule extends AbstractLogModule {

    public AdvancementModule(OneWayLogger plugin, AsyncStorageWriter writer) {
        super(plugin, writer);
    }

    @Override
    public String getName() {
        return "advancement";
    }

    @Override
    public List<LogType> getLogTypes() {
        return List.of(LogType.ADVANCEMENT);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onAdvancement(PlayerAdvancementDoneEvent event) {
        Advancement advancement = event.getAdvancement();
        String key = advancement.getKey().toString();
        boolean logRecipes = plugin.getConfigManager().getModuleConfig()
                .getBoolean("advancement", "log-recipes", false);

        if (!logRecipes && key.startsWith("minecraft:recipes/")) return;

        int criteriaCount = advancement.getCriteria().size();

        JsonUtil.Builder extra = JsonUtil.builder()
                .put("advancement", key)
                .put("criteria_count", String.valueOf(criteriaCount));

        log(LogType.ADVANCEMENT, event.getPlayer(), event.getPlayer().getLocation(), extra);
    }
}
