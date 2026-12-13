package dev.lucasouza.recorte;

import android.app.Activity;
import android.content.pm.ApplicationInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.webkit.ConsoleMessage;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class MainActivity extends Activity {
    private static final String FRONTEND = "https://recorte.invalid/";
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
        if (debug) {
            web.setWebChromeClient(new WebChromeClient() {
                @Override
                public boolean onConsoleMessage(ConsoleMessage message) {
                    if (message.messageLevel() == ConsoleMessage.MessageLevel.ERROR) {
                        Log.e("RecorteQA", message.message());
                    }
                    return true;
                }
            });
        }
        setContentView(web);
        try {
            web.loadDataWithBaseURL(FRONTEND, readFrontend(), "text/html", "UTF-8", FRONTEND);
        } catch (IOException error) {
            throw new IllegalStateException("Não foi possível ler o frontend empacotado", error);
        }
    }

    private String readFrontend() throws IOException {
        StringBuilder html = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
            getAssets().open("index.html"), StandardCharsets.UTF_8
        ))) {
            String line;
            while ((line = reader.readLine()) != null) html.append(line).append('\n');
        }
        return html.toString();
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
