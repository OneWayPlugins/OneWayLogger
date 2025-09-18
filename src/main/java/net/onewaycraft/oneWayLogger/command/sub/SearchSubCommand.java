package net.onewaycraft.oneWayLogger.command.sub;

import net.onewaycraft.oneWayLogger.OneWayLogger;
import net.onewaycraft.oneWayLogger.config.LangManager;
import net.onewaycraft.oneWayLogger.storage.LogEntry;
import net.onewaycraft.oneWayLogger.storage.LogStorage;
import net.onewaycraft.oneWayLogger.storage.LogType;
import net.onewaycraft.oneWayLogger.util.JsonUtil;
import net.onewaycraft.oneWayLogger.util.TimeUtil;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SearchSubCommand implements SubCommand {

    private final OneWayLogger plugin;
    private final LogStorage storage;
    private final LangManager lang;

    public SearchSubCommand(OneWayLogger plugin, LogStorage storage, LangManager lang) {
        this.plugin = plugin;
        this.storage = storage;
        this.lang = lang;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length < 2) {
            lang.send(sender, "search.usage");
            return;
        }

        String typeArg = args[0];
        LogType type = LogType.fromKey(typeArg);
        if (type == null) {
            lang.send(sender, "error.unknown-type", Map.of("type", typeArg));
            return;
        }

        String playerName = args[1];

        plugin.getServer().getAsyncScheduler().runNow(plugin, task -> {
            @SuppressWarnings("deprecation")
            OfflinePlayer target = Bukkit.getOfflinePlayer(playerName);
            if (!target.hasPlayedBefore() && !target.isOnline()) {
                sendToSender(sender, () -> lang.send(sender, "error.player-not-found", Map.of("player", playerName)));
                return;
            }

            String uuid = target.getUniqueId().toString();

            Long fromTimestamp = null;
            int page = 1;
            String timeArg = "";

            if (args.length >= 3) {
                long timeRange = TimeUtil.parseTimeRange(args[2]);
                if (timeRange > 0) {
                    fromTimestamp = System.currentTimeMillis() - timeRange;
                    timeArg = args[2];
                } else {
                    try {
                        page = Integer.parseInt(args[2]);
                    } catch (NumberFormatException e) {
                        sendToSender(sender, () -> lang.send(sender, "error.invalid-time", Map.of("value", args[2])));
                        return;
                    }
                }
            }

            if (args.length >= 4) {
                try {
                    page = Integer.parseInt(args[3]);
                } catch (NumberFormatException e) {
                    sendToSender(sender, () -> lang.send(sender, "error.invalid-number", Map.of("value", args[3])));
                    return;
                }
            }

            int pageSize = plugin.getConfigManager().getPageSize();
            int finalPage = page;
            Long finalFrom = fromTimestamp;
            String finalTimeArg = timeArg;

            storage.searchCount(type, uuid, fromTimestamp, null).thenAccept(totalCount -> {
                int maxPage = Math.max(1, (int) Math.ceil((double) totalCount / pageSize));

                storage.search(type, uuid, finalFrom, null, finalPage, pageSize).thenAccept(results -> {
                    sendToSender(sender, () -> {
                        if (results.isEmpty()) {
                            lang.send(sender, "search.no-results");
                            return;
                        }

                        lang.sendNoPrefix(sender, "search.header", Map.of(
                                "type", type.getKey(),
                                "player", playerName,
                                "page", String.valueOf(finalPage),
                                "max_page", String.valueOf(maxPage)
                        ));

                        for (LogEntry entry : results) {
                            Map<String, String> placeholders = buildPlaceholders(entry, type);

                            String langKey = "search.entry." + type.getKey();
                            lang.sendNoPrefix(sender, langKey, placeholders);
                        }

                        int nextPage = finalPage + 1;
                        if (nextPage <= maxPage) {
                            lang.sendNoPrefix(sender, "search.footer", Map.of(
                                    "type", type.getKey(),
                                    "player", playerName,
                                    "time_arg", finalTimeArg.isEmpty() ? "" : finalTimeArg + " ",
                                    "next_page", String.valueOf(nextPage)
                            ));
                        }
                    });
                });
            });
        });
    }

    /**
     * Builds a full placeholder map from a LogEntry, including:
     * - Core fields: time, player_name, world, x, y, z
     * - All extra_data JSON fields (dimension, biome, gamemode, level, health, etc.)
     * - Derived/aliased fields per log type for convenience in lang.yml
     */
    private Map<String, String> buildPlaceholders(LogEntry entry, LogType type) {
        Map<String, String> data = JsonUtil.parse(entry.extraData());
        Map<String, String> p = new HashMap<>();

        // Core fields from LogEntry columns
        p.put("time", TimeUtil.formatTimestamp(entry.timestamp()));
        p.put("player_name", entry.playerName());
        p.put("player_uuid", entry.playerUuid());
        p.put("world", entry.world() != null ? entry.world() : "unknown");
        p.put("x", entry.x() != null ? String.valueOf(entry.x()) : "?");
        p.put("y", entry.y() != null ? String.valueOf(entry.y()) : "?");
        p.put("z", entry.z() != null ? String.valueOf(entry.z()) : "?");

        // Location shorthand
        String loc = (entry.x() != null ? entry.x() : "?") + ", "
                + (entry.y() != null ? entry.y() : "?") + ", "
                + (entry.z() != null ? entry.z() : "?");
        p.put("location", loc);

        // All extra_data fields get auto-injected (dimension, biome, gamemode, level, health, etc.)
        data.forEach(p::put);

        // Ensure common context fields have safe defaults even if missing
        p.putIfAbsent("dimension", "unknown");
        p.putIfAbsent("biome", "unknown");
        p.putIfAbsent("gamemode", "unknown");
        p.putIfAbsent("level", "0");
        p.putIfAbsent("health", "0");
        p.putIfAbsent("max_health", "20");
        p.putIfAbsent("food", "0");
        p.putIfAbsent("exp", "0");

        // Type-specific derived placeholders
        switch (type) {
            case SIGN -> {
                String linesRaw = data.getOrDefault("lines", "[]");
                List<String> lines = JsonUtil.parseArray(linesRaw);
                p.put("lines", String.join(" | ", lines));
            }
            case DEATH -> {
                p.putIfAbsent("death_message", data.getOrDefault("message", ""));
                p.putIfAbsent("killer", "");
                p.putIfAbsent("killer_type", "");
                p.putIfAbsent("weapon", "");
                p.putIfAbsent("damage", "0");
                p.putIfAbsent("dropped_exp", "0");
                p.putIfAbsent("drops_count", "0");
                p.putIfAbsent("keep_inventory", "false");
            }
            case BLOCK_BREAK -> {
                p.putIfAbsent("tool", "HAND");
                p.putIfAbsent("exp_drop", "0");
            }
            case BLOCK_PLACE -> {
                p.putIfAbsent("placed_against", "");
            }
            case CONTAINER_OPEN -> {
                p.putIfAbsent("container_title", "");
                p.putIfAbsent("container_size", "0");
                p.putIfAbsent("item_count", "0");
            }
            case CONTAINER_CLOSE -> {
                p.putIfAbsent("item_count", "0");
            }
            case JOIN -> {
                p.putIfAbsent("first_join", "false");
                p.putIfAbsent("ip", "hidden");
            }
            case QUIT -> {
                p.putIfAbsent("play_time_hours", "0");
            }
            case PRIVATE_MESSAGE -> {
                p.putIfAbsent("trigger_command", "");
                p.putIfAbsent("recipient", "");
                p.putIfAbsent("message", "");
            }
            case ADVANCEMENT -> {
                p.putIfAbsent("criteria_count", "0");
            }
            default -> {}
        }

        return p;
    }

    private void sendToSender(CommandSender sender, Runnable action) {
        if (sender instanceof Player player) {
            player.getScheduler().run(plugin, task -> action.run(), null);
        } else {
            plugin.getServer().getGlobalRegionScheduler().run(plugin, task -> action.run());
        }
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return Arrays.stream(LogType.values())
                    .map(LogType::getKey)
                    .filter(k -> k.startsWith(args[0].toLowerCase()))
                    .toList();
        }
        if (args.length == 2) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(n -> n.toLowerCase().startsWith(args[1].toLowerCase()))
                    .toList();
        }
        if (args.length == 3) {
            return List.of("1h", "6h", "12h", "1d", "7d", "30d");
        }
        return List.of();
    }

    @Override
    public String getPermission() {
        return "owlog.search";
    }

    @Override
    public String getUsage() {
        return "<type> <player> [time-range] [page]";
    }

    @Override
    public String getDescription() {
        return "Search logs by type and player";
    }
}
