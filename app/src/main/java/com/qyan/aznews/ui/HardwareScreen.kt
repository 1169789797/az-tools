package com.qyan.aznews.ui

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.qyan.aznews.hardware.HardwareCatalog
import com.qyan.aznews.hardware.HardwareCategory
import com.qyan.aznews.hardware.HardwareDoc
import com.qyan.aznews.hardware.HardwareMarkdown
import com.qyan.aznews.ui.theme.AzCardShape
import com.qyan.aznews.ui.theme.Card
import com.qyan.aznews.ui.theme.Ink
import com.qyan.aznews.ui.theme.Line
import com.qyan.aznews.ui.theme.Mute
import com.qyan.aznews.ui.theme.Red

private const val KEY_LAST_CATEGORY = "hardware_last_category"
private const val KEY_LAST_DOC = "hardware_last_doc"

@Composable
fun HardwareScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("aznews", Context.MODE_PRIVATE)
    var categoryId by rememberSaveable { mutableStateOf<String?>(null) }
    var docId by rememberSaveable { mutableStateOf<String?>(null) }
    var showIntro by rememberSaveable { mutableStateOf(false) }

    val category = categoryId?.let { HardwareCatalog.category(it) }
    val doc = docId?.let { HardwareCatalog.doc(it) }

    when {
        showIntro -> {
            IntroReader(
                onBack = { showIntro = false },
                onOpenDoc = { opened ->
                    prefs.edit()
                        .putString(KEY_LAST_DOC, opened.id)
                        .apply()
                    showIntro = false
                    categoryId = null
                    docId = opened.id
                },
            )
        }
        doc != null -> {
            DocReader(
                doc = doc,
                onBack = { docId = null },
                onOpenDoc = { opened ->
                    prefs.edit()
                        .putString(KEY_LAST_DOC, opened.id)
                        .apply()
                    val owner = HardwareCatalog.categories.find { cat ->
                        cat.groups.any { g -> g.docs.any { it.id == opened.id } }
                    }
                    if (owner != null) {
                        categoryId = owner.id
                        prefs.edit().putString(KEY_LAST_CATEGORY, owner.id).apply()
                    }
                    docId = opened.id
                },
            )
        }
        category != null -> {
            CategoryHub(
                category = category,
                lastDocId = prefs.getString(KEY_LAST_DOC, null),
                onBack = { categoryId = null },
                onOpenDoc = { id ->
                    prefs.edit()
                        .putString(KEY_LAST_CATEGORY, category.id)
                        .putString(KEY_LAST_DOC, id)
                        .apply()
                    docId = id
                },
            )
        }
        else -> {
            CategoryList(
                lastCategoryId = prefs.getString(KEY_LAST_CATEGORY, null),
                onBack = onBack,
                onOpenIntro = { showIntro = true },
                onOpen = { id ->
                    prefs.edit().putString(KEY_LAST_CATEGORY, id).apply()
                    docId = null
                    categoryId = id
                },
            )
        }
    }
}

@Composable
private fun CategoryList(
    lastCategoryId: String?,
    onBack: () -> Unit,
    onOpenIntro: () -> Unit,
    onOpen: (String) -> Unit,
) {
    BackHandler(onBack = onBack)
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        BackLink("工具箱", onBack)
        Text("数码硬件", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            "选购、对比、库存笔记。按设备类型浏览，表格可左右滑动。",
            color = Mute,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        )
        Spacer(Modifier.height(16.dp))
        Surface(
            color = Card,
            shape = AzCardShape,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Line, AzCardShape)
                .clickable(onClick = onOpenIntro),
        ) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text("总目录说明", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "从 az-pc 迁入的硬件调研总览与通用习惯。",
                    color = Mute,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        HardwareCatalog.categories.forEach { category ->
            Surface(
                color = Card,
                shape = AzCardShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .border(1.dp, Line, AzCardShape)
                    .clickable { onOpen(category.id) },
            ) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            category.title,
                            color = Ink,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(category.summary, color = Mute, fontSize = 13.sp, lineHeight = 18.sp)
                        if (category.id == lastCategoryId) {
                            Spacer(Modifier.height(4.dp))
                            Text("上次打开", color = Mute, fontSize = 12.sp)
                        }
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Mute,
                    )
                }
            }
        }
        Text(
            "正文保存在安装包 assets/hardware；状态习惯：调研中 / 候选 / 已定 / 淘汰。",
            color = Mute,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            modifier = Modifier.padding(bottom = 20.dp),
        )
    }
}

@Composable
private fun CategoryHub(
    category: HardwareCategory,
    lastDocId: String?,
    onBack: () -> Unit,
    onOpenDoc: (String) -> Unit,
) {
    BackHandler(onBack = onBack)
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        BackLink("数码硬件", onBack)
        Text(category.title, color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(category.summary, color = Mute, fontSize = 14.sp, lineHeight = 20.sp)
        Spacer(Modifier.height(18.dp))
        category.groups.forEach { group ->
            Text(
                group.title,
                color = Red,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            group.docs.forEach { doc ->
                Surface(
                    color = Card,
                    shape = AzCardShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .border(1.dp, Line, AzCardShape)
                        .clickable { onOpenDoc(doc.id) },
                ) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(doc.title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            if (doc.summary.isNotBlank()) {
                                Spacer(Modifier.height(3.dp))
                                Text(doc.summary, color = Mute, fontSize = 12.sp)
                            }
                            if (doc.id == lastDocId) {
                                Spacer(Modifier.height(3.dp))
                                Text("上次阅读", color = Mute, fontSize = 12.sp)
                            }
                        }
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Mute,
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun IntroReader(
    onBack: () -> Unit,
    onOpenDoc: (HardwareDoc) -> Unit,
) {
    val intro = remember {
        HardwareDoc(
            id = "intro",
            title = "硬件与设备调研",
            assetPath = HardwareCatalog.introAssetPath,
            summary = "总目录",
        )
    }
    DocReader(doc = intro, onBack = onBack, onOpenDoc = onOpenDoc)
}

@Composable
private fun DocReader(
    doc: HardwareDoc,
    onBack: () -> Unit,
    onOpenDoc: (HardwareDoc) -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val html = remember(doc.id, doc.assetPath) {
        val md = runCatching { HardwareMarkdown.loadAsset(context, doc.assetPath) }
            .getOrElse { "# 无法打开\n\n找不到文件：`${doc.assetPath}`" }
        HardwareMarkdown.toHtmlDocument(doc.title, md)
    }
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "返回",
                    tint = Red,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text("返回", color = Red, fontSize = 14.sp)
            }
            Text(
                doc.title,
                color = Ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
        }
        MarkdownWebView(
            html = html,
            currentAssetPath = doc.assetPath,
            onOpenDoc = onOpenDoc,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 4.dp),
        )
    }
}

private fun hardwareBaseUrl(assetPath: String): String {
    val parent = assetPath.substringBeforeLast('/', missingDelimiterValue = "")
    return if (parent.isEmpty()) {
        "https://az.local/hardware/"
    } else {
        "https://az.local/hardware/$parent/"
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun MarkdownWebView(
    html: String,
    currentAssetPath: String,
    onOpenDoc: (HardwareDoc) -> Unit,
    modifier: Modifier = Modifier,
) {
    val baseUrl = hardwareBaseUrl(currentAssetPath)
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                setBackgroundColor(0xFFFFFCF8.toInt())
                settings.javaScriptEnabled = false
                settings.domStorageEnabled = false
                webViewClient = hardwareClient(currentAssetPath, onOpenDoc)
                loadDataWithBaseURL(baseUrl, html, "text/html", "utf-8", null)
            }
        },
        update = { view ->
            view.webViewClient = hardwareClient(currentAssetPath, onOpenDoc)
            view.loadDataWithBaseURL(baseUrl, html, "text/html", "utf-8", null)
        },
    )
}

private fun hardwareClient(
    currentAssetPath: String,
    onOpenDoc: (HardwareDoc) -> Unit,
): WebViewClient = object : WebViewClient() {
    override fun shouldOverrideUrlLoading(
        view: WebView,
        request: WebResourceRequest,
    ): Boolean {
        val url = request.url?.toString().orEmpty()
        return handleLink(url, currentAssetPath, onOpenDoc)
    }

    @Deprecated("Deprecated in Java")
    override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
        return handleLink(url, currentAssetPath, onOpenDoc)
    }
}

private fun handleLink(
    url: String,
    currentAssetPath: String,
    onOpenDoc: (HardwareDoc) -> Unit,
): Boolean {
    val decoded = android.net.Uri.decode(url)
        .substringBefore('#')
        .substringBefore('?')
    if (decoded.startsWith("https://az.local/hardware/")) {
        val href = decoded.removePrefix("https://az.local/hardware/")
        val target = HardwareCatalog.docByAssetPath(href)
            ?: HardwareCatalog.resolveRelative(currentAssetPath, href)
        if (target != null) onOpenDoc(target)
        return true
    }
    if (decoded.startsWith("http://") || decoded.startsWith("https://")) {
        // 外链不跳出 App
        return true
    }
    val target = HardwareCatalog.resolveRelative(currentAssetPath, decoded)
        ?: HardwareCatalog.docByAssetPath(decoded)
    if (target != null) onOpenDoc(target)
    return true
}

@Composable
private fun BackLink(label: String, onBack: () -> Unit) {
    TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
        Icon(
            Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "返回$label",
            tint = Red,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(label, color = Red, fontSize = 14.sp)
    }
}
