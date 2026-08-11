package com.blooddonation.util;

import java.lang.reflect.Array;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Map;

/**
 * Lightweight JSON serializer so the project does not need any external JSON
 * dependency.
 */
public final class JsonUtil {

    private JsonUtil() {
    }

    public static String toJson(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof String str) {
            return '"' + escape(str) + '"';
        }
        if (value instanceof Number || value instanceof Boolean) {
            return String.valueOf(value);
        }
        if (value instanceof LocalDate || value instanceof Date || value instanceof Timestamp) {
            return '"' + escape(String.valueOf(value)) + '"';
        }
        if (value instanceof Map) {
            StringBuilder json = new StringBuilder("{");
            boolean first = true;
            for (Object entryObject : ((Map<?, ?>) value).entrySet()) {
                Map.Entry<?, ?> entry = (Map.Entry<?, ?>) entryObject;
                if (!first) {
                    json.append(',');
                }
                json.append('"').append(escape(String.valueOf(entry.getKey()))).append('"').append(':');
                json.append(toJson(entry.getValue()));
                first = false;
            }
            return json.append('}').toString();
        }
        if (value instanceof Collection) {
            StringBuilder json = new StringBuilder("[");
            boolean first = true;
            for (Object item : (Collection<?>) value) {
                if (!first) {
                    json.append(',');
                }
                json.append(toJson(item));
                first = false;
            }
            return json.append(']').toString();
        }
        if (value.getClass().isArray()) {
            StringBuilder json = new StringBuilder("[");
            int length = Array.getLength(value);
            for (int index = 0; index < length; index++) {
                if (index > 0) {
                    json.append(',');
                }
                json.append(toJson(Array.get(value, index)));
            }
            return json.append(']').toString();
        }
        return '"' + escape(String.valueOf(value)) + '"';
    }

    public static String escape(String value) {
        StringBuilder output = new StringBuilder();
        for (char ch : value.toCharArray()) {
            switch (ch) {
                case '"' -> output.append("\\\"");
                case '\\' -> output.append("\\\\");
                case '\b' -> output.append("\\b");
                case '\f' -> output.append("\\f");
                case '\n' -> output.append("\\n");
                case '\r' -> output.append("\\r");
                case '\t' -> output.append("\\t");
                default -> {
                    if (ch < 32) {
                        output.append(String.format("\\u%04x", (int) ch));
                    } else {
                        output.append(ch);
                    }
                }
            }
        }
        return output.toString();
    }
}