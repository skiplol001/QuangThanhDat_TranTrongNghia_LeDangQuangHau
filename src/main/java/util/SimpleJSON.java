package util;

import java.util.LinkedHashMap;
import java.util.Map;

public class SimpleJSON {
    private Map<String, Object> map = new LinkedHashMap<>();

    public SimpleJSON() {}

    public SimpleJSON put(String key, Object value) {
        map.put(key, value);
        return this;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        boolean first = true;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (!first) {
                sb.append(",");
            }
            first = false;
            sb.append("\"").append(escape(entry.getKey())).append("\":");
            Object value = entry.getValue();
            if (value instanceof String) {
                sb.append("\"").append(escape(value.toString())).append("\"");
            } else if (value instanceof SimpleJSON) {
                sb.append(value.toString());
            } else {
                sb.append(value);
            }
        }
        sb.append("}");
        return sb.toString();
    }

    private String escape(String string) {
        if (string == null) {
            return null;
        }
        return string.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\b", "\\b")
                    .replace("\f", "\\f")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
    }
}