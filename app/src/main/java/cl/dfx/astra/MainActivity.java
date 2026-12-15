package cl.dfx.astra;

import android.app.Activity;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParser;
import java.io.InputStream;
import android.util.Xml;
import android.content.res.Resources;
import android.graphics.drawable.LayerDrawable;
import android.app.Dialog;
import java.util.LinkedHashMap;
import android.provider.Settings;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.ColorDrawable;
import android.content.pm.ApplicationInfo;
import java.util.UUID;
import java.security.NoSuchAlgorithmException;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import android.util.Base64;
import android.text.InputType;
import android.text.InputFilter;
import android.os.CancellationSignal;
import android.hardware.biometrics.BiometricPrompt;
import android.hardware.biometrics.BiometricManager;
import java.util.HashMap;
import android.view.animation.OvershootInterpolator;
import android.view.ViewGroup;
import android.view.DragEvent;
import android.util.DisplayMetrics;
import android.graphics.Shader;
import android.graphics.RenderEffect;
import android.graphics.Rect;
import android.graphics.Insets;
import java.util.function.Consumer;
import org.json.JSONObject;
import org.json.JSONException;
import org.json.JSONArray;
import android.view.WindowManager;
import android.view.WindowInsetsController;
import android.view.WindowInsets;
import android.os.Build;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.Paint;
import android.graphics.Canvas;
import java.util.concurrent.ConcurrentHashMap;
import android.view.animation.DecelerateInterpolator;
import android.os.UserHandle;
import android.graphics.drawable.RippleDrawable;
import android.content.pm.PackageManager;
import android.content.pm.LauncherApps;
import android.content.res.ColorStateList;
import android.app.ActivityOptions;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import java.util.function.IntConsumer;
import java.util.Map;
import android.widget.HorizontalScrollView;
import android.text.TextUtils;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Drawable;
import android.content.Context;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.ImageDecoder;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextClock;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.Collator;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends Activity {
    private static final int MIN_SLOTS = 5;
    private static final int PICK_IMAGE = 1;
    private static final int HOME = 0, ALL = 1, SETTINGS = 2;

    private static final String[] ALIGN = {"Izquierda", "Centro", "Derecha"};
    private static final int[] GRAVITY = {Gravity.START, Gravity.CENTER_HORIZONTAL, Gravity.END};
    private static final String[] SIZE = {"Muy pequeña", "Pequeña", "Mediana", "Grande", "Muy grande", "Enorme"};
    private static final int[] APP_SP = {16, 20, 24, 30, 36, 44};
    private static final int[] TIME_SP = {24, 32, 44, 56, 72, 88};
    private static final int[] DATE_SP = {12, 14, 18, 22, 28, 34};
    private static final String[] CLOCK = {"Nada", "Solo hora", "Solo fecha", "Hora y fecha"};
    private static final String[] ZONE = {"Arriba izquierda", "Arriba centro", "Arriba derecha",
            "Abajo izquierda", "Abajo centro", "Abajo derecha"};
    private static final String[] FONT = {"Normal", "Ligera", "Delgada", "Media", "Condensada",
            "Serif", "Monoespaciada", "Casual", "Manuscrita"};
    private static final String[] FAMILY = {"sans-serif", "sans-serif-light", "sans-serif-thin",
            "sans-serif-medium", "sans-serif-condensed", "serif", "monospace", "casual", "cursive"};
    private static final String[] BACKGROUND = {"Negro", "Gris oscuro", "Azul noche", "Verde bosque",
            "Vino", "Blanco", "Crema", "Fondo del teléfono", "Imagen de la galería"};
    private static final int[] BACKGROUND_COLOR = {0xFF000000, 0xFF1E1E1E, 0xFF0B1630, 0xFF0F261C,
            0xFF2B0D17, 0xFFFFFFFF, 0xFFF3EBDD};
    private static final int BG_PHONE = 7, BG_IMAGE = 8;
    private static final String[] TEXT_COLOR = {"Blanco", "Negro"};
    private static final String[] DIM = {"Sin oscurecer", "Suave", "Medio", "Fuerte"};
    private static final int[] DIM_COLOR = {0x00000000, 0x40000000, 0x80000000, 0xB0000000};

    private static final String[] SLOT_COUNT = {"5", "6", "7", "8", "9", "10"};
    private static final String[] STYLE = {"Solo nombres", "Lista con iconos", "Cuadrícula clásica",
            "Solo iconos", "Páginas estilo One UI"};
    private static final int NAMES = 0, ICON_LIST = 1, GRID = 2, ICONS = 3, PAGES = 4;
    private static final String[] COLUMNS = {"3", "4", "5"};
    private static final String[] ICON_SIZE = {"Pequeños", "Medianos", "Grandes"};
    private static final int[] ICON_DP = {42, 52, 62};
    private static final String SWIPE_LEFT = "swipeLeft", SWIPE_RIGHT = "swipeRight";

    private static final String[] UNLOCK = {"Huella o rostro (o PIN)", "Solo PIN"};
    private static final String[] ORDER = {"Alfabético", "Personalizado (arrastrar)"};
    private static final String[] BAR = {"Visible", "Oculta"};
    private static final String[] PAGE_TITLE = {"Opciones", "Hora y fecha", "Inicio", "Gestos",
            "Lista de apps", "Apariencia", "Seguridad"};

    private static class Folder {
        String name;
        final List<String> keys = new ArrayList<>();
        Folder(String name) {
            this.name = name;
        }
    }

    private static class Cell {
        final View view;
        final App app;
        Cell(View view, App app) {
            this.view = view;
            this.app = app;
        }
    }

    private static class App {
        final String name;
        final ComponentName component;
        App(String name, ComponentName component) {
            this.name = name;
            this.component = component;
        }
        ResolveInfo info;
        Folder folder; // si no es null, esta entrada es una carpeta
        String key() {
            return component.flattenToString();
        }
        String id() {
            return folder != null ? "folder:" + folder.name : key();
        }
    }

    private SharedPreferences prefs;
    private GestureDetector gestures;
    private int screen = HOME;
    private int settingsScroll;
    private ScrollView settingsView;
    private Bitmap image;
    private Runnable gesture;
    private ScrollView homeScroll;
    private boolean atBottom;
    private boolean atTop;
    private volatile Map<String, Drawable> icons = new ConcurrentHashMap<>();
    private Map<String, String> packMap; // componente -> nombre del dibujo en el paquete
    private Resources packResources;
    private String packName;
    private List<App> cache;
    private LauncherApps.Callback packages;
    private int drawn = HOME;
    private int settingsPage;
    private ScrollView listScroll;
    private View handle;
    private FrameLayout folderOverlay;
    private View folderPanel;
    private FrameLayout screenRoot;
    private final List<Cell> cells = new ArrayList<>();
    private List<App> shown = new ArrayList<>();
    private boolean canReorder;
    private int savedScroll, savedPage;
    private int glassCount;
    private float folderDx, folderDy;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("home", MODE_PRIVATE);
        gestures = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent event) {
                ScrollView active = screen == ALL ? listScroll : homeScroll;
                atBottom = active == null || !active.canScrollVertically(1);
                atTop = homeScroll == null || !homeScroll.canScrollVertically(-1);
                return false;
            }

            @Override
            public boolean onFling(MotionEvent start, MotionEvent end, float vx, float vy) {
                if (start == null || screen == SETTINGS || folderOverlay != null) return false;
                float dx = end.getX() - start.getX();
                float dy = end.getY() - start.getY();
                if (screen == ALL) {
                    // Desde la franja inferior siempre; desde otro punto, solo al final de la lista.
                    boolean up = (atBottom || startsOnHandle(start)) && -dy > dp(80);
                    boolean down = atTop && dy > dp(80);
                    if ((up || down) && Math.abs(dy) > Math.abs(dx)) {
                        gesture = MainActivity.this::showHome;
                    }
                    return gesture != null;
                }
                if (atBottom && -dy > dp(80) && -dy > Math.abs(dx)) {
                    gesture = MainActivity.this::showAll;
                } else if (atTop && dy > dp(80) && dy > Math.abs(dx)) {
                    gesture = MainActivity.this::openNotifications;
                } else if (Math.abs(dx) > dp(80) && Math.abs(dx) > 1.5f * Math.abs(dy)) {
                    String key = dx < 0 ? SWIPE_LEFT : SWIPE_RIGHT;
                    gesture = () -> swipe(key);
                }
                return gesture != null;
            }
        });
        // La lista de apps se guarda en memoria y solo se vuelve a leer si algo cambia.
        packages = new LauncherApps.Callback() {
            @Override
            public void onPackageAdded(String name, UserHandle user) { reloadApps(); }
            @Override
            public void onPackageRemoved(String name, UserHandle user) { reloadApps(); }
            @Override
            public void onPackageChanged(String name, UserHandle user) { reloadApps(); }
            @Override
            public void onPackagesAvailable(String[] names, UserHandle user, boolean replacing) { reloadApps(); }
            @Override
            public void onPackagesUnavailable(String[] names, UserHandle user, boolean replacing) { reloadApps(); }
        };
        getSystemService(LauncherApps.class).registerCallback(packages);
    }

    private boolean startsOnHandle(MotionEvent start) {
        if (handle == null) return false;
        int[] position = new int[2];
        handle.getLocationInWindow(position);
        return start.getY() >= position[1] - dp(16);
    }

    @Override
    public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) applyStatusBar();
    }

    @Override
    protected void onDestroy() {
        getSystemService(LauncherApps.class).unregisterCallback(packages);
        super.onDestroy();
    }

    private void reloadApps() {
        cache = null;
        resetIcons();
        if (screen == HOME) showHome();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (screen == SETTINGS) showSettings();
        else showHome();
    }

    @Override
    protected void onStop() {
        super.onStop();
        removeFolder();
        if (screen == ALL) screen = HOME;
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        settingsScroll = 0;
        showHome();
    }

    @Override
    public void onBackPressed() {
        if (folderOverlay != null) {
            closeFolder();
        } else if (screen == SETTINGS && settingsPage != 0) {
            openPage(0);
        } else if (screen != HOME) {
            showHome();
        }
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        gestures.onTouchEvent(event);
        if (gesture == null) return super.dispatchTouchEvent(event);
        // Cancela el toque en curso para que el gesto no pulse además una app.
        MotionEvent cancel = MotionEvent.obtain(event);
        cancel.setAction(MotionEvent.ACTION_CANCEL);
        super.dispatchTouchEvent(cancel);
        cancel.recycle();
        Runnable action = gesture;
        gesture = null;
        action.run();
        return true;
    }

    private void swipe(String key) {
        String saved = prefs.getString(key, "");
        for (App app : installedApps(true)) {
            if (app.key().equals(saved)) {
                int enter = key.equals(SWIPE_LEFT) ? R.anim.from_right : R.anim.from_left;
                open(app, ActivityOptions.makeCustomAnimation(this, enter, R.anim.stay).toBundle());
                return;
            }
        }
        pickInto(key, this::showHome);
    }

    // ---------- Apps ----------

    private List<App> installedApps(boolean includeHidden) {
        if (cache == null) {
            Intent query = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
            List<App> apps = new ArrayList<>();
            for (ResolveInfo info : getPackageManager().queryIntentActivities(query, 0)) {
                if (info.activityInfo.packageName.equals(getPackageName())) continue;
                App app = new App(info.loadLabel(getPackageManager()).toString(),
                        new ComponentName(info.activityInfo.packageName, info.activityInfo.name));
                app.info = info;
                apps.add(app);
            }
            Collator collator = Collator.getInstance();
            apps.sort((a, b) -> collator.compare(a.name, b.name));
            cache = apps;
            preloadIcons(apps);
        }
        Set<String> hidden = hiddenApps();
        List<App> result = new ArrayList<>();
        for (App app : cache) {
            if (includeHidden || !hidden.contains(app.key())) result.add(app);
        }
        return result;
    }

    // Carga los iconos en segundo plano para que la lista abra sin tirones.
    private void preloadIcons(List<App> apps) {
        Map<String, Drawable> target = icons;
        new Thread(() -> {
            for (App app : apps) {
                if (!target.containsKey(app.key())) target.put(app.key(), loadIcon(app));
            }
        }).start();
    }

    // ---------- Paquetes de iconos ----------

    private void resetIcons() {
        synchronized (this) {
            packMap = null;
            packResources = null;
        }
        icons = new ConcurrentHashMap<>();
    }

    // Icono del paquete elegido; si no trae uno para la app, el original.
    private Drawable loadIcon(App app) {
        Drawable themed = null;
        synchronized (this) {
            if (packMap == null) readPack();
            String drawable = packMap.get(app.component.toString());
            if (drawable != null && packResources != null) {
                int id = packResources.getIdentifier(drawable, "drawable", packName);
                if (id == 0) id = packResources.getIdentifier(drawable, "mipmap", packName);
                if (id != 0) {
                    try {
                        themed = packResources.getDrawable(id, null);
                    } catch (Resources.NotFoundException e) {
                        themed = null;
                    }
                }
            }
        }
        return themed != null ? themed : app.info.loadIcon(getPackageManager());
    }

    // Lee appfilter.xml, el formato habitual de los paquetes de iconos de Android.
    private void readPack() {
        packMap = new HashMap<>();
        packName = prefs.getString("iconPack", "");
        if (packName.isEmpty()) return;
        try {
            packResources = getPackageManager().getResourcesForApplication(packName);
            int id = packResources.getIdentifier("appfilter", "xml", packName);
            if (id != 0) {
                parseFilter(packResources.getXml(id));
            } else {
                try (InputStream in = packResources.getAssets().open("appfilter.xml")) {
                    XmlPullParser parser = Xml.newPullParser();
                    parser.setInput(in, null);
                    parseFilter(parser);
                }
            }
        } catch (PackageManager.NameNotFoundException | IOException | XmlPullParserException e) {
            packMap.clear();
        }
    }

    private void parseFilter(XmlPullParser parser) throws IOException, XmlPullParserException {
        int event;
        while ((event = parser.next()) != XmlPullParser.END_DOCUMENT) {
            if (event != XmlPullParser.START_TAG || !"item".equals(parser.getName())) continue;
            String component = parser.getAttributeValue(null, "component");
            String drawable = parser.getAttributeValue(null, "drawable");
            if (component != null && drawable != null) packMap.put(component, drawable);
        }
    }

    private Map<String, String> installedPacks() {
        List<Intent> queries = new ArrayList<>();
        queries.add(new Intent("org.adw.launcher.THEMES"));
        queries.add(new Intent("com.gau.go.launcherex.theme"));
        queries.add(new Intent(Intent.ACTION_MAIN).addCategory("com.novalauncher.THEME"));
        Map<String, String> packs = new LinkedHashMap<>();
        for (Intent query : queries) {
            for (ResolveInfo info : getPackageManager().queryIntentActivities(query, 0)) {
                packs.put(info.activityInfo.packageName,
                        info.activityInfo.applicationInfo.loadLabel(getPackageManager()).toString());
            }
        }
        return packs;
    }

    private String packLabel() {
        String label = installedPacks().get(prefs.getString("iconPack", ""));
        return label == null ? "Iconos originales" : label;
    }

    private void chooseIconPack() {
        Map<String, String> packs = installedPacks();
        List<String> ids = new ArrayList<>(packs.keySet());
        String[] names = new String[ids.size() + 1];
        names[0] = "Iconos originales";
        for (int i = 0; i < ids.size(); i++) names[i + 1] = packs.get(ids.get(i));
        int current = ids.indexOf(prefs.getString("iconPack", "")) + 1;
        choose("Paquete de iconos", names, current, which -> {
            prefs.edit().putString("iconPack", which == 0 ? "" : ids.get(which - 1)).apply();
            resetIcons();
            if (cache != null) preloadIcons(cache);
            if (which == 0 && ids.isEmpty()) {
                Toast.makeText(this, "Instala un paquete de iconos desde Play Store",
                        Toast.LENGTH_LONG).show();
            }
            showSettings();
        });
    }

    private Set<String> hiddenApps() {
        return new HashSet<>(prefs.getStringSet("hidden", new HashSet<>()));
    }

    private void open(App app) {
        open(app, (Bundle) null);
    }

    // La app crece desde el punto que se tocó.
    private void open(App app, View from) {
        open(app, ActivityOptions.makeScaleUpAnimation(from, 0, 0,
                from.getWidth(), from.getHeight()).toBundle());
    }

    private void open(App app, Bundle animation) {
        if (lockedApps().contains(app.key()) && hasPin()) {
            authenticate(app.name, () -> launch(app, animation));
        } else {
            launch(app, animation);
        }
    }

    private void launch(App app, Bundle animation) {
        Intent intent = new Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setComponent(app.component)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        try {
            startActivity(intent, animation);
        } catch (RuntimeException e) {
            Toast.makeText(this, "No se pudo abrir " + app.name, Toast.LENGTH_SHORT).show();
        }
    }

    @SuppressLint("WrongConstant")
    private void openNotifications() {
        try {
            Object statusBar = getSystemService("statusbar");
            Class.forName("android.app.StatusBarManager")
                    .getMethod("expandNotificationsPanel").invoke(statusBar);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Toast.makeText(this, "Este teléfono no permite abrir las notificaciones así",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // ---------- Inicio ----------

    private void showHome() {
        screen = HOME;
        savedPage = 0;
        savedScroll = 0;
        hideKeyboard();
        List<App> apps = installedApps(true);

        LinearLayout column = column();
        column.setGravity(Gravity.CENTER_VERTICAL);
        int slots = MIN_SLOTS + get("slots", 0);
        for (int i = 0; i < slots; i++) {
            final int slot = i;
            String saved = prefs.getString("slot" + slot, "");
            App found = null;
            for (App app : apps) {
                if (app.key().equals(saved)) found = app;
            }
            final App app = found;
            TextView item = text(app == null ? "Elegir app" : app.name,
                    APP_SP[get("homeSize", 3)], textColor());
            if (app == null) item.setAlpha(0.5f);
            int space = dp(slots > 7 ? 4 : slots > 5 ? 8 : 12);
            item.setPadding(dp(32), space, dp(32), space);
            item.setOnClickListener(v -> {
                if (app == null) pick(slot);
                else open(app, v);
            });
            item.setOnLongClickListener(v -> {
                if (app == null) {
                    pick(slot);
                    return true;
                }
                Map<String, Runnable> actions = new LinkedHashMap<>();
                actions.put("Cambiar app", () -> pick(slot));
                commonActions(actions, app);
                menu(app.name, actions);
                return true;
            });
            column.addView(item, aligned(GRAVITY[get("homeAlign", 0)]));
        }
        column.setOnLongClickListener(v -> openSettings());

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        homeScroll = scroll;
        scroll.addView(column);

        LinearLayout content = column();
        content.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        content.setOnLongClickListener(v -> openSettings());

        View clock = clock();
        if (clock != null) {
            if (get("zone", 0) < 3) content.addView(clock, 0);
            else content.addView(clock);
        }
        show(content);
    }

    private View clock() {
        int mode = get("clock", 3);
        if (mode == 0) return null;
        int gravity = GRAVITY[get("zone", 0) % 3];
        LinearLayout box = column();
        box.setPadding(0, dp(24), 0, dp(24));
        if (mode == 1 || mode == 3) {
            box.addView(textClock("HH:mm", "h:mm a", TIME_SP[get("timeSize", 2)]), aligned(gravity));
        }
        if (mode == 2 || mode == 3) {
            String format = "EEEE d 'de' MMMM";
            box.addView(textClock(format, format, DATE_SP[get("dateSize", 2)]), aligned(gravity));
        }
        return box;
    }

    private TextClock textClock(String format24, String format12, int size) {
        TextClock view = new TextClock(this);
        view.setFormat24Hour(format24);
        view.setFormat12Hour(format12);
        view.setTextSize(size);
        view.setTextColor(textColor());
        view.setTypeface(font());
        view.setPadding(dp(32), 0, dp(32), 0);
        return view;
    }

    private void pick(int slot) {
        pickInto("slot" + slot, this::showHome);
    }

    private void pickInto(String key, Runnable after) {
        List<App> apps = installedApps(false);
        String[] names = new String[apps.size() + 1];
        names[0] = "(Dejar vacío)";
        for (int i = 0; i < apps.size(); i++) names[i + 1] = apps.get(i).name;
        choose("Elegir app", names, -1, which -> {
            prefs.edit().putString(key, which == 0 ? "" : apps.get(which - 1).key()).apply();
            after.run();
        });
    }

    private String appName(String key) {
        String saved = prefs.getString(key, "");
        for (App app : installedApps(true)) {
            if (app.key().equals(saved)) return app.name;
        }
        return "Ninguna";
    }

    // ---------- Lista de apps ----------

    private void showAll() {
        screen = ALL;
        List<App> apps = installedApps(false);
        int style = get("style", NAMES);
        int size = APP_SP[get("menuSize", 2)];
        // En las cuadrículas el buscador va centrado; en las listas sigue la alineación elegida.
        int gravity = style == NAMES || style == ICON_LIST
                ? GRAVITY[get("menuAlign", 0)] : Gravity.CENTER_HORIZONTAL;

        EditText search = new EditText(this);
        search.setHint("Buscar");
        search.setSingleLine(true);
        search.setTextSize(style == NAMES || style == ICON_LIST ? size : 18);
        search.setTextColor(textColor());
        search.setHintTextColor((textColor() & 0x00FFFFFF) | 0x80000000);
        search.setTypeface(font());
        search.setGravity(gravity);
        search.setImeOptions(EditorInfo.IME_ACTION_GO);

        LinearLayout.LayoutParams searchParams = new LinearLayout.LayoutParams(-1, -2);
        if (style == PAGES) {
            GradientDrawable pill = new GradientDrawable();
            pill.setColor((textColor() & 0x00FFFFFF) | 0x26000000);
            pill.setCornerRadius(dp(28));
            search.setBackground(pill);
            search.setPadding(dp(20), dp(12), dp(20), dp(12));
            searchParams.setMargins(dp(16), dp(8), dp(16), dp(12));
        } else {
            search.setBackgroundColor(Color.TRANSPARENT);
            search.setPadding(dp(24), dp(12), dp(24), dp(16));
        }

        FrameLayout body = new FrameLayout(this);
        List<App> results = new ArrayList<>();
        Runnable refresh = () -> {
            String query = plain(search.getText().toString().trim());
            results.clear();
            Set<String> filed = new HashSet<>();
            if (query.isEmpty()) {
                for (Folder folder : folders()) {
                    App entry = new App(folder.name, null);
                    entry.folder = folder;
                    results.add(entry);
                    filed.addAll(folder.keys);
                }
            }
            for (App app : apps) {
                if (!filed.contains(app.key()) && plain(app.name).contains(query)) results.add(app);
            }
            canReorder = query.isEmpty();
            if (canReorder && get("order", 0) == 1) sortCustom(results);
            shown = results;
            cells.clear();
            body.removeAllViews();
            listScroll = null;
            if (style == PAGES) showPages(body, results);
            else showScroll(body, results, style);
        };
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable s) {
                refresh.run();
            }
        });
        search.setOnEditorActionListener((v, action, event) -> {
            if (!results.isEmpty() && search.length() > 0) open(results.get(0));
            return true;
        });

        LinearLayout content = column();
        content.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));
        content.addView(search, searchParams);
        body.setOnDragListener(dragListener(cells, body, null));

        // Deslizar hacia arriba desde el buscador vuelve al inicio.
        handle = search;
        show(content);
        // Las páginas necesitan saber el alto disponible antes de dibujarse.
        if (style == PAGES) {
            body.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
                if (b - t != ob - ot || r - l != or - ol) body.post(refresh);
            });
        } else {
            refresh.run();
        }
    }

    private void showScroll(FrameLayout body, List<App> apps, int style) {
        LinearLayout list = column();
        if (style == NAMES || style == ICON_LIST) {
            int gravity = GRAVITY[get("menuAlign", 0)];
            for (App app : apps) {
                String label = app.folder != null && style == NAMES ? app.name + "  ›" : app.name;
                TextView item = text(label, APP_SP[get("menuSize", 2)], textColor());
                item.setPadding(dp(16), dp(10), dp(16), dp(10));
                if (style == ICON_LIST) {
                    Drawable icon = icon(app);
                    int side = dp(ICON_DP[get("iconSize", 1)]);
                    icon.setBounds(0, 0, side, side);
                    item.setCompoundDrawablesRelative(icon, null, null, null);
                    item.setCompoundDrawablePadding(dp(16));
                    item.setGravity(Gravity.CENTER_VERTICAL);
                }
                bind(item, app);
                list.addView(item, aligned(gravity));
            }
        } else {
            int columns = 3 + get("columns", 1);
            for (int i = 0; i < apps.size(); i += columns) {
                list.addView(gridRow(apps, i, columns, style != ICONS),
                        new LinearLayout.LayoutParams(-1, -2));
            }
        }
        ScrollView scroll = new ScrollView(this);
        // Si son pocas quedan al centro; si son muchas, con aire arriba.
        list.setGravity(Gravity.CENTER_VERTICAL);
        list.setPadding(dp(8), dp(16), dp(8), dp(8));
        scroll.setFillViewport(true);
        scroll.addView(list);
        listScroll = scroll;
        final int y = savedScroll;
        savedScroll = 0;
        if (y > 0) scroll.post(() -> scroll.scrollTo(0, y));
        body.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
    }

    private void showPages(FrameLayout body, List<App> apps) {
        int width = body.getWidth();
        int columns = 3 + get("columns", 1);
        float textHeight = 13 * 1.35f * getResources().getDisplayMetrics().scaledDensity;
        // Icono, dos líneas de nombre y un respiro arriba y abajo.
        int cell = dp(ICON_DP[get("iconSize", 1)]) + dp(20) + Math.round(2 * textHeight);
        int available = body.getHeight() - dp(36); // espacio para los puntos
        int rows = Math.max(1, available / cell);
        // Las filas se reparten por todo el alto.
        int rowHeight = Math.max(cell, available / rows);
        int perPage = rows * columns;
        int pages = Math.max(1, (apps.size() + perPage - 1) / perPage);

        Pager pager = new Pager(this);
        LinearLayout strip = new LinearLayout(this);
        for (int page = 0; page < pages; page++) {
            LinearLayout grid = column();
            grid.setPadding(dp(12), dp(4), dp(12), 0);
            int last = Math.min(apps.size(), (page + 1) * perPage);
            for (int i = page * perPage; i < last; i += columns) {
                grid.addView(gridRow(apps.subList(0, last), i, columns, true),
                        new LinearLayout.LayoutParams(-1, rowHeight));
            }
            strip.addView(grid, new LinearLayout.LayoutParams(width, -1));
        }
        pager.addView(strip);

        TextView dots = text("", 16, textColor());
        dots.setGravity(Gravity.CENTER);
        dots.setPadding(0, 0, 0, 0);
        final int total = pages;
        pager.onPage = page -> {
            StringBuilder marks = new StringBuilder();
            for (int i = 0; i < total; i++) marks.append(i == page ? "● " : "○ ");
            dots.setText(total > 1 && total <= 15 ? marks.toString().trim() : (page + 1) + " / " + total);
        };
        pager.page = Math.min(savedPage, total - 1);
        pager.onPage.accept(pager.page);
        pager.post(() -> pager.scrollTo(pager.page * width, 0));

        LinearLayout box = column();
        box.addView(pager, new LinearLayout.LayoutParams(-1, 0, 1));
        box.addView(dots, new LinearLayout.LayoutParams(-1, -2));
        body.addView(box, new FrameLayout.LayoutParams(-1, -1));
    }

    private LinearLayout gridRow(List<App> apps, int from, int columns, boolean labels) {
        LinearLayout row = new LinearLayout(this);
        for (int i = from; i < from + columns; i++) {
            LinearLayout cell = column();
            cell.setGravity(Gravity.CENTER);
            cell.setPadding(dp(2), dp(6), dp(2), dp(6));
            if (i < apps.size()) {
                App app = apps.get(i);
                ImageView picture = new ImageView(this);
                picture.setImageDrawable(icon(app));
                picture.setContentDescription(app.name);
                int side = dp(ICON_DP[get("iconSize", 1)]);
                cell.addView(picture, new LinearLayout.LayoutParams(side, side));
                if (labels) {
                    TextView name = text(app.name, 13, textColor());
                    name.setPadding(0, dp(6), 0, 0);
                    name.setGravity(Gravity.CENTER);
                    name.setMaxLines(2);
                    name.setEllipsize(TextUtils.TruncateAt.END);
                    cell.addView(name, new LinearLayout.LayoutParams(-1, -2));
                }
                bind(cell, app);
            }
            row.addView(cell, new LinearLayout.LayoutParams(0, -1, 1));
        }
        return row;
    }

    private void bind(View view, App app) {
        cells.add(new Cell(view, app));
        view.setOnClickListener(v -> {
            if (app.folder != null) openFolder(app.folder.name, v);
            else open(app, v);
        });
        view.setOnLongClickListener(v -> {
            if (canReorder) startDrag(v, app);
            else menuFor(app);
            return true;
        });
    }

    private Drawable icon(App app) {
        if (app.folder != null) return folderIcon(app.folder);
        Drawable icon = icons.get(app.key());
        if (icon == null) {
            icon = loadIcon(app);
            icons.put(app.key(), icon);
        }
        // Copia propia: cada vista fija sus medidas sin afectar a las demás.
        Drawable.ConstantState state = icon.getConstantState();
        return state == null ? icon : state.newDrawable(getResources());
    }

    // Desplazamiento horizontal que se detiene en páginas completas.
    private class Pager extends HorizontalScrollView {
        IntConsumer onPage;
        private int page;
        private float downX;
        private ObjectAnimator glide;

        Pager(Context context) {
            super(context);
            setHorizontalScrollBarEnabled(false);
            setOverScrollMode(OVER_SCROLL_NEVER);
        }

        @Override
        public void fling(int velocity) {}

        void flip(int step) {
            int count = ((LinearLayout) getChildAt(0)).getChildCount();
            page = Math.max(0, Math.min(count - 1, page + step));
            savedPage = page;
            smoothScrollTo(page * getWidth(), 0);
            onPage.accept(page);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                downX = event.getRawX();
                if (glide != null) glide.cancel();
            }
            boolean handled = super.dispatchTouchEvent(event);
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                float moved = event.getRawX() - downX;
                int count = ((LinearLayout) getChildAt(0)).getChildCount();
                if (moved < -dp(40)) page = Math.min(count - 1, page + 1);
                else if (moved > dp(40)) page = Math.max(0, page - 1);
                post(() -> {
                    glide = ObjectAnimator.ofInt(this, "scrollX", page * getWidth());
                    glide.setInterpolator(new DecelerateInterpolator(2f));
                    glide.setDuration(320).start();
                });
                savedPage = page;
                onPage.accept(page);
            }
            return handled;
        }
    }

    private void menuFor(App app) {
        if (app.folder != null) folderMenu(app.folder.name);
        else appMenu(app);
    }

    private void appMenu(App app) {
        Map<String, Runnable> actions = new LinkedHashMap<>();
        actions.put("Agregar a carpeta", () -> chooseFolder(app));
        actions.put("Ocultar app", () -> {
            Set<String> hidden = hiddenApps();
            hidden.add(app.key());
            prefs.edit().putStringSet("hidden", hidden).apply();
            refreshDrawer();
        });
        commonActions(actions, app);
        menu(app.name, actions);
    }

    // Bloqueo, información y desinstalación, iguales en todos los menús.
    private void commonActions(Map<String, Runnable> actions, App app) {
        boolean locked = lockedApps().contains(app.key());
        actions.put(locked ? "Quitar bloqueo" : "Bloquear app", () -> toggleLock(app));
        String name = app.component.getPackageName();
        Uri uri = Uri.fromParts("package", name, null);
        actions.put("Información de la app", () -> guarded(app, () ->
                start(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, uri))));
        // Las apps que vienen con el teléfono no se pueden desinstalar.
        int flags = app.info.activityInfo.applicationInfo.flags;
        if ((flags & (ApplicationInfo.FLAG_SYSTEM | ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)) == 0) {
            actions.put("Desinstalar", () -> guarded(app, () ->
                    start(new Intent(Intent.ACTION_DELETE, uri))));
        }
    }

    private void guarded(App app, Runnable action) {
        if (lockedApps().contains(app.key()) && hasPin()) authenticate(app.name, action);
        else action.run();
    }

    private void start(Intent intent) {
        try {
            startActivity(intent);
        } catch (RuntimeException e) {
            Toast.makeText(this, "No se pudo abrir", Toast.LENGTH_SHORT).show();
        }
    }

    // ---------- Vidrio ----------

    private GradientDrawable glass(int radius, boolean solid) {
        GradientDrawable shape = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                solid ? new int[]{0x66A0A0A0, 0x40404040, 0x55808080}
                        : new int[]{0x40FFFFFF, 0x12FFFFFF, 0x24FFFFFF});
        shape.setCornerRadius(dp(radius));
        shape.setStroke(Math.max(1, dp(1)), 0x55FFFFFF);
        return shape;
    }

    // Gota de vidrio: translúcida, con reflejo arriba y borde claro.
    private Drawable glassIcon() {
        GradientDrawable base = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0x4DFFFFFF, 0x0DFFFFFF, 0x26FFFFFF});
        base.setCornerRadius(dp(17));
        base.setStroke(Math.max(1, dp(1)), 0x80FFFFFF);
        GradientDrawable shine = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x59FFFFFF, 0x00FFFFFF});
        shine.setCornerRadius(dp(13));
        LayerDrawable layers = new LayerDrawable(new Drawable[]{base, shine});
        layers.setLayerInset(1, dp(4), dp(2), dp(4), dp(26));
        return layers;
    }

    private void updateBlur() {
        if (Build.VERSION.SDK_INT < 31) return;
        RenderEffect blur = RenderEffect.createBlurEffect(dp(22), dp(22), Shader.TileMode.CLAMP);
        if (screenRoot != null) {
            screenRoot.setRenderEffect(glassCount > 0 || folderOverlay != null ? blur : null);
        }
        if (folderOverlay != null) folderOverlay.setRenderEffect(glassCount > 0 ? blur : null);
    }

    private void showGlass(Dialog dialog) {
        glassCount++;
        dialog.setOnDismissListener(d -> {
            glassCount--;
            updateBlur();
        });
        // Algunos teléfonos (One UI) anclan los diálogos abajo.
        dialog.getWindow().setGravity(Gravity.CENTER);
        dialog.getWindow().setDimAmount(0.45f);
        dialog.show();
        updateBlur();
    }

    // Para los diálogos con casillas o campos de texto.
    private void glassify(AlertDialog dialog) {
        dialog.getWindow().setBackgroundDrawable(
                new InsetDrawable(glass(32, true), dp(16)));
        showGlass(dialog);
    }

    private AlertDialog.Builder dialogBuilder() {
        return new AlertDialog.Builder(this, R.style.AstraDialog);
    }

    private void menu(String title, Map<String, Runnable> actions) {
        List<Runnable> runs = new ArrayList<>(actions.values());
        choose(title, actions.keySet().toArray(new String[0]), -1, which -> runs.get(which).run());
    }

    private void choose(String title, String[] items, int checked, IntConsumer done) {
        Dialog dialog = new Dialog(this, android.R.style.Theme_DeviceDefault_Dialog_NoActionBar);
        LinearLayout panel = column();
        panel.setPadding(dp(8), dp(18), dp(8), dp(12));
        panel.setBackground(glass(32, true));

        TextView heading = text(title, 20, Color.WHITE);
        heading.setPadding(dp(18), 0, dp(18), dp(10));
        panel.addView(heading);

        LinearLayout list = column();
        for (int i = 0; i < items.length; i++) {
            final int which = i;
            TextView item = text(i == checked ? items[i] + "  ✓" : items[i], 17,
                    Color.WHITE);
            if (i == checked) item.setTypeface(font(), Typeface.BOLD);
            item.setPadding(dp(18), dp(13), dp(18), dp(13));
            GradientDrawable mask = new GradientDrawable();
            mask.setColor(Color.WHITE);
            mask.setCornerRadius(dp(18));
            item.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), null, mask));
            item.setOnClickListener(v -> {
                dialog.dismiss();
                done.accept(which);
            });
            list.addView(item, new LinearLayout.LayoutParams(-1, -2));
        }
        final int limit = Math.round(getResources().getDisplayMetrics().heightPixels * 0.6f);
        ScrollView scroll = new ScrollView(this) {
            @Override
            protected void onMeasure(int width, int height) {
                super.onMeasure(width, MeasureSpec.makeMeasureSpec(limit, MeasureSpec.AT_MOST));
            }
        };
        scroll.addView(list);
        panel.addView(scroll, new LinearLayout.LayoutParams(-1, -2));

        dialog.setContentView(panel);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        showGlass(dialog);
        int width = Math.min(getResources().getDisplayMetrics().widthPixels - dp(48), dp(360));
        dialog.getWindow().setLayout(width, -2);
    }

    private void refreshDrawer() {
        savedScroll = listScroll == null ? 0 : listScroll.getScrollY();
        showAll();
    }

    // ---------- Bloqueo con PIN o huella ----------

    private Set<String> lockedApps() {
        return new HashSet<>(prefs.getStringSet("locked", new HashSet<>()));
    }

    private boolean hasPin() {
        return prefs.contains("pinHash");
    }

    private void toggleLock(App app) {
        Set<String> locked = lockedApps();
        if (locked.contains(app.key())) {
            authenticate("Quitar bloqueo", () -> {
                locked.remove(app.key());
                prefs.edit().putStringSet("locked", locked).apply();
                Toast.makeText(this, app.name + " desbloqueada", Toast.LENGTH_SHORT).show();
            });
            return;
        }
        Runnable lock = () -> {
            locked.add(app.key());
            prefs.edit().putStringSet("locked", locked).apply();
            Toast.makeText(this, app.name + " bloqueada en Astra", Toast.LENGTH_SHORT).show();
        };
        if (hasPin()) lock.run();
        else createPin(lock);
    }

    private void authenticate(String title, Runnable success) {
        if (get("unlock", 0) == 1) {
            checkPin(title, success);
            return;
        }
        try {
            BiometricPrompt.Builder builder = new BiometricPrompt.Builder(this)
                    .setTitle(title)
                    .setNegativeButton("Usar PIN", getMainExecutor(),
                            (dialog, which) -> checkPin(title, success));
            if (Build.VERSION.SDK_INT >= 30) {
                builder.setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_WEAK);
            }
            builder.build().authenticate(new CancellationSignal(), getMainExecutor(),
                    new BiometricPrompt.AuthenticationCallback() {
                        @Override
                        public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                            success.run();
                        }

                        @Override
                        public void onAuthenticationError(int code, CharSequence message) {
                            // Si se cancela no se hace nada; ante cualquier otro problema, se pide el PIN.
                            if (code != BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED
                                    && code != BiometricPrompt.BIOMETRIC_ERROR_CANCELED) {
                                checkPin(title, success);
                            }
                        }
                    });
        } catch (RuntimeException e) {
            checkPin(title, success);
        }
    }

    private void checkPin(String title, Runnable success) {
        long wait = prefs.getLong("waitUntil", 0) - System.currentTimeMillis();
        if (wait > 0 && wait <= 30000) {
            Toast.makeText(this, "Demasiados intentos. Espera " + (wait / 1000 + 1) + " s",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        askPin(title, pin -> {
            if (hash(pin).equals(prefs.getString("pinHash", ""))) {
                prefs.edit().remove("failures").apply();
                success.run();
                return;
            }
            int failures = get("failures", 0) + 1;
            SharedPreferences.Editor edit = prefs.edit().putInt("failures", failures % 5);
            if (failures >= 5) edit.putLong("waitUntil", System.currentTimeMillis() + 30000);
            edit.apply();
            Toast.makeText(this, "PIN incorrecto", Toast.LENGTH_SHORT).show();
        });
    }

    private void createPin(Runnable done) {
        askPin("Crea un PIN de 4 dígitos", first -> askPin("Repite el PIN", second -> {
            if (!first.equals(second)) {
                Toast.makeText(this, "Los PIN no coinciden", Toast.LENGTH_SHORT).show();
                return;
            }
            prefs.edit().putString("salt", UUID.randomUUID().toString()).apply();
            prefs.edit().putString("pinHash", hash(second)).apply();
            done.run();
        }));
    }

    private void askPin(String title, Consumer<String> done) {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4)});
        input.setGravity(Gravity.CENTER);
        input.setTextSize(28);
        input.setTextColor(Color.WHITE);
        AlertDialog dialog = dialogBuilder()
                .setTitle(title)
                .setView(input)
                .setNegativeButton("Cancelar", null)
                .create();
        input.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable text) {
                if (text.length() != 4) return;
                String pin = text.toString();
                dialog.dismiss();
                done.accept(pin);
            }
        });
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        glassify(dialog);
        input.requestFocus();
    }

    private String hash(String pin) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest((prefs.getString("salt", "") + pin)
                    .getBytes(StandardCharsets.UTF_8));
            return Base64.encodeToString(bytes, Base64.NO_WRAP);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private void chooseLocked() {
        List<App> apps = installedApps(true);
        Set<String> locked = lockedApps();
        String[] names = new String[apps.size()];
        boolean[] checked = new boolean[apps.size()];
        for (int i = 0; i < names.length; i++) {
            names[i] = apps.get(i).name;
            checked[i] = locked.contains(apps.get(i).key());
        }
        AlertDialog list = dialogBuilder()
                .setTitle("Marca las apps a bloquear")
                .setMultiChoiceItems(names, checked, (dialog, which, value) -> checked[which] = value)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    Set<String> result = new HashSet<>();
                    for (int i = 0; i < checked.length; i++) {
                        if (checked[i]) result.add(apps.get(i).key());
                    }
                    prefs.edit().putStringSet("locked", result).apply();
                    showSettings();
                })
                .setNegativeButton("Cancelar", null)
                .create();
        glassify(list);
    }

    // ---------- Arrastrar y ordenar ----------

    private void startDrag(View view, App app) {
        if (view.startDragAndDrop(null, new View.DragShadowBuilder(view), new Cell(view, app), 0)) {
            view.setAlpha(0.3f);
        }
    }

    private List<String> savedOrder() {
        List<String> order = new ArrayList<>();
        try {
            JSONArray saved = new JSONArray(prefs.getString("customOrder", "[]"));
            for (int i = 0; i < saved.length(); i++) order.add(saved.getString(i));
        } catch (JSONException e) {
            order.clear();
        }
        return order;
    }

    // Lo que no tiene posición guardada queda al final, en el orden en que llegó.
    private void sortCustom(List<App> entries) {
        Map<String, Integer> position = new HashMap<>();
        for (String id : savedOrder()) position.put(id, position.size());
        entries.sort((a, b) -> Integer.compare(position.getOrDefault(a.id(), Integer.MAX_VALUE),
                position.getOrDefault(b.id(), Integer.MAX_VALUE)));
    }

    private void useCustomOrder() {
        if (get("order", 0) == 0) {
            prefs.edit().putInt("order", 1).apply();
            Toast.makeText(this, "Orden personalizado activado", Toast.LENGTH_SHORT).show();
        }
    }

    private static <T> void move(List<T> list, T item, T target) {
        int to = list.indexOf(target);
        if (to < 0 || !list.remove(item)) return;
        list.add(Math.min(to, list.size()), item);
    }

    // folderName == null: lista principal. Si no, el interior de esa carpeta.
    private View.OnDragListener dragListener(List<Cell> targets, View area, String folderName) {
        return new View.OnDragListener() {
            private float startX, startY, x, y;
            private boolean started, moved, dropped;
            private int direction;
            private long lastFlip;

            private final Runnable autoScroll = new Runnable() {
                @Override
                public void run() {
                    if (direction == 0 || listScroll == null) return;
                    listScroll.scrollBy(0, direction * dp(8));
                    area.postDelayed(this, 16);
                }
            };

            @Override
            public boolean onDrag(View v, DragEvent event) {
                if (!(event.getLocalState() instanceof Cell)) return false;
                Cell source = (Cell) event.getLocalState();
                switch (event.getAction()) {
                    case DragEvent.ACTION_DRAG_STARTED:
                        started = moved = dropped = false;
                        return true;
                    case DragEvent.ACTION_DRAG_LOCATION:
                        x = event.getX();
                        y = event.getY();
                        if (!started) {
                            started = true;
                            startX = x;
                            startY = y;
                        }
                        if (Math.hypot(x - startX, y - startY) > dp(20)) moved = true;
                        if (moved && folderName == null) edges(v);
                        return true;
                    case DragEvent.ACTION_DROP:
                        dropped = true;
                        x = event.getX();
                        y = event.getY();
                        if (!moved) v.post(() -> menu(source.app));
                        else v.post(() -> drop(v, source.app, x, y));
                        return true;
                    case DragEvent.ACTION_DRAG_ENDED:
                        direction = 0;
                        source.view.setAlpha(1f);
                        if (!dropped && !moved) v.post(() -> menu(source.app));
                        return true;
                    default:
                        return true;
                }
            }

            private void menu(App app) {
                if (folderName == null) menuFor(app);
                else removeMenu(app, folderName);
            }

            // Cerca de los bordes, la lista se desplaza o cambia de página.
            private void edges(View v) {
                if (listScroll != null) {
                    int wanted = y < dp(80) ? -1 : y > v.getHeight() - dp(80) ? 1 : 0;
                    if (wanted != direction) {
                        direction = wanted;
                        area.removeCallbacks(autoScroll);
                        area.post(autoScroll);
                    }
                    return;
                }
                Pager pager = findPager(v);
                long now = System.currentTimeMillis();
                if (pager == null || now - lastFlip < 700) return;
                int step = x < dp(32) ? -1 : x > v.getWidth() - dp(32) ? 1 : 0;
                if (step != 0) {
                    lastFlip = now;
                    pager.flip(step);
                }
            }

            private void drop(View v, App app, float dropX, float dropY) {
                if (folderName != null) {
                    int[] place = new int[2];
                    int[] base = new int[2];
                    folderPanel.getLocationInWindow(place);
                    v.getLocationInWindow(base);
                    float px = base[0] + dropX - place[0], py = base[1] + dropY - place[1];
                    if (px < 0 || py < 0 || px > folderPanel.getWidth() || py > folderPanel.getHeight()) {
                        moveToFolder(app, null); // soltada fuera: sale de la carpeta
                        return;
                    }
                }
                int[] base = new int[2];
                v.getLocationInWindow(base);
                float px = base[0] + dropX, py = base[1] + dropY;
                boolean rows = get("style", NAMES) == NAMES || get("style", NAMES) == ICON_LIST;
                Cell best = null;
                boolean inside = false;
                double bestDistance = Double.MAX_VALUE;
                for (Cell cell : targets) {
                    Rect rect = new Rect();
                    if (!cell.view.isAttachedToWindow() || !cell.view.getGlobalVisibleRect(rect)) continue;
                    double distance = rows ? Math.abs(py - rect.exactCenterY())
                            : Math.hypot(px - rect.exactCenterX(), py - rect.exactCenterY());
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        best = cell;
                        inside = rows ? py >= rect.top && py <= rect.bottom
                                : rect.contains((int) px, (int) py);
                    }
                }
                if (best == null || best.app.id().equals(app.id())) return;
                if (folderName != null) {
                    reorderFolder(folderName, app.key(), best.app.key());
                } else if (best.app.folder != null && app.folder == null && inside) {
                    moveToFolder(app, best.app.folder.name);
                } else {
                    List<String> ids = new ArrayList<>();
                    for (App entry : shown) ids.add(entry.id());
                    move(ids, app.id(), best.app.id());
                    useCustomOrder();
                    prefs.edit().putString("customOrder", new JSONArray(ids).toString()).apply();
                    refreshDrawer();
                }
            }
        };
    }

    private Pager findPager(View view) {
        if (view instanceof Pager) return (Pager) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                Pager found = findPager(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private void reorderFolder(String name, String key, String target) {
        List<Folder> folders = folders();
        Folder folder = find(folders, name);
        if (folder == null) return;
        List<String> keys = new ArrayList<>();
        for (App app : folderApps(folder)) keys.add(app.key());
        move(keys, key, target);
        // Conserva al final las apps ocultas o desinstaladas de la carpeta.
        for (String other : folder.keys) {
            if (!keys.contains(other)) keys.add(other);
        }
        folder.keys.clear();
        folder.keys.addAll(keys);
        useCustomOrder();
        saveFolders(folders);
        refreshDrawer();
        openFolder(name, null);
    }

    private List<App> folderApps(Folder folder) {
        List<App> apps = new ArrayList<>();
        for (App app : installedApps(false)) {
            if (folder.keys.contains(app.key())) apps.add(app);
        }
        if (get("order", 0) == 1) {
            apps.sort((a, b) -> Integer.compare(folder.keys.indexOf(a.key()), folder.keys.indexOf(b.key())));
        }
        return apps;
    }

    // ---------- Carpetas ----------

    private List<Folder> folders() {
        List<Folder> folders = new ArrayList<>();
        try {
            JSONArray saved = new JSONArray(prefs.getString("folders", "[]"));
            for (int i = 0; i < saved.length(); i++) {
                JSONObject item = saved.getJSONObject(i);
                Folder folder = new Folder(item.getString("name"));
                JSONArray keys = item.getJSONArray("apps");
                for (int k = 0; k < keys.length(); k++) folder.keys.add(keys.getString(k));
                folders.add(folder);
            }
        } catch (JSONException e) {
            folders.clear();
        }
        return folders;
    }

    private void saveFolders(List<Folder> folders) {
        JSONArray saved = new JSONArray();
        try {
            for (Folder folder : folders) {
                saved.put(new JSONObject().put("name", folder.name)
                        .put("apps", new JSONArray(folder.keys)));
            }
        } catch (JSONException e) {
            return;
        }
        prefs.edit().putString("folders", saved.toString()).apply();
    }

    private Folder find(List<Folder> folders, String name) {
        for (Folder folder : folders) {
            if (folder.name.equals(name)) return folder;
        }
        return null;
    }

    // Una app está como máximo en una carpeta. Con name == null queda suelta.
    private void moveToFolder(App app, String name) {
        List<Folder> folders = folders();
        for (Folder folder : folders) folder.keys.remove(app.key());
        if (name != null) {
            Folder target = find(folders, name);
            if (target == null) {
                target = new Folder(name);
                folders.add(target);
            }
            target.keys.add(app.key());
        }
        folders.removeIf(folder -> folder.keys.isEmpty());
        saveFolders(folders);
        refreshDrawer();
    }

    private void chooseFolder(App app) {
        List<Folder> folders = folders();
        String[] names = new String[folders.size() + 1];
        names[0] = "+ Nueva carpeta";
        for (int i = 0; i < folders.size(); i++) names[i + 1] = folders.get(i).name;
        choose("Agregar a carpeta", names, -1, which -> {
            if (which == 0) askName("Nueva carpeta", "", name -> moveToFolder(app, name));
            else moveToFolder(app, names[which]);
        });
    }

    private void askName(String title, String current, Consumer<String> done) {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("Nombre de la carpeta");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(0x80FFFFFF);
        input.setText(current);
        AlertDialog box = dialogBuilder()
                .setTitle(title)
                .setView(input)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (!name.isEmpty()) done.accept(name);
                })
                .setNegativeButton("Cancelar", null)
                .create();
        glassify(box);
    }

    private void folderMenu(String name) {
        Map<String, Runnable> actions = new LinkedHashMap<>();
        actions.put("Cambiar nombre", () -> askName("Cambiar nombre", name, renamed -> {
            List<Folder> folders = folders();
            Folder folder = find(folders, name);
            if (folder == null || find(folders, renamed) != null) {
                Toast.makeText(this, "Ya existe una carpeta con ese nombre", Toast.LENGTH_SHORT).show();
                return;
            }
            folder.name = renamed;
            saveFolders(folders);
            List<String> ids = savedOrder();
            int at = ids.indexOf("folder:" + name);
            if (at >= 0) ids.set(at, "folder:" + renamed);
            prefs.edit().putString("customOrder", new JSONArray(ids).toString()).apply();
            refreshDrawer();
        }));
        actions.put("Eliminar carpeta", () -> {
            List<Folder> folders = folders();
            folders.removeIf(folder -> folder.name.equals(name));
            saveFolders(folders);
            refreshDrawer();
        });
        menu(name, actions);
    }

    // from == null: se redibuja sin animación.
    private void openFolder(String name, View from) {
        Folder folder = find(folders(), name);
        if (folder == null || screenRoot == null) return;
        removeFolder();
        hideKeyboard();
        List<App> apps = folderApps(folder);
        int style = get("style", NAMES);
        boolean light = get("textColor", 0) == 1;

        LinearLayout panel = column();
        panel.setPadding(dp(10), dp(20), dp(10), dp(18));
        // Vidrio: relleno translúcido con brillo en diagonal y un borde claro.
        GradientDrawable glass = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                light ? new int[]{0xE6FFFFFF, 0xB3FFFFFF, 0xCCFFFFFF}
                        : new int[]{0x59FFFFFF, 0x1FFFFFFF, 0x33FFFFFF});
        glass.setCornerRadius(dp(40));
        glass.setStroke(Math.max(1, dp(1)), 0x80FFFFFF);
        panel.setBackground(glass);
        panel.setElevation(0);
        panel.setClickable(true);

        TextView title = text(name, 22, textColor());
        title.setGravity(Gravity.CENTER);
        panel.addView(title, new LinearLayout.LayoutParams(-1, -2));

        List<Cell> inside = new ArrayList<>();
        int before = cells.size();
        LinearLayout list = column();
        if (style == NAMES || style == ICON_LIST) {
            for (App app : apps) {
                TextView item = text(app.name, APP_SP[get("menuSize", 2)], textColor());
                item.setGravity(Gravity.CENTER);
                if (style == ICON_LIST) {
                    Drawable icon = icon(app);
                    int side = dp(ICON_DP[get("iconSize", 1)]);
                    icon.setBounds(0, 0, side, side);
                    item.setCompoundDrawablesRelative(icon, null, null, null);
                    item.setCompoundDrawablePadding(dp(16));
                    item.setGravity(Gravity.CENTER_VERTICAL);
                }
                folderItem(item, app, inside);
                list.addView(item, new LinearLayout.LayoutParams(-1, -2));
            }
        } else {
            for (int i = 0; i < apps.size(); i += 3) {
                LinearLayout row = gridRow(apps, i, 3, style != ICONS);
                for (int k = 0; k < 3 && i + k < apps.size(); k++) {
                    folderItem(row.getChildAt(k), apps.get(i + k), inside);
                }
                list.addView(row, new LinearLayout.LayoutParams(-1, -2));
            }
        }
        // Las celdas de la carpeta no cuentan como destinos de la lista principal.
        while (cells.size() > before) cells.remove(cells.size() - 1);

        final int limit = Math.round(getResources().getDisplayMetrics().heightPixels * 0.6f);
        ScrollView scroll = new ScrollView(this) {
            @Override
            protected void onMeasure(int width, int height) {
                super.onMeasure(width, MeasureSpec.makeMeasureSpec(limit, MeasureSpec.AT_MOST));
            }
        };
        scroll.addView(list);
        panel.addView(scroll, new LinearLayout.LayoutParams(-1, -2));

        FrameLayout overlay = new FrameLayout(this);
        overlay.setBackgroundColor(light ? 0x33000000 : 0x66000000);
        overlay.setOnClickListener(v -> closeFolder());
        FrameLayout.LayoutParams center = new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER);
        center.setMargins(dp(24), 0, dp(24), 0);
        overlay.addView(panel, center);
        overlay.setOnDragListener(dragListener(inside, overlay, name));
        addContentView(overlay, new ViewGroup.LayoutParams(-1, -1));
        folderOverlay = overlay;
        folderPanel = panel;
        folderDx = folderDy = 0;

        updateBlur();
        if (from == null) return;
        // La carpeta crece desde su icono hasta el centro.
        int[] origin = new int[2];
        from.getLocationInWindow(origin);
        DisplayMetrics screenSize = getResources().getDisplayMetrics();
        folderDx = origin[0] + from.getWidth() / 2f - screenSize.widthPixels / 2f;
        folderDy = origin[1] + from.getHeight() / 2f - screenSize.heightPixels / 2f;
        overlay.setAlpha(0f);
        overlay.animate().alpha(1f).setDuration(220);
        panel.setScaleX(0.25f);
        panel.setScaleY(0.25f);
        panel.setTranslationX(folderDx);
        panel.setTranslationY(folderDy);
        panel.animate().scaleX(1f).scaleY(1f).translationX(0).translationY(0)
                .setDuration(380).setInterpolator(new OvershootInterpolator(0.9f));
    }

    private void folderItem(View view, App app, List<Cell> inside) {
        inside.add(new Cell(view, app));
        view.setOnClickListener(v -> {
            open(app, v);
            v.postDelayed(this::removeFolder, 400);
        });
        view.setOnLongClickListener(v -> {
            startDrag(v, app);
            return true;
        });
    }

    private void removeMenu(App app, String folder) {
        Map<String, Runnable> actions = new LinkedHashMap<>();
        actions.put("Quitar de " + folder, () -> moveToFolder(app, null));
        commonActions(actions, app);
        menu(app.name, actions);
    }

    private void closeFolder() {
        FrameLayout overlay = folderOverlay;
        if (overlay == null) return;
        folderPanel.animate().scaleX(0.25f).scaleY(0.25f).translationX(folderDx).translationY(folderDy)
                .setDuration(220).setInterpolator(new DecelerateInterpolator());
        overlay.animate().alpha(0f).setDuration(220).withEndAction(() -> {
            if (folderOverlay == overlay) removeFolder();
        });
    }

    private void removeFolder() {
        if (folderOverlay == null) return;
        ViewGroup parent = (ViewGroup) folderOverlay.getParent();
        if (parent != null) parent.removeView(folderOverlay);
        folderOverlay = null;
        updateBlur();
    }

    // Icono de carpeta: un cuadro redondeado con las primeras cuatro apps.
    private Drawable folderIcon(Folder folder) {
        int side = dp(ICON_DP[get("iconSize", 1)]);
        Bitmap bitmap = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor((textColor() & 0x00FFFFFF) | 0x33000000);
        canvas.drawRoundRect(0, 0, side, side, side * 0.3f, side * 0.3f, paint);
        int small = Math.round(side * 0.34f);
        int gap = Math.round(side * 0.08f);
        int start = (side - 2 * small - gap) / 2;
        int count = 0;
        for (App app : installedApps(false)) {
            if (!folder.keys.contains(app.key())) continue;
            Drawable icon = icon(app);
            int left = start + (count % 2) * (small + gap);
            int top = start + (count / 2) * (small + gap);
            icon.setBounds(left, top, left + small, top + small);
            icon.draw(canvas);
            if (++count == 4) break;
        }
        return new BitmapDrawable(getResources(), bitmap);
    }

    private static String plain(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    // ---------- Opciones ----------

    private boolean openSettings() {
        openPage(0);
        return true;
    }

    private void openPage(int page) {
        settingsPage = page;
        settingsScroll = 0;
        settingsView = null;
        screen = SETTINGS;
        drawn = HOME; // fuerza la animación
        showSettings();
    }

    private void showSettings() {
        if (settingsView != null) settingsScroll = settingsView.getScrollY();
        screen = SETTINGS;
        hideKeyboard();
        LinearLayout list = column();
        list.setPadding(dp(16), dp(12), dp(16), dp(32));
        int page = settingsPage;
        title(list, page);

        if (page == 0) {
            category(list, 1, R.drawable.ic_clock, "Qué mostrar, dónde y en qué tamaño");
            category(list, 2, R.drawable.ic_home, "Cantidad de apps, alineación y letra");
            category(list, 3, R.drawable.ic_gesture, "Apps al deslizar hacia los lados");
            category(list, 4, R.drawable.ic_apps, "Estilo, columnas y apps ocultas");
            category(list, 5, R.drawable.ic_palette, "Letra, colores y fondo");
            card(list, R.drawable.ic_lock, PAGE_TITLE[6], "Bloquear apps con PIN o huella", () -> {
                if (hasPin()) authenticate("Seguridad", () -> openPage(6));
                else openPage(6);
            });
            card(list, R.drawable.ic_star, "Créditos", "Astra · DFx & Claude", null);
        } else if (page == 1) {
            option(list, R.drawable.ic_clock, "Mostrar", "clock", CLOCK, 3);
            option(list, R.drawable.ic_position, "Posición", "zone", ZONE, 0);
            option(list, R.drawable.ic_size, "Tamaño de la hora", "timeSize", SIZE, 2);
            option(list, R.drawable.ic_calendar, "Tamaño de la fecha", "dateSize", SIZE, 2);
        } else if (page == 2) {
            option(list, R.drawable.ic_number, "Cantidad de apps", "slots", SLOT_COUNT, 0);
            option(list, R.drawable.ic_align, "Alineación", "homeAlign", ALIGN, 0);
            option(list, R.drawable.ic_size, "Tamaño de letra", "homeSize", SIZE, 3);
        } else if (page == 3) {
            row(list, R.drawable.ic_gesture, "Deslizar desde la derecha al centro",
                    appName(SWIPE_LEFT), () -> pickInto(SWIPE_LEFT, this::showSettings));
            row(list, R.drawable.ic_gesture, "Deslizar desde la izquierda al centro",
                    appName(SWIPE_RIGHT), () -> pickInto(SWIPE_RIGHT, this::showSettings));
        } else if (page == 4) {
            option(list, R.drawable.ic_style, "Estilo", "style", STYLE, NAMES);
            option(list, R.drawable.ic_number, "Orden", "order", ORDER, 0);
            option(list, R.drawable.ic_columns, "Columnas (cuadrículas)", "columns", COLUMNS, 1);
            option(list, R.drawable.ic_apps, "Tamaño de iconos", "iconSize", ICON_SIZE, 1);
            row(list, R.drawable.ic_style, "Paquete de iconos", packLabel(), this::chooseIconPack);
            option(list, R.drawable.ic_align, "Alineación", "menuAlign", ALIGN, 0);
            option(list, R.drawable.ic_size, "Tamaño de letra", "menuSize", SIZE, 2);
            row(list, R.drawable.ic_eye, "Apps ocultas", hiddenApps().size() + " ocultas", this::chooseHidden);
        } else if (page == 6) {
            row(list, R.drawable.ic_lock, "PIN de 4 dígitos", hasPin() ? "Cambiar PIN" : "Crear PIN",
                    () -> createPin(this::showSettings));
            option(list, R.drawable.ic_eye, "Desbloquear con", "unlock", UNLOCK, 0);
            row(list, R.drawable.ic_apps, "Apps bloqueadas", lockedApps().size() + " bloqueadas", () -> {
                if (hasPin()) chooseLocked();
                else createPin(this::chooseLocked);
            });
            TextView notice = text("El bloqueo solo actúa al abrir apps desde Astra. No protege "
                    + "desde notificaciones, apps recientes u otro launcher.", 13, 0xFF9AA0B4);
            list.addView(notice);
        } else {
            option(list, R.drawable.ic_font, "Tipo de letra", "font", FONT, 0);
            option(list, R.drawable.ic_color, "Color de letra", "textColor", TEXT_COLOR, 0);
            row(list, R.drawable.ic_image, "Fondo de pantalla",
                    BACKGROUND[get("background", 0)], this::chooseBackground);
            option(list, R.drawable.ic_eye, "Barra de notificaciones", "hideBar", BAR, 0);
            option(list, R.drawable.ic_color, "Oscurecer fondo de foto", "dim", DIM, 1);
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setFitsSystemWindows(true);
        scroll.addView(list);
        settingsView = scroll;
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        root.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
        folderOverlay = null;
        screenRoot = root;
        setContentView(root);
        updateBlur();
        bars(false);
        if (drawn != SETTINGS) {
            animate(list, dp(48), 0);
            drawn = SETTINGS;
        }
        final int y = settingsScroll;
        scroll.post(() -> scroll.scrollTo(0, y));
    }

    private void title(LinearLayout list, int page) {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        ImageView back = new ImageView(this);
        back.setImageResource(R.drawable.ic_back);
        back.setContentDescription("Volver");
        back.setPadding(dp(12), dp(12), dp(12), dp(12));
        back.setOnClickListener(v -> onBackPressed());
        bar.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));
        TextView name = text(PAGE_TITLE[page], 24, Color.WHITE);
        name.setPadding(dp(8), 0, 0, 0);
        bar.addView(name);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(12);
        list.addView(bar, params);
    }

    private void category(LinearLayout list, int page, int icon, String summary) {
        card(list, icon, PAGE_TITLE[page], summary, () -> openPage(page));
    }

    private void row(LinearLayout list, int icon, String label, String value, Runnable action) {
        card(list, icon, label, value, action);
    }

    private void card(LinearLayout list, int icon, String label, String value, Runnable action) {
        LinearLayout card = new LinearLayout(this);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(14), dp(14), dp(14));
        card.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), glass(26, false), null));

        ImageView picture = new ImageView(this);
        picture.setImageResource(icon);
        picture.setPadding(dp(10), dp(10), dp(10), dp(10));
        picture.setBackground(glassIcon());
        card.addView(picture, new LinearLayout.LayoutParams(dp(48), dp(48)));

        LinearLayout texts = column();
        texts.setPadding(dp(14), 0, dp(8), 0);
        TextView name = text(label, 17, Color.WHITE);
        name.setPadding(0, 0, 0, 0);
        TextView detail = text(value, 13, 0xFF9AA0B4);
        detail.setPadding(0, dp(2), 0, 0);
        texts.addView(name);
        texts.addView(detail);
        card.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));

        if (action != null) {
            ImageView chevron = new ImageView(this);
            chevron.setImageResource(R.drawable.ic_chevron);
            chevron.setAlpha(0.5f);
            card.addView(chevron, new LinearLayout.LayoutParams(dp(20), dp(20)));
            card.setOnClickListener(v -> action.run());
        }
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(10);
        list.addView(card, params);
    }

    private void option(LinearLayout list, int icon, String label, String key, String[] values, int fallback) {
        row(list, icon, label, values[get(key, fallback)],
                () -> choose(label, values, get(key, fallback), which -> {
                    prefs.edit().putInt(key, which).apply();
                    showSettings();
                }));
    }

    private void chooseHidden() {
        List<App> apps = installedApps(true);
        Set<String> hidden = hiddenApps();
        String[] names = new String[apps.size()];
        boolean[] checked = new boolean[apps.size()];
        for (int i = 0; i < names.length; i++) {
            names[i] = apps.get(i).name;
            checked[i] = hidden.contains(apps.get(i).key());
        }
        AlertDialog list = dialogBuilder()
                .setTitle("Marca las apps a ocultar")
                .setMultiChoiceItems(names, checked, (dialog, which, value) -> checked[which] = value)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    Set<String> result = new HashSet<>();
                    for (int i = 0; i < checked.length; i++) {
                        if (checked[i]) result.add(apps.get(i).key());
                    }
                    prefs.edit().putStringSet("hidden", result).apply();
                    showSettings();
                })
                .setNegativeButton("Cancelar", null)
                .create();
        glassify(list);
    }

    private void chooseBackground() {
        choose("Fondo de pantalla", BACKGROUND, get("background", 0), which -> {
                    if (which == BG_IMAGE) {
                        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT)
                                .addCategory(Intent.CATEGORY_OPENABLE)
                                .setType("image/*");
                        try {
                            startActivityForResult(intent, PICK_IMAGE);
                        } catch (RuntimeException e) {
                            Toast.makeText(this, "No hay selector de imágenes", Toast.LENGTH_SHORT).show();
                        }
                        return;
                    }
                    SharedPreferences.Editor edit = prefs.edit().putInt("background", which);
                    // Los fondos claros usan letra negra; los oscuros, blanca.
                    if (which < BG_PHONE) {
                        edit.putInt("textColor", Color.luminance(BACKGROUND_COLOR[which]) > 0.5f ? 1 : 0);
                    }
                    edit.apply();
                    showSettings();
        });
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != PICK_IMAGE || result != RESULT_OK || data == null) return;
        Uri uri = data.getData();
        if (uri == null) return;
        try {
            Bitmap bitmap = decode(ImageDecoder.createSource(getContentResolver(), uri));
            try (FileOutputStream out = new FileOutputStream(imageFile())) {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out);
            }
            image = bitmap;
            prefs.edit().putInt("background", BG_IMAGE).apply();
        } catch (IOException | RuntimeException e) {
            Toast.makeText(this, "No se pudo usar esa imagen", Toast.LENGTH_SHORT).show();
        }
    }

    private Bitmap decode(ImageDecoder.Source source) throws IOException {
        int limit = Math.max(getResources().getDisplayMetrics().widthPixels,
                getResources().getDisplayMetrics().heightPixels);
        return ImageDecoder.decodeBitmap(source, (decoder, info, src) -> {
            int largest = Math.max(info.getSize().getWidth(), info.getSize().getHeight());
            decoder.setTargetSampleSize(Math.max(1, largest / limit));
            decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
        });
    }

    private File imageFile() {
        return new File(getFilesDir(), "fondo.jpg");
    }

    // ---------- Vistas ----------

    private void show(View content) {
        settingsView = null;
        int background = get("background", 0);
        FrameLayout root = new FrameLayout(this);
        if (background < BG_PHONE) {
            root.setBackgroundColor(BACKGROUND_COLOR[background]);
        } else {
            if (background == BG_IMAGE) {
                if (image == null && imageFile().exists()) {
                    try {
                        image = decode(ImageDecoder.createSource(imageFile()));
                    } catch (IOException e) {
                        image = null;
                    }
                }
                ImageView picture = new ImageView(this);
                picture.setScaleType(ImageView.ScaleType.CENTER_CROP);
                picture.setImageBitmap(image);
                root.setBackgroundColor(Color.BLACK);
                root.addView(picture, new FrameLayout.LayoutParams(-1, -1));
            }
            View shade = new View(this);
            shade.setBackgroundColor(DIM_COLOR[get("dim", 1)]);
            root.addView(shade, new FrameLayout.LayoutParams(-1, -1));
        }
        if (Build.VERSION.SDK_INT >= 30) {
            content.setOnApplyWindowInsetsListener((v, insets) -> {
                Insets space = insets.getInsets(WindowInsets.Type.systemBars()
                        | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                v.setPadding(space.left, space.top, space.right, space.bottom);
                return insets;
            });
        } else {
            content.setFitsSystemWindows(true);
        }
        folderOverlay = null;
        screenRoot = root;
        FrameLayout.LayoutParams area = new FrameLayout.LayoutParams(-1, -1);
        // Sin la barra, se deja espacio para que la cámara no tape el contenido.
        if (get("hideBar", 0) == 1) area.topMargin = dp(32);
        root.addView(content, area);
        setContentView(root);
        bars(get("textColor", 0) == 1);
        if (screen != drawn) {
            // La lista sube desde abajo; al volver, el inicio baja suavemente.
            animate(content, 0, screen == ALL ? dp(96) : -dp(32));
            drawn = screen;
        }
    }

    private void animate(View view, int x, int y) {
        view.setAlpha(0f);
        view.setTranslationX(x);
        view.setTranslationY(y);
        view.animate().alpha(1f).translationX(0).translationY(0)
                .setDuration(280).setInterpolator(new DecelerateInterpolator(2f)).withLayer();
    }

    @SuppressWarnings("deprecation")
    private void bars(boolean darkIcons) {
        getWindow().getDecorView().setSystemUiVisibility(darkIcons
                ? View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR : 0);
        applyStatusBar();
    }

    @SuppressWarnings("deprecation")
    private void applyStatusBar() {
        boolean hide = prefs.getInt("hideBar", 0) == 1;
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller == null) return;
            if (hide) {
                controller.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                controller.hide(WindowInsets.Type.statusBars());
            } else {
                controller.show(WindowInsets.Type.statusBars());
            }
        } else if (hide) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        } else {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        }
    }

    private void hideKeyboard() {
        View focus = getCurrentFocus();
        if (focus != null) {
            getSystemService(InputMethodManager.class).hideSoftInputFromWindow(focus.getWindowToken(), 0);
        }
    }

    private int get(String key, int fallback) {
        return prefs.getInt(key, fallback);
    }

    private int textColor() {
        return get("textColor", 0) == 1 ? Color.BLACK : Color.WHITE;
    }

    private Typeface font() {
        return Typeface.create(FAMILY[get("font", 0)], Typeface.NORMAL);
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private LinearLayout.LayoutParams aligned(int gravity) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
        params.gravity = gravity;
        return params;
    }

    private TextView text(String value, int size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setTypeface(font());
        view.setPadding(dp(32), dp(12), dp(32), dp(12));
        return view;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
