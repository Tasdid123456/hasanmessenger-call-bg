package com.rocky.messengerbg;

import android.annotation.SuppressLint;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.CookieManager;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String TARGET_URL = "https://www.messenger.com/";
    private WebView webView;

    private static final String AUTO_BG_SCRIPT =
            "(function(){" +
            "  if (window.__messengerAutoBgInstalled) return;" +
            "  window.__messengerAutoBgInstalled = true;" +
            "  function applyBg(){" +
            "    var nodes = document.querySelectorAll('[role=\"dialog\"], video, [data-testid*=\"call\"]');" +
            "    if (!nodes.length) return;" +
            "    document.querySelectorAll('div').forEach(function(el){" +
            "      var r = el.getBoundingClientRect();" +
            "      if (r.width > 120 && r.height > 120 && el.querySelector('video')) {" +
            "        el.style.backgroundColor = '#0b1020';" +
            "        el.style.backgroundImage = 'radial-gradient(circle at top, #1f3b73, #070913)';" +
            "        el.style.backgroundSize = 'cover';" +
            "      }" +
            "    });" +
            "  }" +
            "  var obs = new MutationObserver(function(){ applyBg(); });" +
            "  obs.observe(document.documentElement || document.body, { childList: true, subtree: true });" +
            "  setInterval(applyBg, 1500);" +
            "  applyBg();" +
            "})();";

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.webView);

        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);
        cookieManager.setAcceptThirdPartyCookies(webView, true);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onPermissionRequest(final PermissionRequest request) {
                runOnUiThread(() -> request.grant(request.getResources()));
            }
        });

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String host = uri != null && uri.getHost() != null ? uri.getHost().toLowerCase() : "";
                if (host.endsWith("messenger.com") || host.endsWith("facebook.com") || host.endsWith("fbcdn.net")) {
                    return false;
                }
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                view.evaluateJavascript(AUTO_BG_SCRIPT, null);
            }
        });

        webView.loadUrl(TARGET_URL);
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
