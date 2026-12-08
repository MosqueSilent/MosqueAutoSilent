package org.mosqueautosilent.app;

import android.content.SharedPreferences;
import java.nio.charset.StandardCharsets;
import android.util.Base64;

/** Keeps selected mosque networks independent when the user switches profiles. */
public final class WifiProfileStore {
    private WifiProfileStore() {}
    public static String key(String mosqueId) {
        String encoded = Base64.encodeToString((mosqueId == null ? "tarfaya" : mosqueId).getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP | Base64.URL_SAFE);
        return "mosque_ssid_" + encoded;
    }
    public static String load(SharedPreferences prefs, String mosqueId) {
        String saved = prefs.getString(key(mosqueId), null);
        if (saved != null) return saved;
        return "tarfaya".equals(mosqueId) ? prefs.getString("selected_ssid", "") : "";
    }
}
