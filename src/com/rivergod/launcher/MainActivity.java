/*
 * RiverGod OS - RiverGod Launcher
 * Custom launcher for RiverGod OS
 *
 * Based on AOSP Launcher3
 */

package com.rivergod.launcher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends Activity {

    private static final String TAG = "RiverGodLauncher";

    private LinearLayout mAppGrid;
    private View mDock;
    private ImageView mWallpaper;

    private List<AppInfo> mInstalledApps = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Полноэкранный режим, edge-to-edge
        getWindow().setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        );

        setContentView(R.layout.activity_main);

        mAppGrid = findViewById(R.id.app_grid);
        mDock = findViewById(R.id.dock);

        loadInstalledApps();
        renderApps();
        setupDock();
        setupGestures();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Обновляем список при возврате
        loadInstalledApps();
        renderApps();
    }

    private void loadInstalledApps() {
        mInstalledApps.clear();

        PackageManager pm = getPackageManager();
        Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);

        List<ResolveInfo> resolveInfos = pm.queryIntentActivities(mainIntent, 0);

        // Сортируем по имени
        Collections.sort(resolveInfos, new Comparator<ResolveInfo>() {
            @Override
            public int compare(ResolveInfo a, ResolveInfo b) {
                return a.loadLabel(pm).toString()
                        .compareToIgnoreCase(b.loadLabel(pm).toString());
            }
        });

        for (ResolveInfo info : resolveInfos) {
            // Не показываем себя
            if (info.activityInfo.packageName.equals(getPackageName())) continue;

            AppInfo app = new AppInfo();
            app.label = info.loadLabel(pm).toString();
            app.packageName = info.activityInfo.packageName;
            app.activityName = info.activityInfo.name;
            app.icon = info.loadIcon(pm);
            mInstalledApps.add(app);
        }
    }

    private void renderApps() {
        mAppGrid.removeAllViews();

        for (AppInfo app : mInstalledApps) {
            View appView = getLayoutInflater().inflate(R.layout.app_icon, mAppGrid, false);

            ImageView icon = appView.findViewById(R.id.app_icon);
            TextView label = appView.findViewById(R.id.app_label);

            icon.setImageDrawable(app.icon);
            label.setText(app.label);

            appView.setOnClickListener(v -> launchApp(app));
            appView.setOnLongClickListener(v -> {
                showAppOptions(app);
                return true;
            });

            mAppGrid.addView(appView);
        }
    }

    private void launchApp(AppInfo app) {
        PackageManager pm = getPackageManager();
        Intent intent = pm.getLaunchIntentForPackage(app.packageName);
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            // Анимация запуска
            overridePendingTransition(
                android.R.anim.fade_in,
                android.R.anim.fade_out
            );
        } else {
            Toast.makeText(this, "Не удалось запустить " + app.label,
                Toast.LENGTH_SHORT).show();
        }
    }

    private void showAppOptions(AppInfo app) {
        // TODO: popup меню — удалить, инфо, пинить
        Toast.makeText(this, app.label, Toast.LENGTH_SHORT).show();
    }

    private void setupDock() {
        // Dock внизу: Телефон, Контакты, Браузер, Камера, Настройки
        String[] dockPackages = {
            "com.android.dialer",
            "com.android.contacts",
            "com.android.browser",
            "com.android.camera2",
            "com.rivergod.settings"
        };

        LinearLayout dockLayout = mDock.findViewById(R.id.dock_layout);
        PackageManager pm = getPackageManager();

        for (String pkg : dockPackages) {
            try {
                Drawable icon = pm.getApplicationIcon(pkg);
                ImageView iconView = new ImageView(this);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    dp(56), dp(56)
                );
                params.setMargins(dp(12), 0, dp(12), 0);
                iconView.setLayoutParams(params);
                iconView.setImageDrawable(icon);
                iconView.setOnClickListener(v -> {
                    Intent intent = pm.getLaunchIntentForPackage(pkg);
                    if (intent != null) startActivity(intent);
                });
                dockLayout.addView(iconView);
            } catch (PackageManager.NameNotFoundException e) {
                // Пакет не установлен — пропускаем
            }
        }
    }

    private void setupGestures() {
        // Свайп вверх — показать весь drawer
        // Свайп вниз — шторка уведомлений
        // TODO: реализовать GestureDetector
    }

    private int dp(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    // ===================== App Info Model =====================
    public static class AppInfo {
        public String label;
        public String packageName;
        public String activityName;
        public Drawable icon;
    }
}
