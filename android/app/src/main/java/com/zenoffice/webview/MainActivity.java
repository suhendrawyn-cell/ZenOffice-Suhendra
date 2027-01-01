package com.zenoffice.webview;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.DownloadListener;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.webkit.WebViewAssetLoader;
import androidx.webkit.WebViewClientCompat;
import java.io.InputStream;
import java.io.OutputStream;

public class MainActivity extends Activity {
    private static final int OPEN_FILE = 4101;
    private static final int SAVE_FILE = 4102;
    private ValueCallback<Uri[]> fileCallback;
    private String pendingDownloadName = "ZenOffice-document";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        WebView web = new WebView(this);
        setContentView(web);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(true);
        WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
            .build();
        web.setWebViewClient(new WebViewClient() {
            @Override public android.webkit.WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return loader.shouldInterceptRequest(request.getUrl());
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[] {
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                    "application/pdf", "application/msword", "application/vnd.ms-excel",
                    "application/vnd.ms-powerpoint", "application/vnd.oasis.opendocument.text",
                    "application/vnd.oasis.opendocument.spreadsheet", "application/vnd.oasis.opendocument.presentation"
                });
                startActivityForResult(intent, OPEN_FILE);
                return true;
            }
        });
        web.setDownloadListener((url, agent, disposition, mime, length) -> {
            pendingDownloadName = "ZenOffice-document";
            try {
                String name = android.webkit.URLUtil.guessFileName(url, disposition, mime);
                if (name != null && !name.isEmpty()) pendingDownloadName = name;
            } catch (Exception ignored) {}
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType(mime == null ? "application/octet-stream" : mime);
            intent.putExtra(Intent.EXTRA_TITLE, pendingDownloadName);
            startActivityForResult(intent, SAVE_FILE);
        });
        web.loadUrl("https://appassets.androidplatform.net/assets/www/index.html");
    }

    @Override protected void onActivityResult(int request, int result, @Nullable Intent data) {
        super.onActivityResult(request, result, data);
        if (request == OPEN_FILE) {
            if (fileCallback != null) {
                Uri uri = result == RESULT_OK && data != null ? data.getData() : null;
                fileCallback.onReceiveValue(uri == null ? null : new Uri[]{uri});
                fileCallback = null;
            }
        } else if (request == SAVE_FILE && result == RESULT_OK && data != null && data.getData() != null) {
            Toast.makeText(this, "Lokasi penyimpanan dipilih. Pastikan alur unduhan web mengirim data ke dokumen.", Toast.LENGTH_LONG).show();
        }
    }

    @Override public void onBackPressed() {
        super.onBackPressed();
    }
}
