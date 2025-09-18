package net.onewaycraft.oneWayLogger.command.sub;

import net.onewaycraft.oneWayLogger.OneWayLogger;
import net.onewaycraft.oneWayLogger.config.LangManager;
import net.onewaycraft.oneWayLogger.storage.LogStorage;
import net.onewaycraft.oneWayLogger.storage.LogType;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;

public class StatsSubCommand implements SubCommand {

    private final OneWayLogger plugin;
    private final LogStorage storage;
    private final LangManager lang;

    public StatsSubCommand(OneWayLogger plugin, LogStorage storage, LangManager lang) {
        this.plugin = plugin;
        this.storage = storage;
        this.lang = lang;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        // /owlog stats [player]
        plugin.getServer().getAsyncScheduler().runNow(plugin, task -> {
            String playerUuid = null;
            String playerName = "";

            if (args.length >= 1) {
                playerName = args[0];
                @SuppressWarnings("deprecation")
                OfflinePlayer target = Bukkit.getOfflinePlayer(playerName);
                if (!target.hasPlayedBefore() && !target.isOnline()) {
                    String finalName = playerName;
                    sendToSender(sender, () -> lang.send(sender, "error.player-not-found", Map.of("player", finalName)));
                    return;
                }
                playerUuid = target.getUniqueId().toString();
            }

            String finalPlayerName = playerName;
            storage.getStats(playerUuid).thenAccept(stats -> {
                sendToSender(sender, () -> {
                    String playerSection = finalPlayerName.isEmpty()
                            ? ""
                            : lang.getRaw("stats.player-section").replace("{player}", finalPlayerName);

                    lang.sendNoPrefix(sender, "stats.header", Map.of("player_section", playerSection));

                    long total = 0;
                    for (Map.Entry<LogType, Long> entry : stats.entrySet()) {
                        lang.sendNoPrefix(sender, "stats.entry", Map.of(
                                "type", entry.getKey().getKey(),
                                "count", String.valueOf(entry.getValue())
                        ));
                        total += entry.getValue();
                    }

                    lang.sendNoPrefix(sender, "stats.total", Map.of("count", String.valueOf(total)));
                });
            });
        });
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
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(n -> n.toLowerCase().startsWith(args[0].toLowerCase()))
                    .toList();
        }
        return List.of();
    }

    @Override
    public String getPermission() {
        return "owlog.stats";
    }

    @Override
    public String getUsage() {
        return "[player]";
    }

    @Override
    public String getDescription() {
        return "Show log statistics";
    }
}
