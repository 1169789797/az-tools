package com.qyan.aznews.obfuscate

import android.Manifest
import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import java.io.OutputStream

/**
 * 图片处理（混淆 / 压缩）。双 WebView 切换，避免 App 内整页跳转。
 */
class ObfuscateActivity : ComponentActivity() {

    private lateinit var root: FrameLayout
    private lateinit var webViewObfuscate: WebView
    private lateinit var webViewCompress: WebView
    private var compressPageLoaded = false
    private var showingCompress = false

    private var filePathCallback: ValueCallback<Array<Uri>>? = null

    private val saveLock = Any()
    private var saveUri: Uri? = null
    private var saveStream: OutputStream? = null
    private var savePendingB64 = StringBuilder()
    private var saveActive = false

    private val fileChooserLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val callback = filePathCallback
            filePathCallback = null
            if (callback == null) return@registerForActivityResult
            if (result.resultCode != RESULT_OK) {
                callback.onReceiveValue(null)
                return@registerForActivityResult
            }
            val data = result.data
            val uris = mutableListOf<Uri>()
            data?.clipData?.let { clip ->
                for (i in 0 until clip.itemCount) {
                    clip.getItemAt(i).uri?.let(uris::add)
                }
            }
            if (uris.isEmpty()) data?.data?.let(uris::add)
            callback.onReceiveValue(if (uris.isEmpty()) null else uris.toTypedArray())
        }

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        @Suppress("DEPRECATION")
        window.statusBarColor = Color.TRANSPARENT
        @Suppress("DEPRECATION")
        window.navigationBarColor = Color.TRANSPARENT

        root = FrameLayout(this).apply { setBackgroundColor(Color.parseColor("#0F0F1A")) }
        webViewObfuscate = createToolWebView()
        webViewCompress = createToolWebView()
        root.addView(
            webViewObfuscate,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
            ),
        )
        root.addView(
            webViewCompress,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
            ),
        )
        webViewCompress.visibility = View.GONE
        setContentView(root)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout(),
            )
            val top = if (bars.top > 0) bars.top else statusBarHeight()
            view.setPadding(bars.left, top, bars.right, bars.bottom)
            insets
        }
        WindowInsetsControllerCompat(window, root).isAppearanceLightStatusBars = false
        ViewCompat.requestApplyInsets(root)
        setupWebView(webViewObfuscate)
        setupWebView(webViewCompress)
        requestMediaPermissionIfNeeded()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (showingCompress) {
                    showObfuscate()
                    return
                }
                if (webViewObfuscate.canGoBack()) {
                    webViewObfuscate.goBack()
                } else {
                    finish()
                }
            }
        })

        webViewObfuscate.loadUrl(OBFUSCATE_URL)
    }

    private val pageFinishedInject = """
        window.__AZ_ANDROID_APP__=true;
        (function(){
          if (window.__azStatusHook) return;
          window.__azStatusHook = true;
          var orig = window.applyTheme;
          function sync(){
            try {
              AndroidBridge.setLightTheme(document.documentElement.getAttribute('data-theme') === 'light');
            } catch (e) {}
          }
          if (typeof orig === 'function') {
            window.applyTheme = function(theme){ orig(theme); sync(); };
          }
          sync();
          if (typeof window.bindAppToolNav === 'function') window.bindAppToolNav();
        })();
    """.trimIndent()

    @SuppressLint("SetJavaScriptEnabled")
    private fun createToolWebView(): WebView =
        WebView(this).apply { setBackgroundColor(Color.parseColor("#F3F4F8")) }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView(target: WebView) {
        target.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = true
            allowContentAccess = true
            loadWithOverviewMode = true
            useWideViewPort = true
            builtInZoomControls = false
            displayZoomControls = false
            mediaPlaybackRequiresUserGesture = false
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            cacheMode = WebSettings.LOAD_DEFAULT
        }
        target.addJavascriptInterface(AndroidBridge(), "AndroidBridge")
        target.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String?) {
                view.evaluateJavascript(pageFinishedInject, null)
            }
        }
        target.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?,
            ): Boolean {
                this@ObfuscateActivity.filePathCallback?.onReceiveValue(null)
                this@ObfuscateActivity.filePathCallback = filePathCallback
                val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "image/*"
                    putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                }
                return try {
                    fileChooserLauncher.launch(Intent.createChooser(intent, "选择图片"))
                    true
                } catch (_: Exception) {
                    this@ObfuscateActivity.filePathCallback = null
                    false
                }
            }
        }
    }

    private fun ensureCompressLoaded() {
        if (compressPageLoaded) return
        compressPageLoaded = true
        webViewCompress.loadUrl(COMPRESS_URL)
    }

    private fun showObfuscate() {
        showingCompress = false
        webViewObfuscate.visibility = View.VISIBLE
        webViewCompress.visibility = View.GONE
        webViewObfuscate.evaluateJavascript(
            """
            try {
              if (typeof applyTheme === 'function') {
                var t = localStorage.getItem('az-img-theme');
                applyTheme(t === 'light' ? 'light' : 'dark');
              }
            } catch (e) {}
            """.trimIndent(),
            null,
        )
    }

    private fun showCompress() {
        ensureCompressLoaded()
        showingCompress = true
        webViewObfuscate.visibility = View.GONE
        webViewCompress.visibility = View.VISIBLE
        webViewCompress.evaluateJavascript(
            """
            try {
              if (typeof applyTheme === 'function') {
                var t = localStorage.getItem('az-img-theme');
                applyTheme(t === 'light' ? 'light' : 'dark');
              }
            } catch (e) {}
            """.trimIndent(),
            null,
        )
    }

    private inner class AndroidBridge {
        @JavascriptInterface
        fun switchImageTool(mode: String) {
            runOnUiThread {
                when (mode.lowercase().trim()) {
                    "compress" -> showCompress()
                    else -> showObfuscate()
                }
            }
        }

        @JavascriptInterface
        fun beginSave(fileName: String, mimeType: String): Boolean {
            return try {
                synchronized(saveLock) {
                    abortSaveLocked()
                    val mime = mimeType.ifBlank { "image/jpeg" }
                    val name = sanitizeFileName(fileName, mime)
                    val uri = createGalleryUri(name, mime) ?: return false
                    val stream = contentResolver.openOutputStream(uri) ?: run {
                        contentResolver.delete(uri, null, null)
                        return false
                    }
                    saveUri = uri
                    saveStream = stream
                    savePendingB64.setLength(0)
                    saveActive = true
                    true
                }
            } catch (_: Exception) {
                synchronized(saveLock) { abortSaveLocked() }
                false
            }
        }

        @JavascriptInterface
        fun appendChunk(chunk: String): Boolean {
            if (chunk.isEmpty()) return true
            return try {
                synchronized(saveLock) {
                    if (!saveActive || saveStream == null) return false
                    savePendingB64.append(chunk)
                    flushPendingB64Locked(false)
                    true
                }
            } catch (_: Exception) {
                synchronized(saveLock) { abortSaveLocked() }
                false
            }
        }

        @JavascriptInterface
        fun endSave(): Boolean {
            val ok = try {
                synchronized(saveLock) {
                    if (!saveActive) return false
                    flushPendingB64Locked(true)
                    saveStream?.flush()
                    saveStream?.close()
                    saveStream = null
                    val uri = saveUri
                    saveUri = null
                    saveActive = false
                    if (uri != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val values = ContentValues().apply {
                            put(MediaStore.Images.Media.IS_PENDING, 0)
                        }
                        contentResolver.update(uri, values, null, null)
                    }
                    uri != null
                }
            } catch (_: Exception) {
                synchronized(saveLock) { abortSaveLocked() }
                false
            }
            runOnUiThread {
                Toast.makeText(
                    this@ObfuscateActivity,
                    if (ok) "已保存到相册" else "保存失败",
                    Toast.LENGTH_SHORT,
                ).show()
            }
            return ok
        }

        @JavascriptInterface
        fun cancelSave() {
            synchronized(saveLock) { abortSaveLocked() }
        }

        @JavascriptInterface
        fun setLightTheme(light: Boolean) {
            runOnUiThread {
                root.setBackgroundColor(Color.parseColor(if (light) "#F3F4F8" else "#0F0F1A"))
                val controller = WindowInsetsControllerCompat(window, root)
                controller.isAppearanceLightStatusBars = light
                controller.isAppearanceLightNavigationBars = light
            }
        }
    }

    private fun flushPendingB64Locked(finish: Boolean) {
        val stream = saveStream ?: return
        val buf = savePendingB64
        val len = buf.length
        val usable = if (finish) len else len - (len % 4)
        if (usable <= 0) {
            if (finish) buf.setLength(0)
            return
        }
        val piece = buf.substring(0, usable)
        if (usable < len) {
            val rest = buf.substring(usable)
            buf.setLength(0)
            buf.append(rest)
        } else {
            buf.setLength(0)
        }
        stream.write(Base64.decode(piece, Base64.DEFAULT))
    }

    private fun abortSaveLocked() {
        try {
            saveStream?.close()
        } catch (_: Exception) {
        }
        saveStream = null
        savePendingB64.setLength(0)
        saveActive = false
        saveUri?.let { uri ->
            try {
                contentResolver.delete(uri, null, null)
            } catch (_: Exception) {
            }
        }
        saveUri = null
    }

    private fun createGalleryUri(displayName: String, mimeType: String): Uri? {
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Images.Media.MIME_TYPE, mimeType)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/阿Z工具")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        return contentResolver.insert(collection, values)
    }

    private fun sanitizeFileName(name: String, mimeType: String): String {
        var cleaned = name.trim().replace(Regex("""[\\/:*?"<>|]"""), "_")
        if (cleaned.isBlank()) cleaned = "azimg_${System.currentTimeMillis()}"
        if (!cleaned.contains('.')) {
            cleaned += when (mimeType) {
                "image/png" -> ".png"
                "image/webp" -> ".webp"
                else -> ".jpg"
            }
        }
        return cleaned
    }

    private fun statusBarHeight(): Int {
        val id = resources.getIdentifier("status_bar_height", "dimen", "android")
        return if (id > 0) resources.getDimensionPixelSize(id) else 0
    }

    private fun requestMediaPermissionIfNeeded() {
        val needed = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                != PackageManager.PERMISSION_GRANTED
            ) {
                needed += Manifest.permission.READ_MEDIA_IMAGES
            }
        } else if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED
            ) {
                needed += Manifest.permission.WRITE_EXTERNAL_STORAGE
            }
        }
        if (needed.isNotEmpty()) permissionLauncher.launch(needed.toTypedArray())
    }

    private fun destroyWebView(wv: WebView) {
        wv.apply {
            loadUrl("about:blank")
            stopLoading()
            destroy()
        }
    }

    override fun onDestroy() {
        synchronized(saveLock) { abortSaveLocked() }
        if (::webViewObfuscate.isInitialized) destroyWebView(webViewObfuscate)
        if (::webViewCompress.isInitialized) destroyWebView(webViewCompress)
        super.onDestroy()
    }

    companion object {
        private const val OBFUSCATE_URL = "file:///android_asset/www/index.html"
        private const val COMPRESS_URL = "file:///android_asset/www/compress.html"
    }
}