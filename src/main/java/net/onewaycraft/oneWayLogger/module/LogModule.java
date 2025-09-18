package net.onewaycraft.oneWayLogger.module;

import net.onewaycraft.oneWayLogger.storage.LogType;

import java.util.List;

public interface LogModule {

    String getName();

    boolean isEnabled();

    void register();

    void unregister();

    List<LogType> getLogTypes();
}
