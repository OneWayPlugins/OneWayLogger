package net.onewaycraft.oneWayLogger.module.sign;

import net.kyori.adventure.text.Component;
import net.onewaycraft.oneWayLogger.OneWayLogger;
import net.onewaycraft.oneWayLogger.module.AbstractLogModule;
import net.onewaycraft.oneWayLogger.storage.AsyncStorageWriter;
import net.onewaycraft.oneWayLogger.storage.LogType;
import net.onewaycraft.oneWayLogger.util.ComponentUtil;
import net.onewaycraft.oneWayLogger.util.JsonUtil;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.SignChangeEvent;

import java.util.ArrayList;
import java.util.List;

public class SignModule extends AbstractLogModule {

    public SignModule(OneWayLogger plugin, AsyncStorageWriter writer) {
        super(plugin, writer);
    }

    @Override
    public String getName() {
        return "sign";
    }

    @Override
    public List<LogType> getLogTypes() {
        return List.of(LogType.SIGN);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSignChange(SignChangeEvent event) {
        List<String> lines = new ArrayList<>(4);
        for (int i = 0; i < 4; i++) {
            Component line = event.line(i);
            lines.add(ComponentUtil.toPlainText(line));
        }

        Block block = event.getBlock();

        JsonUtil.Builder extra = JsonUtil.builder()
                .put("sign_type", block.getType().name())
                .putArray("lines", lines);

        log(LogType.SIGN, event.getPlayer(), block.getLocation(), extra);
    }
}
