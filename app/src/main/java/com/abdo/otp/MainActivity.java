package com.abdo.otp;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.Color;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebSettings;

public class MainActivity extends Activity {

    WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout layout = new FrameLayout(this);

        ImageView splash = new ImageView(this);
        splash.setImageResource(R.drawable.background);
        splash.setScaleType(ImageView.ScaleType.CENTER_CROP);

        web = new WebView(this);

        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);

        web.setWebViewClient(new WebViewClient());

        web.setVisibility(View.GONE);

        layout.addView(web);
        layout.addView(splash);

        setContentView(layout);

        new Handler().postDelayed(() -> {
            splash.setVisibility(View.GONE);
            web.setVisibility(View.VISIBLE);
            web.loadUrl("https://www.facebook.com/");
        }, 2000);
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
