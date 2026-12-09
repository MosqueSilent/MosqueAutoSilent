package org.mosqueautosilent.app;

import android.content.SharedPreferences;
import org.json.JSONArray;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.nio.charset.StandardCharsets;
import android.util.Base64;

/** Keeps selected mosque networks independent when the user switches profiles. */
public final class WifiProfileStore {
    private WifiProfileStore() {}
    public static String key(String mosqueId) {
        String encoded = Base64.encodeToString((mosqueId == null ? "tarfaya" : mosqueId).getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP | Base64.URL_SAFE);
        return "mosque_ssids_" + encoded;
    }
    public static String load(SharedPreferences prefs, String mosqueId) {
        List<String> values = loadAll(prefs, mosqueId);
        return values.isEmpty() ? "" : values.get(0);
    }
    public static List<String> loadAll(SharedPreferences prefs, String mosqueId) {
        String saved = prefs.getString(key(mosqueId), null);
        if (saved != null) {
            List<String> values = new ArrayList<>();
            try {
                JSONArray array = new JSONArray(saved);
                for (int i = 0; i < array.length(); i++) {
                    String value = array.optString(i, "").trim();
                    if (!value.isEmpty() && !values.contains(value)) values.add(value);
                }
            } catch (Exception ignored) { }
            return values;
        }
        String encoded = Base64.encodeToString((mosqueId == null ? "tarfaya" : mosqueId).getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP | Base64.URL_SAFE);
        String oldSingle = prefs.getString("mosque_ssid_" + encoded, "");
        if (oldSingle != null && !oldSingle.trim().isEmpty()) return new ArrayList<>(Arrays.asList(oldSingle));
        String legacy = "tarfaya".equals(mosqueId) ? prefs.getString("selected_ssid", "") : "";
        return legacy == null || legacy.trim().isEmpty() ? new ArrayList<>() : new ArrayList<>(Arrays.asList(legacy));
    }
    public static void save(SharedPreferences prefs, String mosqueId, List<String> ssids) {
        JSONArray array = new JSONArray();
        for (String ssid : ssids) if (ssid != null && !ssid.trim().isEmpty()) array.put(ssid.trim());
        SharedPreferences.Editor edit = prefs.edit().putString(key(mosqueId), array.toString());
        if ("tarfaya".equals(mosqueId)) edit.putString("selected_ssid", ssids.isEmpty() ? "" : ssids.get(0));
        edit.apply();
    }
}
