package com.loopify.mysolarmonitor;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String PREFS = "solar_monitor";
    private static final String KEY_URL = "dashboard_url";
    private static final String DEFAULT_URL = "http://192.168.31.100";
    private WebView webView;
    private ProgressBar progress;
    private TextView status;
    private SharedPreferences prefs;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(10, 35, 48));
        getWindow().setNavigationBarColor(Color.rgb(10, 35, 48));
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        buildUi();
        loadDashboard();
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(241, 245, 249));

        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(14), dp(8), dp(10), dp(8));
        bar.setBackgroundColor(Color.rgb(10, 35, 48));

        TextView title = new TextView(this);
        title.setText("☀  My Solar Monitor");
        title.setTextColor(Color.WHITE);
        title.setTextSize(18);
        title.setTypeface(null, 1);
        bar.addView(title, new LinearLayout.LayoutParams(0, dp(44), 1));

        Button refresh = toolbarButton("↻");
        refresh.setOnClickListener(v -> loadDashboard());
        bar.addView(refresh);

        Button settings = toolbarButton("⋮");
        settings.setOnClickListener(v -> showAddressDialog());
        bar.addView(settings);
        root.addView(bar);

        status = new TextView(this);
        status.setText("Connecting to your home logger…");
        status.setTextColor(Color.rgb(55, 75, 85));
        status.setTextSize(12);
        status.setPadding(dp(14), dp(6), dp(14), dp(6));
        root.addView(status);

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        root.addView(progress, new LinearLayout.LayoutParams(-1, dp(3)));

        webView = new WebView(this);
        webView.setBackgroundColor(Color.rgb(241, 245, 249));
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setLoadsImagesAutomatically(true);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        webView.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView view, int newProgress) {
                progress.setProgress(newProgress);
                progress.setVisibility(newProgress >= 100 ? View.GONE : View.VISIBLE);
            }
        });
        webView.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                // Keep logger pages and their local resources inside the app.
                String host = request.getUrl().getHost();
                if (host != null && (host.equals("192.168.31.100") || host.equals("192.168.4.1"))) return false;
                return false;
            }
            @Override public void onPageFinished(WebView view, String url) {
                status.setText("Logger dashboard • " + url);
                progress.setVisibility(View.GONE);
            }
            @Override public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    status.setText("Cannot reach logger. Connect to the same home Wi‑Fi and tap refresh.");
                }
            }
        });
        root.addView(webView, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
    }

    private Button toolbarButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(20);
        b.setTextColor(Color.WHITE);
        b.setMinWidth(dp(44));
        b.setMinimumWidth(dp(44));
        b.setBackgroundColor(Color.TRANSPARENT);
        return b;
    }

    private void loadDashboard() {
        String url = prefs.getString(KEY_URL, DEFAULT_URL);
        status.setText("Connecting to " + url + " …");
        progress.setVisibility(View.VISIBLE);
        webView.loadUrl(url);
    }

    private void showAddressDialog() {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setText(prefs.getString(KEY_URL, DEFAULT_URL));
        input.setHint("http://192.168.31.100");
        new AlertDialog.Builder(this)
            .setTitle("Logger dashboard address")
            .setMessage("Use the logger's JioAirFiber IP address. Your phone must be on the same Wi‑Fi.")
            .setView(input)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save & connect", (d, w) -> {
                String value = input.getText().toString().trim();
                if (!value.startsWith("http://") && !value.startsWith("https://")) value = "http://" + value;
                if (value.length() > 8) {
                    prefs.edit().putString(KEY_URL, value).apply();
                    loadDashboard();
                } else {
                    Toast.makeText(this, "Enter a valid logger address", Toast.LENGTH_SHORT).show();
                }
            }).show();
    }

    private int dp(int value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }

    @Override protected void onDestroy() {
        if (webView != null) {
            webView.stopLoading();
            webView.destroy();
        }
        super.onDestroy();
    }
}
