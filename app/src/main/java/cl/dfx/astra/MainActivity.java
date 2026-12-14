package cl.dfx.astra;

import android.app.Activity;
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
    private static final int SLOTS = 5;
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

    private static class App {
        final String name;
        final ComponentName component;
        App(String name, ComponentName component) {
            this.name = name;
            this.component = component;
        }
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

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("home", MODE_PRIVATE);
        gestures = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onFling(MotionEvent start, MotionEvent end, float vx, float vy) {
                if (screen != HOME || start == null) return false;
                float up = start.getY() - end.getY();
                if (up > dp(80) && up > Math.abs(start.getX() - end.getX())) {
                    showAll();
                    return true;
                }
                return false;
            }
        });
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
        if (screen != HOME) {
            settingsScroll = 0;
            showHome();
        }
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        gestures.onTouchEvent(event);
        return super.dispatchTouchEvent(event);
    }

    // ---------- Apps ----------

    private List<App> installedApps(boolean includeHidden) {
        Intent query = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        Set<String> hidden = hiddenApps();
        List<App> apps = new ArrayList<>();
        for (ResolveInfo info : getPackageManager().queryIntentActivities(query, 0)) {
            if (info.activityInfo.packageName.equals(getPackageName())) continue;
            App app = new App(info.loadLabel(getPackageManager()).toString(),
                    new ComponentName(info.activityInfo.packageName, info.activityInfo.name));
            if (includeHidden || !hidden.contains(app.key())) apps.add(app);
        }
        Collator collator = Collator.getInstance();
        apps.sort((a, b) -> collator.compare(a.name, b.name));
        return apps;
    }

    private Set<String> hiddenApps() {
        return new HashSet<>(prefs.getStringSet("hidden", new HashSet<>()));
    }

    private void open(App app) {
        Intent intent = new Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setComponent(app.component)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        try {
            startActivity(intent);
        } catch (RuntimeException e) {
            Toast.makeText(this, "No se pudo abrir " + app.name, Toast.LENGTH_SHORT).show();
        }
    }

    // ---------- Inicio ----------

    private void showHome() {
        screen = HOME;
        hideKeyboard();
        List<App> apps = installedApps(true);

        LinearLayout column = column();
        column.setGravity(Gravity.CENTER_VERTICAL);
        for (int i = 0; i < SLOTS; i++) {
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
            item.setOnClickListener(v -> {
                if (app == null) pick(slot);
                else open(app);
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
        List<App> apps = installedApps(false);
        String[] names = new String[apps.size() + 1];
        names[0] = "(Dejar vacío)";
        for (int i = 0; i < apps.size(); i++) names[i + 1] = apps.get(i).name;
        new AlertDialog.Builder(this)
                .setTitle("Elegir app")
                .setItems(names, (dialog, which) -> {
                    String key = which == 0 ? "" : apps.get(which - 1).key();
                    prefs.edit().putString("slot" + slot, key).apply();
                    showHome();
                })
                .show();
    }

    // ---------- Lista de apps ----------

    private void showAll() {
        screen = ALL;
        List<App> apps = installedApps(false);
        LinearLayout list = column();
        int gravity = GRAVITY[get("menuAlign", 0)];
        int size = APP_SP[get("menuSize", 2)];

        EditText search = new EditText(this);
        search.setHint("Buscar");
        search.setSingleLine(true);
        search.setTextSize(size);
        search.setTextColor(textColor());
        search.setHintTextColor((textColor() & 0x00FFFFFF) | 0x80000000);
        search.setTypeface(font());
        search.setGravity(gravity);
        search.setBackgroundColor(Color.TRANSPARENT);
        search.setImeOptions(EditorInfo.IME_ACTION_GO);
        search.setPadding(dp(32), dp(24), dp(32), dp(16));

        List<App> results = new ArrayList<>();
        Runnable refresh = () -> {
            String query = plain(search.getText().toString().trim());
            results.clear();
            list.removeAllViews();
            for (App app : apps) {
                if (!plain(app.name).contains(query)) continue;
                results.add(app);
                TextView item = text(app.name, size, textColor());
                item.setOnClickListener(v -> open(app));
                item.setOnLongClickListener(v -> {
                    appMenu(app);
                    return true;
                });
                list.addView(item, aligned(gravity));
            }
            if (query.isEmpty()) {
                TextView settings = text("Opciones de Astra", size, textColor());
                settings.setAlpha(0.5f);
                settings.setOnClickListener(v -> openSettings());
                list.addView(settings, aligned(gravity));
            }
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
        refresh.run();

        ScrollView scroll = new ScrollView(this);
        scroll.addView(list);
        LinearLayout content = column();
        content.addView(search, new LinearLayout.LayoutParams(-1, -2));
        content.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        show(content);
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
        screen = SETTINGS;
        settingsScroll = 0;
        settingsView = null;
        showSettings();
        return true;
    }

    private void showSettings() {
        if (settingsView != null) settingsScroll = settingsView.getScrollY();
        screen = SETTINGS;
        hideKeyboard();
        LinearLayout list = column();
        list.setPadding(0, dp(16), 0, dp(32));

        header(list, "Hora y fecha");
        option(list, "Mostrar", "clock", CLOCK, 3);
        option(list, "Posición", "zone", ZONE, 0);
        option(list, "Tamaño de la hora", "timeSize", SIZE, 2);
        option(list, "Tamaño de la fecha", "dateSize", SIZE, 2);

        header(list, "Inicio");
        option(list, "Alineación", "homeAlign", ALIGN, 0);
        option(list, "Tamaño de letra", "homeSize", SIZE, 3);

        header(list, "Lista de apps");
        option(list, "Alineación", "menuAlign", ALIGN, 0);
        option(list, "Tamaño de letra", "menuSize", SIZE, 2);
        row(list, "Apps ocultas", hiddenApps().size() + " ocultas", this::chooseHidden);

        header(list, "Apariencia");
        option(list, "Tipo de letra", "font", FONT, 0);
        option(list, "Color de letra", "textColor", TEXT_COLOR, 0);
        row(list, "Fondo de pantalla", BACKGROUND[get("background", 0)], this::chooseBackground);
        option(list, "Oscurecer fondo de foto", "dim", DIM, 1);

        header(list, "Créditos");
        TextView credits = text("Astra\nDFx & Claude", 18, Color.WHITE);
        list.addView(credits);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.BLACK);
        scroll.setFitsSystemWindows(true);
        scroll.addView(list);
        settingsView = scroll;
        setContentView(scroll);
        bars(false);
        final int y = settingsScroll;
        scroll.post(() -> scroll.scrollTo(0, y));
    }

    private void header(LinearLayout list, String title) {
        TextView view = text(title.toUpperCase(Locale.getDefault()), 13, Color.GRAY);
        view.setPadding(dp(32), dp(28), dp(32), dp(4));
        list.addView(view);
    }

    private void row(LinearLayout list, String label, String value, Runnable action) {
        TextView view = text(label + "\n" + value, 18, Color.WHITE);
        view.setOnClickListener(v -> action.run());
        list.addView(view, new LinearLayout.LayoutParams(-1, -2));
    }

    private void option(LinearLayout list, String label, String key, String[] values, int fallback) {
        row(list, label, values[get(key, fallback)], () -> new AlertDialog.Builder(this)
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
