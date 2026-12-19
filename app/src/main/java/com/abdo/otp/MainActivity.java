package com.abdo.otp;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebSettings;
import android.webkit.CookieManager;
import android.view.View;
import android.widget.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.app.AlertDialog;

public class MainActivity extends Activity {

    WebView web;
    LinearLayout root;
    LinearLayout toolbar;

    final String HOME = "https://www.facebook.com/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);

        // شريط الأدوات
        toolbar = new LinearLayout(this);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setBackgroundColor(Color.rgb(20, 45, 85));
        toolbar.setPadding(5, 8, 5, 8);

        addButton("رجوع", () -> {
            if (web.canGoBack()) web.goBack();
        });

        addButton("تقدم", () -> {
            if (web.canGoForward()) web.goForward();
        });

        addButton("تحديث", () -> web.reload());

        addButton("الإعدادات", () -> showSettings());

        root.addView(toolbar);

        // المتصفح
        web = new WebView(this);

        WebSettings settings = web.getSettings();

        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);

        web.setWebViewClient(new WebViewClient());

        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);

        web.setVisibility(View.GONE);

        root.addView(web, new LinearLayout.LayoutParams(
            -1, 0, 1
        ));

        setContentView(root);

        // شاشة البداية
        ImageView splash = new ImageView(this);
        splash.setImageResource(R.drawable.background);
        splash.setScaleType(ImageView.ScaleType.CENTER_CROP);

        FrameLayout frame = new FrameLayout(this);
        frame.addView(root);
        frame.addView(splash);

        setContentView(frame);

        new Handler().postDelayed(() -> {
            splash.setVisibility(View.GONE);
            web.setVisibility(View.VISIBLE);
            web.loadUrl(HOME);
        }, 2000);
    }

    private void addButton(String title, Runnable action) {

        Button button = new Button(this);
        button.setText(title);
        button.setTextColor(Color.WHITE);
        button.setTextSize(11);
        button.setBackgroundColor(Color.rgb(20, 45, 85));

        button.setOnClickListener(v -> action.run());

        toolbar.addView(button, new LinearLayout.LayoutParams(
            0, -2, 1
        ));
    }

    private void showSettings() {

        String[] options = {
            "إدارة ملفات Cookies",
            "مسح ملفات Cookies",
            "مسح ذاكرة التخزين المؤقت",
            "مسح سجل التصفح",
            "مسح جميع بيانات التصفح",
            "معلومات التطبيق",
            "الصفحة الرئيسية"
        };

        new AlertDialog.Builder(this)
            .setTitle("إعدادات Fb Abdo")
            .setItems(options, (dialog, which) -> {

                switch (which) {

                    case 0:
                        showCookieInfo();
                        break;

                    case 1:
                        clearCookies();
                        break;

                    case 2:
                        web.clearCache(true);
                        toast("تم مسح ذاكرة التخزين المؤقت");
                        break;

                    case 3:
                        web.clearHistory();
                        toast("تم مسح سجل التصفح");
                        break;

                    case 4:
                        clearAllBrowsingData();
                        break;

                    case 5:
                        showAppInfo();
                        break;

                    case 6:
                        web.loadUrl(HOME);
                        break;
                }
            })
            .setNegativeButton("إغلاق", null)
            .show();
    }

    private void showCookieInfo() {

        boolean enabled = CookieManager.getInstance()
            .acceptCookie();

        new AlertDialog.Builder(this)
            .setTitle("ملفات Cookies")
            .setMessage(
                "حالة ملفات Cookies: " +
                (enabled ? "مفعلة" : "غير مفعلة") +
                "\n\nيمكنك مسح ملفات Cookies من الإعدادات."
            )
            .setPositiveButton("حسناً", null)
            .show();
    }

    private void clearCookies() {

        CookieManager manager = CookieManager.getInstance();

        manager.removeAllCookies(value -> {
            manager.flush();
            toast("تم مسح ملفات Cookies");
            web.reload();
        });
    }

    private void clearAllBrowsingData() {

        new AlertDialog.Builder(this)
            .setTitle("مسح بيانات التصفح")
            .setMessage("هل تريد مسح جميع بيانات التصفح؟")
            .setPositiveButton("مسح", (d, w) -> {

                CookieManager manager =
                    CookieManager.getInstance();

                manager.removeAllCookies(value -> {

                    manager.flush();

                    web.clearCache(true);
                    web.clearHistory();
                    web.clearFormData();

                    toast("تم مسح بيانات التصفح");

                    web.loadUrl(HOME);
                });

            })
            .setNegativeButton("إلغاء", null)
            .show();
    }

    private void showAppInfo() {

        String version = "غير معروف";

        try {
            version = getPackageManager()
                .getPackageInfo(getPackageName(), 0)
                .versionName;
        } catch (Exception e) {
            e.printStackTrace();
        }

        new AlertDialog.Builder(this)
            .setTitle("معلومات Fb Abdo")
            .setMessage(
                "اسم التطبيق: Fb Abdo\n\n" +
                "Package ID: " + getPackageName() +
                "\n\nإصدار التطبيق: " + version +
                "\n\nالمصادقة: تتم من خلال صفحة فيسبوك الرسمية."
            )
            .setPositiveButton("حسناً", null)
            .show();
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onBackPressed() {

        if (web != null && web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
