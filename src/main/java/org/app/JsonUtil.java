package org.app;

import java.util.*;
import java.util.stream.Collectors;

public class JsonUtil {
    public static Map<String, String> parseObject(String json) {
        Map<String, String> out = new HashMap<>();
        if (json == null) return out;
        json = json.trim();
        if (json.startsWith("{")) json = json.substring(1);
        if (json.endsWith("}")) json = json.substring(0, json.length()-1);

        // naive split by commas not in quotes
        List<String> parts = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '\"') { inQuotes = !inQuotes; cur.append(c); }
                else if (c == ',' && !inQuotes) { parts.add(cur.toString()); cur.setLength(0); }
            else { cur.append(c); }
        }

        if (cur.length() > 0) parts.add(cur.toString());

        for (String kv : parts) {
            if (kv.isBlank()) continue;
                String[] arr = kv.split(":", 2);
            if (arr.length < 2) continue;
                String k = stripQuotes(arr[0].trim());
                String v = arr[1].trim();
            if ("null".equals(v)) out.put(k, null);
                else out.put(k, stripQuotes(v));
        }

        return out;
    }

    private static String stripQuotes(String s) {

        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
            s = s.substring(1, s.length()-1);
        }

        // unescape: \" -> "
        return s.replace("\\\"", "\"");
    }

    public static String toJson(Map<String, Object> map) {

        String body = map.entrySet().stream().map(e -> {
            Object val = e.getValue();
            String v;
            if (val == null) v = "null";
                else if (val instanceof Number || val instanceof Boolean) v = val.toString();
                else v = "\"" + val.toString().replace("\"", "\\\"") + "\"";
            return "\"" + e.getKey().replace("\"","\\\"") + "\":" + v;
        }).collect(Collectors.joining(","));

        return "{" + body + "}";
    }
}
