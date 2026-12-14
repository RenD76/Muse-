package com.rens.musemultimanager.proto;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.Gravity;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.DownloadListener;
import android.webkit.URLUtil;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Slot WebView terisolasi per akun: membuka halaman resmi Muse.
 * Login dilakukan pengguna langsung di halaman resmi.
 * Aplikasi ini TIDAK menyimpan password atau kode OTP.
 */
public abstract class SlotActivity extends Activity {
    protected abstract int slotNumber();
    private static boolean suffixSet = false;

    private static final String START_URL = "https://muse.ai";
    private static final int FILE_CHOOSER_REQUEST = 1001;

    private WebView webView;
    private TextView statusText;
    private ProgressBar progressBar;
    private ValueCallback<Uri[]> filePathCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Isolasi cookie/storage per slot: suffix dipasang sebelum WebView dibuat,
        // sekali saja per proses (activity bisa dibuat ulang dalam proses yang sama).
        if (!suffixSet) {
            WebView.setDataDirectorySuffix("slot" + slotNumber());
            suffixSet = true;
        }
        super.onCreate(savedInstanceState);
        buildLayout();
        configureWebView();
        if (savedInstanceState == null) {
            if (getIntent().getBooleanExtra("needsReset", false)) {
                // Slot bekas akun lain: bersihkan cookie/storage/cache/history
                // DULU, baru muat halaman login resmi yang benar-benar baru.
                clearSlotData(() -> webView.loadUrl(START_URL));
            } else {
                webView.loadUrl(START_URL);
            }
        } else {
            webView.restoreState(savedInstanceState);
        }
    }

    private void buildLayout() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(11, 16, 32));

        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setPadding(dp(12), dp(8), dp(8), dp(4));

        TextView title = new TextView(this);
        String accountName = getIntent().getStringExtra("accountName");
        title.setText("MUSE MULTI MANAGER — "
                + (accountName == null ? "Slot " + slotNumber()
                        : accountName + " • Slot " + slotNumber()));
        title.setTextColor(Color.WHITE);
        title.setTextSize(15);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        toolbar.addView(title, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Button reload = smallButton("Muat Ulang");
        reload.setOnClickListener(v -> webView.reload());
        toolbar.addView(reload);

        Button reset = smallButton("Reset Slot");
        reset.setOnClickListener(v -> confirmReset());
        toolbar.addView(reset);

        root.addView(toolbar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        statusText = new TextView(this);
        statusText.setText(START_URL);
        statusText.setTextColor(Color.rgb(170, 180, 205));
        statusText.setTextSize(11);
        statusText.setSingleLine(true);
        statusText.setPadding(dp(12), 0, dp(12), dp(4));
        root.addView(statusText, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setProgress(0);
        root.addView(progressBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(3)));

        webView = new WebView(this);
        root.addView(webView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(root);
    }

    private Button smallButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(12);
        b.setAllCaps(false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(6);
        b.setLayoutParams(lp);
        return b;
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void configureWebView() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setSupportMultipleWindows(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);

        // Samarkan penanda WebView agar halaman login memperlakukannya
        // seperti browser HP biasa.
        String ua = settings.getUserAgentString();
        if (ua != null) {
            settings.setUserAgentString(ua.replace("; wv", ""));
        }

        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(true);
        cookies.setAcceptThirdPartyCookies(webView, true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String scheme = uri.getScheme();
                if ("http".equals(scheme) || "https".equals(scheme)) {
                    return false;
                }
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, uri));
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(SlotActivity.this,
                            "Tidak ada aplikasi untuk membuka tautan ini",
                            Toast.LENGTH_SHORT).show();
                }
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                statusText.setText(url);
                // Simpan cookie sesi agar tetap login setelah aplikasi ditutup.
                CookieManager.getInstance().flush();
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progressBar.setProgress(newProgress);
                progressBar.setVisibility(newProgress >= 100
                        ? android.view.View.GONE : android.view.View.VISIBLE);
            }

            @Override
            public boolean onShowFileChooser(WebView view,
                                             ValueCallback<Uri[]> callback,
                                             FileChooserParams params) {
                if (filePathCallback != null) {
                    filePathCallback.onReceiveValue(null);
                }
                filePathCallback = callback;
                Intent intent = params.createIntent();
                try {
                    startActivityForResult(intent, FILE_CHOOSER_REQUEST);
                } catch (ActivityNotFoundException e) {
                    filePathCallback = null;
                    Toast.makeText(SlotActivity.this,
                            "Tidak ada aplikasi pemilih file",
                            Toast.LENGTH_SHORT).show();
                    return false;
                }
                return true;
            }

            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog,
                                          boolean isUserGesture, android.os.Message resultMsg) {
                // Pop-up (mis. alur login) dibuka di WebView yang sama.
                WebView popup = new WebView(SlotActivity.this);
                popup.setWebViewClient(new WebViewClient() {
                    @Override
                    public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest request) {
                        webView.loadUrl(request.getUrl().toString());
                        return true;
                    }
                });
                WebView.WebViewTransport transport =
                        (WebView.WebViewTransport) resultMsg.obj;
                transport.setWebView(popup);
                resultMsg.sendToTarget();
                return true;
            }
        });

        webView.setDownloadListener(new DownloadListener() {
            @Override
            public void onDownloadStart(String url, String userAgent,
                                        String contentDisposition, String mimeType,
                                        long contentLength) {
                try {
                    DownloadManager.Request request =
                            new DownloadManager.Request(Uri.parse(url));
                    request.setMimeType(mimeType);
                    String cookie = CookieManager.getInstance().getCookie(url);
                    if (cookie != null) {
                        request.addRequestHeader("Cookie", cookie);
                    }
                    request.addRequestHeader("User-Agent", userAgent);
                    request.setNotificationVisibility(
                            DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                    request.setDestinationInExternalPublicDir(
                            Environment.DIRECTORY_DOWNLOADS,
                            URLUtil.guessFileName(url, contentDisposition, mimeType));
                    DownloadManager dm = (DownloadManager)
                            getSystemService(Context.DOWNLOAD_SERVICE);
                    dm.enqueue(request);
                    Toast.makeText(SlotActivity.this, "Unduhan dimulai",
                            Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Toast.makeText(SlotActivity.this, "Unduhan gagal dimulai",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void confirmReset() {
        new AlertDialog.Builder(this)
                .setTitle("Reset slot ini?")
                .setMessage("Cookie, cache, dan storage slot ini akan dihapus. "
                        + "Kamu harus login lagi setelahnya.")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Ya, Reset", (dialog, which) -> resetSlot())
                .show();
    }

    /** Hapus cookie/storage/cache/history slot ini, lalu jalankan after. */
    private void clearSlotData(Runnable after) {
        WebStorage.getInstance().deleteAllData();
        webView.clearCache(true);
        webView.clearHistory();
        webView.clearFormData();
        CookieManager cookies = CookieManager.getInstance();
        // Tunggu cookie benar-benar terhapus sebelum halaman dimuat,
        // agar sesi akun sebelumnya tidak sempat muncul.
        cookies.removeAllCookies(removed -> {
            cookies.flush();
            if (after != null) after.run();
        });
    }

    private void resetSlot() {
        clearSlotData(() -> webView.loadUrl(START_URL));
        Toast.makeText(this, "Slot direset", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == FILE_CHOOSER_REQUEST && filePathCallback != null) {
            Uri[] results = WebChromeClient.FileChooserParams
                    .parseResult(resultCode, data);
            filePathCallback.onReceiveValue(results);
            filePathCallback = null;
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        webView.saveState(outState);
    }

    @Override
    protected void onPause() {
        CookieManager.getInstance().flush();
        super.onPause();
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
