package net.onewaycraft.oneWayLogger.config;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.onewaycraft.oneWayLogger.OneWayLogger;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.Map;

public class LangManager {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    private final OneWayLogger plugin;
    private FileConfiguration langConfig;

    public LangManager(OneWayLogger plugin) {
        this.plugin = plugin;
    }

    public void load() {
        File langFile = new File(plugin.getDataFolder(), "lang.yml");
        if (!langFile.exists()) {
            plugin.saveResource("lang.yml", false);
        }
        langConfig = YamlConfiguration.loadConfiguration(langFile);
    }

    public String getRaw(String key) {
        return langConfig.getString(key, "<red>Missing message: " + key + "</red>");
    }

    public Component get(String key) {
        return MINI_MESSAGE.deserialize(getRaw(key));
    }

    public Component get(String key, Map<String, String> placeholders) {
        String raw = getRaw(key);
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            raw = raw.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        return MINI_MESSAGE.deserialize(raw);
    }

    public void send(CommandSender sender, String key) {
        String prefix = getRaw("prefix");
        String message = getRaw(key);
        sender.sendMessage(MINI_MESSAGE.deserialize(prefix + message));
    }

    public void send(CommandSender sender, String key, Map<String, String> placeholders) {
        String prefix = getRaw("prefix");
        String message = getRaw(key);
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            message = message.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        sender.sendMessage(MINI_MESSAGE.deserialize(prefix + message));
    }

    /**
     * Sends a message without prefix.
     * Supports multiline messages (from YAML block scalars): each line is sent as a separate message.
     */
    public void sendNoPrefix(CommandSender sender, String key) {
        String raw = getRaw(key);
        sendMultiline(sender, raw);
    }

    /**
     * Sends a message without prefix, replacing placeholders.
     * Supports multiline messages (from YAML block scalars): each line is sent as a separate message.
     */
    public void sendNoPrefix(CommandSender sender, String key, Map<String, String> placeholders) {
        String message = getRaw(key);
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            message = message.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        sendMultiline(sender, message);
    }

    private void sendMultiline(CommandSender sender, String message) {
        if (message.contains("\n")) {
            for (String line : message.split("\n")) {
                String trimmed = line.stripTrailing();
                if (!trimmed.isEmpty()) {
                    sender.sendMessage(MINI_MESSAGE.deserialize(trimmed));
                }
            }
        } else {
            sender.sendMessage(MINI_MESSAGE.deserialize(message));
        }
    }
}
