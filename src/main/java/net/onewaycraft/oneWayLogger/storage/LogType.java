package net.onewaycraft.oneWayLogger.storage;

public enum LogType {

    CHAT("chat"),
    COMMAND("command"),
    JOIN("join"),
    QUIT("quit"),
    DEATH("death"),
    BLOCK_BREAK("block_break"),
    BLOCK_PLACE("block_place"),
    CONTAINER_OPEN("container_open"),
    CONTAINER_CLOSE("container_close"),
    PRIVATE_MESSAGE("private_message"),
    SIGN("sign"),
    ADVANCEMENT("advancement"),
    TPA_TELEPORT("tpa_teleport");

    private final String key;

    LogType(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }

    public static LogType fromKey(String key) {
        for (LogType type : values()) {
            if (type.key.equalsIgnoreCase(key)) {
                return type;
            }
        }
        return null;
    }
}
