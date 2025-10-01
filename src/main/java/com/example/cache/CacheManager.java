package com.example.cache;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CacheManager {

    private static final Map<String, String> CACHE = new ConcurrentHashMap<>();

    public static String get(String key) {
        return CACHE.get(key);
    }

    public static void put(String key, String value) {
        CACHE.put(key, value);
    }

    public static void clear() {
        CACHE.clear();
    }
}
