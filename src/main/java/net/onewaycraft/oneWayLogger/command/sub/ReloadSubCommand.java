package net.onewaycraft.oneWayLogger.command.sub;

import net.onewaycraft.oneWayLogger.OneWayLogger;
import net.onewaycraft.oneWayLogger.config.LangManager;
import org.bukkit.command.CommandSender;

import java.util.List;

public class ReloadSubCommand implements SubCommand {

    private final OneWayLogger plugin;
    private final LangManager lang;

    public ReloadSubCommand(OneWayLogger plugin, LangManager lang) {
        this.plugin = plugin;
        this.lang = lang;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        plugin.getConfigManager().load();
        plugin.getLangManager().load();
        lang.send(sender, "reload.success");
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        return List.of();
    }

    @Override
    public String getPermission() {
        return "owlog.reload";
    }

    @Override
    public String getUsage() {
        return "";
    }

    @Override
    public String getDescription() {
        return "Reload configuration";
    }
}
