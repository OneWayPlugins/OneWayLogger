package net.onewaycraft.oneWayLogger.command.sub;

import net.onewaycraft.oneWayLogger.config.LangManager;
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.Map;

public class HelpSubCommand implements SubCommand {

    private final Map<String, SubCommand> subCommands;
    private final LangManager lang;

    public HelpSubCommand(Map<String, SubCommand> subCommands, LangManager lang) {
        this.subCommands = subCommands;
        this.lang = lang;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        lang.sendNoPrefix(sender, "help.header");

        for (Map.Entry<String, SubCommand> entry : subCommands.entrySet()) {
            String name = entry.getKey();
            SubCommand sub = entry.getValue();
            String perm = sub.getPermission();
            if (perm != null && !sender.hasPermission(perm)) continue;

            lang.sendNoPrefix(sender, "help.entry", Map.of(
                    "command", "owlog " + name + " " + sub.getUsage(),
                    "description", sub.getDescription()
            ));
        }

        lang.sendNoPrefix(sender, "help.footer");
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        return List.of();
    }

    @Override
    public String getPermission() {
        return "owlog.use";
    }

    @Override
    public String getUsage() {
        return "";
    }

    @Override
    public String getDescription() {
        return "Show help menu";
    }
}
