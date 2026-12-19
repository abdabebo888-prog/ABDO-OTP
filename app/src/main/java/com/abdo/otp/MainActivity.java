package com.abdo.otp;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.net.Uri;

public class MainActivity extends Activity {
    private int BG = Color.rgb(16,16,16);
    private int PANEL = Color.rgb(24,39,67);
    private int GREEN = Color.rgb(28,110,78);
    private int TEXT = Color.WHITE;
    private int INPUT = Color.rgb(38,38,38);
    private LinearLayout rootPage, headerBar;
    private TextView brandTitle, brandNote;
    private Button themeButton;
    private boolean nightMode = true;
    private WebView web;
    private EditText address;
    private TextView status;
    private ProgressBar progress;
    private SharedPreferences prefs;

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        setTheme(com.abdo.otp.R.style.AppTheme);
        prefs = getSharedPreferences("browser", MODE_PRIVATE);
        nightMode = prefs.getBoolean("night_mode", true);
        applyPalette();
        CookieManager.getInstance().setAcceptCookie(true);

        LinearLayout page = new LinearLayout(this);
        rootPage = page;
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(BG);

        LinearLayout header = new LinearLayout(this);
        headerBar = header;
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(8), dp(8), dp(8), dp(8));
        header.setBackgroundColor(PANEL);

        LinearLayout brandBox = new LinearLayout(this);
        brandBox.setOrientation(LinearLayout.VERTICAL);
        brandBox.setGravity(Gravity.CENTER);
        brandTitle = new TextView(this);
        brandTitle.setText("Fb ABDO");
        brandTitle.setTextColor(TEXT);
        brandTitle.setTextSize(23);
        brandTitle.setTypeface(null, Typeface.BOLD);
        brandTitle.setGravity(Gravity.CENTER);
        brandNote = new TextView(this);
        brandNote.setText("متصفح غير رسمي");
        brandNote.setTextColor(Color.LTGRAY);
        brandNote.setTextSize(10);
        brandNote.setGravity(Gravity.CENTER);
        brandBox.addView(brandTitle);
        brandBox.addView(brandNote);
        header.addView(brandBox, new LinearLayout.LayoutParams(0, dp(46), 1));
        Button id = button("معلومات"), cookies = button("Cookies");
        Button save = button("حفظ"), clear = button("مسح"), menu = button("☰");
        themeButton = button(nightMode ? "☀ نهاري" : "☾ ليلي");
        header.addView(themeButton); header.addView(id); header.addView(cookies); header.addView(save); header.addView(clear); header.addView(menu);
        page.addView(header, new LinearLayout.LayoutParams(-1, dp(62)));

        LinearLayout urlRow = new LinearLayout(this);
        urlRow.setPadding(dp(10), dp(8), dp(10), dp(8));
        urlRow.setGravity(Gravity.CENTER_VERTICAL);
        address = new EditText(this);
        address.setSingleLine(true);
        address.setTextColor(Color.WHITE);
        address.setHintTextColor(Color.LTGRAY);
        address.setHint("اكتب عنوان الموقع أو ابحث");
        address.setTextSize(15);
        address.setPadding(dp(12), 0, dp(12), 0);
        address.setBackgroundColor(INPUT);
        address.setImeOptions(EditorInfo.IME_ACTION_GO);
        urlRow.addView(address, new LinearLayout.LayoutParams(0, dp(46), 1));
        Button go = button("اذهب");
        urlRow.addView(go);
        page.addView(urlRow);

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        page.addView(progress, new LinearLayout.LayoutParams(-1, dp(3)));

        web = new WebView(this);
        web.setBackgroundColor(Color.WHITE);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setLoadsImagesAutomatically(true);
        web.getSettings().setSupportZoom(true);
        web.getSettings().setBuiltInZoomControls(true);
        web.getSettings().setDisplayZoomControls(false);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(false);
        web.getSettings().setSafeBrowsingEnabled(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true);
        web.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView view, int p) {
                progress.setProgress(p);
                progress.setVisibility(p >= 100 ? View.GONE : View.VISIBLE);
                if (p >= 100) updateAddress();
            }
            @Override public void onReceivedTitle(WebView view, String title) {
                status.setText(title == null ? "ABDO OTP" : title);
            }
        });
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                String target = r.getUrl().toString();
                if (isFacebookUrl(target)) return false;
                Toast.makeText(MainActivity.this, "ABDO OTP يفتح موقع Facebook الرسمي فقط", Toast.LENGTH_SHORT).show();
                return true;
            }
            @Override public void onPageFinished(WebView v, String url) {
                if (!isFacebookUrl(url)) {
                    web.post(() -> web.loadUrl("https://www.facebook.com/"));
                    return;
                }
                updateAddress();
                CookieManager.getInstance().flush();
            }
        });
        page.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));

        status = new TextView(this);
        status.setText("Fb ABDO — متصفح غير رسمي");
        status.setTextColor(Color.LTGRAY);
        status.setTextSize(12);
        status.setPadding(dp(12), dp(5), dp(12), dp(5));
        page.addView(status);
        setContentView(page);

        go.setOnClickListener(v -> loadAddress());
        address.setOnEditorActionListener((v, action, event) -> {
            if (action == EditorInfo.IME_ACTION_GO) { loadAddress(); return true; }
            return false;
        });
        id.setOnClickListener(v -> showPageInfo());
        cookies.setOnClickListener(v -> showCookieNames());
        save.setOnClickListener(v -> saveCurrentPage());
        clear.setOnClickListener(v -> confirmClear());
        menu.setOnClickListener(v -> showMenu());
        themeButton.setOnClickListener(v -> {
            nightMode = !nightMode;
            prefs.edit().putBoolean("night_mode", nightMode).apply();
            applyPalette();
        });
        String last = prefs.getString("last_url", "https://www.facebook.com/");
        if (!isFacebookUrl(last)) last = "https://www.facebook.com/";
        web.loadUrl(last);
    }

    private void applyPalette() {
        if (nightMode) {
            BG = Color.rgb(16,16,16); PANEL = Color.rgb(20,39,72);
            GREEN = Color.rgb(25,91,210); TEXT = Color.WHITE; INPUT = Color.rgb(38,38,38);
        } else {
            BG = Color.rgb(245,247,251); PANEL = Color.rgb(222,234,250);
            GREEN = Color.rgb(25,91,190); TEXT = Color.rgb(25,35,52); INPUT = Color.WHITE;
        }
        if (rootPage != null) {
            rootPage.setBackgroundColor(BG);
            headerBar.setBackgroundColor(PANEL);
            brandTitle.setTextColor(TEXT);
            brandNote.setTextColor(nightMode ? Color.LTGRAY : Color.DKGRAY);
            address.setTextColor(TEXT);
            address.setHintTextColor(nightMode ? Color.LTGRAY : Color.GRAY);
            address.setBackgroundColor(INPUT);
            status.setTextColor(nightMode ? Color.LTGRAY : Color.DKGRAY);
            themeButton.setText(nightMode ? "☀ نهاري" : "☾ ليلي");
            themeButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(GREEN));
        }
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label); b.setTextColor(Color.WHITE); b.setTextSize(10);
        b.setAllCaps(false); b.setTypeface(null, Typeface.BOLD);
        b.setPadding(dp(3), 0, dp(3), 0);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(GREEN));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(42));
        lp.setMargins(dp(2), 0, dp(2), 0); b.setLayoutParams(lp);
        return b;
    }
    private boolean isFacebookUrl(String value) {
        try {
            Uri u = Uri.parse(value);
            String scheme = u.getScheme();
            String host = u.getHost();
            if (scheme == null || host == null ||
                !(scheme.equalsIgnoreCase("https") || scheme.equalsIgnoreCase("http"))) return false;
            host = host.toLowerCase(java.util.Locale.ROOT);
            return host.equals("facebook.com") || host.endsWith(".facebook.com");
        } catch (Exception e) { return false; }
    }

    private void loadAddress() {
        String value = address.getText().toString().trim();
        if (value.isEmpty()) return;
        String target = value.matches("(?i)^https?://.*") ? value : "https://www.facebook.com/";
        if (!isFacebookUrl(target)) {
            Toast.makeText(this, "المتصفح مخصص لموقع Facebook الرسمي فقط", Toast.LENGTH_LONG).show();
            address.setText(web.getUrl());
            return;
        }
        web.loadUrl(target);
        ((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE))
            .hideSoftInputFromWindow(address.getWindowToken(), 0);
    }
    private void updateAddress() {
        if (web != null && address != null) address.setText(web.getUrl());
        if (web != null && isFacebookUrl(web.getUrl()))
            prefs.edit().putString("last_url", web.getUrl()).apply();
    }
    private void showPageInfo() {
        new AlertDialog.Builder(this).setTitle("معلومات الصفحة")
            .setMessage("اسم الصفحة: " + safe(web.getTitle()) + "\nالعنوان: " + safe(web.getUrl()) + "\nالمتصفح: Android WebView")
            .setPositiveButton("إغلاق", null).show();
    }
    // Cookie values are deliberately hidden because they can contain private login/session tokens.
    private void showCookieNames() {
        String url = web.getUrl(); if (url == null) return;
        String raw = CookieManager.getInstance().getCookie(url);
        StringBuilder names = new StringBuilder(); int count = 0;
        if (raw != null && !raw.isEmpty()) for (String item : raw.split(";")) {
            String part = item.trim(); int eq = part.indexOf('=');
            if (count++ > 0) names.append("\n");
            names.append("• ").append(eq > 0 ? part.substring(0, eq) : part);
        }
        String msg = count == 0 ? "لا توجد كوكيز ظاهرة لهذا الموقع." :
            "عدد ملفات الارتباط: " + count + "\n\nأسماء الكوكيز فقط:\n" + names + "\n\nالقيم السرية غير معروضة.";
        new AlertDialog.Builder(this).setTitle("Cookies").setMessage(msg).setPositiveButton("إغلاق", null).show();
    }
    private void saveCurrentPage() {
        String url = web.getUrl(); if (url == null) return;
        prefs.edit().putString("saved_url", url).apply(); CookieManager.getInstance().flush();
        Toast.makeText(this, "تم حفظ الصفحة والجلسة تُحفظ تلقائيًا بواسطة المتصفح", Toast.LENGTH_LONG).show();
    }
    private void confirmClear() {
        new AlertDialog.Builder(this).setTitle("مسح بيانات التصفح")
            .setMessage("سيتم حذف الكوكيز وبيانات المواقع، وقد يتم تسجيل خروجك.")
            .setNegativeButton("إلغاء", null).setPositiveButton("مسح", (d,w) ->
                CookieManager.getInstance().removeAllCookies(done -> {
                    CookieManager.getInstance().flush(); web.clearCache(true); web.clearHistory(); web.clearFormData();
                    Toast.makeText(this, "تم مسح بيانات التصفح", Toast.LENGTH_LONG).show();
                })).show();
    }
    private void showMenu() {
        String[] items = {"رجوع", "تقدم", "تحديث", "فتح الصفحة المحفوظة", "Facebook الرسمي"};
        new AlertDialog.Builder(this).setTitle("ABDO OTP").setItems(items, (d,n) -> {
            switch(n) {
                case 0: if(web.canGoBack()) web.goBack(); break;
                case 1: if(web.canGoForward()) web.goForward(); break;
                case 2: web.reload(); break;
                case 3: String saved=prefs.getString("saved_url",null); if(saved!=null) web.loadUrl(saved); break;
                case 4: web.loadUrl("https://www.facebook.com/"); break;
            }
        }).show();
    }
    private String safe(String s) { return s == null ? "غير متاح" : s; }
    @Override public void onBackPressed() { if(web!=null && web.canGoBack()) web.goBack(); else super.onBackPressed(); }
    @Override protected void onPause() { super.onPause(); if(web!=null) CookieManager.getInstance().flush(); }
}
