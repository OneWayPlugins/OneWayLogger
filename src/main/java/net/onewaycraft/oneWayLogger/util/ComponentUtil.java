package net.onewaycraft.oneWayLogger.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

public final class ComponentUtil {

    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    private ComponentUtil() {
    }

    public static String toPlainText(Component component) {
        return component != null ? PLAIN.serialize(component) : "";
    }
}
