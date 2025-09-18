package net.onewaycraft.oneWayLogger.command;

import net.onewaycraft.oneWayLogger.OneWayLogger;
import net.onewaycraft.oneWayLogger.command.sub.*;
import net.onewaycraft.oneWayLogger.config.LangManager;
import net.onewaycraft.oneWayLogger.module.ModuleRegistry;
import net.onewaycraft.oneWayLogger.storage.LogStorage;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class OwlogCommand implements CommandExecutor, TabCompleter {

    private final Map<String, SubCommand> subCommands = new LinkedHashMap<>();
    private final LangManager lang;

    public OwlogCommand(OneWayLogger plugin, LogStorage storage, LangManager lang, ModuleRegistry moduleRegistry) {
        this.lang = lang;

        subCommands.put("help", new HelpSubCommand(subCommands, lang));
        subCommands.put("search", new SearchSubCommand(plugin, storage, lang));
        subCommands.put("types", new TypesSubCommand(moduleRegistry, lang));
        subCommands.put("stats", new StatsSubCommand(plugin, storage, lang));
        subCommands.put("purge", new PurgeSubCommand(plugin, storage, lang));
        subCommands.put("reload", new ReloadSubCommand(plugin, lang));
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            subCommands.get("help").execute(sender, args);
            return true;
        }

        SubCommand sub = subCommands.get(args[0].toLowerCase());
        if (sub == null) {
            lang.send(sender, "error.unknown-command");
            return true;
        }

        String perm = sub.getPermission();
        if (perm != null && !sender.hasPermission(perm)) {
            lang.send(sender, "error.no-permission");
            return true;
        }

        String[] subArgs = Arrays.copyOfRange(args, 1, args.length);
        sub.execute(sender, subArgs);
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                      @NotNull String label, @NotNull String[] args) {
        if (args.length == 1) {
            return subCommands.entrySet().stream()
                    .filter(e -> {
                        String perm = e.getValue().getPermission();
                        return perm == null || sender.hasPermission(perm);
                    })
                    .map(Map.Entry::getKey)
                    .filter(k -> k.startsWith(args[0].toLowerCase()))
                    .toList();
        }

        if (args.length >= 2) {
            SubCommand sub = subCommands.get(args[0].toLowerCase());
            if (sub != null) {
                String[] subArgs = Arrays.copyOfRange(args, 1, args.length);
                return sub.tabComplete(sender, subArgs);
            }
        }

        return List.of();
    }
}
