package com.weeklyenglish.app;

import android.app.Activity;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.util.Locale;

/**
 * 大学英语周计划 Android 容器。
 * UI 来自 APK 内置 HTML/CSS/JS；英语朗读使用 Android 系统 TTS。
 */
public class MainActivity extends Activity implements TextToSpeech.OnInitListener {
    private WebView webView;
    private TextToSpeech tts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(false);
        settings.setTextZoom(100);

        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient());
        webView.addJavascriptInterface(new AppBridge(), "NativeApp");

        tts = new TextToSpeech(this, this);
        webView.loadUrl("file:///android_asset/www/index.html");
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS && tts != null) {
            tts.setLanguage(Locale.US);
        }
    }

    public class AppBridge {
        /** 仅向内置网页开放朗读功能。 */
        @JavascriptInterface
        public void speak(String text, float rate) {
            runOnUiThread(() -> {
                if (tts == null || text == null || text.trim().isEmpty()) return;
                tts.setSpeechRate(Math.max(0.6f, Math.min(1.4f, rate)));
                tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "weekly-english");
            });
        }

        /** 停止当前朗读。 */
        @JavascriptInterface
        public void stopSpeak() {
            runOnUiThread(() -> {
                if (tts != null) tts.stop();
            });
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        if (webView != null) webView.destroy();
        super.onDestroy();
    }
}
