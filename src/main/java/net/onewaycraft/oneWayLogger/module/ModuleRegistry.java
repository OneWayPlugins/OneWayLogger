package net.onewaycraft.oneWayLogger.module;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ModuleRegistry {

    private final Map<String, LogModule> modules = new LinkedHashMap<>();

    public void register(LogModule module) {
        modules.put(module.getName(), module);
    }

    public void enableAll() {
        for (LogModule module : modules.values()) {
            module.register();
        }
    }

    public void disableAll() {
        for (LogModule module : modules.values()) {
            module.unregister();
        }
    }

    public LogModule getByName(String name) {
        return modules.get(name);
    }

    public Collection<LogModule> getAll() {
        return Collections.unmodifiableCollection(modules.values());
    }
}
