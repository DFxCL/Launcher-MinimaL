package cl.minimo.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.Collator;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private static final int SLOTS = 5;

    private static class App {
        final String name;
        final ComponentName component;
        App(String name, ComponentName component) {
            this.name = name;
            this.component = component;
        }
    }

    private SharedPreferences prefs;
    private GestureDetector gestures;
    private boolean showingAll;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("home", MODE_PRIVATE);
        gestures = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onFling(MotionEvent start, MotionEvent end, float vx, float vy) {
                if (showingAll || start == null) return false;
                if (start.getY() - end.getY() > dp(80)) {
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
        showHome();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        showHome();
    }

    @Override
    public void onBackPressed() {
        if (showingAll) showHome();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        gestures.onTouchEvent(event);
        return super.dispatchTouchEvent(event);
    }

    private List<App> installedApps() {
        Intent query = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        List<App> apps = new ArrayList<>();
        for (ResolveInfo info : getPackageManager().queryIntentActivities(query, 0)) {
            if (info.activityInfo.packageName.equals(getPackageName())) continue;
            apps.add(new App(info.loadLabel(getPackageManager()).toString(),
                    new ComponentName(info.activityInfo.packageName, info.activityInfo.name)));
        }
        Collator collator = Collator.getInstance();
        apps.sort((a, b) -> collator.compare(a.name, b.name));
        return apps;
    }

    private void showHome() {
        showingAll = false;
        List<App> apps = installedApps();
        LinearLayout list = column();
        list.setGravity(Gravity.CENTER_VERTICAL);
        for (int i = 0; i < SLOTS; i++) {
            final int slot = i;
            String saved = prefs.getString("slot" + slot, "");
            App found = null;
            for (App app : apps) {
                if (app.component.flattenToString().equals(saved)) found = app;
            }
            final App app = found;
            TextView item = text(app == null ? "Elegir app" : app.name, 30);
            if (app == null) item.setTextColor(Color.GRAY);
            item.setOnClickListener(v -> {
                if (app == null) pick(slot);
                else open(app);
            });
            item.setOnLongClickListener(v -> {
                pick(slot);
                return true;
            });
            list.addView(item);
        }
        setContentView(list);
    }

    private void showAll() {
        showingAll = true;
        LinearLayout list = column();
        for (App app : installedApps()) {
            TextView item = text(app.name, 22);
            item.setOnClickListener(v -> open(app));
            list.addView(item);
        }
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.BLACK);
        scroll.setFitsSystemWindows(true);
        scroll.addView(list);
        setContentView(scroll);
    }

    private void pick(int slot) {
        List<App> apps = installedApps();
        String[] names = new String[apps.size()];
        for (int i = 0; i < names.length; i++) names[i] = apps.get(i).name;
        new AlertDialog.Builder(this)
                .setTitle("Elegir app")
                .setItems(names, (dialog, which) -> {
                    prefs.edit().putString("slot" + slot,
                            apps.get(which).component.flattenToString()).apply();
                    showHome();
                })
                .show();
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

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(Color.BLACK);
        layout.setFitsSystemWindows(true);
        return layout;
    }

    private TextView text(String value, int size) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(Color.WHITE);
        view.setPadding(dp(32), dp(14), dp(32), dp(14));
        return view;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
