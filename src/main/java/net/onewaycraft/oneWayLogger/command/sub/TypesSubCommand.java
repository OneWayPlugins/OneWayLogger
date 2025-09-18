package net.onewaycraft.oneWayLogger.command.sub;

import net.onewaycraft.oneWayLogger.config.LangManager;
import net.onewaycraft.oneWayLogger.module.LogModule;
import net.onewaycraft.oneWayLogger.module.ModuleRegistry;
import net.onewaycraft.oneWayLogger.storage.LogType;
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.Map;

public class TypesSubCommand implements SubCommand {

    private final ModuleRegistry moduleRegistry;
    private final LangManager lang;

    public TypesSubCommand(ModuleRegistry moduleRegistry, LangManager lang) {
        this.moduleRegistry = moduleRegistry;
        this.lang = lang;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        lang.sendNoPrefix(sender, "types.header");

        for (LogModule module : moduleRegistry.getAll()) {
            for (LogType type : module.getLogTypes()) {
                String status = module.isEnabled()
                        ? lang.getRaw("types.enabled")
                        : lang.getRaw("types.disabled");
                lang.sendNoPrefix(sender, "types.entry", Map.of(
                        "type", type.getKey(),
                        "status", status
                ));
            }
        }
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
        return "List available log types";
    }
}
