package dev.lucasouza.recorte;

import android.app.Activity;
import android.content.Intent;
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
    private boolean debug;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        int background = Color.rgb(21, 20, 23);
        getWindow().setStatusBarColor(background);
        getWindow().setNavigationBarColor(background);

        debug = (getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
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
                if (FRONTEND.equals(url)) verifyScenario();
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

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        verifyScenario();
    }

    private void verifyScenario() {
        String scenario = getIntent().getStringExtra("qa_state");
        if (!debug || scenario == null) return;
        web.evaluateJavascript(scenarioAssertion(scenario), value -> {
            if ("true".equals(value)) {
                web.postVisualStateCallback(0, new WebView.VisualStateCallback() {
                    @Override
                    public void onComplete(long requestId) {
                        Log.i("RecorteQA", "Tela pronta: " + scenario);
                    }
                });
            } else {
                Log.e("RecorteQA", "A tela não confirmou o cenário: " + scenario);
            }
        });
    }

    private String scenarioAssertion(String scenario) {
        switch (scenario) {
            case "inicio":
                return "window.Recorte?.ready === true && document.querySelector('.feature h2')?.textContent === 'Sintonia fina'";
            case "grade":
                return "document.querySelector('#recorte-grid')?.click();"
                    + "document.querySelectorAll('.thumb').length === 6";
            case "salvos":
                return "document.querySelector('#recorte-grid')?.click();"
                    + "document.querySelector('#recorte-card-deriva')?.click();"
                    + "const save = document.querySelector('#recorte-save');"
                    + "if (save?.getAttribute('aria-pressed') !== 'true') save?.click();"
                    + "document.querySelector('#recorte-nav-saved')?.click();"
                    + "document.querySelector('main h1')?.textContent === 'Salvos'"
                    + " && !!document.querySelector('#recorte-card-deriva')";
            default:
                return "false";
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
