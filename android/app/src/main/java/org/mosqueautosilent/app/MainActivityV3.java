package org.mosqueautosilent.app;

import android.Manifest;
import android.app.AlarmManager;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import android.view.Gravity;
import android.view.GestureDetector;
import android.text.InputType;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ViewFlipper;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.Drawable;
import com.google.mlkit.common.model.DownloadConditions;
import com.google.mlkit.nl.translate.Translation;
import com.google.mlkit.nl.translate.Translator;
import com.google.mlkit.nl.translate.TranslatorOptions;
import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Set;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

/** Mosque Auto-Silent's refreshed native interface and local session controller. */
class MainActivityV3 extends AppCompatActivity {
    private static final String TAG = "MosqueAutoSilent";
    private static final int PAGE_HOME = 0;
    private static final int PAGE_SETUP = 1;
    private static final int PAGE_SCHEDULE = 2;
    private static final int PAGE_IMAM = 3;
    private static final int PAGE_MORE = 4;
    private static final String KEY_THEME_MODE = "theme_mode";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private SharedPreferences store;
    private WifiScanner wifiScanner;
    private GeofenceManager geofenceManager;
    private AudioProfileController audioController;
    private UiPalette colors;

    private final List<String> ssids = new ArrayList<>();
    private final List<WifiScanner.Network> wifiNetworks = new ArrayList<>();
    private TextView ssidSelector;
    private SignalBarsView homeWifiSignalBars;
    private TextView mosqueSelector;
    private TextView wifiScanInfo;
    private TextView locationInfo;
    private TextView homeWifiStatus;
    private TextView homeGeoStatus;
    private TextView homeModeStatus;
    private TextView homeCountdown;
    private TextView homeCountdownLabel;
    private TextView homeNextPrayer;
    private IqamaCountdownView homeCountdownRing;
    private TextView homeTopProfile;
    private TextView sessionStatus;
    private TextView attendeeStatus;
    private TextView connectedCount;
    private TextView localSessionsCount;
    private TextView localReleaseCount;
    private LinearLayout scheduleRows;
    private FrameLayout pageContainer;
    private Button endPrayerButton;
    private SeekBar durationSeek;
    private TextView durationText;
    private SwitchCompat ruleWifiSwitch;
    private SwitchCompat ruleGeoSwitch;
    private SwitchCompat ruleTimeSwitch;
    private boolean ruleWifiEnabled = true;
    private boolean ruleGeoEnabled = true;
    private boolean ruleTimeEnabled = true;
    private TextView[] navigationTabs;
    private TextView alarmAccessStatus;
    private Button alarmAccessButton;
    private SwitchCompat demoWifiSwitch;
    private SwitchCompat demoGeoSwitch;
    private String appLanguageCode = "en";
    private Translator translator;
    private boolean translationReady;
    private boolean translating;
    private boolean startupFailed;
    private boolean translationChanged;
    private final ArrayDeque<String> translationQueue = new ArrayDeque<>();
    private final Set<String> queuedTranslations = new HashSet<>();
    private final Set<String> failedTranslations = new HashSet<>();
    private final Map<String, String> translationCache = new HashMap<>();
    private final Runnable translationRefresh = () -> {
        if (translationChanged) {
            translationChanged = false;
            recreate();
        }
    };
    private TextView translationInfo;
    private static final String[] LANGUAGE_CODES = {
        "en","ar","fr","af","be","bg","bn","ca","cs","cy","da","de","el","eo","es","et","fa","fi","ga","gl","gu","hi","hr","ht","hu","id","is","it","ja","ka","kn","ko","lt","lv","mk","mr","ms","mt","nl","no","pl","pt","ro","sk","sl","sq","sv","sw","ta","te","th","tl","tr","uk","ur","vi","zh"

    };
    private static final String[] LANGUAGE_NAMES = {
        "English","العربية","Français","Afrikaans","Беларуская","Български","বাংলা","Català","Čeština","Cymraeg","Dansk","Deutsch","Ελληνικά","Esperanto","Español","Eesti","فارسی","Suomi","Gaeilge","Galego","ગુજરાતી","हिन्दी","Hrvatski","Kreyòl ayisyen","Magyar","Bahasa Indonesia","Íslenska","Italiano","日本語","ქართული","ಕನ್ನಡ","한국어","Lietuvių","Latviešu","Македонски","मराठी","Bahasa Melayu","Malti","Nederlands","Norsk","Polski","Português","Română","Русский","Slovenčina","Slovenščina","Shqip","Svenska","Kiswahili","தமிழ்","తెలుగు","ไทย","Filipino","Türkçe","Українська","اردو","Tiếng Việt","中文"

    };
    private static final String[] LANGUAGE_FLAGS = {
        "🇬🇧","🇲🇦","🇫🇷","🇿🇦","🇧🇾","🇧🇬","🇧🇩","🇪🇸","🇨🇿","🏴","🇩🇰","🇩🇪","🇬🇷","🌐","🇪🇸","🇪🇪","🇮🇷","🇫🇮","🇮🇪","🇪🇸","🇮🇳","🇮🇳","🇭🇷","🇭🇹","🇭🇺","🇮🇩","🇮🇸","🇮🇹","🇯🇵","🇬🇪","🇮🇳","🇰🇷","🇱🇹","🇱🇻","🇲🇰","🇮🇳","🇲🇾","🇲🇹","🇳🇱","🇳🇴","🇵🇱","🇵🇹","🇷🇴","🇷🇺","🇸🇰","🇸🇮","🇦🇱","🇸🇪","🇰🇪","🇮🇳","🇮🇳","🇹🇭","🇵🇭","🇹🇷","🇺🇦","🇵🇰","🇻🇳","🇨🇳"

    };
    private ImageView homeWifiIcon;
    private ImageView homeGeoIcon;
    private TextView mosqueHeader;
    private final List<MosqueProfile> mosqueProfiles = new ArrayList<>();
    private MosqueProfile selectedMosque;

    private String selectedSsid = "";
    private final List<String> selectedSsids = new ArrayList<>();
    private WebView geofenceMap;
    private FrameLayout geofenceMapContainer;
    private TextView mapCenterLabel;
    private TextView geofenceRadiusLabel;
    private SeekBar geofenceRadiusSeek;
    private double mapCenterLatitude;
    private double mapCenterLongitude;
    private ActivityResultLauncher<Intent> scheduleImportRequest;
    private ActivityResultLauncher<Intent> adhkarCarouselRequest;
    private boolean adhkarCarouselOpen;
    private TextView adhkarArabic;
    private TextView adhkarTransliteration;
    private TextView adhkarTranslation;
    private TextView adhkarSource;
    private TextView adhkarCounter;
    private TextView adhkarPosition;
    private int adhkarIndex;
    private int[] adhkarCounts = {0, 0, 0};
    private int[] afterPrayerCounts = {0, 0, 0, 0, 0, 0};
    private final List<TextView> afterPrayerCounters = new ArrayList<>();
    private ViewFlipper adhkarCarousel;
    private TextView adhkarCarouselPosition;
    private View dailyDhikrCard;
    private View carouselCard;
    private View afterPrayerCard;
    private View adhkarCounterBlock;
    private static final String[] ADHKAR_TITLES = {"When leaving the home", "Seeking protection when going out", "Invocation for going to the mosque"};
    private static final String[] ADHKAR_ARABIC = {
        "بِسْمِ اللهِ، تَوَكَّلْتُ عَلَى اللهِ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللهِ.",
        "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ أَنْ أَضِلَّ، أَوْ أُضَلَّ، أَوْ أَزِلَّ، أَوْ أُزَلَّ، أَوْ أَظْلِمَ، أَوْ أُظْلَمَ، أَوْ أَجْهَلَ، أَوْ يُجْهَلَ عَلَيَّ.",
        "اللَّهُمَّ اجْعَلْ فِي قَلْبِي نُورًا، وَفِي لِسَانِي نُورًا، وَفِي سَمْعِي نُورًا، وَفِي بَصَرِي نُورًا، وَمِنْ فَوْقِي نُورًا، وَمِنْ تَحْتِي نُورًا، وَعَنْ يَمِينِي نُورًا، وَعَنْ شِمَالِي نُورًا، وَمِنْ أَمَامِي نُورًا، وَمِنْ خَلْفِي نُورًا، وَاجْعَلْ فِي نَفْسِي نُورًا، وَأَعْظِمْ لِي نُورًا، وَعَظِّمْ لِي نُورًا، وَاجْعَلْ لِي نُورًا، وَاجْعَلْنِي نُورًا، اللَّهُمَّ أَعْطِنِي نُورًا، وَاجْعَلْ فِي عَصَبِي نُورًا، وَفِي لَحْمِي نُورًا، وَفِي دَمِي نُورًا، وَفِي شَعْرِي نُورًا، وَفِي بَشَرِي نُورًا. اللَّهُمَّ اجْعَلْ لِي نُورًا فِي قَبْرِي، وَنُورًا فِي عِظَامِي، وَزِدْنِي نُورًا، وَزِدْنِي نُورًا، وَزِدْنِي نُورًا، وَهَبْ لِي نُورًا عَلَى نُورٍ."
    };
    private static final String[] ADHKAR_TRANSLITERATION = {
        "Bismil-lah, tawakkaltu AAlal-lah, wala hawla wala quwwata illa billah.",
        "Allahumma innee aAAoothu bika an adilla aw odal, aw azilla aw ozal, aw athlima aw othlam, aw ajhala aw yujhala AAlay.",
        "Allahumma ijAAal fee qalbee nooran, wa fee lisaanee nooran, wa fee samAAee nooran, wa fee basaree nooran, wa min fawqee nooran, wa min tahtee nooran, wa AAan yameenee nooran, wa AAan shimaalee nooran, wa min amaamee nooran, wa min khalfee nooran, wajAAal fee nafsee nooran, wa aAAzim lee nooran, wa AAaDDim lee nooran, wajAAal lee nooran, wajAAalnee nooran. Allahumma aAAtinee nooran, wajAAal fee AAasabi nooran, wa fee lahmee nooran, wa fee damee nooran, wa fee shaAAree nooran, wa fee basharee nooran. Allahumma ijAAal lee nooran fee qabree wa nooran fee AAithamee, wa zidnee nooran, wa zidnee nooran, wa zidnee nooran, wa hab lee nooran AAala noor."
    };
    private static final String[] ADHKAR_TRANSLATIONS = {
        "In the name of Allah, I place my trust in Allah, and there is no might nor power except with Allah.",
        "O Allah, I take refuge with You lest I should stray or be led astray, or slip or be tripped, or oppress or be oppressed, or behave foolishly or be treated foolishly.",
        "O Allah, place light in my heart, on my tongue, in my hearing and sight; above and below me, to my right and left, before and behind me. Place light in my soul. Magnify and increase my light. Grant me light in my nerves, flesh, blood, hair and skin. Place light in my grave and bones, increase me in light, and grant me light upon light."
    };
    private static final String[] ADHKAR_REFERENCES = {
        "أبو داود 4/325؛ الترمذي 5/490؛ وانظر صحيح الترمذي 3/151.",
        "",
        "جميع هذه الخصال في البخاري 11/116 برقم 6316 ومسلم 1/526، 529، 530 برقم 763؛ الترمذي 5/483 برقم 3419؛ الأدب المفرد 695 ص258 وصحح إسناده الألباني في صحيح الأدب المفرد 536. ذكره ابن حجر في فتح الباري 11/118 وعزاه إلى ابن أبي عاصم في كتاب الدعاء."
    };
    private static final int[] ADHKAR_TARGETS = {1, 1, 1};
    private boolean active;
    private boolean manualWifiOverride;
    private boolean manualGeoOverride;
    private int durationMinutes = PrayerWindow.DEFAULT_DURATION_MINUTES;
    private int geofenceRadiusMetres = 100;
    private long lastFreshScan;
    private long testIqamaAt;
    private long activeIqamaAt;
    private long activeRestoreAt;
    private LocalDate displayedDate;
    private PrayerPhase displayPhase = PrayerPhase.COUNTDOWN;
    private int selectedPage = PAGE_HOME;
    private ActivityResultLauncher<String[]> permissionRequest;
    private Runnable pendingNearbyMosqueSearch;

    private final Runnable ticker = new Runnable() {
        @Override public void run() {
            if (startupFailed) return;
            try {
                evaluateState();
                handler.postDelayed(this, 1000L);
            } catch (RuntimeException error) {
                Log.e(TAG, "Periodic status refresh failed", error);
                showStartupFailure(error);
            }
        }
    };
    @Override protected void onCreate(Bundle savedInstanceState) {
        SharedPreferences preferences = getSharedPreferences(GeofenceReceiver.PREFS, MODE_PRIVATE);
        AppCompatDelegate.setDefaultNightMode(preferences.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM));
        super.onCreate(savedInstanceState);

        try {

        store = preferences;
        if (!store.getBoolean("geo_simulation_ephemeral_v2", false)) {
            store.edit().putBoolean(GeofenceReceiver.KEY_INSIDE, false)
                .putBoolean("geo_simulation_ephemeral_v2", true)
                .putBoolean("reconcile_geofence_presence", true).apply();
        }
        appLanguageCode = store.getString("app_language", store.getBoolean("arabic_language", false) ? "ar" : "en");
        if (!isKnownLanguage(appLanguageCode)) appLanguageCode = "en";
        if (!isBuiltInLanguage(appLanguageCode)) loadTranslationCache();
        selectedPage = clamp(store.getInt("selected_page", PAGE_HOME), PAGE_HOME, PAGE_MORE);
        if (savedInstanceState != null) selectedPage = clamp(savedInstanceState.getInt("selected_page", selectedPage), PAGE_HOME, PAGE_MORE);
        loadMosqueProfiles();
        wifiScanner = new WifiScanner(this);
        geofenceManager = new GeofenceManager(this);
        audioController = new AudioProfileController(this);
        selectedSsids.clear();
        selectedSsids.addAll(WifiProfileStore.loadAll(store, selectedMosque.id));
        selectedSsid = String.join(", ", selectedSsids);
        ruleWifiEnabled = store.getBoolean("rule_wifi_enabled", true);
        ruleGeoEnabled = store.getBoolean("rule_geofence_enabled", true);
        ruleTimeEnabled = store.getBoolean("rule_prayer_time_enabled", true);
        durationMinutes = clamp(store.getInt("duration_minutes", PrayerWindow.DEFAULT_DURATION_MINUTES), 1, 30);
        geofenceRadiusMetres = clamp(store.getInt("geofence_radius", 100), 20, 400);
        geofenceRadiusMetres = clamp(store.getInt("geofence_radius_" + selectedMosque.id, geofenceRadiusMetres), 20, 400);
        for (int i = 0; i < adhkarCounts.length; i++) adhkarCounts[i] = clamp(store.getInt("adhkar_count_" + i, 0), 0, ADHKAR_TARGETS[i]);
        int[] afterPrayerTargets = {3, 1, 33, 33, 33, 1};
        for (int i = 0; i < afterPrayerCounts.length; i++) afterPrayerCounts[i] = clamp(store.getInt("after_prayer_count_" + i, 0), 0, afterPrayerTargets[i]);
        testIqamaAt = store.getLong("test_iqama_at", 0L);
        displayPhase = prayerPhase(System.currentTimeMillis());
        colors = new UiPalette(isNightMode(), displayPhase);
        activeIqamaAt = store.getLong("active_iqama_at", 0L);
        activeRestoreAt = store.getLong("active_restore_at", 0L);
        active = store.getBoolean("mosque_active", false) || audioController.hasPendingRestore();
        if (active && activeRestoreAt <= 0L && ruleTimeEnabled) {
            boolean restored = audioController.restore();
            active = !restored;
            if (restored) {
                activeIqamaAt = 0L;
                store.edit().putBoolean("mosque_active", false)
                    .remove("active_iqama_at").remove("active_restore_at").commit();
            }
        }
        permissionRequest = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
            if (hasWifiPermissions()) scanWifi(false);
            Runnable pending = pendingNearbyMosqueSearch;
            pendingNearbyMosqueSearch = null;
            if (pending != null && hasWifiPermissions()) pending.run();
        });
        scheduleImportRequest = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null && result.getData().getData() != null)
                importMosqueSchedule(result.getData().getData());
        });
        adhkarCarouselRequest = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            adhkarCarouselOpen = false;
            if (result.getResultCode() == Activity.RESULT_OK) showDhikr(3);
            else if (adhkarTitleView != null) showDhikr(2);
        });
        boolean fenceBelongsToSelectedMosque = selectedMosque.id.equals(store.getString("geofence_mosque_id", "tarfaya"));
        mapCenterLatitude = fenceBelongsToSelectedMosque && store.contains("geofence_lat_e6")
            ? store.getLong("geofence_lat_e6", 0L) / 1_000_000d : selectedMosque.latitude;
        mapCenterLongitude = fenceBelongsToSelectedMosque && store.contains("geofence_lon_e6")
            ? store.getLong("geofence_lon_e6", 0L) / 1_000_000d : selectedMosque.longitude;

        buildUi();
        if (!isBuiltInLanguage(appLanguageCode)) prepareTranslationModel();
        refreshScheduleRows();
        schedulePrayerAlarms();
        BackgroundPrayerScheduler.scheduleNext(this);
        evaluateState();
        } catch (RuntimeException error) {
            Log.e(TAG, "Activity startup failed", error);
            showStartupFailure(error);
        }
    }

    private void showStartupFailure(RuntimeException error) {
        startupFailed = true;
        handler.removeCallbacks(ticker);
        StringBuilder details = new StringBuilder(error.getClass().getSimpleName());
        if (error.getMessage() != null && !error.getMessage().isEmpty()) details.append(": ").append(error.getMessage());
        for (StackTraceElement frame : error.getStackTrace()) {
            details.append("\n at ").append(frame);
            if (details.length() > 1800) break;
        }
        TextView diagnostic = new TextView(this);
        diagnostic.setText("Mosque Auto-Silent could not finish starting.\n\nPlease share or screenshot this diagnostic:\n\n" + details);
        diagnostic.setTextSize(15);
        diagnostic.setTextColor(Color.WHITE);
        diagnostic.setBackgroundColor(Color.rgb(7, 29, 24));
        diagnostic.setPadding(dp(24), dp(32), dp(24), dp(32));
        diagnostic.setTextIsSelectable(true);
        setContentView(diagnostic);
    }

    private void buildUi() {
        LinearLayout shell = column();
        shell.setBackground(new AtmosphereDrawable(colors, isNightMode()));
        shell.setLayoutDirection("ar".equals(appLanguageCode) || "fa".equals(appLanguageCode) || "he".equals(appLanguageCode) || "ur".equals(appLanguageCode)
            ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        shell.setPadding(dp(18), dp(12), dp(18), dp(8));

        LinearLayout header = row();
        ImageView logo = new ImageView(this);
        logo.setImageResource(org.mosqueautosilent.app.R.drawable.brand_logo);
        LinearLayout.LayoutParams logoParams = new LinearLayout.LayoutParams(dp(48), dp(48));
        logoParams.setMarginEnd(dp(12));
        header.addView(logo, logoParams);
        LinearLayout brand = column();
        brand.addView(text("Mosque Auto-Silent", 19, colors.text, true));
        mosqueHeader = textRaw(selectedMosque.name + (selectedMosque.id.equals("tarfaya") ? " · Meknes" : ""), 12, colors.muted, false);
        brand.addView(mosqueHeader);
        header.addView(brand, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView version = text("1.0.0", 11, colors.green, true);
        version.setGravity(Gravity.CENTER);
        version.setBackground(roundRect(colors.goodSoft, dp(14), colors.goodSoft));
        header.addView(version, new LinearLayout.LayoutParams(dp(52), dp(30)));
        shell.addView(header);
        addSpace(shell, 10);

        LinearLayout navigation = row();
        navigation.setPadding(dp(4), dp(4), dp(4), dp(4));
        navigation.setBackground(roundRect(colors.surface, dp(18), colors.border));
        String[] labels = {"Home", "Setup", "Schedule", "Imam", "Adhkar"};
        TextView[] tabs = new TextView[labels.length];
        navigationTabs = tabs;
        for (int i = 0; i < labels.length; i++) {
            final int page = i;
            TextView tab = text(L(labels[i]), 11, i == selectedPage ? colors.onPrimary : colors.muted, true);
            tab.setGravity(Gravity.CENTER);
            tab.setBackground(roundRect(i == selectedPage ? colors.primaryAction : colors.surface, dp(14),
                i == selectedPage ? colors.primaryAction : colors.surface));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(40), 1f);
            params.setMargins(dp(2), 0, dp(2), 0);
            navigation.addView(tab, params);
            tabs[i] = tab;
            tab.setOnClickListener(v -> {
                selectedPage = page;
                store.edit().putInt("selected_page", selectedPage).apply();
                for (int j = 0; j < tabs.length; j++) {
                    tabs[j].setTextColor(j == page ? colors.onPrimary : colors.muted);
                    tabs[j].setBackground(roundRect(j == page ? colors.primaryAction : colors.surface, dp(14),
                        j == page ? colors.primaryAction : colors.surface));
                }
                showPage(page);
            });
        }
        shell.addView(navigation);
        addSpace(shell, 8);

        FrameLayout content = new FrameLayout(this);
        pageContainer = content;
        shell.addView(content, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        LinearLayout[] pageBodies = new LinearLayout[5];
        for (int i = 0; i < pageBodies.length; i++) {
            ScrollView scroll = new ScrollView(this);
            final int gesturePage = i;
            GestureDetector gestures = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
                @Override public boolean onFling(android.view.MotionEvent start, android.view.MotionEvent end, float velocityX, float velocityY) {
                    float dx = end.getX() - start.getX();
                    float dy = end.getY() - start.getY();
                    if (dy > dp(90) && Math.abs(dy) > Math.abs(dx) * 1.2f) {
                        refreshPage(gesturePage);
                        return true;
                    }
                    if (dx > dp(90) && Math.abs(dx) > Math.abs(dy) * 1.2f) {
                        if (gesturePage == PAGE_MORE) {
                            if (isCarouselGesture(scroll, start.getY())) moveAdhkarCarousel(-1);
                            else showDhikr(Math.max(0, adhkarIndex - 1));
                            return true;
                        }
                        showAndSelectPage((gesturePage + 1) % (PAGE_MORE + 1));
                        return true;
                    }
                    if (dx < -dp(90) && Math.abs(dx) > Math.abs(dy) * 1.2f && gesturePage == PAGE_MORE) {
                        if (isCarouselGesture(scroll, start.getY())) moveAdhkarCarousel(1);
                        else showDhikr(Math.min(ADHKAR_ARABIC.length - 1, adhkarIndex + 1));
                        return true;
                    }
                    return false;
                }
            });
            scroll.setOnTouchListener((view, event) -> { gestures.onTouchEvent(event); return false; });
            scroll.setFillViewport(true);
            LinearLayout body = column();
            body.setPadding(dp(7), dp(4), dp(7), dp(36));
            scroll.setClipToPadding(false);
            scroll.addView(body);
            content.addView(scroll, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
            scroll.setVisibility(i == selectedPage ? View.VISIBLE : View.GONE);
            pageBodies[i] = body;
        }
        buildHomePage(pageBodies[PAGE_HOME]);
        buildSetupPage(pageBodies[PAGE_SETUP]);
        buildSchedulePage(pageBodies[PAGE_SCHEDULE]);
        buildImamPage(pageBodies[PAGE_IMAM]);
        buildMorePage(pageBodies[PAGE_MORE]);
        setContentView(shell);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        androidx.core.view.WindowInsetsControllerCompat bars = new androidx.core.view.WindowInsetsControllerCompat(getWindow(), shell);
        bars.setAppearanceLightStatusBars(!isNightMode());
        bars.setAppearanceLightNavigationBars(!isNightMode());
        ViewCompat.setOnApplyWindowInsetsListener(shell, (view, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(dp(18) + insets.left, dp(12) + insets.top,
                dp(18) + insets.right, dp(8) + insets.bottom);
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(shell);
    }

    private void buildHomePage(LinearLayout page) {
        homeTopProfile = text("Phone profile · " + AudioProfileController.modeName(audioController.currentMode()), 11, colors.muted, true);
        TextView section = homeTopProfile;
        section.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        section.setPadding(dp(12), dp(8), dp(12), dp(8));
        section.setBackground(roundRect(colors.surface, dp(14), colors.border));
        FrameLayout profileRow = new FrameLayout(this);
        profileRow.addView(section, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.END));
        page.addView(profileRow, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        addSpace(page, 4);

        FrameLayout counter = new FrameLayout(this);
        homeCountdownRing = new IqamaCountdownView(this);
        counter.addView(homeCountdownRing, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout counterContent = column();
        counterContent.setGravity(Gravity.CENTER);
        counterContent.setPadding(dp(20), dp(24), dp(20), dp(24));
        homeCountdownLabel = text("COUNTDOWN TO IQAMA", 12, colors.heroMuted, true);
        homeCountdownLabel.setGravity(Gravity.CENTER);
        counterContent.addView(homeCountdownLabel);
        homeCountdown = text("--:--:--", 47, Color.WHITE, true);
        homeCountdown.setGravity(Gravity.CENTER);
        homeCountdown.setIncludeFontPadding(false);
        homeCountdown.setLetterSpacing(0.015f);
        LinearLayout.LayoutParams countdownParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        countdownParams.topMargin = dp(7);
        counterContent.addView(homeCountdown, countdownParams);
        homeNextPrayer = text("Prayer times are unavailable", 14, Color.WHITE, true);
        homeNextPrayer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams nextPrayerParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nextPrayerParams.topMargin = dp(8);
        counterContent.addView(homeNextPrayer, nextPrayerParams);
        TextView leadTime = text("Silence begins 30 seconds before Iqama", 11, colors.heroMuted, false);
        leadTime.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams leadParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        leadParams.topMargin = dp(18);
        counterContent.addView(leadTime, leadParams);
        counter.addView(counterContent, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        page.addView(counter, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(340)));

        addSpace(page, 3);
        LinearLayout statusRow = row();
        FrameLayout wifiCard = signalCard("WI-FI", "Not detected", "Select a network in Setup", colors.waiting, colors.waitingSoft, true);
        FrameLayout geoCard = signalCard("GEOFENCE", "Outside", "Set a location in Setup", colors.waiting, colors.waitingSoft, false);
        statusRow.addView(wifiCard, new LinearLayout.LayoutParams(0, dp(124), 1f));
        View gap = new View(this);
        statusRow.addView(gap, new LinearLayout.LayoutParams(dp(10), 1));
        statusRow.addView(geoCard, new LinearLayout.LayoutParams(0, dp(124), 1f));
        page.addView(statusRow);

        addSpace(page, 10);
        homeModeStatus = statusPill("Waiting for conditions", colors.waiting, colors.waitingSoft);
        page.addView(homeModeStatus);
        addSpace(page, 8);
        addSpace(page, 10);
        page.addView(text("STATUS KEY", 10, colors.muted, true));
        addLegend(page);

    }

    private void buildSetupPage(LinearLayout page) {
        addPageTitle(page, "Setup", "Choose the Wi-Fi and location conditions for this phone.");
        buildAutomationRules(page);
        addSection(page, "MOSQUE");
        LinearLayout mosqueCard = card();
        mosqueCard.addView(text("Selected mosque", 14, colors.text, true));
        mosqueSelector = selectorRaw(selectedMosque.name);
        mosqueSelector.setOnClickListener(v -> showMosquePicker());
        mosqueCard.addView(mosqueSelector, matchWrap());
        Button addMosque = button("Add a mosque", false);
        mosqueCard.addView(addMosque, matchWrap());
        addMosque.setOnClickListener(v -> showAddMosqueDialog());
        page.addView(mosqueCard);

        addSection(page, "WI-FI PRESENCE");
        LinearLayout wifiCard = card();
        wifiCard.addView(text("Mosque Wi-Fi networks", 14, colors.text, true));
        ssidSelector = selector(selectedSsids.isEmpty() ? "Choose one or more networks" : String.join(", ", selectedSsids));
        ssidSelector.setOnClickListener(v -> showWifiPicker());
        wifiCard.addView(ssidSelector, matchWrap());
        wifiScanInfo = text("No scan yet", 12, colors.muted, false);
        wifiCard.addView(wifiScanInfo);
        Button scan = button("Refresh Wi-Fi networks", true);
        wifiCard.addView(scan, matchWrap());
        scan.setOnClickListener(v -> ensureWifiPermissionsAndScan());
        page.addView(wifiCard);

        addSection(page, "LOCATION PRESENCE");
        LinearLayout locationCard = card();
        locationInfo = text("Location has not been refreshed", 12, colors.muted, false);
        locationCard.addView(locationInfo);
        mapCenterLabel = text("Map center · " + String.format(Locale.getDefault(), "%.5f, %.5f", mapCenterLatitude, mapCenterLongitude), 11, colors.muted, false);
        locationCard.addView(mapCenterLabel);
        locationCard.addView(text("Map tiles load online from OpenStreetMap; the displayed map area is included in tile requests.", 11, colors.muted, false));
        geofenceMapContainer = new FrameLayout(this);
        geofenceMapContainer.setBackground(roundRect(colors.surface, dp(12), colors.border));
        geofenceMapContainer.setOnClickListener(v -> ensureGeofenceMap());
        LinearLayout.LayoutParams mapParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(220));
        mapParams.topMargin = dp(8);
        mapParams.bottomMargin = dp(8);
        locationCard.addView(geofenceMapContainer, mapParams);
        geofenceRadiusLabel = text("Geofence radius · " + geofenceRadiusMetres + " m", 13, colors.text, true);
        locationCard.addView(geofenceRadiusLabel);
        geofenceRadiusSeek = new SeekBar(this);
        geofenceRadiusSeek.setMax(380);
        geofenceRadiusSeek.setProgress(geofenceRadiusMetres - 20);
        locationCard.addView(geofenceRadiusSeek);
        geofenceRadiusSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                geofenceRadiusMetres = progress + 20;
                geofenceRadiusLabel.setText(L("Geofence radius · " + geofenceRadiusMetres + " m"));
                store.edit().putInt("geofence_radius", geofenceRadiusMetres)
                    .putInt("geofence_radius_" + selectedMosque.id, geofenceRadiusMetres).apply();
                updateGeofenceMapCircle();
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });
        Button refreshLocation = button("Refresh current location", true);
        locationCard.addView(refreshLocation, matchWrap());
        refreshLocation.setOnClickListener(v -> refreshLocationOnly());
        Button currentCenter = button("Use current location as test-zone center", false);
        locationCard.addView(currentCenter, matchWrap());
        currentCenter.setOnClickListener(v -> ensureLocationForGeofence());
        Button selectedMosqueZone = button("Set map center as mosque geofence", false);
        locationCard.addView(selectedMosqueZone, matchWrap());
        selectedMosqueZone.setOnClickListener(v -> ensureSelectedMosqueGeofence());
        page.addView(locationCard);

        addSection(page, "MOSQUE PRAYER CALENDAR");
        LinearLayout scheduleCard = card();
        scheduleCard.addView(text("Import a CSV with date,fajr,dhuhr,asr,maghrib,isha columns. Times use 24-hour HH:mm format.", 12, colors.muted, false));
        Button importSchedule = button("Choose mosque schedule CSV", false);
        scheduleCard.addView(importSchedule, matchWrap());
        importSchedule.setOnClickListener(v -> {
            Intent picker = new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("text/*")
                .addCategory(Intent.CATEGORY_OPENABLE).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            scheduleImportRequest.launch(picker);
        });
        page.addView(scheduleCard);

        addSection(page, "RESTORE DURATION");
        LinearLayout timing = card();
        timing.addView(text("Automatic restore after Iqama", 14, colors.text, true));
        durationText = text("Restore · " + durationMinutes + " minutes after Iqama", 13, colors.muted, false);
        timing.addView(durationText);
        durationSeek = new SeekBar(this);
        durationSeek.setMax(29);
        durationSeek.setProgress(durationMinutes - 1);
        timing.addView(durationSeek);
        durationSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                durationMinutes = progress + 1;
                durationText.setText(L("Restore · " + durationMinutes + " minutes after Iqama"));
                store.edit().putInt("duration_minutes", durationMinutes).apply();
                schedulePrayerAlarms();
                BackgroundPrayerScheduler.scheduleNext(MainActivityV3.this);
                evaluateState();
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });
        timing.addView(text("Set from 1 to 30 minutes. Default: 10 minutes.", 12, colors.muted, false));
        page.addView(timing);

        addSection(page, "PRECISE BACKGROUND TIMING");
        LinearLayout alarmCard = card();
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        boolean exactAllowed = Build.VERSION.SDK_INT < 31 || (alarmManager != null && alarmManager.canScheduleExactAlarms());
        alarmAccessStatus = text(exactAllowed ? "Precise prayer alarms are enabled." :
            "Android may delay prayer automation until precise alarm access is granted.", 13, colors.text, true);
        alarmCard.addView(alarmAccessStatus);
        alarmAccessButton = button(exactAllowed ? "Open alarm access settings" : "Enable precise background timing", false);
        alarmCard.addView(alarmAccessButton, matchWrap());
        alarmAccessButton.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= 31) {
                try { startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    android.net.Uri.parse("package:" + getPackageName()))); }
                catch (RuntimeException ignored) { startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    android.net.Uri.parse("package:" + getPackageName()))); }
            } else startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                android.net.Uri.parse("package:" + getPackageName())));
        });
        alarmCard.addView(text("A wake-up alarm requests one Wi-Fi scan 60 seconds before Iqama, then checks again when silence should begin. Android can throttle background scans and delay alarms.",
            12, colors.muted, false));
        page.addView(alarmCard);
        addSection(page, "SCREEN-LOCKED OPERATION");
        LinearLayout batteryCard = card();
        batteryCard.addView(text("For reliable checks while the screen is locked, allow background location, keep Wi-Fi auto-join enabled, and set this app to Unrestricted battery use. On Samsung, also add it to Never sleeping apps.",
            13, colors.text, false));
        Button batterySettings = button("Open battery optimization settings", false);
        batteryCard.addView(batterySettings, matchWrap());
        batterySettings.setOnClickListener(v -> {
            try { startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)); }
            catch (RuntimeException ignored) {
                startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    android.net.Uri.parse("package:" + getPackageName())));
            }
        });
        page.addView(batteryCard);
        buildPreferencesAndAccess(page);
    }

    private void buildAutomationRules(LinearLayout page) {
        addSection(page, "AUTOMATION RULES");
        LinearLayout rules = card();
        ruleWifiSwitch = addRuleSwitch(rules, "Selected mosque Wi-Fi", ruleWifiEnabled, checked -> {
            ruleWifiEnabled = checked;
            store.edit().putBoolean("rule_wifi_enabled", checked).apply();
            evaluateState();
        });
        ruleGeoSwitch = addRuleSwitch(rules, "Inside mosque geofence", ruleGeoEnabled, checked -> {
            ruleGeoEnabled = checked;
            store.edit().putBoolean("rule_geofence_enabled", checked).apply();
            evaluateState();
        });
        ruleTimeSwitch = addRuleSwitch(rules, "Prayer time window", ruleTimeEnabled, checked -> {
            ruleTimeEnabled = checked;
            store.edit().putBoolean("rule_prayer_time_enabled", checked).apply();
            if (!checked && active) {
                activeRestoreAt = 0L;
                store.edit().remove("active_restore_at").apply();
                BackgroundPrayerScheduler.cancelRestore(this);
            } else if (checked && active && activeRestoreAt <= 0L) {
                restoreSound("Prayer timing enabled");
            }
            schedulePrayerAlarms();
            BackgroundPrayerScheduler.scheduleNext(this);
            evaluateState();
        });
        rules.addView(text("All enabled rules must match. With prayer timing off, silence follows the enabled presence rules until you leave or end Salat.",
            12, colors.muted, false));
        page.addView(rules);
    }

    private void buildSchedulePage(LinearLayout page) {
        addPageTitle(page, "Iqama schedule", "Times are calculated from the selected mosque's available prayer calendar.");
        addSection(page, "TODAY · ADHAN → IQAMA");
        scheduleRows = column();
        page.addView(scheduleRows);

        addSection(page, "SILENT WINDOW");
        LinearLayout timing = card();
        timing.addView(text("Start · 30 seconds before Iqama", 14, colors.text, true));
        timing.addView(text("Restore · " + durationMinutes + " minutes after Iqama (change in Setup)", 13, colors.muted, false));
        page.addView(timing);

        addSection(page, "DEVICE TEST");
        LinearLayout testButtons = row();
        Button test30 = button("Test in 30 sec", false);
        Button test90 = button("Test in 90 sec", false);
        testButtons.addView(test30, new LinearLayout.LayoutParams(0, dp(48), 1f));
        testButtons.addView(test90, new LinearLayout.LayoutParams(0, dp(48), 1f));
        page.addView(testButtons);
        test30.setOnClickListener(v -> setTestIqama(30_000L));
        test90.setOnClickListener(v -> setTestIqama(90_000L));
    }

    private void buildImamPage(LinearLayout page) {
        addPageTitle(page, "Imam dashboard", "Local controls and this phone's activity.");
        sessionStatus = statusPill("No active local session", colors.waiting, colors.waitingSoft);
        page.addView(sessionStatus);
        addSpace(page, 10);

        LinearLayout actionCard = card();
        actionCard.addView(text("END SALAT", 11, colors.muted, true));
        actionCard.addView(text("Restore this phone's previous sound profile.", 14, colors.text, true));
        endPrayerButton = button("End Salat · Restore Sound", true);
        actionCard.addView(endPrayerButton, matchWrap());
        endPrayerButton.setEnabled(false);
        endPrayerButton.setOnClickListener(v -> restoreSound("Imam ended Salat locally"));
        actionCard.addView(text("This action affects this phone only.", 12, colors.muted, false));
        page.addView(actionCard);

        addSection(page, "LOCAL COUNTERS · THIS PHONE");
        LinearLayout stats = row();
        localSessionsCount = metricCard("0", "Silence sessions");
        localReleaseCount = metricCard("0", "Imam releases");
        stats.addView(localSessionsCount, new LinearLayout.LayoutParams(0, dp(92), 1f));
        View spacer = new View(this);
        stats.addView(spacer, new LinearLayout.LayoutParams(dp(9), 1));
        stats.addView(localReleaseCount, new LinearLayout.LayoutParams(0, dp(92), 1f));
        page.addView(stats);

        addSection(page, "ATTENDEES");
        LinearLayout attendees = card();
        LinearLayout attendeeHeader = row();
        attendeeHeader.addView(text("Connected attendees", 14, colors.text, true),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        connectedCount = text("—", 18, colors.muted, true);
        attendeeHeader.addView(connectedCount);
        attendees.addView(attendeeHeader);
        attendeeStatus = text("Live attendee data is not connected. The mosque-wide roster and release require the authenticated backend and attendee clients.",
            12, colors.muted, false);
        attendees.addView(attendeeStatus);
        page.addView(attendees);
    }

    private void buildPreferencesAndAccess(LinearLayout page) {
        addSection(page, "LANGUAGE");
        LinearLayout language = card();
        language.addView(text("App language", 14, colors.text, true));
        String[] languageOptions = new String[LANGUAGE_CODES.length];
        int selectedLanguage = 0;
        for (int i = 0; i < languageOptions.length; i++) {
            languageOptions[i] = LANGUAGE_FLAGS[i] + "  " + LANGUAGE_NAMES[i];
            if (LANGUAGE_CODES[i].equals(appLanguageCode)) selectedLanguage = i;
        }
        String languageValue = LANGUAGE_FLAGS[selectedLanguage] + "  " + LANGUAGE_NAMES[selectedLanguage];
        TextView languageSelector = selector(languageValue);
        languageSelector.setOnClickListener(v -> showChoiceDialog(L("App language"), Arrays.asList(languageOptions), languageValue, true, false, chosenValue -> {
            int position = java.util.Arrays.asList(languageOptions).indexOf(chosenValue);
            if (position >= 0 && !LANGUAGE_CODES[position].equals(appLanguageCode)) {
                store.edit().putString("app_language", LANGUAGE_CODES[position]).putBoolean("arabic_language", "ar".equals(LANGUAGE_CODES[position])).apply();
                recreate();
            }
        }));
        language.addView(languageSelector, matchWrap());
        translationInfo = text(L("English, Arabic and French are built in. Other languages use on-device ML Kit and download their model over Wi-Fi."),
            12, colors.muted, false);
        language.addView(translationInfo);
        page.addView(language);

        addSection(page, "APPEARANCE");
        LinearLayout appearance = card();
        appearance.addView(text("Theme", 14, colors.text, true));
        String[] themes = {L("Follow device"), L("Light"), L("Dark")};
        int mode = store.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        int themePosition = mode == AppCompatDelegate.MODE_NIGHT_NO ? 1 : mode == AppCompatDelegate.MODE_NIGHT_YES ? 2 : 0;
        TextView themeSelector = selector(themes[themePosition]);
        themeSelector.setOnClickListener(v -> showChoiceDialog(L("Theme"), Arrays.asList(themes), themes[themePosition], false, false, chosen -> {
            int position = Arrays.asList(themes).indexOf(chosen);
            int selectedMode = position == 1 ? AppCompatDelegate.MODE_NIGHT_NO :
                position == 2 ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
            store.edit().putInt(KEY_THEME_MODE, selectedMode).apply();
            AppCompatDelegate.setDefaultNightMode(selectedMode);
        }));
        appearance.addView(themeSelector, matchWrap());
        page.addView(appearance);

        addSection(page, "TEST OVERRIDES");
        LinearLayout overrides = card();
        demoWifiSwitch = new SwitchCompat(this);
        demoWifiSwitch.setText(L("Simulate Wi-Fi presence"));
        demoWifiSwitch.setTextColor(colors.text);
        demoWifiSwitch.setChecked(false);
        demoWifiSwitch.setOnCheckedChangeListener((button, checked) -> {
            manualWifiOverride = checked;
            evaluateState();
        });
        overrides.addView(demoWifiSwitch);
        demoGeoSwitch = new SwitchCompat(this);
        demoGeoSwitch.setText(L("Simulate inside geofence"));
        demoGeoSwitch.setTextColor(colors.text);
        demoGeoSwitch.setChecked(false);
        demoGeoSwitch.setOnCheckedChangeListener((button, checked) -> {
            manualGeoOverride = checked;
            evaluateState();
        });
        overrides.addView(demoGeoSwitch);
        overrides.addView(text("Test-only overrides reset when the app process stops. They do not represent mosque-wide attendance or count as real background presence.", 12, colors.muted, false));
        page.addView(overrides);

        addSection(page, "DEVICE ACCESS");
        LinearLayout access = card();
        Button policy = button("Sound & Do Not Disturb access", false);
        access.addView(policy, matchWrap());
        policy.setOnClickListener(v -> startActivity(audioController.policyAccessSettingsIntent()));
        Button permissions = button("Review app permissions", false);
        access.addView(permissions, matchWrap());
        permissions.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            android.net.Uri.parse("package:" + getPackageName()))));
        page.addView(access);
    }

    private void buildMorePage(LinearLayout page) {
        addPageTitle(page, "Adhkar", "Read, count and share these supplications.");
        LinearLayout titleCard = card();
        TextView title = text("", 19, colors.text, true);
        title.setGravity(Gravity.CENTER);
        titleCard.addView(title);
        page.addView(titleCard);

        LinearLayout prayerCard = card();
        dailyDhikrCard = prayerCard;
        prayerCard.setPadding(dp(20), dp(22), dp(20), dp(22));
        prayerCard.setBackground(roundRect(colors.hero, dp(24), colors.border));
        prayerCard.setOnClickListener(v -> incrementDhikr());
        adhkarArabic = text("", 27, colors.heroMuted, true);
        adhkarArabic.setGravity(Gravity.CENTER);
        adhkarArabic.setTextDirection(View.TEXT_DIRECTION_RTL);
        adhkarArabic.setLineSpacing(dp(8), 1f);
        prayerCard.addView(adhkarArabic);
        addSpace(prayerCard, 18);
        adhkarTransliteration = text("", 15, colors.muted, false);
        adhkarTransliteration.setGravity(Gravity.CENTER);
        prayerCard.addView(adhkarTransliteration);
        addSpace(prayerCard, 16);
        View divider = new View(this);
        divider.setBackgroundColor(colors.border);
        prayerCard.addView(divider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
        addSpace(prayerCard, 16);
        adhkarTranslation = text("", 16, colors.text, false);
        adhkarTranslation.setGravity(Gravity.CENTER);
        prayerCard.addView(adhkarTranslation);
        adhkarSource = text("", 11, colors.muted, false);
        adhkarSource.setGravity(Gravity.CENTER);
        prayerCard.addView(adhkarSource);
        addSpace(prayerCard, 16);
        Button share = button("Share this dhikr", false);
        prayerCard.addView(share, matchWrap());
        share.setOnClickListener(v -> shareCurrentDhikr());
        page.addView(prayerCard);

        LinearLayout imageCard = card();
        carouselCard = imageCard;
        imageCard.setOnClickListener(v -> launchAdhkarCarousel());
        TextView carouselTitle = text("A supplication for light", 18, colors.text, true);
        carouselTitle.setGravity(Gravity.CENTER);
        imageCard.addView(carouselTitle, matchWrap());
        addSpace(imageCard, 12);
        adhkarCarousel = new ViewFlipper(this);
        adhkarCarousel.setBackground(roundRect(colors.hero, dp(18), colors.border));
        adhkarCarousel.setClipToOutline(true);
        String[] imageNames = {"adhkar_light_01", "adhkar_light_02", "adhkar_light_03", "adhkar_light_04", "adhkar_light_05"};
        for (String imageName : imageNames) {
            ImageView image = new ImageView(this);
            int imageId = getResources().getIdentifier(imageName, "drawable", getPackageName());
            if (imageId != 0) image.setImageResource(imageId);
            image.setContentDescription("Light supplication illustration");
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setAdjustViewBounds(true);
            adhkarCarousel.addView(image, new ViewFlipper.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(218)));
        }
        imageCard.addView(adhkarCarousel, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(218)));
        adhkarCarouselPosition = text("1 / 5", 13, colors.muted, true);
        adhkarCarouselPosition.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams carouselPositionParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        carouselPositionParams.topMargin = dp(10);
        imageCard.addView(adhkarCarouselPosition, carouselPositionParams);
        TextView carouselHint = text("Swipe the image to continue through the supplication.", 13, colors.muted, false);
        carouselHint.setGravity(Gravity.CENTER);
        imageCard.addView(carouselHint, matchWrap());
        page.addView(imageCard);

        LinearLayout afterPrayer = column();
        afterPrayerCard = afterPrayer;
        TextView afterPrayerIntro = text("Tap each remembrance to count it. Your progress resets after the next prayer.", 14, colors.muted, false);
        afterPrayerIntro.setGravity(Gravity.CENTER);
        afterPrayer.addView(afterPrayerIntro, matchWrap());
        addSpace(afterPrayer, 8);
        addAfterPrayerCounter(afterPrayer, "Seek forgiveness", "أَسْتَغْفِرُ اللَّهَ", "Astaghfirullah", 3);
        addAfterPrayerCounter(afterPrayer, "Allah is Peace", "اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ", "Allahumma anta as-salam wa minka as-salam, tabarakta ya dhal-jalali wal-ikram", 1);
        addAfterPrayerCounter(afterPrayer, "Glorify Allah", "سُبْحَانَ اللَّهِ", "SubhanAllah", 33);
        addAfterPrayerCounter(afterPrayer, "Praise Allah", "الْحَمْدُ لِلَّهِ", "Alhamdulillah", 33);
        addAfterPrayerCounter(afterPrayer, "Declare Allah's greatness", "اللَّهُ أَكْبَرُ", "Allahu Akbar", 33);
        addAfterPrayerCounter(afterPrayer, "Complete one hundred", "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ", "La ilaha illallahu wahdahu la sharika lahu, lahul-mulku wa lahul-hamdu wa huwa AAala kulli shay'in qadeer", 1);
        TextView source = text("Sources: Sahih Muslim 591 and Sahih Muslim 597a.", 12, colors.muted, false);
        source.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams sourceParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sourceParams.topMargin = dp(12);
        afterPrayer.addView(source, sourceParams);
        page.addView(afterPrayer);

        LinearLayout counterCard = column();
        adhkarCounterBlock = counterCard;
        counterCard.setGravity(Gravity.CENTER);
        counterCard.setPadding(0, dp(14), 0, dp(8));
        int gold = Color.rgb(214, 184, 103);
        adhkarCounter = text("0 / 1", 24, gold, true);
        adhkarCounter.setGravity(Gravity.CENTER);
        adhkarCounter.setPadding(dp(24), dp(20), dp(24), dp(20));
        adhkarCounter.setBackground(roundRect(colors.hero, dp(60), gold));
        adhkarCounter.setOnClickListener(v -> incrementDhikr());
        counterCard.addView(adhkarCounter, new LinearLayout.LayoutParams(dp(112), dp(112)));
        adhkarPosition = text("1 / 3", 13, colors.muted, true);
        adhkarPosition.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams positionParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        positionParams.topMargin = dp(9);
        counterCard.addView(adhkarPosition, positionParams);
        page.addView(counterCard);

        adhkarTitleView = title;
        showDhikr(adhkarIndex);
    }

    private void addAfterPrayerCounter(LinearLayout parent, String title, String arabic, String transliteration, int target) {
        int index = afterPrayerCounters.size();
        LinearLayout item = card();
        item.setOnClickListener(v -> incrementAfterPrayer(index));
        TextView heading = text(title + "  ·  " + target, 15, colors.text, true);
        item.addView(heading);
        TextView arabicView = text(arabic, 21, colors.heroMuted, true);
        arabicView.setGravity(Gravity.CENTER);
        arabicView.setTextDirection(View.TEXT_DIRECTION_RTL);
        arabicView.setLineSpacing(dp(5), 1f);
        item.addView(arabicView, matchWrap());
        TextView latin = text(transliteration, 13, colors.muted, false);
        latin.setGravity(Gravity.CENTER);
        item.addView(latin, matchWrap());
        TextView counter = text("0 / " + target, 17, colors.text, true);
        counter.setGravity(Gravity.CENTER);
        counter.setPadding(dp(14), dp(11), dp(14), dp(11));
        counter.setBackground(roundRect(colors.surface, dp(18), colors.border));
        LinearLayout.LayoutParams counterParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        counterParams.topMargin = dp(8);
        item.addView(counter, counterParams);
        counter.setOnClickListener(v -> incrementAfterPrayer(index));
        afterPrayerCounters.add(counter);
        LinearLayout.LayoutParams itemParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        itemParams.topMargin = dp(9);
        parent.addView(item, itemParams);
    }

    private TextView adhkarTitleView;

    private void showDhikr(int index) {
        int previousIndex = adhkarIndex;
        adhkarIndex = Math.max(0, Math.min(3, index));
        if (adhkarTitleView == null) return;
        boolean dailyText = adhkarIndex < 2;
        boolean images = adhkarIndex == 2;
        dailyDhikrCard.setVisibility(dailyText ? View.VISIBLE : View.GONE);
        carouselCard.setVisibility(images ? View.VISIBLE : View.GONE);
        afterPrayerCard.setVisibility(adhkarIndex == 3 ? View.VISIBLE : View.GONE);
        adhkarCounterBlock.setVisibility(adhkarIndex < 2 ? View.VISIBLE : View.GONE);
        adhkarTitleView.setText(adhkarIndex == 2 ? "A supplication for light" : adhkarIndex == 3 ? "After prayer" : L(ADHKAR_TITLES[adhkarIndex]));
        if (dailyText) {
            adhkarArabic.setText(ADHKAR_ARABIC[adhkarIndex]);
            adhkarTransliteration.setText(ADHKAR_TRANSLITERATION[adhkarIndex]);
            adhkarTranslation.setText(L(ADHKAR_TRANSLATIONS[adhkarIndex]));
            adhkarSource.setText(ADHKAR_REFERENCES[adhkarIndex]);
            adhkarSource.setVisibility(ADHKAR_REFERENCES[adhkarIndex].isEmpty() ? View.GONE : View.VISIBLE);
        }
        adhkarCounter.setText(adhkarCounts[Math.min(adhkarIndex, 2)] + " / " + ADHKAR_TARGETS[Math.min(adhkarIndex, 2)]);
        adhkarPosition.setText((adhkarIndex + 1) + " / 4");
        if (adhkarCarouselPosition != null) adhkarCarouselPosition.setText((adhkarCarousel.getDisplayedChild() + 1) + " / 5");
        if (adhkarIndex == 2 && previousIndex != 2 && !adhkarCarouselOpen && adhkarCarouselRequest != null) {
            launchAdhkarCarousel();
        }
    }

    private void launchAdhkarCarousel() {
        if (adhkarCarouselOpen || adhkarCarouselRequest == null) return;
        adhkarCarouselOpen = true;
        adhkarCarouselRequest.launch(new Intent(this, AdhkarCarouselActivity.class));
    }

    private void incrementDhikr() {
        if (adhkarIndex >= 3 || adhkarCounts[adhkarIndex] >= ADHKAR_TARGETS[adhkarIndex]) return;
        adhkarCounts[adhkarIndex]++;
        store.edit().putInt("adhkar_count_" + adhkarIndex, adhkarCounts[adhkarIndex]).apply();
        if (adhkarCounts[adhkarIndex] >= ADHKAR_TARGETS[adhkarIndex] && adhkarIndex < 3) showDhikr(adhkarIndex + 1);
        else showDhikr(adhkarIndex);
    }

    private void incrementAfterPrayer(int index) {
        int[] targets = {3, 1, 33, 33, 33, 1};
        if (index < 0 || index >= afterPrayerCounts.length || afterPrayerCounts[index] >= targets[index]) return;
        afterPrayerCounts[index]++;
        store.edit().putInt("after_prayer_count_" + index, afterPrayerCounts[index]).apply();
        afterPrayerCounters.get(index).setText(afterPrayerCounts[index] + " / " + targets[index]);
    }

    private boolean isCarouselGesture(ScrollView scroll, float startY) {
        if (adhkarCarousel == null || adhkarCarousel.getVisibility() != View.VISIBLE) return false;
        int[] carouselLocation = new int[2];
        int[] scrollLocation = new int[2];
        adhkarCarousel.getLocationOnScreen(carouselLocation);
        scroll.getLocationOnScreen(scrollLocation);
        float touchY = scrollLocation[1] + startY;
        return touchY >= carouselLocation[1] && touchY <= carouselLocation[1] + adhkarCarousel.getHeight();
    }

    private void moveAdhkarCarousel(int direction) {
        if (adhkarCarousel == null) return;
        int current = adhkarCarousel.getDisplayedChild();
        int next = Math.max(0, Math.min(adhkarCarousel.getChildCount() - 1, current + direction));
        if (next == current) {
            if (direction > 0 && adhkarIndex == 2) showDhikr(3);
            else if (direction < 0 && adhkarIndex == 2) showDhikr(1);
            return;
        }
        adhkarCarousel.setDisplayedChild(next);
        adhkarCarouselPosition.setText((next + 1) + " / " + adhkarCarousel.getChildCount());
    }

    private void shareCurrentDhikr() {
        String content = ADHKAR_TITLES[adhkarIndex] + "\n\n" + ADHKAR_ARABIC[adhkarIndex] + "\n\n" +
            ADHKAR_TRANSLITERATION[adhkarIndex] + "\n\n" + ADHKAR_TRANSLATIONS[adhkarIndex] +
            (ADHKAR_REFERENCES[adhkarIndex].isEmpty() ? "" : "\n\n" + ADHKAR_REFERENCES[adhkarIndex]);
        Intent share = new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, content);
        startActivity(Intent.createChooser(share, L("Share this dhikr")));
    }

    private void loadMosqueProfiles() {
        mosqueProfiles.clear();
        mosqueProfiles.add(new MosqueProfile("tarfaya", "Tarfaya Mosque", 33.90066, -5.54761, true));
        try {
            JSONArray saved = new JSONArray(store.getString("custom_mosques", "[]"));
            for (int i = 0; i < saved.length(); i++) {
                JSONObject item = saved.getJSONObject(i);
                mosqueProfiles.add(new MosqueProfile(item.getString("id"), item.getString("name"),
                    item.getDouble("latitude"), item.getDouble("longitude"), false));
            }
        } catch (Exception ignored) {
            // A malformed local directory falls back to the known Tarfaya profile.
        }
        String selectedId = store.getString("selected_mosque_id", "tarfaya");
        selectedMosque = mosqueProfiles.get(0);
        for (MosqueProfile profile : mosqueProfiles) if (profile.id.equals(selectedId)) selectedMosque = profile;
    }

    private void refreshMosqueChoices() {
        if (mosqueSelector != null && selectedMosque != null) mosqueSelector.setText(selectedMosque.name + "     \u2304");
    }

    private void showMosquePicker() {
        List<String> options = new ArrayList<>();
        for (MosqueProfile profile : mosqueProfiles) options.add(profile.name);
        String selected = selectedMosque.name;
        showChoiceDialog(L("Selected mosque"), options, selected, true, false, value -> {
            int index = options.indexOf(value);
            if (index >= 0) selectMosque(mosqueProfiles.get(index));
        });
    }

    private void selectMosque(MosqueProfile profile) {
        if (selectedMosque != null && !selectedMosque.id.equals(profile.id)) {
            if (active) restoreSound("Mosque selection changed");
            store.edit().putBoolean(GeofenceReceiver.KEY_INSIDE, false).apply();
            if (demoGeoSwitch != null) demoGeoSwitch.setChecked(false);
        }
        selectedMosque = profile;
        geofenceRadiusMetres = clamp(store.getInt("geofence_radius_" + profile.id,
            store.getInt("geofence_radius", 100)), 20, 400);
        if (geofenceRadiusLabel != null) geofenceRadiusLabel.setText(L("Geofence radius · " + geofenceRadiusMetres + " m"));
        if (geofenceRadiusSeek != null) geofenceRadiusSeek.setProgress(geofenceRadiusMetres - 50);
        selectedSsids.clear();
        selectedSsids.addAll(WifiProfileStore.loadAll(store, profile.id));
        selectedSsid = String.join(", ", selectedSsids);
        store.edit().putString("selected_mosque_id", profile.id).apply();
        refreshWifiSelectionLabel();
        if (mosqueHeader != null) mosqueHeader.setText(profile.name + (profile.id.equals("tarfaya") ? " · Meknes" : ""));
        if (locationInfo != null) locationInfo.setText(L(hasPrayerCalendar(profile)
            ? "Selected mosque location: Tarfaya, Meknes." : "Selected mosque saved. Its prayer calendar is not configured yet."));
        mapCenterLatitude = profile.latitude;
        mapCenterLongitude = profile.longitude;
        updateGeofenceMapCenter();
        refreshScheduleRows();
        schedulePrayerAlarms();
        BackgroundPrayerScheduler.scheduleNext(this);
        evaluateState();
    }

    private void showAddMosqueDialog() {
        LinearLayout content = column();
        applyAppDirection(content);
        content.setPadding(dp(18), dp(8), dp(18), dp(4));
        EditText mosqueName = new EditText(this);
        mosqueName.setSingleLine(true);
        mosqueName.setTextSize(15);
        mosqueName.setHint(L("Mosque name"));
        mosqueName.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        mosqueName.setPadding(dp(14), dp(8), dp(14), dp(8));
        mosqueName.setBackground(roundRect(colors.background, dp(14), colors.border));
        content.addView(mosqueName);
        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setTextSize(15);
        search.setHint(L("Mosque name and city"));
        search.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        search.setPadding(dp(14), dp(8), dp(14), dp(8));
        search.setBackground(roundRect(colors.background, dp(14), colors.border));
        content.addView(search);
        TextView helper = text(L("Search for the mosque and city, then choose the matching location."), 12, colors.muted, false);
        helper.setPadding(dp(3), dp(5), dp(3), dp(5));
        content.addView(helper);
        LinearLayout actions = row();
        Button find = button("Find mosque", true);
        Button nearby = button("Nearby suggestions", false);
        actions.addView(find, new LinearLayout.LayoutParams(0, dp(48), 1f));
        View gap = new View(this);
        actions.addView(gap, new LinearLayout.LayoutParams(dp(8), 1));
        actions.addView(nearby, new LinearLayout.LayoutParams(0, dp(48), 1f));
        content.addView(actions);
        ScrollView resultScroll = new ScrollView(this);
        LinearLayout results = column();
        resultScroll.addView(results);
        LinearLayout.LayoutParams resultsParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(195));
        resultsParams.topMargin = dp(8);
        content.addView(resultScroll, resultsParams);
        TextView chosenLocation = text(L("Choose a search result to fill the mosque location."), 12, colors.muted, false);
        chosenLocation.setPadding(dp(3), dp(8), dp(3), dp(4));
        content.addView(chosenLocation);
        double[] chosenCoordinates = {Double.NaN, Double.NaN};
        String[] chosenName = {null};
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle(L("Add a mosque"))
            .setView(content).setPositiveButton(L("Save mosque"), null).setNegativeButton(L("Cancel"), null).create();

        Consumer<Boolean> searchAction = nearbySearch -> {
            String query = nearbySearch ? "mosque" : search.getText().toString().trim();
            if (query.isEmpty()) {
                Toast.makeText(this, L("Enter a mosque name and city."), Toast.LENGTH_SHORT).show();
                return;
            }
            Location bias = lastKnownSearchLocation();
            if (nearbySearch && bias == null && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {
                pendingNearbyMosqueSearch = () -> geocodeMosques(query, search, results, chosenLocation, chosenCoordinates, chosenName, true);
                permissionRequest.launch(new String[]{Manifest.permission.ACCESS_FINE_LOCATION});
                return;
            }
            geocodeMosques(query, search, results, chosenLocation, chosenCoordinates, chosenName, nearbySearch);
        };
        find.setOnClickListener(v -> searchAction.accept(false));
        nearby.setOnClickListener(v -> searchAction.accept(true));
        dialog.setOnShowListener(unused -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String customName = mosqueName.getText().toString().trim();
            if (customName.isEmpty()) {
                Toast.makeText(this, L("Enter a mosque name."), Toast.LENGTH_LONG).show();
                return;
            }
            if (chosenName[0] == null || !Double.isFinite(chosenCoordinates[0]) || !Double.isFinite(chosenCoordinates[1])) {
                Toast.makeText(this, L("Search and choose the correct mosque location first."), Toast.LENGTH_LONG).show();
                return;
            }
            MosqueProfile profile = new MosqueProfile("custom_" + System.currentTimeMillis(), customName,
                chosenCoordinates[0], chosenCoordinates[1], false);
            mosqueProfiles.add(profile);
            saveCustomMosques();
            selectMosque(profile);
            refreshMosqueChoices();
            dialog.dismiss();
        }));
        dialog.show();
        styleBottomDialog(dialog, true);
    }

    private Location lastKnownSearchLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) return null;
        LocationManager manager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (manager == null) return null;
        Location best = null;
        for (String provider : new String[]{LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER}) {
            try {
                Location candidate = manager.getLastKnownLocation(provider);
                if (candidate != null && (best == null || candidate.getTime() > best.getTime())) best = candidate;
            } catch (SecurityException ignored) { }
        }
        return best;
    }

    private void geocodeMosques(String query, EditText search, LinearLayout results, TextView chosenLocation,
                               double[] chosenCoordinates, String[] chosenName, boolean nearbyOnly) {
        if (!Geocoder.isPresent()) {
            chosenLocation.setText(L("Location search is not available on this device."));
            return;
        }
        chosenLocation.setText(L("Searching map locations..."));
        results.removeAllViews();
        Location bias = lastKnownSearchLocation();
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        Geocoder.GeocodeListener listener = new Geocoder.GeocodeListener() {
            @Override public void onGeocode(List<Address> addresses) {
                if ((addresses == null || addresses.isEmpty()) && bias != null && !nearbyOnly) {
                    geocoder.getFromLocationName(query, 5, this);
                    return;
                }
                runOnUiThread(() -> showMosqueResults(query, addresses, search, results, chosenLocation,
                    chosenCoordinates, chosenName, bias, nearbyOnly));
            }
            @Override public void onError(String errorMessage) {
                runOnUiThread(() -> chosenLocation.setText(L("Search failed. Check your connection and try again.")));
            }
        };
        if (Build.VERSION.SDK_INT >= 33) {
            if (bias != null) {
                double lat = bias.getLatitude(), lon = bias.getLongitude();
                geocoder.getFromLocationName(query, 5, Math.max(-90, lat - 0.25), Math.max(-180, lon - 0.25),
                    Math.min(90, lat + 0.25), Math.min(180, lon + 0.25), listener);
            } else geocoder.getFromLocationName(query, 5, listener);
        } else {
            new Thread(() -> {
                List<Address> found = null;
                try {
                    if (bias != null) {
                        double lat = bias.getLatitude(), lon = bias.getLongitude();
                        found = geocoder.getFromLocationName(query, 5, Math.max(-90, lat - 0.25), Math.max(-180, lon - 0.25),
                            Math.min(90, lat + 0.25), Math.min(180, lon + 0.25));
                    } else found = geocoder.getFromLocationName(query, 5);
                    if ((found == null || found.isEmpty()) && bias != null && !nearbyOnly)
                        found = geocoder.getFromLocationName(query, 5);
                } catch (Exception ignored) { }
                List<Address> result = found;
                runOnUiThread(() -> showMosqueResults(query, result, search, results, chosenLocation,
                    chosenCoordinates, chosenName, bias, nearbyOnly));
            }, "mosque-geocoder").start();
        }
    }

    private void showMosqueResults(String query, List<Address> addresses, EditText search, LinearLayout results,
                                   TextView chosenLocation, double[] chosenCoordinates, String[] chosenName,
                                   Location bias, boolean nearbyOnly) {
        results.removeAllViews();
        if (addresses == null || addresses.isEmpty()) {
            chosenLocation.setText(L("No locations found. Try adding a more specific city."));
            return;
        }
        List<Address> matches = new ArrayList<>(addresses);
        if (bias != null) matches.sort((a, b) -> Float.compare(distanceFrom(bias, a), distanceFrom(bias, b)));
        for (Address address : matches) {
            String line = address.getMaxAddressLineIndex() >= 0 ? address.getAddressLine(0) : "";
            String feature = address.getFeatureName();
            String displayName = feature == null || feature.trim().isEmpty() || "mosque".equalsIgnoreCase(query)
                ? (nearbyOnly && !line.isEmpty() ? "Mosque - " + line : query) : feature;
            String detail = line.isEmpty() ? String.format(Locale.getDefault(), "%.5f, %.5f", address.getLatitude(), address.getLongitude()) : line;
            LinearLayout option = column();
            option.setPadding(dp(13), dp(7), dp(13), dp(7));
            option.setBackground(rippleBackground(colors.surface, dp(14), colors.border));
            option.addView(textRaw(displayName, 14, colors.text, true));
            option.addView(textRaw(detail, 11, colors.muted, false));
            LinearLayout.LayoutParams optionParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
            optionParams.bottomMargin = dp(6);
            option.setOnClickListener(v -> {
                chosenCoordinates[0] = address.getLatitude();
                chosenCoordinates[1] = address.getLongitude();
                chosenName[0] = displayName;
                search.setText(displayName);
                search.setSelection(search.length());
                chosenLocation.setText(L("Location selected. Coordinates have been filled from the map result."));
            });
            results.addView(option, optionParams);
        }
        chosenLocation.setText(L("Choose the result that matches your mosque. Location results may need on-site verification."));
    }

    private float distanceFrom(Location origin, Address address) {
        float[] distance = new float[1];
        Location.distanceBetween(origin.getLatitude(), origin.getLongitude(), address.getLatitude(), address.getLongitude(), distance);
        return distance[0];
    }

    private boolean hasPrayerCalendar(MosqueProfile profile) {
        return profile != null && (profile.hasPrayerCalendar || store.contains("schedule_csv_" + profile.id));
    }

    private void importMosqueSchedule(Uri uri) {
        try (InputStream input = getContentResolver().openInputStream(uri);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            if (input == null) throw new IllegalArgumentException("Could not open the selected file.");
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) {
                if (output.size() + read > 400_000) throw new IllegalArgumentException("Schedule CSV is too large.");
                output.write(buffer, 0, read);
            }
            String csv = output.toString(StandardCharsets.UTF_8.name()).replace("\r", "");
            String[] lines = csv.split("\n");
            if (lines.length < 2) throw new IllegalArgumentException("The CSV has no schedule rows.");
            String header = lines[0].replace("\uFEFF", "").toLowerCase(Locale.ROOT).replace(" ", "");
            for (String required : new String[]{"date", "fajr", "dhuhr", "asr", "maghrib", "isha"})
                if (!Arrays.asList(header.split(",", -1)).contains(required))
                    throw new IllegalArgumentException("Required CSV columns: date,fajr,dhuhr,asr,maghrib,isha.");
            String[] headers = header.split(",", -1);
            int dateColumn = Arrays.asList(headers).indexOf("date");
            if (dateColumn < 0) throw new IllegalArgumentException("Required CSV columns: date,fajr,dhuhr,asr,maghrib,isha.");
            int[] timeColumns = new int[5];
            String[] timeNames = {"fajr", "dhuhr", "asr", "maghrib", "isha"};
            for (int column = 0; column < timeNames.length; column++) {
                timeColumns[column] = Arrays.asList(headers).indexOf(timeNames[column]);
                if (timeColumns[column] < 0) throw new IllegalArgumentException("Required CSV columns: date,fajr,dhuhr,asr,maghrib,isha.");
            }
            boolean hasData = false;
            for (int i = 1; i < lines.length; i++) {
                String[] columns = lines[i].trim().split(",", -1);
                if (columns.length < headers.length || columns.length <= dateColumn || columns[dateColumn].trim().isEmpty()) continue;
                LocalDate.parse(columns[dateColumn].trim());
                for (int column : timeColumns) {
                    String time = columns[column].trim();
                    if (time.isEmpty()) throw new IllegalArgumentException("Each dated row needs all five Adhan times in HH:mm format.");
                    java.time.LocalTime.parse(time);
                }
                hasData = true;
            }
            if (!hasData) throw new IllegalArgumentException("No dated schedule rows were found.");
            store.edit().putString("schedule_csv_" + selectedMosque.id, csv).apply();
            refreshScheduleRows();
            if (locationInfo != null) locationInfo.setText(L("Prayer calendar imported for this mosque."));
            schedulePrayerAlarms();
            BackgroundPrayerScheduler.scheduleNext(this);
            evaluateState();
            Toast.makeText(this, L("Schedule imported for " + selectedMosque.name), Toast.LENGTH_LONG).show();
        } catch (Exception error) {
            Toast.makeText(this, L("Schedule import failed: " + (error.getMessage() == null ? "Invalid CSV" : error.getMessage())), Toast.LENGTH_LONG).show();
        }
    }

    private void saveCustomMosques() {
        JSONArray saved = new JSONArray();
        for (MosqueProfile profile : mosqueProfiles) {
            if (profile.id.equals("tarfaya")) continue;
            JSONObject item = new JSONObject();
            try {
                item.put("id", profile.id);
                item.put("name", profile.name);
                item.put("latitude", profile.latitude);
                item.put("longitude", profile.longitude);
                saved.put(item);
            } catch (org.json.JSONException ignored) {}
        }
        store.edit().putString("custom_mosques", saved.toString()).apply();
    }

    private static final class MosqueProfile {
        final String id;
        final String name;
        double latitude;
        double longitude;
        final boolean hasPrayerCalendar;

        MosqueProfile(String id, String name, double latitude, double longitude, boolean hasPrayerCalendar) {
            this.id = id;
            this.name = name;
            this.latitude = latitude;
            this.longitude = longitude;
            this.hasPrayerCalendar = hasPrayerCalendar;
        }
    }

    private void refreshScheduleRows() {
        if (scheduleRows == null) return;
        LocalDate today = LocalDate.now(ZoneId.of("Africa/Casablanca"));
        displayedDate = today;
        scheduleRows.removeAllViews();
        if (selectedMosque == null || !hasPrayerCalendar(selectedMosque)) {
            scheduleRows.addView(text("No Adhan calendar is configured for this mosque yet. Add its local prayer data before using automatic timing.",
                13, colors.waiting, false));
            return;
        }
        List<PrayerSchedule.Event> events = PrayerSchedule.forMosque(this, today, selectedMosque.id);
        if (events.isEmpty()) {
            scheduleRows.addView(text("Iqama times are not available for this date.", 13, colors.muted, false));
            return;
        }
        LinearLayout columnHeaders = row();
        columnHeaders.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        columnHeaders.setPadding(dp(14), dp(2), dp(14), dp(5));
        TextView adhanHeader = text("Adhan", 13, colors.muted, true);
        TextView iqamaHeader = text("Iqama", 13, colors.green, true);
        iqamaHeader.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        columnHeaders.addView(adhanHeader, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        columnHeaders.addView(iqamaHeader, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        scheduleRows.addView(columnHeaders);
        for (PrayerSchedule.Event event : events) {
            LinearLayout scheduleCard = column();
            applyAppDirection(scheduleCard);
            scheduleCard.setPadding(dp(14), dp(11), dp(14), dp(11));
            scheduleCard.setMinimumHeight(dp(100));
            scheduleCard.setBackground(roundRect(colors.surface, dp(17), colors.border));
            LinearLayout.LayoutParams outer = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            outer.bottomMargin = dp(7);
            scheduleCard.addView(text(L(event.prayer), 14, colors.text, true));
            addSpace(scheduleCard, 4);
            LinearLayout times = row();
            times.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            LinearLayout adhan = column();
            adhan.setGravity(Gravity.START);
            adhan.addView(text(event.adhanText, 17, colors.text, true));
            times.addView(adhan, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout iqama = column();
            iqama.setGravity(Gravity.END);
            TextView iqamaTime = text(timeOf(event.iqamaAt), 17, colors.green, true);
            iqamaTime.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            TextView iqamaOffset = text("Adhan " + event.offsetLabel(), 11, colors.muted, false);
            iqamaOffset.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            iqama.addView(iqamaTime);
            iqama.addView(iqamaOffset);
            times.addView(iqama, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            scheduleCard.addView(times);
            scheduleRows.addView(scheduleCard, outer);
        }
    }

    private void evaluateState() {
        boolean storedActive = store.getBoolean("mosque_active", false) || audioController.hasPendingRestore();
        if (storedActive != active) {
            active = storedActive;
            activeIqamaAt = store.getLong("active_iqama_at", 0L);
            activeRestoreAt = store.getLong("active_restore_at", 0L);
        }
        if (scheduleRows != null && !LocalDate.now(ZoneId.of("Africa/Casablanca")).equals(displayedDate)) refreshScheduleRows();
        long now = System.currentTimeMillis();
        if (testIqamaAt > 0 && now >= PrayerWindow.restoresAt(testIqamaAt, durationMinutes)) {
            testIqamaAt = 0L;
            store.edit().remove("test_iqama_at").apply();
        }

        String candidatePrayer = "";
        long candidateIqamaAt = 0L;
        if (testIqamaAt > 0) {
            candidatePrayer = "Test Iqama";
            candidateIqamaAt = testIqamaAt;
        } else {
            PrayerSchedule.Event event = selectedMosque == null ? null : PrayerSchedule.currentOrNext(this, now, durationMinutes, selectedMosque.id);
            if (event != null) {
                candidatePrayer = event.prayer;
                candidateIqamaAt = event.iqamaAt;
            }
        }
        boolean wifiCondition = effectiveWifiPresent(now);
        boolean insideCondition = manualGeoOverride || store.getBoolean(GeofenceReceiver.KEY_INSIDE, false);
        boolean wifi = !ruleWifiEnabled || wifiCondition;
        boolean inside = !ruleGeoEnabled || insideCondition;
        long targetStart = candidateIqamaAt > 0 ? PrayerWindow.silenceStartsAt(candidateIqamaAt) : Long.MAX_VALUE;
        long targetEnd = candidateIqamaAt > 0 ? PrayerWindow.restoresAt(candidateIqamaAt, durationMinutes) : 0L;
        boolean inWindow = !ruleTimeEnabled || (candidateIqamaAt > 0 && now >= targetStart && now < targetEnd);
        long releasedFor = store.getLong("released_iqama_at", 0L);
        if (!wifi || !inside) store.edit().putBoolean("released_until_presence_exit", false).apply();

        boolean anyRuleEnabled = ruleWifiEnabled || ruleGeoEnabled || ruleTimeEnabled;
        if (!anyRuleEnabled && active) restoreSound("Automation rules disabled");
        if (!active && anyRuleEnabled && wifi && inside && inWindow && (!ruleTimeEnabled || releasedFor != candidateIqamaAt))
            if (ruleTimeEnabled || !store.getBoolean("released_until_presence_exit", false))
                activateSound(ruleTimeEnabled ? candidateIqamaAt : 0L, ruleTimeEnabled ? targetEnd : 0L);
        if (active && (!wifi || !inside)) restoreSound(!wifi ? "Selected Wi-Fi left range" : "Geofence exited");
        if (active && ruleTimeEnabled && activeRestoreAt > 0 && now >= activeRestoreAt) restoreSound("Restore duration elapsed");

        PrayerPhase phase = prayerPhase(now);
        if (phase != displayPhase) {
            displayPhase = phase;
            colors = new UiPalette(isNightMode(), displayPhase);
            recreate();
            return;
        }
        refreshAdhkarCounts();
        updateHome(wifi, inside, candidatePrayer, candidateIqamaAt, now);
        updateImamPage();
    }

    private void updateHome(boolean wifi, boolean inside, String prayer, long targetAt, long now) {
        if (homeWifiStatus == null) return;
        boolean wifiConfigured = !ruleWifiEnabled || manualWifiOverride || !selectedSsids.isEmpty();
        WifiScanner.Network selectedNetwork = null;
        for (WifiScanner.Network network : wifiNetworks) if (selectedSsids.contains(network.ssid) &&
                (selectedNetwork == null || network.signalPercent > selectedNetwork.signalPercent)) selectedNetwork = network;
        String strength = selectedNetwork == null ? "" : "\n" + L("RSSI") + " " + selectedNetwork.rssiDbm + " dBm";
        if (homeWifiSignalBars != null) homeWifiSignalBars.setSignal(selectedNetwork == null ? 0 : selectedNetwork.signalPercent);
        homeWifiStatus.setText(L("WI-FI") + "\n" + L(!ruleWifiEnabled ? "RULE OFF" : wifi ? "PRESENT" : wifiConfigured ? "NOT DETECTED" : "NOT SET") +
            (selectedSsids.isEmpty() ? "" : "\n" + String.join(", ", selectedSsids)) + strength);
        int wifiTone = !ruleWifiEnabled ? colors.waiting : wifi ? colors.good : wifiConfigured ? colors.bad : colors.waiting;
        int wifiSoft = !ruleWifiEnabled ? colors.waitingSoft : wifi ? colors.goodSoft : wifiConfigured ? colors.badSoft : colors.waitingSoft;
        homeWifiStatus.setTextColor(wifiTone);
        if (homeWifiIcon != null) homeWifiIcon.setColorFilter(wifiTone);
        homeWifiStatus.setBackground(roundRect(wifiSoft, dp(19), wifiSoft));
        homeGeoStatus.setText(L("GEOFENCE") + "\n" + L(!ruleGeoEnabled ? "RULE OFF" : inside ? "INSIDE" : "OUTSIDE") + "\n" +
            L(geofenceRadiusMetres + " m radius"));
        homeGeoStatus.setTextColor(inside ? colors.good : colors.bad);
        if (homeGeoIcon != null) homeGeoIcon.setColorFilter(inside ? colors.good : colors.bad);
        homeGeoStatus.setBackground(roundRect(inside ? colors.goodSoft : colors.badSoft, dp(19), inside ? colors.goodSoft : colors.badSoft));

        long nextAt = nextFutureIqama(now);
        if (testIqamaAt > now) {
            nextAt = testIqamaAt;
            homeNextPrayer.setText(L("Test Iqama · " + timeOf(testIqamaAt)));
        } else if (nextAt > 0) {
            PrayerSchedule.Event next = nextFutureEvent(now);
            homeNextPrayer.setText(L(next == null ? "Next Iqama · " + timeOf(nextAt) :
                "Next Iqama · " + next.prayer + " · " + timeOf(next.iqamaAt)));
        } else {
            homeNextPrayer.setText(L("Iqama schedule unavailable"));
        }
        boolean imamEndedThisSalat = targetAt > 0 && store.getLong("released_iqama_at", 0L) == targetAt;
        boolean prayerOngoing = targetAt > 0 && now >= targetAt && now < PrayerWindow.restoresAt(targetAt, durationMinutes) && !imamEndedThisSalat;
        if (prayerOngoing) {
            long salatEndsAt = PrayerWindow.restoresAt(targetAt, durationMinutes);
            homeCountdownLabel.setText(L("SALAT ENDS IN"));
            homeCountdown.setText(formatMs(salatEndsAt - now));
            if (homeCountdownRing != null) homeCountdownRing.setProgress(
                Math.max(0f, Math.min(1f, (float) (salatEndsAt - now) / (durationMinutes * 60_000f))));
        } else {
            homeCountdownLabel.setText(L(displayPhase == PrayerPhase.PRE_IQAMA ? "IQAMA IN" : "COUNTDOWN TO IQAMA"));
            homeCountdown.setText(nextAt > 0 ? formatMs(nextAt - now) : "--:--:--");
            if (homeCountdownRing != null) homeCountdownRing.setProgress(countdownProgress(now, nextAt));
        }
        boolean anyRuleEnabled = ruleWifiEnabled || ruleGeoEnabled || ruleTimeEnabled;
        homeModeStatus.setText(L(active ? "●  SALAT ACTIVE · SILENT" : !anyRuleEnabled ? "●  AUTOMATION PAUSED" : wifi && inside ? "●  PRESENCE READY · WAITING FOR IQAMA" : "●  WAITING FOR CONDITIONS"));
        homeModeStatus.setTextColor(active ? colors.good : anyRuleEnabled && wifi && inside ? colors.good : colors.waiting);
        homeModeStatus.setBackground(roundRect(active ? colors.goodSoft : anyRuleEnabled && wifi && inside ? colors.goodSoft : colors.waitingSoft,
            dp(15), active ? colors.goodSoft : anyRuleEnabled && wifi && inside ? colors.goodSoft : colors.waitingSoft));
        if (homeTopProfile != null) {
            homeTopProfile.setText(L("Phone profile · " + AudioProfileController.modeName(audioController.currentMode())));
            homeTopProfile.setTextColor(active ? colors.good : colors.muted);
            homeTopProfile.setBackground(roundRect(active ? colors.goodSoft : colors.surface, dp(14), active ? colors.goodSoft : colors.border));
        }
    }

    private float countdownProgress(long now, long iqamaAt) {
        if (iqamaAt <= now) return 0f;
        long previousAt = 0L;
        LocalDate today = LocalDate.now(ZoneId.of("Africa/Casablanca"));
        for (int offset = -1; offset <= 1; offset++) {
            for (PrayerSchedule.Event event : PrayerSchedule.forMosque(this, today.plusDays(offset), selectedMosque == null ? "tarfaya" : selectedMosque.id)) {
                if (event.iqamaAt < iqamaAt && event.iqamaAt > previousAt) previousAt = event.iqamaAt;
            }
        }
        long interval = previousAt > 0L ? iqamaAt - previousAt : 12L * 60L * 60L * 1000L;
        if (interval <= 0L) interval = 12L * 60L * 60L * 1000L;
        return Math.max(0f, Math.min(1f, (float) (iqamaAt - now) / interval));
    }

    private PrayerPhase prayerPhase(long now) {
        long iqamaAt = testIqamaAt > 0L ? testIqamaAt : 0L;
        if (iqamaAt <= 0L && selectedMosque != null) {
            PrayerSchedule.Event event = PrayerSchedule.currentOrNext(this, now, durationMinutes, selectedMosque.id);
            if (event != null) iqamaAt = event.iqamaAt;
        }
        if (iqamaAt <= 0L) return PrayerPhase.COUNTDOWN;
        if (store != null && store.getLong("released_iqama_at", 0L) == iqamaAt &&
                now < PrayerWindow.restoresAt(iqamaAt, durationMinutes)) return PrayerPhase.COUNTDOWN;
        if (now >= iqamaAt && now < PrayerWindow.restoresAt(iqamaAt, durationMinutes)) return PrayerPhase.PRAYER;
        if (now >= PrayerWindow.silenceStartsAt(iqamaAt) && now < iqamaAt) return PrayerPhase.PRE_IQAMA;
        return PrayerPhase.COUNTDOWN;
    }

    private enum PrayerPhase { COUNTDOWN, PRE_IQAMA, PRAYER }

    private void updateImamPage() {
        if (sessionStatus == null) return;
        sessionStatus.setText(L(active ? "●  SALAT ACTIVE ON THIS PHONE" : "●  NO ACTIVE LOCAL SESSION"));
        sessionStatus.setTextColor(active ? colors.good : colors.muted);
        sessionStatus.setBackground(roundRect(active ? colors.goodSoft : colors.surface, dp(15), active ? colors.goodSoft : colors.border));
        endPrayerButton.setEnabled(active);
        endPrayerButton.setAlpha(active ? 1f : 0.55f);
        localSessionsCount.setText(store.getInt("silence_sessions", 0) + "\n" + L("Silence sessions"));
        localReleaseCount.setText(store.getInt("imam_release_count", 0) + "\n" + L("Imam releases"));
        connectedCount.setText("—");
        attendeeStatus.setText(L("Live attendee data is not connected. The mosque-wide roster and release require the authenticated backend and attendee clients."));
    }

    private boolean effectiveWifiPresent(long now) {
        if (manualWifiOverride) return true;
        if (selectedSsids.isEmpty()) return false;
        if (PrayerAlarmReceiver.isSelectedWifiConnected(this, store)) return true;
        return lastFreshScan > 0 && ssids.stream().anyMatch(selectedSsids::contains) &&
            (active || now - lastFreshScan <= 120_000L);
    }

    private void activateSound(long iqamaAt, long restoreAt) {
        if (!audioController.hasPolicyAccess()) {
            Toast.makeText(this, L("Open Sound access to enable automatic silence."), Toast.LENGTH_LONG).show();
            startActivity(audioController.policyAccessSettingsIntent());
            return;
        }
        if (!audioController.silenceAndSave()) {
            Toast.makeText(this, L("Silent mode could not be applied on this phone."), Toast.LENGTH_LONG).show();
            return;
        }
        active = true;
        activeIqamaAt = iqamaAt;
        activeRestoreAt = restoreAt;
        store.edit().putBoolean("mosque_active", true)
            .putLong("active_iqama_at", activeIqamaAt)
            .putLong("active_restore_at", activeRestoreAt)
            .putInt("silence_sessions", store.getInt("silence_sessions", 0) + 1)
            .commit();
        BackgroundPrayerScheduler.scheduleRestore(this, restoreAt);
        BackgroundPrayerScheduler.scheduleNext(this);
        Toast.makeText(this, L("Silent mode on · previous profile saved"), Toast.LENGTH_SHORT).show();
    }

    private void restoreSound(String reason) {
        if (!active) return;
        boolean imamRelease = reason.toLowerCase(Locale.ROOT).contains("imam");
        boolean salatFinished = imamRelease || (activeRestoreAt > 0L && System.currentTimeMillis() >= activeRestoreAt);
        if (salatFinished) resetAdhkarCounters();
        boolean restored = audioController.restore();
        if (!restored) {
            Toast.makeText(this, L("Restore pending · Sound access is required."), Toast.LENGTH_LONG).show();
            return;
        }
        long releasedIqama = activeIqamaAt;
        active = false;
        activeIqamaAt = 0L;
        activeRestoreAt = 0L;
        SharedPreferences.Editor edit = store.edit().putBoolean("mosque_active", false)
            .remove("active_iqama_at").remove("active_restore_at");
        if (salatFinished) edit.remove("adhkar_reset_at");
        if (imamRelease) {
            edit.putLong("released_iqama_at", releasedIqama)
                .putInt("imam_release_count", store.getInt("imam_release_count", 0) + 1);
            if (!ruleTimeEnabled) edit.putBoolean("released_until_presence_exit", true);
        }
        edit.commit();
        BackgroundPrayerScheduler.cancelRestore(this);
        BackgroundPrayerScheduler.scheduleNext(this);
        Toast.makeText(this, L("Restored " + AudioProfileController.modeName(audioController.currentMode()) + " · " + reason),
            Toast.LENGTH_SHORT).show();
    }

    private void resetAdhkarCounters() {
        for (int i = 0; i < adhkarCounts.length; i++) adhkarCounts[i] = 0;
        Arrays.fill(afterPrayerCounts, 0);
        PrayerAlarmReceiver.resetAdhkar(store);
        updateAfterPrayerCounters();
        showDhikr(adhkarIndex);
    }

    private void refreshAdhkarCounts() {
        boolean changed = false;
        for (int i = 0; i < adhkarCounts.length; i++) {
            int current = clamp(store.getInt("adhkar_count_" + i, 0), 0, ADHKAR_TARGETS[i]);
            if (adhkarCounts[i] != current) {
                adhkarCounts[i] = current;
                changed = true;
            }
        }
        int[] afterPrayerTargets = {3, 1, 33, 33, 33, 1};
        for (int i = 0; i < afterPrayerCounts.length; i++) {
            int current = clamp(store.getInt("after_prayer_count_" + i, 0), 0, afterPrayerTargets[i]);
            if (afterPrayerCounts[i] != current) {
                afterPrayerCounts[i] = current;
                changed = true;
            }
        }
        if (changed) updateAfterPrayerCounters();
        if (changed) showDhikr(adhkarIndex);
    }

    private void updateAfterPrayerCounters() {
        int[] targets = {3, 1, 33, 33, 33, 1};
        for (int i = 0; i < afterPrayerCounters.size(); i++) {
            afterPrayerCounters.get(i).setText(afterPrayerCounts[i] + " / " + targets[i]);
        }
    }

    private void ensureWifiPermissionsAndScan() {
        List<String> missing = new ArrayList<>();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED)
            missing.add(Manifest.permission.ACCESS_FINE_LOCATION);
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this, Manifest.permission.NEARBY_WIFI_DEVICES) != PackageManager.PERMISSION_GRANTED)
            missing.add(Manifest.permission.NEARBY_WIFI_DEVICES);
        if (!missing.isEmpty()) permissionRequest.launch(missing.toArray(new String[0]));
        else scanWifi(false);
    }

    private boolean hasWifiPermissions() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void scanWifi(boolean showToast) {
        LocationManager manager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        boolean locationOn = manager != null && (Build.VERSION.SDK_INT >= 28 ? manager.isLocationEnabled() :
            manager.isProviderEnabled(LocationManager.GPS_PROVIDER) || manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER));
        if (!locationOn) {
            if (wifiScanInfo != null) wifiScanInfo.setText(L("Turn on Android Location, then refresh again."));
            return;
        }
        if (wifiScanInfo != null) wifiScanInfo.setText(L("Scanning visible networks…"));
        wifiScanner.requestScan((found, fresh) -> runOnUiThread(() -> {
            wifiNetworks.clear();
            wifiNetworks.addAll(found);
            ssids.clear();
            for (WifiScanner.Network network : found) ssids.add(network.ssid);
            if (fresh) lastFreshScan = System.currentTimeMillis();
            refreshWifiSelectionLabel();
            if (wifiScanInfo != null) wifiScanInfo.setText(L((fresh ? "Fresh scan" : "Cached / throttled scan") + " · " + found.size() + " networks · " +
                new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date())));
            evaluateState();
            if (showToast) Toast.makeText(this, L("Wi-Fi list refreshed"), Toast.LENGTH_SHORT).show();
        }));
    }

    private void showWifiPicker() {
        if (wifiNetworks.isEmpty()) {
            Toast.makeText(this, L("Refresh networks to choose an SSID"), Toast.LENGTH_SHORT).show();
            return;
        }
        Set<String> pendingSelection = new LinkedHashSet<>(selectedSsids);
        LinearLayout list = column();
        applyAppDirection(list);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(list);
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle(L("Select mosque Wi-Fi networks"))
            .setView(scroll).setPositiveButton(L("Save networks"), null).setNegativeButton(L("Cancel"), null).create();
        for (WifiScanner.Network network : wifiNetworks) {
            LinearLayout option = row();
            option.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            option.setGravity(Gravity.CENTER_VERTICAL);
            option.setPadding(dp(12), dp(7), dp(12), dp(7));
            option.setBackground(rippleBackground(pendingSelection.contains(network.ssid) ? colors.goodSoft : colors.surface, dp(15), colors.border));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(72));
            params.bottomMargin = dp(6);
            SignalBarsView bars = new SignalBarsView(this);
            bars.setSignal(network.signalPercent);
            LinearLayout.LayoutParams barsParams = new LinearLayout.LayoutParams(dp(38), dp(30));
            barsParams.setMarginEnd(dp(9));
            option.addView(bars, barsParams);
            LinearLayout details = column();
            details.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
            details.addView(textRaw(network.ssid, 14, colors.text, true));
            details.addView(textRaw(pendingSelection.contains(network.ssid) ? L("Selected") : L("Tap to add"), 11, colors.muted, false));
            option.addView(details, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
            LinearLayout strength = column();
            strength.setGravity(Gravity.CENTER_VERTICAL | Gravity.END);
            strength.setMinimumWidth(dp(94));
            TextView percent = textRaw(network.signalPercent + "%", 14, colors.text, true);
            percent.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            TextView rssi = textRaw(network.rssiDbm + " dBm", 11, colors.muted, false);
            rssi.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            strength.addView(percent);
            strength.addView(rssi);
            option.addView(strength, new LinearLayout.LayoutParams(dp(94), ViewGroup.LayoutParams.MATCH_PARENT));
            Runnable refreshRow = () -> {
                boolean chosen = pendingSelection.contains(network.ssid);
                details.getChildAt(1).setVisibility(View.VISIBLE);
                ((TextView) details.getChildAt(1)).setText(L(chosen ? "Selected" : "Tap to add"));
                option.setBackground(rippleBackground(chosen ? colors.goodSoft : colors.surface, dp(15), colors.border));
            };
            option.setOnClickListener(v -> {
                if (!pendingSelection.add(network.ssid)) pendingSelection.remove(network.ssid);
                refreshRow.run();
            });
            list.addView(option, params);
        }
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            selectedSsids.clear();
            selectedSsids.addAll(pendingSelection);
            selectedSsid = String.join(", ", selectedSsids);
            WifiProfileStore.save(store, selectedMosque.id, selectedSsids);
            refreshWifiSelectionLabel();
            BackgroundPrayerScheduler.scheduleNext(this);
            evaluateState();
            dialog.dismiss();
        });
        styleBottomDialog(dialog, false);
    }

    private void refreshWifiSelectionLabel() {
        if (ssidSelector == null) return;
        String label = selectedSsids.isEmpty()
            ? (ssids.isEmpty() ? "Refresh networks to choose an SSID" : "Choose one or more networks")
            : String.join(", ", selectedSsids);
        ssidSelector.setText(L(label) + "     \u2304");
    }

    private void ensureLocationForGeofence() {
        if (!ensureLocationPermissions()) return;
        locationInfo.setText(L("Setting geofence at current location…"));
        geofenceManager.armAtCurrentLocation(geofenceRadiusMetres, (ok, message) -> runOnUiThread(() -> {
            if (ok) {
                store.edit().putString("geofence_mode", "current").putString("geofence_mosque_id", selectedMosque.id)
                    .putBoolean(GeofenceReceiver.KEY_INSIDE, true).apply();
                mapCenterLatitude = store.getLong("geofence_lat_e6", 0L) / 1_000_000d;
                mapCenterLongitude = store.getLong("geofence_lon_e6", 0L) / 1_000_000d;
                updateGeofenceMapCenter();
            }
            locationInfo.setText(L(message));
            evaluateState();
            Toast.makeText(this, L(ok ? "Location and geofence refreshed" : message), Toast.LENGTH_LONG).show();
        }));
    }

    private void refreshLocationOnly() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionRequest.launch(new String[]{Manifest.permission.ACCESS_FINE_LOCATION});
            return;
        }
        if (locationInfo != null) locationInfo.setText(L("Refreshing current location…"));
        geofenceManager.refreshGeofencePresence((ok, message) -> runOnUiThread(() -> {
            if (ok && store.getBoolean("reconcile_geofence_presence", false))
                store.edit().putBoolean("reconcile_geofence_presence", false).apply();
            if (locationInfo != null) locationInfo.setText(L(message));
            evaluateState();
            if (!ok) Toast.makeText(this, L(message), Toast.LENGTH_LONG).show();
        }));
    }

    private void ensureSelectedMosqueGeofence() {
        if (!ensureLocationPermissions()) return;
        geofenceManager.armAtCoordinates(mapCenterLatitude, mapCenterLongitude, geofenceRadiusMetres,
            selectedMosque.name, (ok, message) -> runOnUiThread(() -> {
                if (ok) {
                    selectedMosque.latitude = mapCenterLatitude;
                    selectedMosque.longitude = mapCenterLongitude;
                    saveCustomMosques();
                    store.edit().putString("geofence_mode", "mosque").putString("geofence_mosque_id", selectedMosque.id).apply();
                }
                locationInfo.setText(L(message));
                Toast.makeText(this, L(message), Toast.LENGTH_LONG).show();
            }));
    }

    private WebView createGeofenceMap() {
        WebView map = new WebView(this);
        map.setBackgroundColor(colors.surface);
        map.getSettings().setJavaScriptEnabled(true);
        map.getSettings().setDomStorageEnabled(false);
        map.getSettings().setCacheMode(android.webkit.WebSettings.LOAD_DEFAULT);
        map.getSettings().setUserAgentString("MosqueAutoSilent/1.0.0 (Android WebView)");
        map.addJavascriptInterface(new Object() {
            @JavascriptInterface public void centerChanged(double latitude, double longitude) {
                if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) return;
                runOnUiThread(() -> {
                    mapCenterLatitude = latitude;
                    mapCenterLongitude = longitude;
                    if (mapCenterLabel != null) mapCenterLabel.setText(L("Map center · " + String.format(Locale.getDefault(), "%.5f, %.5f", latitude, longitude)));
                });
            }
        }, "MosqueMap");
        map.setWebViewClient(new WebViewClient());
        String html = "<!doctype html><html><head><meta name='viewport' content='width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no'>"
            + "<link rel='stylesheet' href='https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'/><style>html,body,#map{height:100%;margin:0;background:#0b3028} .leaflet-control-attribution{font-size:9px!important}</style>"
            + "<script src='https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'></script></head><body><div id='map'></div><script>"
            + "const center=[" + mapCenterLatitude + "," + mapCenterLongitude + "];const map=L.map('map',{zoomControl:true,maxZoom:19}).setView(center,18);"
            + "L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png',{maxZoom:19,attribution:'© OpenStreetMap contributors'}).addTo(map);"
            + "const marker=L.marker(center,{draggable:false}).addTo(map);const fence=L.circle(center,{radius:" + geofenceRadiusMetres + ",color:'#60d7b0',fillColor:'#60d7b0',fillOpacity:0.18,weight:3}).addTo(map);"
            + "map.on('click',e=>{const c=e.latlng;marker.setLatLng(c);fence.setLatLng(c);MosqueMap.centerChanged(c.lat,c.lng)});"
            + "window.setFenceRadius=r=>fence.setRadius(r);window.setMapCenter=(lat,lon)=>{const c=[lat,lon];map.setView(c,18);marker.setLatLng(c);fence.setLatLng(c)};"
            + "</script></body></html>";
        map.loadDataWithBaseURL("https://mosqueautosilent.local/", html, "text/html", "UTF-8", null);
        return map;
    }

    private void ensureGeofenceMap() {
        if (geofenceMap != null || geofenceMapContainer == null) return;
        try {
            geofenceMap = createGeofenceMap();
            geofenceMapContainer.addView(geofenceMap, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } catch (RuntimeException error) {
            android.util.Log.e("MosqueAutoSilent", "Unable to initialize setup map", error);
            TextView fallback = text("Map unavailable. The saved geofence remains usable.", 12, colors.muted, false);
            fallback.setGravity(Gravity.CENTER);
            geofenceMapContainer.addView(fallback, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
    }

    private void updateGeofenceMapCircle() {
        if (geofenceMap != null) geofenceMap.evaluateJavascript("if(window.setFenceRadius)window.setFenceRadius(" + geofenceRadiusMetres + ")", null);
    }

    private void updateGeofenceMapCenter() {
        if (geofenceMap != null) geofenceMap.evaluateJavascript("if(window.setMapCenter)window.setMapCenter(" + mapCenterLatitude + "," + mapCenterLongitude + ")", null);
        if (mapCenterLabel != null) mapCenterLabel.setText(L("Map center · " + String.format(Locale.getDefault(), "%.5f, %.5f", mapCenterLatitude, mapCenterLongitude)));
    }

    private boolean ensureLocationPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionRequest.launch(new String[]{Manifest.permission.ACCESS_FINE_LOCATION});
            return false;
        }
        if (Build.VERSION.SDK_INT >= 29 && ContextCompat.checkSelfPermission(this,
            Manifest.permission.ACCESS_BACKGROUND_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            new AlertDialog.Builder(this).setTitle(L("Allow background location"))
                .setMessage(L("Choose Allow all the time in app location settings so geofence enter and exit events can arrive while the app is closed."))
                .setPositiveButton(L("Open app settings"), (dialog, which) -> startActivity(new Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse("package:" + getPackageName()))))
                .setNegativeButton(L("Cancel"), null).show();
            return false;
        }
        return true;
    }

    private void setTestIqama(long delayMs) {
        testIqamaAt = System.currentTimeMillis() + delayMs;
        store.edit().putLong("test_iqama_at", testIqamaAt).remove("released_iqama_at").apply();
        schedulePrayerAlarms();
        evaluateState();
    }

    private void schedulePrayerAlarms() {
        BackgroundPrayerScheduler.scheduleNext(this);
    }

    private long nextFutureIqama(long now) {
        if (testIqamaAt > now) return testIqamaAt;
        PrayerSchedule.Event event = nextFutureEvent(now);
        return event == null ? 0L : event.iqamaAt;
    }

    private PrayerSchedule.Event nextFutureEvent(long now) {
        if (!hasPrayerCalendar(selectedMosque)) return null;
        for (PrayerSchedule.Event event : PrayerSchedule.nextTwoDays(this, LocalDate.now(ZoneId.of("Africa/Casablanca")), selectedMosque.id))
            if (event.iqamaAt > now) return event;
        return null;
    }

    private void showPage(int index) {
        if (pageContainer == null) return;
        for (int i = 0; i < pageContainer.getChildCount(); i++)
            pageContainer.getChildAt(i).setVisibility(i == index ? View.VISIBLE : View.GONE);
        if (index == PAGE_SETUP) ensureGeofenceMap();
    }

    private void showAndSelectPage(int index) {
        if (index < PAGE_HOME || index > PAGE_MORE || navigationTabs == null) return;
        selectedPage = index;
        store.edit().putInt("selected_page", selectedPage).apply();
        for (int i = 0; i < navigationTabs.length; i++) {
            navigationTabs[i].setTextColor(i == index ? colors.onPrimary : colors.muted);
            navigationTabs[i].setBackground(roundRect(i == index ? colors.primaryAction : colors.surface, dp(14),
                i == index ? colors.primaryAction : colors.surface));
        }
        showPage(index);
    }

    private void refreshPage(int page) {
        if (page == PAGE_HOME || page == PAGE_SETUP) {
            if (hasWifiPermissions()) scanWifi(false);
            refreshLocationOnly();
        } else if (page == PAGE_SCHEDULE) {
            refreshScheduleRows();
            schedulePrayerAlarms();
        } else {
            evaluateState();
            if (page == PAGE_SETUP && !isBuiltInLanguage(appLanguageCode)) prepareTranslationModel();
        }
    }

    private SwitchCompat addRuleSwitch(LinearLayout parent, String label, boolean checked, Consumer<Boolean> change) {
        SwitchCompat control = new SwitchCompat(this);
        control.setText(L(label));
        control.setTextColor(colors.text);
        control.setChecked(checked);
        control.setOnCheckedChangeListener((button, value) -> change.accept(value));
        parent.addView(control);
        return control;
    }

    private void addPageTitle(LinearLayout page, String title, String subtitle) {
        page.addView(text(title, 23, colors.text, true));
        page.addView(text(subtitle, 12, colors.muted, false));
        addSpace(page, 10);
    }

    private void refreshAlarmAccessUi() {
        if (alarmAccessStatus == null || alarmAccessButton == null) return;
        AlarmManager manager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        boolean allowed = Build.VERSION.SDK_INT < 31 || (manager != null && manager.canScheduleExactAlarms());
        alarmAccessStatus.setText(L(allowed ? "Precise prayer alarms are enabled." :
            "Android may delay prayer automation until precise alarm access is granted."));
        alarmAccessButton.setText(L(allowed ? "Open alarm access settings" : "Enable precise background timing"));
    }

    private void applyAppDirection(View view) {
        boolean rtl = "ar".equals(appLanguageCode) || "fa".equals(appLanguageCode) ||
            "he".equals(appLanguageCode) || "ur".equals(appLanguageCode);
        view.setLayoutDirection(rtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
    }

    private TextView selector(String value) {
        return selectorRaw(L(value));
    }

    private TextView selectorRaw(String value) {
        TextView field = textRaw(value, 14, colors.text, true);
        field.setText(value + "     \u2304");
        field.setSingleLine(true);
        field.setEllipsize(android.text.TextUtils.TruncateAt.END);
        field.setPaddingRelative(dp(15), dp(12), dp(15), dp(12));
        field.setMinHeight(dp(52));
        field.setBackground(rippleBackground(colors.surface, dp(15), colors.border));
        return field;
    }

    private void showChoiceDialog(String title, List<String> options, String selected,
                                  boolean searchable, boolean translateOptions, Consumer<String> onSelected) {
        LinearLayout content = column();
        applyAppDirection(content);
        content.setPadding(dp(18), dp(18), dp(18), dp(12));
        TextView heading = text(title, 20, colors.text, true);
        heading.setPadding(dp(3), dp(5), dp(3), dp(12));
        content.addView(heading);
        EditText search = null;
        if (searchable) {
            search = new EditText(this);
            search.setSingleLine(true);
            search.setTextSize(15);
            search.setHint(L("Search"));
            search.setPadding(dp(14), dp(7), dp(14), dp(7));
            search.setBackground(roundRect(colors.background, dp(14), colors.border));
            content.addView(search, matchWrap());
        }
        final EditText searchInput = search;
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        LinearLayout choices = column();
        scroll.addView(choices);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            searchable ? dp(410) : ViewGroup.LayoutParams.WRAP_CONTENT);
        scrollParams.topMargin = dp(10);
        content.addView(scroll, scrollParams);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(content).create();
        Runnable refresh = () -> {
            choices.removeAllViews();
            String filter = searchInput == null ? "" : searchInput.getText().toString().trim().toLowerCase(Locale.ROOT);
            int shown = 0;
            for (String option : options) {
                String visible = translateOptions ? L(option) : option;
                if (!filter.isEmpty() && !visible.toLowerCase(Locale.ROOT).contains(filter)) continue;
                TextView item = textRaw(visible, 15, colors.text, visible.equals(selected));
                item.setPaddingRelative(dp(15), dp(10), dp(15), dp(10));
                item.setMinHeight(dp(52));
                item.setBackground(rippleBackground(visible.equals(selected) ? colors.goodSoft : colors.surface, dp(14), colors.border));
                LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
                rowParams.bottomMargin = dp(5);
                item.setOnClickListener(v -> {
                    onSelected.accept(option);
                    dialog.dismiss();
                });
                choices.addView(item, rowParams);
                shown++;
            }
            if (shown == 0) choices.addView(text("No matches", 13, colors.muted, false));
        };
        refresh.run();
        if (searchInput != null) {
            searchInput.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) { refresh.run(); }
                @Override public void afterTextChanged(Editable s) {}
            });
        }
        dialog.show();
        styleBottomDialog(dialog, searchable);
    }

    private void styleBottomDialog(AlertDialog dialog, boolean expanded) {
        if (dialog.getWindow() == null) return;
        dialog.getWindow().setBackgroundDrawable(roundRect(colors.surface, dp(26), colors.border));
        dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
        params.dimAmount = 0.34f;
        params.gravity = Gravity.BOTTOM;
        params.y = dp(8);
        int width = getResources().getDisplayMetrics().widthPixels - dp(20);
        params.width = width;
        params.height = expanded ? Math.min((int) (getResources().getDisplayMetrics().heightPixels * 0.82f), dp(680))
            : WindowManager.LayoutParams.WRAP_CONTENT;
        dialog.getWindow().setAttributes(params);
    }

    private RippleDrawable rippleBackground(int fill, int radius, int stroke) {
        int ripple = Color.argb(38, Color.red(colors.primaryAction), Color.green(colors.primaryAction), Color.blue(colors.primaryAction));
        return new RippleDrawable(ColorStateList.valueOf(ripple), roundRect(fill, radius, stroke),
            roundRect(Color.WHITE, radius, Color.WHITE));
    }

    private final class SignalBarsView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int signal = 0;
        SignalBarsView(Context context) { super(context); }
        void setSignal(int percent) { signal = clamp(percent, 0, 100); invalidate(); }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int color = signal >= 67 ? colors.good : signal >= 34 ? colors.waiting : colors.bad;
            float width = getWidth();
            float height = getHeight();
            float gap = width * 0.08f;
            float barWidth = (width - gap * 3) / 4f;
            for (int i = 0; i < 4; i++) {
                float barHeight = height * (0.28f + i * 0.22f);
                float left = i * (barWidth + gap);
                paint.setColor(signal >= (i + 1) * 25 ? color : colors.border);
                canvas.drawRoundRect(left, height - barHeight, left + barWidth, height, barWidth / 2f, barWidth / 2f, paint);
            }
        }
    }

    private final class IqamaCountdownView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF circle = new RectF();
        private float progress = 0f;

        IqamaCountdownView(Context context) { super(context); }

        void setProgress(float value) {
            float next = Math.max(0f, Math.min(1f, value));
            if (Math.abs(progress - next) > 0.001f) {
                progress = next;
                invalidate();
            }
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float size = Math.min(getWidth(), getHeight());
            float cx = getWidth() * 0.5f;
            float cy = getHeight() * 0.5f;
            float radius = size * 0.435f;

            paint.setStyle(Paint.Style.FILL);
            paint.setShader(new RadialGradient(cx, cy, radius * 1.12f,
                new int[]{colors.hero, colors.background}, null, Shader.TileMode.CLAMP));
            canvas.drawCircle(cx, cy, radius * 1.12f, paint);
            paint.setShader(null);

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1));
            paint.setColor(Color.argb(isNightMode() ? 42 : 32, Color.red(colors.good), Color.green(colors.good), Color.blue(colors.good)));
            canvas.drawCircle(cx, cy, radius * 1.22f, paint);
            canvas.drawCircle(cx, cy, radius * 1.14f, paint);
            canvas.drawOval(new RectF(cx - radius * 1.25f, cy - radius * 0.55f,
                cx + radius * 1.25f, cy + radius * 0.55f), paint);
            canvas.drawOval(new RectF(cx - radius * 0.55f, cy - radius * 1.25f,
                cx + radius * 0.55f, cy + radius * 1.25f), paint);

            for (int i = 0; i < 48; i++) {
                if (i % 4 != 0) continue;
                double angle = Math.toRadians(i * 7.5 - 90);
                float inner = radius * 1.04f;
                float outer = radius * (i % 12 == 0 ? 1.12f : 1.08f);
                paint.setStrokeWidth(dp(i % 12 == 0 ? 1.3f : 0.8f));
                canvas.drawLine(cx + (float) Math.cos(angle) * inner, cy + (float) Math.sin(angle) * inner,
                    cx + (float) Math.cos(angle) * outer, cy + (float) Math.sin(angle) * outer, paint);
            }

            paint.setColor(Color.argb(isNightMode() ? 25 : 20, 131, 226, 187));
            paint.setStrokeWidth(dp(1));
            canvas.drawCircle(cx, cy, radius, paint);
            circle.set(cx - radius, cy - radius, cx + radius, cy + radius);
            paint.setStrokeWidth(dp(9));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(isNightMode() ? Color.rgb(22, 72, 61) : Color.rgb(218, 235, 225));
            canvas.drawArc(circle, -90f, 360f, false, paint);
            if (progress > 0f) {
                paint.setShader(new SweepGradient(cx, cy,
                    new int[]{colors.phaseAccent, colors.phaseAccent, colors.phaseAccent, colors.phaseAccent},
                    new float[]{0f, 0.36f, 0.72f, 1f}));
                canvas.save();
                canvas.rotate(-90f, cx, cy);
                canvas.drawArc(circle, 0f, progress * 360f, false, paint);
                canvas.restore();
                paint.setShader(null);
                double endAngle = Math.toRadians(-90f + progress * 360f);
                float endX = cx + (float) Math.cos(endAngle) * radius;
                float endY = cy + (float) Math.sin(endAngle) * radius;
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(colors.phaseAccent);
                canvas.drawCircle(endX, endY, dp(5), paint);
            }

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.BUTT);
            paint.setStrokeWidth(dp(1));
            paint.setColor(Color.argb(isNightMode() ? 65 : 45, Color.red(colors.border), Color.green(colors.border), Color.blue(colors.border)));
            canvas.drawCircle(cx, cy, radius * 0.87f, paint);

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.argb(isNightMode() ? 130 : 95, Color.red(colors.green), Color.green(colors.green), Color.blue(colors.green)));
            drawOrbitStar(canvas, cx - radius * 1.08f, cy - radius * 0.58f, dp(3));
            drawOrbitStar(canvas, cx + radius * 1.07f, cy + radius * 0.47f, dp(3));
            drawOrbitStar(canvas, cx + radius * 0.77f, cy - radius * 0.91f, dp(2));
            canvas.drawCircle(cx - radius * 0.92f, cy + radius * 0.72f, dp(2), paint);
            canvas.drawCircle(cx + radius * 0.96f, cy - radius * 0.18f, dp(2), paint);
        }

        private void drawOrbitStar(Canvas canvas, float x, float y, float radius) {
            Path star = new Path();
            for (int i = 0; i < 8; i++) {
                double angle = Math.toRadians(i * 45 - 90);
                float r = i % 2 == 0 ? radius : radius * 0.28f;
                float px = x + (float) Math.cos(angle) * r;
                float py = y + (float) Math.sin(angle) * r;
                if (i == 0) star.moveTo(px, py); else star.lineTo(px, py);
            }
            star.close();
            canvas.drawPath(star, paint);
        }
    }

    private final class AtmosphereDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final UiPalette palette;
        private final boolean dark;

        AtmosphereDrawable(UiPalette palette, boolean dark) {
            this.palette = palette;
            this.dark = dark;
        }

        @Override public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float width = bounds.width();
            float height = bounds.height();
            if (width <= 0 || height <= 0) return;
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(new LinearGradient(0, 0, width * 0.8f, height,
                dark ? new int[]{Color.rgb(5, 25, 21), Color.rgb(10, 48, 39), Color.rgb(5, 27, 22)} :
                    new int[]{Color.rgb(246, 251, 247), Color.rgb(229, 242, 233), Color.rgb(241, 248, 242)},
                null, Shader.TileMode.CLAMP));
            canvas.drawRect(bounds, paint);
            paint.setShader(new RadialGradient(width * 0.52f, height * 0.39f, width * 0.74f,
                new int[]{dark ? Color.argb(60, 40, 151, 111) : Color.argb(24, 36, 140, 103), palette.background},
                null, Shader.TileMode.CLAMP));
            canvas.drawRect(bounds, paint);
            paint.setShader(null);

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(0.8f));
            paint.setColor(Color.argb(dark ? 18 : 22, Color.red(palette.green), Color.green(palette.green), Color.blue(palette.green)));
            float cx = width * 0.52f;
            float cy = height * 0.43f;
            for (int i = 1; i <= 4; i++) {
                float rx = width * (0.22f + 0.17f * i);
                float ry = rx * 0.66f;
                canvas.drawOval(new RectF(cx - rx, cy - ry, cx + rx, cy + ry), paint);
            }
            canvas.drawLine(0, cy, width, cy, paint);
            canvas.drawLine(cx, 0, cx, height, paint);
            canvas.drawLine(width * 0.08f, height * 0.13f, width * 0.92f, height * 0.83f, paint);
            canvas.drawLine(width * 0.91f, height * 0.15f, width * 0.09f, height * 0.81f, paint);

            paint.setColor(Color.argb(dark ? 21 : 28, Color.red(palette.green), Color.green(palette.green), Color.blue(palette.green)));
            float stepX = width / 3.15f;
            float stepY = height / 5.1f;
            for (int row = 0; row < 6; row++) {
                for (int col = 0; col < 4; col++) {
                    float x = col * stepX + (row % 2 == 0 ? 0 : stepX * 0.5f);
                    float y = row * stepY;
                    if (x < width + dp(8)) drawZellijStar(canvas, x, y, dp(15));
                }
            }
            paint.setStyle(Paint.Style.FILL);
        }

        private void drawZellijStar(Canvas canvas, float x, float y, float radius) {
            Path star = new Path();
            for (int i = 0; i < 16; i++) {
                double angle = Math.toRadians(i * 22.5 - 90);
                float r = i % 2 == 0 ? radius : radius * 0.54f;
                float px = x + (float) Math.cos(angle) * r;
                float py = y + (float) Math.sin(angle) * r;
                if (i == 0) star.moveTo(px, py); else star.lineTo(px, py);
            }
            star.close();
            canvas.drawPath(star, paint);
            canvas.drawCircle(x, y, radius * 0.2f, paint);
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); invalidateSelf(); }
        @Override public void setColorFilter(ColorFilter colorFilter) { paint.setColorFilter(colorFilter); invalidateSelf(); }
        @Override public int getOpacity() { return PixelFormat.OPAQUE; }
    }

    private FrameLayout signalCard(String title, String status, String detail, int tint, int background, boolean wifi) {
        FrameLayout card = new FrameLayout(this);
        TextView label = text(title + "\n" + status + "\n" + detail, 11, tint, true);
        label.setGravity(Gravity.CENTER_VERTICAL);
        label.setPaddingRelative(dp(44), dp(11), dp(45), dp(11));
        label.setBackground(roundRect(background, dp(19), background));
        if (wifi) homeWifiStatus = label; else homeGeoStatus = label;
        card.addView(label, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        ImageView statusIcon = new ImageView(this);
        statusIcon.setImageResource(wifi ? R.drawable.ic_wifi : R.drawable.ic_location);
        statusIcon.setColorFilter(tint);
        if (wifi) homeWifiIcon = statusIcon; else homeGeoIcon = statusIcon;
        FrameLayout.LayoutParams statusIconParams = new FrameLayout.LayoutParams(dp(25), dp(25), Gravity.START | Gravity.TOP);
        statusIconParams.setMarginStart(dp(11));
        statusIconParams.topMargin = dp(12);
        card.addView(statusIcon, statusIconParams);
        if (wifi) {
            homeWifiSignalBars = new SignalBarsView(this);
            FrameLayout.LayoutParams barsParams = new FrameLayout.LayoutParams(dp(35), dp(23), Gravity.END | Gravity.BOTTOM);
            barsParams.setMarginEnd(dp(9));
            barsParams.bottomMargin = dp(8);
            card.addView(homeWifiSignalBars, barsParams);
        }

        ImageButton refresh = new ImageButton(this);
        refresh.setImageResource(R.drawable.ic_refresh);
        refresh.setColorFilter(colors.onPrimary);
        refresh.setContentDescription(L(wifi ? "Refresh Wi-Fi networks" : "Refresh geofence"));
        refresh.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        refresh.setPadding(dp(7), dp(7), dp(7), dp(7));
        refresh.setElevation(dp(2));
        refresh.setBackground(new RippleDrawable(ColorStateList.valueOf(0x44FFFFFF),
            roundRect(colors.primaryAction, dp(12), colors.primaryAction), roundRect(Color.WHITE, dp(12), Color.WHITE)));
        FrameLayout.LayoutParams iconParams = new FrameLayout.LayoutParams(dp(40), dp(40), Gravity.END | Gravity.TOP);
        iconParams.topMargin = dp(7);
        iconParams.setMarginEnd(dp(7));
        card.addView(refresh, iconParams);
        refresh.setOnClickListener(v -> {
            v.animate().rotationBy(180f).setDuration(260L).start();
            if (wifi) ensureWifiPermissionsAndScan();
            else refreshGeofenceFromHome();
        });
        return card;
    }

    private void refreshGeofenceFromHome() {
        if ("current".equals(store.getString("geofence_mode", "mosque"))) ensureLocationForGeofence();
        else ensureSelectedMosqueGeofence();
    }

    private TextView statusPill(String value, int foreground, int background) {
        TextView pill = text(value, 12, foreground, true);
        pill.setPadding(dp(13), dp(9), dp(13), dp(9));
        pill.setBackground(roundRect(background, dp(15), background));
        return pill;
    }

    private void addLegend(LinearLayout page) {
        LinearLayout legend = row();
        legend.addView(legendItem("Ready", colors.good));
        legend.addView(legendItem("Waiting", colors.waiting));
        legend.addView(legendItem("Not detected", colors.bad));
        page.addView(legend);
    }

    private TextView legendItem(String label, int color) {
        TextView item = text("●  " + label, 10, color, true);
        item.setPadding(0, 0, dp(10), 0);
        return item;
    }

    private TextView metricCard(String count, String label) {
        TextView view = text(count + "\n" + label, 14, colors.text, true);
        view.setGravity(Gravity.CENTER_VERTICAL);
        view.setPadding(dp(13), dp(12), dp(10), dp(12));
        view.setBackground(roundRect(colors.surface, dp(17), colors.border));
        return view;
    }

    private LinearLayout card() {
        LinearLayout card = column();
        card.setPadding(dp(15), dp(14), dp(15), dp(14));
        card.setBackground(roundRect(colors.surface, dp(20), colors.border));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(2);
        card.setLayoutParams(params);
        return card;
    }

    private Button button(String label, boolean primary) {
        Button button = new Button(this);
        button.setText(L(label));
        button.setAllCaps(false);
        button.setTextSize(13);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setIncludeFontPadding(true);
        button.setLineSpacing(dp(2), 1.0f);
        button.setSingleLine(false);
        button.setMaxLines(2);
        button.setGravity(Gravity.CENTER);
        button.setTextColor(primary ? colors.onPrimary : colors.primaryAction);
        button.setBackground(roundRect(primary ? colors.primaryAction : colors.buttonSoft, dp(15),
            primary ? colors.primaryAction : colors.buttonSoft));
        button.setPaddingRelative(dp(12), dp(5), dp(12), dp(5));
        button.setMinHeight(dp(48));
        return button;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        return textRaw(L(value), size, color, bold);
    }

    private TextView textRaw(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        view.setGravity(Gravity.CENTER_VERTICAL);
        view.setIncludeFontPadding(true);
        view.setLineSpacing(dp(2), 1.0f);
        view.setPadding(dp(3), dp(6), dp(3), dp(6));
        return view;
    }

    private void addSection(LinearLayout page, String title) {
        TextView section = text(title, 10, colors.muted, true);
        section.setPadding(dp(3), dp(14), 0, dp(6));
        page.addView(section);
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private LinearLayout row() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        return layout;
    }

    private LinearLayout.LayoutParams matchWrap() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(8);
        return params;
    }

    private GradientDrawable roundRect(int fill, int radius, int stroke) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fill);
        drawable.setCornerRadius(radius);
        if (fill != stroke) drawable.setStroke(dp(1), stroke);
        return drawable;
    }

    private void addSpace(LinearLayout parent, int height) {
        parent.addView(new View(this), new LinearLayout.LayoutParams(1, dp(height)));
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private static boolean isKnownLanguage(String code) {
        for (String supported : LANGUAGE_CODES) if (supported.equals(code)) return true;
        return false;
    }

    private static boolean isBuiltInLanguage(String code) {
        return "en".equals(code) || "ar".equals(code) || "fr".equals(code);
    }

    private void loadTranslationCache() {
        try {
            JSONObject saved = new JSONObject(store.getString("translation_cache_" + appLanguageCode, "{}"));
            java.util.Iterator<String> keys = saved.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                translationCache.put(key, saved.optString(key, key));
            }
        } catch (Exception ignored) { }
    }

    private void prepareTranslationModel() {
        TranslatorOptions options = new TranslatorOptions.Builder()
            .setSourceLanguage("en")
            .setTargetLanguage(appLanguageCode)
            .build();
        translator = Translation.getClient(options);
        DownloadConditions wifiOnly = new DownloadConditions.Builder().requireWifi().build();
        translator.downloadModelIfNeeded(wifiOnly)
            .addOnSuccessListener(unused -> {
                translationReady = true;
                store.edit().putBoolean("translation_model_ready_" + appLanguageCode, true).apply();
                translateNext();
                if (translationInfo != null) translationInfo.setText(L("On-device translation is ready. Translation text is generated on this phone."));
            })
            .addOnFailureListener(error -> {
                translationReady = false;
                if (translationInfo != null) translationInfo.setText(L("Language model needs Wi-Fi. English remains available until the download succeeds."));
                Toast.makeText(this, L("Connect to Wi-Fi to download the language model. English remains available."), Toast.LENGTH_LONG).show();
            });
    }

    private void enqueueTranslation(String source) {
        if (source == null || source.isEmpty() || translationCache.containsKey(source) || failedTranslations.contains(source) || !queuedTranslations.add(source)) return;
        handler.removeCallbacks(translationRefresh);
        translationQueue.add(source);
        if (translationReady) translateNext();
    }

    private void translateNext() {
        if (!translationReady || translator == null || translating) return;
        String source = translationQueue.poll();
        if (source == null) {
            handler.removeCallbacks(translationRefresh);
            if (translationChanged) handler.postDelayed(translationRefresh, 150L);
            return;
        }
        translating = true;
        translator.translate(source)
            .addOnSuccessListener(result -> {
                translationCache.put(source, result);
                translationChanged = true;
                try {
                    JSONObject saved = new JSONObject();
                    for (Map.Entry<String, String> entry : translationCache.entrySet()) saved.put(entry.getKey(), entry.getValue());
                    store.edit().putString("translation_cache_" + appLanguageCode, saved.toString()).apply();
                } catch (Exception ignored) { }
                translating = false;
                translateNext();
            })
            .addOnFailureListener(error -> {
                translating = false;
                queuedTranslations.remove(source);
                failedTranslations.add(source);
                translateNext();
            });
    }

    /** English, Arabic and French are bundled. Other additional languages use on-device ML Kit. */
    private String L(String value) {
        if (value == null || "en".equals(appLanguageCode)) return value;
        if ("fr".equals(appLanguageCode)) return french(value);
        if (!"ar".equals(appLanguageCode)) {
            if (value.startsWith("Next Iqama · ")) {
                String details = value.substring("Next Iqama · ".length());
                int separator = details.indexOf(" · ");
                return L("Next Iqama") + " · " + (separator < 0 ? details : L(details.substring(0, separator)) + " · " + details.substring(separator + 3));
            }
            if (value.startsWith("Test Iqama · ")) return L("Test Iqama") + " · " + value.substring("Test Iqama · ".length());
            if (value.startsWith("Adhan ")) return L("Adhan") + " " + value.substring("Adhan ".length());
            if (value.startsWith("Iqama +")) return L("Iqama after") + " " + value.substring("Iqama +".length());
            if (value.startsWith("Geofence radius · ")) return L("Geofence radius") + " · " + value.substring("Geofence radius · ".length());
            if (value.startsWith("Restore · ") && value.endsWith(" minutes after Iqama")) {
                String minutes = value.substring("Restore · ".length(), value.length() - " minutes after Iqama".length());
                return L("Restore") + " · " + minutes + " " + L("minutes after Iqama");
            }
            if (value.startsWith("Current location · ")) return L("Current location") + " · " + value.substring("Current location · ".length());
            String cached = translationCache.get(value);
            if (cached != null) return cached;
            enqueueTranslation(value);
            return value;
        }
        if (value.endsWith(" m radius")) return value.substring(0, value.length() - " m radius".length()) + " م نصف قطر";
        if (value.startsWith("Restored ")) return value.replace("Restored ", "تمت استعادة وضع ")
            .replace("Normal", "عادي").replace("Vibrate", "اهتزاز").replace("Silent", "صامت")
            .replace(" · Imam ended Salat locally", " · أنهى الإمام الصلاة على هذا الهاتف")
            .replace(" · Selected Wi-Fi left range", " · خرجت شبكة واي فاي المختارة من النطاق")
            .replace(" · Geofence exited", " · خرج الهاتف من النطاق الجغرافي")
            .replace(" · Restore duration elapsed", " · انتهت مدة الاستعادة");
        if (value.startsWith("Geofence armed: ")) return value.replace("Geofence armed: ", "تم تفعيل النطاق الجغرافي: ")
            .replace("current test location", "موقع الاختبار الحالي").replace("Tarfaya Mosque", "مسجد طرفاية").replace(" m radius.", " م نصف قطر.");
        if (value.startsWith("Current location · ")) return value.replace("Current location", "الموقع الحالي")
            .replace(" · accuracy ±", " · الدقة ±").replace(" m", " م");
        if (value.startsWith("Could not refresh current location: ")) return value.replace("Could not refresh current location:", "تعذّر تحديث الموقع الحالي:");
        if (value.startsWith("Location lookup failed: ")) return value.replace("Location lookup failed:", "فشل تحديد الموقع:");
        if (value.startsWith("Location permission is missing: ")) return value.replace("Location permission is missing:", "إذن الموقع غير متاح:");
        if (value.startsWith("Geofence radius · "))
            return "نصف قطر النطاق · " + value.substring("Geofence radius · ".length()).replace(" m", " م");
        if (value.startsWith("Map center · ")) return "مركز الخريطة · " + value.substring("Map center · ".length());
        if (value.startsWith("Restore · ") && value.endsWith(" minutes after Iqama")) {
            String number = value.substring("Restore · ".length(), value.length() - " minutes after Iqama".length());
            return "استعادة الصوت بعد الإقامة بـ" + number + " دقيقة";
        }
        if (value.startsWith("Next Iqama · ")) {
            String details = value.substring("Next Iqama · ".length());
            int separator = details.indexOf(" · ");
            return separator < 0 ? "الإقامة القادمة · " + details : "الإقامة القادمة · " +
                L(details.substring(0, separator)) + " · " + details.substring(separator + 3);
        }
        if (value.startsWith("Test Iqama · ")) return "إقامة تجريبية · " + value.substring("Test Iqama · ".length());
        if (value.startsWith("Adhan ")) return "الأذان " + value.substring("Adhan ".length());
        if (value.startsWith("Iqama +")) return "الإقامة بعد " + value.substring("Iqama +".length()).replace(" min", " دقيقة");
        if (value.startsWith("Phone profile · ")) return value.replace("Phone profile · ", "ملف صوت الهاتف · ")
            .replace("Normal", "عادي").replace("Vibrate", "اهتزاز").replace("Silent", "صامت")
            .replace("restores", "يستعيد الصوت");
        if (value.startsWith("Fresh scan · ") || value.startsWith("Cached / throttled scan · ")) {
            boolean fresh = value.startsWith("Fresh scan · ");
            String details = value.substring(value.indexOf(" · ") + 3).replace(" networks · ", " شبكة · ");
            return (fresh ? "بحث حديث · " : "بحث محفوظ أو مقيّد · ") + details;
        }
        switch (value) {
            case "🇲🇦 العربية": return "🇲🇦 العربية";
            case "🇬🇧 English": return "🇬🇧 English";
            case "العربية": return "العربية";
            case "English": return "English";
            case "Home": return "الرئيسية";
            case "Setup": return "الإعدادات";
            case "Schedule": return "الجدول";
            case "Imam": return "الإمام";
            case "Adhkar": return "الأذكار";
            case "More": return "المزيد";
            case "Phone profile · Normal": return "ملف صوت الهاتف · عادي";
            case "Phone profile · Vibrate": return "ملف صوت الهاتف · اهتزاز";
            case "Phone profile · Silent": return "ملف صوت الهاتف · صامت";
            case "Read, count and share these supplications.": return "اقرأ هذه الأذكار وعدّها وشاركها.";
            case "DAILY SUPPLICATIONS": return "أذكار يومية";
            case "When leaving the home": return "عند الخروج من المنزل";
            case "Invocation for going to the mosque": return "دعاء الذهاب إلى المسجد";
            case "Share this dhikr": return "مشاركة هذا الذكر";
            case "Mark as read": return "تمت القراءة";
            case "Previous dhikr": return "الذكر السابق";
            case "Next dhikr": return "الذكر التالي";
            case "Choose one or more networks": return "اختر شبكة أو أكثر";
            case "Select mosque Wi-Fi networks": return "اختر شبكات واي فاي المسجد";
            case "Save networks": return "حفظ الشبكات";
            case "Tap to add": return "اضغط للإضافة";
            case "Selected": return "محدد";
            case "Mosque Wi-Fi networks": return "شبكات واي فاي المسجد";
            case "Set map center as mosque geofence": return "تعيين مركز الخريطة كنطاق للمسجد";
            case "Choose mosque schedule CSV": return "اختيار ملف CSV لمواقيت المسجد";
            case "Map tiles load online from OpenStreetMap; the displayed map area is included in tile requests.": return "تُحمّل الخريطة من OpenStreetMap عبر الإنترنت، ويُرسل نطاق الخريطة الظاهر ضمن طلبات البلاطات.";
            case "Enter a mosque name.": return "أدخل اسم المسجد.";
            case "Prayer calendar imported for this mosque.": return "تم استيراد تقويم الصلاة لهذا المسجد.";
            case "Simulate inside geofence": return "محاكاة الوجود داخل النطاق";
            case "Tarfaya Mosque · Meknes": return "مسجد طرفاية · مكناس";
            case "MOSQUE": return "المسجد";
            case "Selected mosque": return "المسجد المختار";
            case "Add a mosque": return "إضافة مسجد";
            case "Set geofence for selected mosque": return "تحديد نطاق المسجد المختار";
            case "Times are calculated from the selected mosque's available prayer calendar.": return "تُحسب الأوقات من تقويم الصلاة المتاح للمسجد المختار.";
            case "No Adhan calendar is configured for this mosque yet. Add its local prayer data before using automatic timing.": return "لا يوجد تقويم أذان مُعدّ لهذا المسجد بعد. أضف بياناته المحلية قبل استخدام التوقيت التلقائي.";
            case "Selected mosque location: Tarfaya, Meknes.": return "موقع المسجد المختار: طرفاية، مكناس.";
            case "Selected mosque saved. Its prayer calendar is not configured yet.": return "تم حفظ المسجد. لم يُعدّ تقويم الصلاة الخاص به بعد.";
            case "Mosque name": return "اسم المسجد";
            case "Latitude (for example 33.90)": return "خط العرض (مثال 33.90)";
            case "Longitude (for example -5.54)": return "خط الطول (مثال -5.54)";
            case "Save mosque": return "حفظ المسجد";
            case "Enter a mosque name and valid latitude and longitude.": return "أدخل اسم المسجد وخط عرض وخط طول صحيحين.";
            case "Fajer": return "الفجر";
            case "Doher": return "الظهر";
            case "Aser": return "العصر";
            case "Maghrib": return "المغرب";
            case "Isha": return "العشاء";
            case "PRAYER STATUS": return "حالة الصلاة";
            case "NEXT IQAMA": return "الإقامة القادمة";
            case "Prayer times are unavailable": return "مواقيت الصلاة غير متاحة";
            case "Silence begins 30 seconds before Iqama": return "يبدأ الصامت قبل الإقامة بـ30 ثانية";
            case "STATUS KEY": return "دليل الحالات";
            case "Ready": return "جاهز";
            case "Waiting": return "انتظار";
            case "Not detected": return "غير مكتشف";
            case "WI-FI": return "واي فاي";
            case "GEOFENCE": return "النطاق الجغرافي";
            case "PRESENT": return "متصل";
            case "NOT DETECTED": return "غير مكتشف";
            case "NOT SET": return "غير محدد";
            case "INSIDE": return "داخل النطاق";
            case "OUTSIDE": return "خارج النطاق";
            case " m radius": return " م نصف قطر";
            case "COUNTDOWN TO IQAMA": return "العد التنازلي للإقامة";
            case "IQAMA IN": return "الوقت حتى الإقامة";
            case "SALAT ENDS IN": return "الوقت المتبقي للصلاة";
            case "PRAYER TIME": return "وقت الصلاة";
            case "NEXT IQAMA AFTER THIS SALAT": return "الإقامة التالية بعد هذه الصلاة";
            case "●  SALAT ACTIVE · SILENT": return "●  الصلاة جارية · الهاتف صامت";
            case "●  PRESENCE READY · WAITING FOR IQAMA": return "●  الموقع جاهز · بانتظار الإقامة";
            case "●  WAITING FOR CONDITIONS": return "●  بانتظار تحقق الشروط";
            case "Iqama schedule unavailable": return "جدول الإقامة غير متاح";
            case "Selected mosque network": return "شبكة المسجد المختارة";
            case "Choose the Wi-Fi and location conditions for this phone.": return "اختر شبكة واي فاي وموقع هذا الهاتف.";
            case "WI-FI PRESENCE": return "التواجد عبر واي فاي";
            case "Refresh networks to choose an SSID": return "حدّث الشبكات لاختيار شبكة واي فاي";
            case "No scan yet": return "لم يتم البحث بعد";
            case "Refresh Wi-Fi networks": return "تحديث شبكات واي فاي";
            case "Refresh geofence": return "تحديث النطاق الجغرافي";
            case "Signal": return "الإشارة";
            case "LOCATION PRESENCE": return "التواجد بالموقع";
            case "Location has not been refreshed": return "لم يتم تحديث الموقع بعد";
            case "Refresh current location": return "تحديث الموقع الحالي";
            case "Use current location as test-zone center": return "استخدام الموقع الحالي مركزاً للنطاق التجريبي";
            case "Use Tarfaya Mosque geofence": return "استخدام نطاق مسجد طرفاية";
            case "ACTIVATION RULE": return "قاعدة التفعيل";
            case "Selected Wi-Fi + inside the geofence + within the prayer window": return "شبكة واي فاي المختارة + داخل النطاق + ضمن وقت الصلاة";
            case "Both presence signals are required. This device scans Wi-Fi and refreshes its geofence from here.": return "يلزم تحقق علامتي التواجد معاً. يبحث هذا الهاتف عن الشبكة ويحدّث موقع النطاق من هنا.";
            case "Iqama schedule": return "جدول الإقامة";
            case "Setting geofence at current location…": return "جارٍ ضبط النطاق الجغرافي عند الموقع الحالي…";
            case "Times are calculated from the Tarfaya Adhan calendar and your offsets.": return "تُحسب الأوقات من تقويم أذان طرفاية والفواصل المحددة.";
            case "TODAY · ADHAN → IQAMA": return "اليوم · الأذان ← الإقامة";
            case "SILENT WINDOW": return "فترة الصمت";
            case "Start · 30 seconds before Iqama": return "البدء · قبل الإقامة بـ30 ثانية";
            case "Restore · 10 minutes after Iqama": return "استعادة الصوت بعد الإقامة بـ10 دقائق";
            case "Restore duration can be set from 1 to 30 minutes. Default: 10 minutes.": return "يمكن ضبط مدة الاستعادة من دقيقة إلى 30 دقيقة. الافتراضي: 10 دقائق.";
            case "DEVICE TEST": return "اختبار الهاتف";
            case "Test in 30 sec": return "اختبار بعد 30 ثانية";
            case "Test in 90 sec": return "اختبار بعد 90 ثانية";
            case "Imam dashboard": return "لوحة الإمام";
            case "Local controls and this phone's activity.": return "عناصر التحكم المحلية ونشاط هذا الهاتف.";
            case "No active local session": return "لا توجد جلسة محلية نشطة";
            case "●  SALAT ACTIVE ON THIS PHONE": return "●  الصلاة جارية على هذا الهاتف";
            case "●  NO ACTIVE LOCAL SESSION": return "●  لا توجد جلسة محلية نشطة";
            case "END SALAT": return "إنهاء الصلاة";
            case "Restore this phone's previous sound profile.": return "استعادة وضع الصوت السابق لهذا الهاتف.";
            case "End Salat · Restore Sound": return "إنهاء الصلاة · استعادة الصوت";
            case "This action affects this phone only.": return "يؤثر هذا الإجراء على هذا الهاتف فقط.";
            case "LOCAL COUNTERS · THIS PHONE": return "عدادات محلية · هذا الهاتف";
            case "Silence sessions": return "جلسات الصمت";
            case "Imam releases": return "مرات إنهاء الإمام";
            case "ATTENDEES": return "المصلون";
            case "Connected attendees": return "المصلون المتصلون";
            case "Live attendee data is not connected. The mosque-wide roster and release require the authenticated backend and attendee clients.": return "بيانات المصلين غير متصلة. تتطلب القائمة والتحكم على مستوى المسجد خادماً موثّقاً وتطبيقات متصلة.";
            case "Appearance, permissions and test controls.": return "المظهر والأذونات وعناصر الاختبار.";
            case "LANGUAGE": return "اللغة";
            case "App language": return "لغة التطبيق";
            case "English, Arabic and French are built in. Other languages use on-device ML Kit and download their model over Wi-Fi.": return "الإنجليزية والعربية والفرنسية مدمجة في التطبيق. تستخدم اللغات الأخرى ترجمة ML Kit على الجهاز بعد تنزيل النموذج عبر واي فاي.";
            case "APPEARANCE": return "المظهر";
            case "Theme": return "السمة";
            case "Follow device": return "اتباع إعداد الجهاز";
            case "Light": return "فاتح";
            case "Dark": return "داكن";
            case "TEST OVERRIDES": return "إعدادات اختبار مؤقتة";
            case "Simulate Wi-Fi presence": return "محاكاة وجود شبكة واي فاي";
            case "Overrides are for local testing and do not represent mosque-wide attendance.": return "هذه الإعدادات للاختبار المحلي ولا تمثل حضور المسجد كله.";
            case "DEVICE ACCESS": return "إذن الهاتف";
            case "SCREEN-LOCKED OPERATION": return "العمل عند قفل الشاشة";
            case "Open battery optimization settings": return "فتح إعدادات تحسين البطارية";
            case "A wake-up alarm requests one Wi-Fi scan 60 seconds before Iqama, then checks again when silence should begin. Android can throttle background scans and delay alarms.": return "يطلب منبّه تنبيه فحص شبكة Wi-Fi قبل الإقامة بستين ثانية، ثم يعيد التحقق عند بدء الصمت. قد يحد Android من الفحص في الخلفية أو يؤخر المنبّهات.";
            case "For reliable checks while the screen is locked, allow background location, keep Wi-Fi auto-join enabled, and set this app to Unrestricted battery use. On Samsung, also add it to Never sleeping apps.": return "لضمان التحقق عند قفل الشاشة، اسمح بالموقع في الخلفية وأبقِ الاتصال التلقائي بشبكة Wi-Fi مفعّلاً واجعل استخدام البطارية لهذا التطبيق غير مقيّد. على Samsung أضفه أيضاً إلى التطبيقات التي لا تنام مطلقاً.";
            case "Sound & Do Not Disturb access": return "إذن الصوت وعدم الإزعاج";
            case "Review app permissions": return "مراجعة أذونات التطبيق";
            case "Iqama times are not available for this date.": return "مواقيت الإقامة غير متاحة لهذا التاريخ.";
            case "Turn on Android Location, then refresh again.": return "فعّل الموقع على Android ثم حدّث مرة أخرى.";
            case "Scanning visible networks…": return "جارٍ البحث عن الشبكات الظاهرة…";
            case "No networks found": return "لم يتم العثور على شبكات";
            case "Select a Wi-Fi network": return "اختر شبكة واي فاي";
            case "Wi-Fi list refreshed": return "تم تحديث قائمة واي فاي";
            case "Refreshing current location…": return "جارٍ تحديث الموقع الحالي…";
            case "Location and geofence refreshed": return "تم تحديث الموقع والنطاق الجغرافي";
            case "Grant precise location to refresh the current position.": return "اسمح بالموقع الدقيق لتحديث موقعك الحالي.";
            case "Current location is unavailable. Turn on Android Location and refresh again.": return "الموقع الحالي غير متاح. فعّل الموقع على Android ثم حدّث مرة أخرى.";
            case "Location permission is missing.": return "إذن الموقع غير متاح.";
            case "Grant precise location first.": return "اسمح بالموقع الدقيق أولاً.";
            case "Allow background location": return "السماح بالموقع في الخلفية";
            case "Open app settings": return "فتح إعدادات التطبيق";
            case "Cancel": return "إلغاء";
            case "Open Sound access to enable automatic silence.": return "افتح إذن الصوت لتفعيل الصمت التلقائي.";
            case "Silent mode could not be applied on this phone.": return "تعذّر تفعيل الوضع الصامت على هذا الهاتف.";
            case "Silent mode on · previous profile saved": return "تم تفعيل الصامت · حُفظ وضع الصوت السابق";
            case "Restore pending · Sound access is required.": return "الاستعادة معلّقة · يلزم إذن الصوت.";
            case "Imam ended Salat locally": return "أنهى الإمام الصلاة على هذا الهاتف";
            case "Selected Wi-Fi left range": return "خرجت شبكة واي فاي المختارة من النطاق";
            case "Geofence exited": return "خرج الهاتف من النطاق الجغرافي";
            case "Restore duration elapsed": return "انتهت مدة الاستعادة";
            case "Choose Allow all the time in app location settings so geofence enter and exit events can arrive while the app is closed.": return "اختر السماح طوال الوقت من إعدادات الموقع حتى تصل أحداث دخول النطاق والخروج منه والتطبيق مغلق.";
            default: return value.replace("Tarfaya Mosque", "مسجد طرفاية").replace("Meknes", "مكناس").replace("Fajer", "الفجر")
                .replace("Doher", "الظهر").replace("Aser", "العصر").replace("Maghrib", "المغرب")
                .replace("Isha", "العشاء").replace("Iqama", "الإقامة").replace("Adhan", "الأذان");
        }
    }

    private String french(String value) {
        if (value.startsWith("Next Iqama · ")) {
            String details = value.substring("Next Iqama · ".length());
            int separator = details.indexOf(" · ");
            return "Prochaine iqama · " + (separator < 0 ? details : french(details.substring(0, separator)) + " · " + details.substring(separator + 3));
        }
        if (value.startsWith("Adhan +")) return value;
        if (value.startsWith("Adhan ")) return "Adhan " + value.substring("Adhan ".length());
        if (value.startsWith("Iqama +")) return "Iqama après " + value.substring("Iqama +".length());
        if (value.startsWith("Restore · ") && value.endsWith(" minutes after Iqama")) {
            String minutes = value.substring("Restore · ".length(), value.length() - " minutes after Iqama".length());
            return "Restaurer · " + minutes + " min après l’iqama";
        }
        if (value.startsWith("Geofence radius · ")) return "Rayon de géorepérage · " + value.substring("Geofence radius · ".length());
        if (value.startsWith("Map center · ")) return "Centre de la carte · " + value.substring("Map center · ".length());
        if (value.startsWith("Current location · ")) return "Position actuelle · " + value.substring("Current location · ".length());
        if (value.startsWith("Phone profile: ")) return "Profil sonore : " + value.substring("Phone profile: ".length())
            .replace("Normal", "Normal").replace("Vibrate", "Vibreur").replace("Silent", "Silencieux");
        if (value.startsWith("Next Iqama after this Salat · ")) return "Prochaine iqama après cette prière · " + value.substring("Next Iqama after this Salat · ".length());
        if (value.startsWith("Geofence armed: ")) return value.replace("Geofence armed: ", "Zone géographique activée : ")
            .replace("current test location", "position actuelle de test").replace("Tarfaya Mosque", "Mosquée de Tarfaya").replace(" m radius.", " m de rayon.");
        if (value.startsWith("Could not refresh current location: ")) return value.replace("Could not refresh current location:", "Impossible d’actualiser la position actuelle :");
        if (value.startsWith("Location lookup failed: ")) return value.replace("Location lookup failed:", "Échec de la recherche de position :");
        if (value.startsWith("Location permission is missing: ")) return value.replace("Location permission is missing:", "Autorisation de localisation manquante :");
        if (value.startsWith("Fresh scan · ")) return value.replace("Fresh scan · ", "Recherche récente · ").replace(" networks · ", " réseaux · ");
        if (value.startsWith("Cached / throttled scan · ")) return value.replace("Cached / throttled scan · ", "Recherche en cache ou limitée · ").replace(" networks · ", " réseaux · ");
        if (value.startsWith("Restored ")) return value.replace("Restored ", "Profil sonore restauré : ")
            .replace("Normal", "Normal").replace("Vibrate", "Vibreur").replace("Silent", "Silencieux")
            .replace(" · Imam ended Salat locally", " · prière terminée localement par l’imam")
            .replace(" · Selected Wi-Fi left range", " · réseau Wi-Fi sélectionné hors de portée")
            .replace(" · Geofence exited", " · sortie de la zone géographique")
            .replace(" · Restore duration elapsed", " · délai de restauration écoulé");
        if (value.equals("Fajer")) return "Fajr";
        if (value.equals("Doher")) return "Dhohr";
        if (value.equals("Aser")) return "Asr";
        if (value.equals("Isha")) return "Icha";
        switch (value) {
            case "Home": return "Accueil";
            case "Setup": return "Configuration";
            case "Schedule": return "Horaires";
            case "Imam": return "Imam";
            case "Adhkar": return "Invocations";
            case "More": return "Plus";
            case "Read, count and share these supplications.": return "Lisez, comptez et partagez ces invocations.";
            case "DAILY SUPPLICATIONS": return "INVOCATIONS QUOTIDIENNES";
            case "When leaving the home": return "En quittant la maison";
            case "Invocation for going to the mosque": return "Invocation pour aller à la mosquée";
            case "Share this dhikr": return "Partager cette invocation";
            case "Mark as read": return "Marquer comme lu";
            case "Previous dhikr": return "Invocation précédente";
            case "Next dhikr": return "Invocation suivante";
            case "Choose one or more networks": return "Choisir un ou plusieurs réseaux";
            case "Select mosque Wi-Fi networks": return "Choisir les réseaux Wi-Fi de la mosquée";
            case "Save networks": return "Enregistrer les réseaux";
            case "Tap to add": return "Toucher pour ajouter";
            case "Selected": return "Sélectionné";
            case "Mosque Wi-Fi networks": return "Réseaux Wi-Fi de la mosquée";
            case "Set map center as mosque geofence": return "Définir le centre de la carte comme zone de la mosquée";
            case "Choose mosque schedule CSV": return "Choisir le calendrier CSV de la mosquée";
            case "Map tiles load online from OpenStreetMap; the displayed map area is included in tile requests.": return "La carte se charge en ligne depuis OpenStreetMap et la zone affichée est incluse dans les requêtes.";
            case "Enter a mosque name.": return "Saisissez le nom de la mosquée.";
            case "Prayer calendar imported for this mosque.": return "Calendrier de prière importé pour cette mosquée.";
            case "Phone profile · Normal": return "Profil sonore · Normal";
            case "Phone profile · Vibrate": return "Profil sonore · Vibreur";
            case "Phone profile · Silent": return "Profil sonore · Silencieux";
            case "Tarfaya Mosque · Meknes": return "Mosquée de Tarfaya · Meknès";
            case "PRAYER STATUS": return "ÉTAT DE LA PRIÈRE";
            case "NEXT IQAMA": return "PROCHAINE IQAMA";
            case "Prayer times are unavailable": return "Horaires de prière indisponibles";
            case "Silence begins 30 seconds before Iqama": return "Le mode silencieux commence 30 secondes avant l’iqama";
            case "STATUS KEY": return "LÉGENDE DES ÉTATS";
            case "Ready": return "Prêt";
            case "Waiting": return "En attente";
            case "Not detected": return "Non détecté";
            case "WI-FI": return "WI-FI";
            case "GEOFENCE": return "ZONE GÉOGRAPHIQUE";
            case "PRESENT": return "PRÉSENT";
            case "NOT DETECTED": return "NON DÉTECTÉ";
            case "NOT SET": return "NON CONFIGURÉ";
            case "INSIDE": return "À L’INTÉRIEUR";
            case "OUTSIDE": return "À L’EXTÉRIEUR";
            case "COUNTDOWN TO IQAMA": return "COMPTE À REBOURS AVANT L’IQAMA";
            case "IQAMA IN": return "TEMPS AVANT L’IQAMA";
            case "SALAT ENDS IN": return "TEMPS RESTANT POUR LA PRIÈRE";
            case "PRAYER TIME": return "DURÉE DE LA PRIÈRE";
            case "NEXT IQAMA AFTER THIS SALAT": return "PROCHAINE IQAMA APRÈS CETTE PRIÈRE";
            case "●  SALAT ACTIVE · SILENT": return "●  PRIÈRE EN COURS · MODE SILENCIEUX";
            case "●  PRESENCE READY · WAITING FOR IQAMA": return "●  PRÉSENCE CONFIRMÉE · EN ATTENTE DE L’IQAMA";
            case "●  WAITING FOR CONDITIONS": return "●  EN ATTENTE DES CONDITIONS";
            case "Iqama schedule unavailable": return "Horaires d’iqama indisponibles";
            case "Selected mosque network": return "Réseau Wi-Fi de la mosquée";
            case "Choose the Wi-Fi and location conditions for this phone.": return "Configurez le Wi-Fi et la zone géographique de ce téléphone.";
            case "MOSQUE": return "MOSQUÉE";
            case "Selected mosque": return "Mosquée sélectionnée";
            case "Add a mosque": return "Ajouter une mosquée";
            case "Set geofence for selected mosque": return "Définir la zone de la mosquée sélectionnée";
            case "Selected mosque location: Tarfaya, Meknes.": return "Emplacement de la mosquée sélectionnée : Tarfaya, Meknès.";
            case "Selected mosque saved. Its prayer calendar is not configured yet.": return "Mosquée enregistrée. Ses horaires de prière ne sont pas encore configurés.";
            case "WI-FI PRESENCE": return "PRÉSENCE WI-FI";
            case "Refresh networks to choose an SSID": return "Actualisez les réseaux pour choisir un SSID";
            case "No scan yet": return "Aucune recherche effectuée";
            case "Refresh Wi-Fi networks": return "Actualiser les réseaux Wi-Fi";
            case "LOCATION PRESENCE": return "PRÉSENCE GÉOGRAPHIQUE";
            case "Location has not been refreshed": return "La position n’a pas été actualisée";
            case "Refresh current location": return "Actualiser la position actuelle";
            case "Refresh geofence": return "Actualiser la zone géographique";
            case "Use current location as test-zone center": return "Utiliser la position actuelle comme centre de test";
            case "Use Tarfaya Mosque geofence": return "Utiliser la zone de la mosquée de Tarfaya";
            case "ACTIVATION RULE": return "RÈGLE D’ACTIVATION";
            case "Selected Wi-Fi + inside the geofence + within the prayer window": return "Wi-Fi sélectionné + dans la zone + pendant la période de prière";
            case "Both presence signals are required. This device scans Wi-Fi and refreshes its geofence from here.": return "Les deux critères de présence sont requis. Actualisez ici le Wi-Fi et la zone géographique.";
            case "Iqama schedule": return "Horaires de l’iqama";
            case "Setting geofence at current location…": return "Définition de la zone à la position actuelle…";
            case "No Adhan calendar is configured for this mosque yet. Add its local prayer data before using automatic timing.": return "Aucun calendrier d’adhan n’est configuré pour cette mosquée. Ajoutez ses horaires locaux avant d’activer la programmation automatique.";
            case "Times are calculated from the selected mosque's available prayer calendar.": return "Les horaires sont calculés à partir du calendrier disponible de la mosquée sélectionnée.";
            case "Times are calculated from the Tarfaya Adhan calendar and your offsets.": return "Horaires calculés depuis le calendrier de l’adhan de Tarfaya et les décalages définis.";
            case "TODAY · ADHAN → IQAMA": return "AUJOURD’HUI · ADHAN → IQAMA";
            case "Iqama": return "Iqama";
            case "Adhan": return "Adhan";
            case "SILENT WINDOW": return "PÉRIODE SILENCIEUSE";
            case "Start · 30 seconds before Iqama": return "Début · 30 secondes avant l’iqama";
            case "Restore · 10 minutes after Iqama": return "Restaurer · 10 minutes après l’iqama";
            case "Restore duration can be set from 1 to 30 minutes. Default: 10 minutes.": return "Durée de restauration réglable de 1 à 30 minutes. Valeur par défaut : 10 minutes.";
            case "DEVICE TEST": return "TEST DE L’APPAREIL";
            case "Test in 30 sec": return "Test dans 30 s";
            case "Test in 90 sec": return "Test dans 90 s";
            case "Imam dashboard": return "Tableau de l’imam";
            case "Local controls and this phone's activity.": return "Commandes locales et activité de ce téléphone.";
            case "No active local session": return "Aucune session locale active";
            case "●  SALAT ACTIVE ON THIS PHONE": return "●  PRIÈRE EN COURS SUR CE TÉLÉPHONE";
            case "●  NO ACTIVE LOCAL SESSION": return "●  AUCUNE SESSION LOCALE ACTIVE";
            case "END SALAT": return "TERMINER LA PRIÈRE";
            case "Restore this phone's previous sound profile.": return "Rétablir le profil sonore précédent de ce téléphone.";
            case "End Salat · Restore Sound": return "Terminer la prière · Rétablir le son";
            case "This action affects this phone only.": return "Cette action concerne uniquement ce téléphone.";
            case "LOCAL COUNTERS · THIS PHONE": return "COMPTEURS LOCAUX · CE TÉLÉPHONE";
            case "Silence sessions": return "Sessions silencieuses";
            case "Imam releases": return "Fins de prière par l’imam";
            case "ATTENDEES": return "FIDÈLES";
            case "Connected attendees": return "Fidèles connectés";
            case "Live attendee data is not connected. The mosque-wide roster and release require the authenticated backend and attendee clients.": return "La liste des fidèles n’est pas connectée. Le suivi et le contrôle à l’échelle de la mosquée nécessitent un serveur sécurisé et des applications connectées.";
            case "Appearance, permissions and test controls.": return "Apparence, autorisations et commandes de test.";
            case "LANGUAGE": return "LANGUE";
            case "App language": return "Langue de l’application";
            case "English, Arabic and French are built in. Other languages use on-device ML Kit and download their model over Wi-Fi.": return "L’anglais, l’arabe et le français sont intégrés. Les autres langues utilisent ML Kit sur l’appareil et téléchargent leur modèle via Wi-Fi.";
            case "APPEARANCE": return "APPARENCE";
            case "Theme": return "Thème";
            case "Follow device": return "Selon l’appareil";
            case "Light": return "Clair";
            case "Dark": return "Sombre";
            case "TEST OVERRIDES": return "OPTIONS DE TEST";
            case "Simulate Wi-Fi presence": return "Simuler la présence du Wi-Fi";
            case "Simulate inside geofence": return "Simuler la présence dans la zone";
            case "Overrides are for local testing and do not represent mosque-wide attendance.": return "Ces options servent aux tests locaux et ne représentent pas la présence dans toute la mosquée.";
            case "DEVICE ACCESS": return "AUTORISATIONS DE L’APPAREIL";
            case "SCREEN-LOCKED OPERATION": return "FONCTIONNEMENT ÉCRAN VERROUILLÉ";
            case "Open battery optimization settings": return "Ouvrir les paramètres d’optimisation de la batterie";
            case "A wake-up alarm requests one Wi-Fi scan 60 seconds before Iqama, then checks again when silence should begin. Android can throttle background scans and delay alarms.": return "Une alarme demande une recherche Wi-Fi 60 secondes avant l’iqama, puis vérifie à nouveau au début du silence. Android peut limiter les recherches en arrière-plan et retarder les alarmes.";
            case "For reliable checks while the screen is locked, allow background location, keep Wi-Fi auto-join enabled, and set this app to Unrestricted battery use. On Samsung, also add it to Never sleeping apps.": return "Pour fiabiliser les vérifications écran verrouillé, autorisez la localisation en arrière-plan, gardez la connexion Wi-Fi automatique et réglez la batterie sur Sans restriction. Sur Samsung, ajoutez aussi l’application à Jamais en veille.";
            case "Sound & Do Not Disturb access": return "Accès au son et au mode Ne pas déranger";
            case "Review app permissions": return "Vérifier les autorisations de l’application";
            case "Iqama times are not available for this date.": return "Les horaires d’iqama ne sont pas disponibles pour cette date.";
            case "Turn on Android Location, then refresh again.": return "Activez la localisation Android, puis actualisez.";
            case "Scanning visible networks…": return "Recherche des réseaux visibles…";
            case "No networks found": return "Aucun réseau trouvé";
            case "Select a Wi-Fi network": return "Choisir un réseau Wi-Fi";
            case "Wi-Fi list refreshed": return "Liste Wi-Fi actualisée";
            case "Refreshing current location…": return "Actualisation de la position…";
            case "Location and geofence refreshed": return "Position et zone actualisées";
            case "Grant precise location to refresh the current position.": return "Autorisez la localisation précise pour actualiser la position.";
            case "Current location is unavailable. Turn on Android Location and refresh again.": return "Position actuelle indisponible. Activez la localisation Android et actualisez.";
            case "Location permission is missing.": return "Autorisation de localisation manquante.";
            case "Grant precise location first.": return "Autorisez d’abord la localisation précise.";
            case "Allow background location": return "Autoriser la localisation en arrière-plan";
            case "Open app settings": return "Ouvrir les paramètres de l’application";
            case "Cancel": return "Annuler";
            case "Open Sound access to enable automatic silence.": return "Autorisez l’accès au son pour activer le mode silencieux automatique.";
            case "Silent mode could not be applied on this phone.": return "Impossible d’activer le mode silencieux sur ce téléphone.";
            case "Silent mode on · previous profile saved": return "Mode silencieux activé · profil précédent enregistré";
            case "Restore pending · Sound access is required.": return "Restauration en attente · autorisation d’accès au son requise.";
            case "Search mosque name and city": return "Rechercher le nom et la ville de la mosquée";
            case "Enter a mosque name and city.": return "Saisissez le nom et la ville de la mosquée.";
            case "Search and choose the correct mosque location first.": return "Recherchez et sélectionnez d’abord l’emplacement correct de la mosquée.";
            case "Connect to Wi-Fi to download the language model. English remains available.": return "Connectez-vous au Wi-Fi pour télécharger le modèle linguistique. L’anglais reste disponible.";
            case "Use my location": return "Utiliser ma position";
            case "Save mosque": return "Enregistrer la mosquée";
            case "Find mosque": return "Rechercher une mosquée";
            case "Nearby suggestions": return "Suggestions à proximité";
            case "No matches": return "Aucun résultat";
            case "Mosque name": return "Nom de la mosquée";
            default: return value;
        }
    }

    private int clamp(int value, int min, int max) { return Math.max(min, Math.min(max, value)); }

    private boolean isNightMode() {
        return (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    private String timeOf(long timestamp) {
        return timestamp <= 0 ? "--:--" : new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(timestamp));
    }

    private String formatMs(long millis) {
        long total = Math.max(0L, millis / 1000L);
        long hours = total / 3600L;
        long minutes = (total % 3600L) / 60L;
        long seconds = total % 60L;
        return hours > 0 ? String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds) :
            String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
    }

    @Override protected void onSaveInstanceState(Bundle outState) {
        outState.putInt("selected_page", selectedPage);
        super.onSaveInstanceState(outState);
    }

    @Override protected void onResume() {
        super.onResume();
        if (startupFailed || store == null || wifiScanner == null) return;
        try {
        handler.removeCallbacks(ticker);
        handler.post(ticker);
        if (hasWifiPermissions()) scanWifi(false);
        if (store.getBoolean("reconcile_geofence_presence", false) && hasWifiPermissions()) refreshLocationOnly();
        refreshScheduleRows();
        schedulePrayerAlarms();
        BackgroundPrayerScheduler.scheduleNext(this);
        refreshAlarmAccessUi();
        PrayerCountdownWidgetProvider.refresh(this);
        } catch (RuntimeException error) {
            Log.e(TAG, "Activity resume failed", error);
            showStartupFailure(error);
        }
    }

    @Override protected void onPause() {
        if (startupFailed || store == null) {
            super.onPause();
            return;
        }
        manualWifiOverride = false;
        manualGeoOverride = false;
        if (demoWifiSwitch != null && demoWifiSwitch.isChecked()) demoWifiSwitch.setChecked(false);
        if (demoGeoSwitch != null && demoGeoSwitch.isChecked()) demoGeoSwitch.setChecked(false);
        evaluateState();
        PrayerCountdownWidgetProvider.refresh(this);
        super.onPause();
        handler.removeCallbacks(ticker);
        wifiScanner.unregister();
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        if (wifiScanner != null) wifiScanner.unregister();
        if (translator != null) translator.close();
    }

    private static final class UiPalette {
        final int background, surface, text, muted, border;
        final int primaryAction, onPrimary, hero, heroMuted, green;
        final int phaseAccent;
        final int good, goodSoft, waiting, waitingSoft, bad, badSoft, buttonSoft;

        UiPalette(boolean dark, PrayerPhase phase) {
            boolean orange = phase == PrayerPhase.PRE_IQAMA;
            boolean red = phase == PrayerPhase.PRAYER;
            phaseAccent = red ? (dark ? Color.rgb(255, 123, 113) : Color.rgb(195, 48, 48)) :
                orange ? (dark ? Color.rgb(255, 195, 91) : Color.rgb(192, 111, 12)) :
                (dark ? Color.rgb(105, 225, 183) : Color.rgb(23, 145, 103));
            background = red ? (dark ? Color.rgb(31, 13, 16) : Color.rgb(255, 241, 240)) :
                orange ? (dark ? Color.rgb(31, 24, 12) : Color.rgb(255, 248, 233)) :
                (dark ? Color.rgb(7, 29, 24) : Color.rgb(239, 247, 241));
            surface = red ? (dark ? Color.rgb(57, 24, 28) : Color.WHITE) :
                orange ? (dark ? Color.rgb(54, 39, 17) : Color.WHITE) :
                (dark ? Color.rgb(16, 53, 45) : Color.WHITE);
            text = dark ? Color.rgb(231, 245, 237) : Color.rgb(25, 56, 46);
            muted = dark ? Color.rgb(190, 195, 182) : Color.rgb(98, 105, 109);
            border = red ? (dark ? Color.rgb(116, 50, 53) : Color.rgb(239, 194, 188)) :
                orange ? (dark ? Color.rgb(111, 79, 33) : Color.rgb(239, 218, 177)) :
                (dark ? Color.rgb(43, 86, 72) : Color.rgb(211, 231, 217));
            primaryAction = red ? (dark ? Color.rgb(180, 48, 54) : Color.rgb(184, 46, 48)) :
                orange ? (dark ? Color.rgb(177, 105, 20) : Color.rgb(183, 106, 12)) :
                (dark ? Color.rgb(19, 139, 105) : Color.rgb(17, 108, 79));
            onPrimary = Color.WHITE;
            hero = red ? (dark ? Color.rgb(65, 23, 29) : Color.rgb(133, 34, 42)) :
                orange ? (dark ? Color.rgb(65, 44, 16) : Color.rgb(139, 82, 16)) :
                (dark ? Color.rgb(9, 43, 35) : Color.rgb(22, 77, 58));
            heroMuted = red ? (dark ? Color.rgb(255, 196, 184) : Color.rgb(255, 222, 214)) :
                orange ? (dark ? Color.rgb(255, 222, 166) : Color.rgb(255, 237, 204)) :
                (dark ? Color.rgb(169, 218, 197) : Color.rgb(201, 230, 212));
            green = phaseAccent;
            good = dark ? Color.rgb(98, 229, 186) : Color.rgb(15, 126, 86);
            goodSoft = dark ? Color.rgb(19, 67, 53) : Color.rgb(226, 244, 231);
            waiting = dark ? Color.rgb(236, 194, 101) : Color.rgb(155, 103, 12);
            waitingSoft = dark ? Color.rgb(64, 52, 28) : Color.rgb(251, 243, 222);
            bad = dark ? Color.rgb(244, 135, 119) : Color.rgb(173, 62, 55);
            badSoft = dark ? Color.rgb(68, 40, 35) : Color.rgb(251, 233, 230);
            buttonSoft = dark ? Color.rgb(24, 66, 55) : Color.rgb(231, 240, 232);
        }
    }
}
