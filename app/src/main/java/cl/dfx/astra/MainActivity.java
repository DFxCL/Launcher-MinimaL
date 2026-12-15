package cl.dfx.astra;

import android.app.Activity;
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

    private static final String[] PAGE_TITLE = {"Opciones", "Hora y fecha", "Inicio", "Gestos",
            "Lista de apps", "Apariencia"};
    private static final int[] COLORS = {0xFF5B5F73, 0xFF3D6FE0, 0xFF2E9E6B, 0xFFD9822B,
            0xFF7B5CD6, 0xFFD4527A};

    private static class App {
        final String name;
        final ComponentName component;
        App(String name, ComponentName component) {
            this.name = name;
            this.component = component;
        }
        ResolveInfo info;
        String key() {
            return component.flattenToString();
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
    private final Map<String, Drawable> icons = new ConcurrentHashMap<>();
    private List<App> cache;
    private LauncherApps.Callback packages;
    private int drawn = HOME;
    private int settingsPage;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("home", MODE_PRIVATE);
        gestures = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent event) {
                atBottom = homeScroll == null || !homeScroll.canScrollVertically(1);
                atTop = homeScroll == null || !homeScroll.canScrollVertically(-1);
                return false;
            }

            @Override
            public boolean onFling(MotionEvent start, MotionEvent end, float vx, float vy) {
                if (screen != HOME || start == null) return false;
                float dx = end.getX() - start.getX();
                float dy = end.getY() - start.getY();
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

    @Override
    protected void onDestroy() {
        getSystemService(LauncherApps.class).unregisterCallback(packages);
        super.onDestroy();
    }

    private void reloadApps() {
        cache = null;
        icons.clear();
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
        if (screen == SETTINGS && settingsPage != 0) {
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
        PackageManager manager = getPackageManager();
        new Thread(() -> {
            for (App app : apps) {
                if (!icons.containsKey(app.key())) icons.put(app.key(), app.info.loadIcon(manager));
            }
        }).start();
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
                pick(slot);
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
        new AlertDialog.Builder(this)
                .setTitle("Elegir app")
                .setItems(names, (dialog, which) -> {
                    prefs.edit().putString(key, which == 0 ? "" : apps.get(which - 1).key()).apply();
                    after.run();
                })
                .show();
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
            searchParams.setMargins(dp(24), dp(16), dp(24), dp(8));
        } else {
            search.setBackgroundColor(Color.TRANSPARENT);
            search.setPadding(dp(32), dp(24), dp(32), dp(16));
        }

        FrameLayout body = new FrameLayout(this);
        List<App> results = new ArrayList<>();
        Runnable refresh = () -> {
            String query = plain(search.getText().toString().trim());
            results.clear();
            for (App app : apps) {
                if (plain(app.name).contains(query)) results.add(app);
            }
            body.removeAllViews();
            if (style == PAGES) showPages(body, results);
            else showScroll(body, results, style, query.isEmpty());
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
        content.addView(search, searchParams);
        content.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));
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

    private void showScroll(FrameLayout body, List<App> apps, int style, boolean withSettings) {
        LinearLayout list = column();
        if (style == NAMES || style == ICON_LIST) {
            int gravity = GRAVITY[get("menuAlign", 0)];
            for (App app : apps) {
                TextView item = text(app.name, APP_SP[get("menuSize", 2)], textColor());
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
        if (withSettings) {
            list.addView(settingsLink(), aligned(style == NAMES || style == ICON_LIST
                    ? GRAVITY[get("menuAlign", 0)] : Gravity.CENTER_HORIZONTAL));
        }
        ScrollView scroll = new ScrollView(this);
        scroll.addView(list);
        body.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
    }

    private void showPages(FrameLayout body, List<App> apps) {
        int width = body.getWidth();
        int columns = 3 + get("columns", 1);
        float textHeight = 14 * 1.4f * getResources().getDisplayMetrics().scaledDensity;
        int cell = dp(ICON_DP[get("iconSize", 1)]) + dp(32) + Math.round(textHeight);
        int footer = dp(72);
        int rows = Math.max(1, (body.getHeight() - footer) / cell);
        int perPage = rows * columns;
        int pages = Math.max(1, (apps.size() + perPage - 1) / perPage);

        Pager pager = new Pager(this);
        LinearLayout strip = new LinearLayout(this);
        for (int page = 0; page < pages; page++) {
            LinearLayout grid = column();
            int last = Math.min(apps.size(), (page + 1) * perPage);
            for (int i = page * perPage; i < last; i += columns) {
                grid.addView(gridRow(apps.subList(0, last), i, columns, true),
                        new LinearLayout.LayoutParams(-1, cell));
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
        pager.onPage.accept(0);

        TextView settings = settingsLink();
        settings.setTextSize(14);
        settings.setPadding(dp(16), dp(8), dp(16), dp(8));

        LinearLayout box = column();
        box.addView(pager, new LinearLayout.LayoutParams(-1, 0, 1));
        box.addView(dots, new LinearLayout.LayoutParams(-1, -2));
        box.addView(settings, aligned(Gravity.CENTER_HORIZONTAL));
        body.addView(box, new FrameLayout.LayoutParams(-1, -1));
    }

    private LinearLayout gridRow(List<App> apps, int from, int columns, boolean labels) {
        LinearLayout row = new LinearLayout(this);
        for (int i = from; i < from + columns; i++) {
            LinearLayout cell = column();
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setPadding(dp(4), dp(12), dp(4), dp(12));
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
                    name.setSingleLine(true);
                    name.setEllipsize(TextUtils.TruncateAt.END);
                    cell.addView(name, new LinearLayout.LayoutParams(-1, -2));
                }
                bind(cell, app);
            }
            row.addView(cell, new LinearLayout.LayoutParams(0, -2, 1));
        }
        return row;
    }

    private void bind(View view, App app) {
        view.setOnClickListener(v -> open(app, v));
        view.setOnLongClickListener(v -> {
            appMenu(app);
            return true;
        });
    }

    private Drawable icon(App app) {
        Drawable icon = icons.get(app.key());
        if (icon == null) {
            icon = app.info.loadIcon(getPackageManager());
            icons.put(app.key(), icon);
        }
        // Copia propia: cada vista fija sus medidas sin afectar a las demás.
        Drawable.ConstantState state = icon.getConstantState();
        return state == null ? icon : state.newDrawable(getResources());
    }

    private TextView settingsLink() {
        TextView settings = text("Opciones de Astra", 18, textColor());
        settings.setAlpha(0.5f);
        settings.setOnClickListener(v -> openSettings());
        return settings;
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
                onPage.accept(page);
            }
            return handled;
        }
    }

    private void appMenu(App app) {
        new AlertDialog.Builder(this)
                .setTitle(app.name)
                .setItems(new String[]{"Ocultar app"}, (dialog, which) -> {
                    Set<String> hidden = hiddenApps();
                    hidden.add(app.key());
                    prefs.edit().putStringSet("hidden", hidden).apply();
                    showAll();
                })
                .show();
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
            card(list, R.drawable.ic_star, COLORS[0], "Créditos", "Astra · DFx & Claude", null);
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
            option(list, R.drawable.ic_columns, "Columnas (cuadrículas)", "columns", COLUMNS, 1);
            option(list, R.drawable.ic_apps, "Tamaño de iconos", "iconSize", ICON_SIZE, 1);
            option(list, R.drawable.ic_align, "Alineación", "menuAlign", ALIGN, 0);
            option(list, R.drawable.ic_size, "Tamaño de letra", "menuSize", SIZE, 2);
            row(list, R.drawable.ic_eye, "Apps ocultas", hiddenApps().size() + " ocultas", this::chooseHidden);
        } else {
            option(list, R.drawable.ic_font, "Tipo de letra", "font", FONT, 0);
            option(list, R.drawable.ic_color, "Color de letra", "textColor", TEXT_COLOR, 0);
            row(list, R.drawable.ic_image, "Fondo de pantalla",
                    BACKGROUND[get("background", 0)], this::chooseBackground);
            option(list, R.drawable.ic_color, "Oscurecer fondo de foto", "dim", DIM, 1);
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF07080D);
        scroll.setFitsSystemWindows(true);
        scroll.addView(list);
        settingsView = scroll;
        setContentView(scroll);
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
        card(list, icon, COLORS[page], PAGE_TITLE[page], summary, () -> openPage(page));
    }

    private void row(LinearLayout list, int icon, String label, String value, Runnable action) {
        card(list, icon, COLORS[settingsPage], label, value, action);
    }

    private void card(LinearLayout list, int icon, int color, String label, String value, Runnable action) {
        LinearLayout card = new LinearLayout(this);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(14), dp(14), dp(14));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(0xFF171A24);
        shape.setCornerRadius(dp(20));
        card.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), shape, null));

        ImageView picture = new ImageView(this);
        picture.setImageResource(icon);
        picture.setPadding(dp(10), dp(10), dp(10), dp(10));
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(color);
        picture.setBackground(circle);
        card.addView(picture, new LinearLayout.LayoutParams(dp(44), dp(44)));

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
        row(list, icon, label, values[get(key, fallback)], () -> new AlertDialog.Builder(this)
                .setTitle(label)
                .setSingleChoiceItems(values, get(key, fallback), (dialog, which) -> {
                    prefs.edit().putInt(key, which).apply();
                    dialog.dismiss();
                    showSettings();
                })
                .show());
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
        new AlertDialog.Builder(this)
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
                .show();
    }

    private void chooseBackground() {
        new AlertDialog.Builder(this)
                .setTitle("Fondo de pantalla")
                .setSingleChoiceItems(BACKGROUND, get("background", 0), (dialog, which) -> {
                    dialog.dismiss();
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
                })
                .show();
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
        content.setFitsSystemWindows(true);
        root.addView(content, new FrameLayout.LayoutParams(-1, -1));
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
