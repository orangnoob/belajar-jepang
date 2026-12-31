package com.nihongo.app

import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewClientCompat
import java.io.File
import java.io.FileOutputStream

class MainActivity : ComponentActivity() {
    private lateinit var webView: WebView
    private var pendingFileCallback: android.webkit.ValueCallback<Array<Uri>>? = null

    private val filePicker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val callback = pendingFileCallback
        pendingFileCallback = null
        if (callback != null) {
            val uri = if (result.resultCode == RESULT_OK) result.data?.data else null
            callback.onReceiveValue(if (uri != null) arrayOf(uri) else null)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        webView = WebView(this)
        webView.setBackgroundColor(android.graphics.Color.rgb(250, 249, 244))
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            allowFileAccess = true
            allowContentAccess = true
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            cacheMode = WebSettings.LOAD_DEFAULT
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            mediaPlaybackRequiresUserGesture = false
            builtInZoomControls = false
            displayZoomControls = false
            textZoom = 100
        }
        WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)
        webView.addJavascriptInterface(DownloadBridge(), "AndroidDownloads")
        val assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()
        webView.webViewClient = object : WebViewClientCompat() {
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): android.webkit.WebResourceResponse? {
                return assetLoader.shouldInterceptRequest(request.url) ?: super.shouldInterceptRequest(view, request)
            }
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val uri = request.url
                if (uri.host == "appassets.androidplatform.net" || uri.scheme == "file") return false
                if (uri.scheme == "http" || uri.scheme == "https") {
                    return try {
                        startActivity(Intent(Intent.ACTION_VIEW, uri))
                        true
                    } catch (_: Exception) {
                        false
                    }
                }
                return uri.scheme != "about"
            }

            override fun onPageFinished(view: WebView, url: String) {
                super.onPageFinished(view, url)
                installDownloadHandler()
                installMobileUi()
            }
        }
        webView.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(
                view: WebView,
                filePathCallback: android.webkit.ValueCallback<Array<Uri>>,
                fileChooserParams: FileChooserParams
            ): Boolean {
                pendingFileCallback?.onReceiveValue(null)
                pendingFileCallback = filePathCallback
                return try {
                    val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "application/json"
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    filePicker.launch(Intent.createChooser(intent, "Pilih cadangan Nihongo"))
                    true
                } catch (_: Exception) {
                    pendingFileCallback = null
                    filePathCallback.onReceiveValue(null)
                    false
                }
            }
        }

        setContentView(webView)
        if (savedInstanceState == null) {
            webView.loadUrl("https://appassets.androidplatform.net/assets/index.html")
        } else {
            webView.restoreState(savedInstanceState) ?: webView.loadUrl("file:///android_asset/index.html")
        }

        onBackPressedDispatcher.addCallback(this) {
            if (::webView.isInitialized && webView.canGoBack()) webView.goBack() else finish()
        }
    }

    private fun installDownloadHandler() {
        val script = """
            (function() {
              if (window.__nihongoDownloadBridgeInstalled) return;
              window.__nihongoDownloadBridgeInstalled = true;
              document.addEventListener('click', function(event) {
                var anchor = event.target && event.target.closest ? event.target.closest('a[download]') : null;
                if (!anchor) return;
                var href = anchor.href || '';
                if (!href.startsWith('blob:') && !href.startsWith('data:')) return;
                event.preventDefault();
                var filename = anchor.getAttribute('download') || 'nihongo-export.txt';
                fetch(href).then(function(response) { return response.blob(); }).then(function(blob) {
                  var reader = new FileReader();
                  reader.onloadend = function() {
                    var result = String(reader.result || '');
                    var base64 = result.substring(result.indexOf(',') + 1);
                    AndroidDownloads.saveBase64(filename, blob.type || 'application/octet-stream', base64);
                  };
                  reader.readAsDataURL(blob);
                }).catch(function() {
                  alert('Berkas tidak dapat disiapkan untuk diunduh.');
                });
              }, true);
            })();
        """.trimIndent()
        webView.evaluateJavascript(script, null)
    }

    private fun installMobileUi() {
        try {
            val css = assets.open("mobile-ui.css").bufferedReader().use { it.readText() }
            val js = assets.open("mobile-ui.js").bufferedReader().use { it.readText() }
            val cssBase64 = Base64.encodeToString(css.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
            val jsBase64 = Base64.encodeToString(js.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
            val script = """
                (function() {
                  if (window.__nihongoMobileAssetsInstalled) return;
                  window.__nihongoMobileAssetsInstalled = true;
                  var style = document.createElement('style');
                  style.id = 'nihongo-mobile-ui-style';
                  style.textContent = decodeURIComponent(escape(atob('$cssBase64')));
                  document.head.appendChild(style);
                  var mobileScript = document.createElement('script');
                  mobileScript.textContent = decodeURIComponent(escape(atob('$jsBase64')));
                  document.documentElement.appendChild(mobileScript);
                  mobileScript.remove();
                })();
            """.trimIndent()
            webView.evaluateJavascript(script, null)
        } catch (error: Exception) {
            Toast.makeText(this, "UI mobile tidak dapat dimuat: ${error.message}", Toast.LENGTH_LONG).show()
        }
    }

    private inner class DownloadBridge {
        @JavascriptInterface
        fun saveBase64(filename: String, mimeType: String, encoded: String) {
            try {
                val bytes = Base64.decode(encoded, Base64.DEFAULT)
                val safeName = filename.substringAfterLast('/').substringAfterLast('\\')
                    .replace(Regex("[^A-Za-z0-9._-]"), "_")
                    .ifBlank { "nihongo-export.bin" }
                val saved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, safeName)
                        put(MediaStore.Downloads.MIME_TYPE, mimeType.ifBlank { "application/octet-stream" })
                        put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Nihongo")
                        put(MediaStore.Downloads.IS_PENDING, 1)
                    }
                    val resolver = contentResolver
                    val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                        ?: throw IllegalStateException("Tidak dapat membuat berkas unduhan")
                    resolver.openOutputStream(uri)?.use { it.write(bytes) }
                        ?: throw IllegalStateException("Tidak dapat menulis berkas")
                    values.clear()
                    values.put(MediaStore.Downloads.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    true
                } else {
                    val directory = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: filesDir
                    directory.mkdirs()
                    FileOutputStream(File(directory, safeName)).use { it.write(bytes) }
                    true
                }
                runOnUiThread {
                    Toast.makeText(this@MainActivity, if (saved) "File tersimpan: $safeName" else "Unduhan gagal", Toast.LENGTH_LONG).show()
                }
            } catch (error: Exception) {
                runOnUiThread {
                    Toast.makeText(this@MainActivity, "Gagal menyimpan file: ${error.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        if (::webView.isInitialized) webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            pendingFileCallback?.onReceiveValue(null)
            pendingFileCallback = null
            webView.removeJavascriptInterface("AndroidDownloads")
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }
}
