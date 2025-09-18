package net.onewaycraft.oneWayLogger.util;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class JsonUtil {

    private JsonUtil() {
    }

    public static String of(String key, String value) {
        return "{\"" + escape(key) + "\":\"" + escape(value) + "\"}";
    }

    public static String of(String key, List<String> values) {
        StringBuilder sb = new StringBuilder("{\"").append(escape(key)).append("\":[");
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(escape(values.get(i))).append("\"");
        }
        sb.append("]}");
        return sb.toString();
    }

    public static Builder builder() {
        return new Builder();
    }

    public static Map<String, String> parse(String json) {
        Map<String, String> result = new LinkedHashMap<>();
        if (json == null || json.isBlank()) return result;

        String trimmed = json.trim();
        if (!trimmed.startsWith("{") || !trimmed.endsWith("}")) return result;

        trimmed = trimmed.substring(1, trimmed.length() - 1).trim();
        if (trimmed.isEmpty()) return result;

        int i = 0;
        while (i < trimmed.length()) {
            i = skipWhitespace(trimmed, i);
            if (i >= trimmed.length()) break;

            String key = readString(trimmed, i);
            if (key == null) break;
            i += key.length() + 2;

            i = skipWhitespace(trimmed, i);
            if (i >= trimmed.length() || trimmed.charAt(i) != ':') break;
            i++;
            i = skipWhitespace(trimmed, i);

            if (i >= trimmed.length()) break;

            if (trimmed.charAt(i) == '"') {
                String value = readString(trimmed, i);
                if (value == null) break;
                result.put(unescape(key), unescape(value));
                i += value.length() + 2;
            } else if (trimmed.charAt(i) == '[') {
                int bracketEnd = findClosingBracket(trimmed, i);
                if (bracketEnd < 0) break;
                String arrayContent = trimmed.substring(i, bracketEnd + 1);
                result.put(unescape(key), arrayContent);
                i = bracketEnd + 1;
            } else {
                int end = trimmed.indexOf(',', i);
                if (end < 0) end = trimmed.length();
                result.put(unescape(key), trimmed.substring(i, end).trim());
                i = end;
            }

            i = skipWhitespace(trimmed, i);
            if (i < trimmed.length() && trimmed.charAt(i) == ',') i++;
        }

        return result;
    }

    public static List<String> parseArray(String jsonArray) {
        if (jsonArray == null || jsonArray.isBlank()) return List.of();
        String trimmed = jsonArray.trim();
        if (!trimmed.startsWith("[") || !trimmed.endsWith("]")) return List.of();
        trimmed = trimmed.substring(1, trimmed.length() - 1).trim();
        if (trimmed.isEmpty()) return List.of();

        java.util.ArrayList<String> list = new java.util.ArrayList<>();
        int i = 0;
        while (i < trimmed.length()) {
            i = skipWhitespace(trimmed, i);
            if (i >= trimmed.length()) break;
            if (trimmed.charAt(i) == '"') {
                String value = readString(trimmed, i);
                if (value == null) break;
                list.add(unescape(value));
                i += value.length() + 2;
            } else {
                int end = trimmed.indexOf(',', i);
                if (end < 0) end = trimmed.length();
                list.add(trimmed.substring(i, end).trim());
                i = end;
            }
            i = skipWhitespace(trimmed, i);
            if (i < trimmed.length() && trimmed.charAt(i) == ',') i++;
        }
        return list;
    }

    private static String escape(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private static String unescape(String value) {
        if (value == null) return "";
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' && i + 1 < value.length()) {
                char next = value.charAt(i + 1);
                switch (next) {
                    case '\\' -> { sb.append('\\'); i++; }
                    case '"' -> { sb.append('"'); i++; }
                    case 'n' -> { sb.append('\n'); i++; }
                    case 'r' -> { sb.append('\r'); i++; }
                    case 't' -> { sb.append('\t'); i++; }
                    default -> sb.append(c);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static int skipWhitespace(String s, int i) {
        while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++;
        return i;
    }

    private static String readString(String s, int start) {
        if (start >= s.length() || s.charAt(start) != '"') return null;
        int end = start + 1;
        while (end < s.length()) {
            if (s.charAt(end) == '\\') {
                end += 2;
                continue;
            }
            if (s.charAt(end) == '"') {
                return s.substring(start + 1, end);
            }
            end++;
        }
        return null;
    }

    private static int findClosingBracket(String s, int openPos) {
        int depth = 0;
        for (int i = openPos; i < s.length(); i++) {
            if (s.charAt(i) == '[') depth++;
            else if (s.charAt(i) == ']') {
                depth--;
                if (depth == 0) return i;
            }
        }
        return -1;
    }

    public static final class Builder {

        private final Map<String, Object> entries = new LinkedHashMap<>();

        Builder() {
        }

        public Builder put(String key, String value) {
            entries.put(key, value != null ? value : "");
            return this;
        }

        public Builder putArray(String key, List<String> values) {
            entries.put(key, values != null ? values : List.of());
            return this;
        }

        /**
         * Merges all entries from another builder into this one.
         * Entries from the other builder overwrite existing entries with the same key.
         */
        public Builder mergeFrom(Builder other) {
            if (other != null) {
                this.entries.putAll(other.entries);
            }
            return this;
        }

        @SuppressWarnings("unchecked")
        public String build() {
            StringBuilder sb = new StringBuilder("{");
            int i = 0;
            for (Map.Entry<String, Object> entry : entries.entrySet()) {
                if (i > 0) sb.append(",");
                sb.append("\"").append(escape(entry.getKey())).append("\":");

                Object value = entry.getValue();
                if (value instanceof List<?> list) {
                    sb.append("[");
                    for (int j = 0; j < list.size(); j++) {
                        if (j > 0) sb.append(",");
                        sb.append("\"").append(escape(String.valueOf(list.get(j)))).append("\"");
                    }
                    sb.append("]");
                } else {
                    sb.append("\"").append(escape(String.valueOf(value))).append("\"");
                }
                i++;
            }
            sb.append("}");
            return sb.toString();
        }
    }
}
