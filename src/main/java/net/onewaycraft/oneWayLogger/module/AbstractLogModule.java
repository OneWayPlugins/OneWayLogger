package net.onewaycraft.oneWayLogger.module;

import net.onewaycraft.oneWayLogger.OneWayLogger;
import net.onewaycraft.oneWayLogger.storage.AsyncStorageWriter;
import net.onewaycraft.oneWayLogger.storage.LogEntry;
import net.onewaycraft.oneWayLogger.storage.LogType;
import net.onewaycraft.oneWayLogger.util.JsonUtil;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

public abstract class AbstractLogModule implements LogModule, Listener {

    protected final OneWayLogger plugin;
    protected final AsyncStorageWriter writer;
    private boolean registered;

    protected AbstractLogModule(OneWayLogger plugin, AsyncStorageWriter writer) {
        this.plugin = plugin;
        this.writer = writer;
    }

    @Override
    public void register() {
        if (!isEnabled() || registered) return;
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        registered = true;
    }

    @Override
    public void unregister() {
        if (registered) {
            HandlerList.unregisterAll(this);
            registered = false;
        }
    }

    @Override
    public boolean isEnabled() {
        return plugin.getConfigManager().getModuleConfig().isModuleEnabled(getName());
    }

    /**
     * Creates a JsonUtil.Builder pre-populated with common player context:
     * dimension, biome, gamemode, level, health, food, exp.
     */
    protected JsonUtil.Builder contextBuilder(Player player, Location loc) {
        JsonUtil.Builder builder = JsonUtil.builder();

        if (loc != null && loc.getWorld() != null) {
            World.Environment env = loc.getWorld().getEnvironment();
            String dimension = switch (env) {
                case NORMAL -> "overworld";
                case NETHER -> "the_nether";
                case THE_END -> "the_end";
                default -> env.name().toLowerCase();
            };
            builder.put("dimension", dimension);

            try {
                Biome biome = loc.getWorld().getBiome(loc);
                builder.put("biome", biome.getKey().getKey());
            } catch (Exception ignored) {
                builder.put("biome", "unknown");
            }
        }

        builder.put("gamemode", player.getGameMode().name().toLowerCase());
        builder.put("level", String.valueOf(player.getLevel()));
        builder.put("health", String.format("%.1f", player.getHealth()));
        AttributeInstance maxHealthAttr = player.getAttribute(Attribute.MAX_HEALTH);
        double maxHealth = maxHealthAttr != null ? maxHealthAttr.getValue() : 20.0;
        builder.put("max_health", String.format("%.1f", maxHealth));
        builder.put("food", String.valueOf(player.getFoodLevel()));
        builder.put("exp", String.format("%.2f", player.getExp()));

        return builder;
    }

    /**
     * Logs an event with full player context (dimension, biome, gamemode, etc.)
     * plus module-specific extra data merged in.
     */
    protected void log(LogType type, Player player, Location loc, JsonUtil.Builder extraBuilder) {
        JsonUtil.Builder fullBuilder = contextBuilder(player, loc);
        fullBuilder.mergeFrom(extraBuilder);

        LogEntry entry = new LogEntry(
                type,
                System.currentTimeMillis(),
                player.getUniqueId().toString(),
                player.getName(),
                loc != null && loc.getWorld() != null ? loc.getWorld().getName() : null,
                loc != null ? loc.getBlockX() : null,
                loc != null ? loc.getBlockY() : null,
                loc != null ? loc.getBlockZ() : null,
                fullBuilder.build()
        );
        writer.submit(entry);
    }
}
