package net.onewaycraft.oneWayLogger.config;

import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class ModuleConfig {

    private final ConfigurationSection modules;

    public ModuleConfig(ConfigurationSection modules) {
        this.modules = modules;
    }

    public boolean isModuleEnabled(String moduleName) {
        if (modules == null) return false;
        ConfigurationSection section = modules.getConfigurationSection(moduleName);
        return section != null && section.getBoolean("enabled", false);
    }

    public List<String> getStringList(String moduleName, String key) {
        if (modules == null) return List.of();
        ConfigurationSection section = modules.getConfigurationSection(moduleName);
        if (section == null) return List.of();
        return section.getStringList(key);
    }

    public boolean getBoolean(String moduleName, String key, boolean defaultValue) {
        if (modules == null) return defaultValue;
        ConfigurationSection section = modules.getConfigurationSection(moduleName);
        if (section == null) return defaultValue;
        return section.getBoolean(key, defaultValue);
    }
}
