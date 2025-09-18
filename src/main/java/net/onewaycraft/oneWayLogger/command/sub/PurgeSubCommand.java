package net.onewaycraft.oneWayLogger.command.sub;

import net.onewaycraft.oneWayLogger.OneWayLogger;
import net.onewaycraft.oneWayLogger.config.LangManager;
import net.onewaycraft.oneWayLogger.storage.LogStorage;
import net.onewaycraft.oneWayLogger.storage.LogType;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class PurgeSubCommand implements SubCommand {

    private final OneWayLogger plugin;
    private final LogStorage storage;
    private final LangManager lang;

    public PurgeSubCommand(OneWayLogger plugin, LogStorage storage, LangManager lang) {
        this.plugin = plugin;
        this.storage = storage;
        this.lang = lang;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        // /owlog purge <type> <days>
        if (args.length < 2) {
            lang.send(sender, "purge.usage");
            return;
        }

        String typeArg = args[0];
        LogType type = LogType.fromKey(typeArg);
        if (type == null) {
            lang.send(sender, "error.unknown-type", Map.of("type", typeArg));
            return;
        }

        int days;
        try {
            days = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            lang.send(sender, "error.invalid-number", Map.of("value", args[1]));
            return;
        }

        long cutoff = System.currentTimeMillis() - (days * 86_400_000L);

        lang.send(sender, "purge.confirm", Map.of(
                "type", type.getKey(),
                "days", String.valueOf(days)
        ));

        storage.purge(type, cutoff).thenAccept(count -> {
            sendToSender(sender, () ->
                    lang.send(sender, "purge.success", Map.of("count", String.valueOf(count)))
            );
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
            return Arrays.stream(LogType.values())
                    .map(LogType::getKey)
                    .filter(k -> k.startsWith(args[0].toLowerCase()))
                    .toList();
        }
        if (args.length == 2) {
            return List.of("7", "14", "30", "60", "90");
        }
        return List.of();
    }

    @Override
    public String getPermission() {
        return "owlog.purge";
    }

    @Override
    public String getUsage() {
        return "<type> <days>";
    }

    @Override
    public String getDescription() {
        return "Delete old logs";
    }
}
