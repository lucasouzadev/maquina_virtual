package dev.lucasouza.recorte;

import android.app.Activity;
import android.content.pm.ApplicationInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public final class MainActivity extends Activity {
    private static final String FRONTEND = "file:///android_asset/index.html";
    private WebView web;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        int background = Color.rgb(21, 20, 23);
        getWindow().setStatusBarColor(background);
        getWindow().setNavigationBarColor(background);

        boolean debug = (getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        WebView.setWebContentsDebuggingEnabled(debug);
        web = new WebView(this);
        web.setBackgroundColor(background);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setBlockNetworkLoads(true);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(false);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return !FRONTEND.equals(request.getUrl().toString());
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (!debug || !FRONTEND.equals(url)) return;
                view.evaluateJavascript("window.Recorte?.ready === true && !!document.querySelector('.feature h2')", value -> {
                    if ("true".equals(value)) Log.i("RecorteQA", "Tela inicial pronta");
                });
            }
        });
        setContentView(web);
        web.loadUrl(FRONTEND);
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("window.Recorte?.back() ?? false", value -> {
            if (!"true".equals(value)) finish();
        });
    }

    @Override
    protected void onDestroy() {
        web.destroy();
        super.onDestroy();
    }
}
