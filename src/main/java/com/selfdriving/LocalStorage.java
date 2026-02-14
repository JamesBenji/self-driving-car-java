package com.selfdriving;

import java.util.prefs.Preferences;

public class LocalStorage {
    private static final Preferences prefs = Preferences.userNodeForPackage(LocalStorage.class);

    public static void set(String key, String value) {
        prefs.put(key, value);
    }

    public static String get(String key) {
        return prefs.get(key, null);
    }

    public static void remove(String key) {
        prefs.remove(key);
    }
}
