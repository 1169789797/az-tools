package com.qyan.aznews.ui

import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qyan.aznews.BuildConfig
import com.qyan.aznews.toolbox.Toolbox
import com.qyan.aznews.ui.theme.AzCardShape
import com.qyan.aznews.ui.theme.Card
import com.qyan.aznews.ui.theme.Ink
import com.qyan.aznews.ui.theme.Line
import com.qyan.aznews.ui.theme.Mute
import com.qyan.aznews.ui.theme.Red

data class AppAboutInfo(
    val appName: String,
    val versionName: String,
    val versionCode: Long,
    val packageName: String,
    val buildType: String,
    val buildTime: String,
    val minSdk: Int,
    val targetSdk: Int,
    val tools: List<String>,
)

@Composable
fun AboutScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val info = remember {
        val pm = context.packageManager
        val pkg = context.packageName
        val pInfo = runCatching {
            if (Build.VERSION.SDK_INT >= 33) {
                pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(pkg, 0)
            }
        }.getOrNull()
        val code = if (Build.VERSION.SDK_INT >= 28) {
            pInfo?.longVersionCode ?: BuildConfig.VERSION_CODE.toLong()
        } else {
            @Suppress("DEPRECATION")
            pInfo?.versionCode?.toLong() ?: BuildConfig.VERSION_CODE.toLong()
        }
        AppAboutInfo(
            appName = context.applicationInfo.loadLabel(pm).toString(),
            versionName = pInfo?.versionName ?: BuildConfig.VERSION_NAME,
            versionCode = code,
            packageName = pkg,
            buildType = BuildConfig.BUILD_TYPE,
            buildTime = BuildConfig.BUILD_TIME,
            minSdk = context.applicationInfo.minSdkVersion,
            targetSdk = context.applicationInfo.targetSdkVersion,
            tools = Toolbox.tools.map { it.title },
        )
    }
    BackHandler(onBack = onBack)
    Column(
        modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "返回工具箱",
                tint = Red,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text("工具箱", color = Red, fontSize = 14.sp)
        }
        Text("关于我们", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            "阿Z工具的版本与构建信息。",
            color = Mute,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        )
        Spacer(Modifier.height(20.dp))
        Surface(
            color = Card,
            shape = AzCardShape,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Line, AzCardShape),
        ) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                AboutRow("应用名称", info.appName)
                AboutRow("版本号", info.versionName)
                AboutRow("内部版本", info.versionCode.toString())
                AboutRow("构建类型", info.buildType)
                AboutRow("构建时间", info.buildTime)
                AboutRow("包名", info.packageName)
                AboutRow("最低系统", androidVersionOf(info.minSdk), "API ${info.minSdk}")
                AboutRow("目标系统", androidVersionOf(info.targetSdk), "API ${info.targetSdk}", last = true)
            }
        }
        Spacer(Modifier.height(16.dp))
        Surface(
            color = Card,
            shape = AzCardShape,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Line, AzCardShape),
        ) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text("内置工具", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                info.tools.forEachIndexed { index, title ->
                    AboutRow(
                        label = "${index + 1}",
                        value = title,
                        last = index == info.tools.lastIndex,
                    )
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(
            "构建时间在每次打包时写入，便于对照安装包是否为最新构建。",
            color = Mute,
            fontSize = 12.sp,
            lineHeight = 18.sp,
        )
        Spacer(Modifier.height(28.dp))
    }
}

private val SDNAMES = mapOf(
    26 to "Android 8.0 Oreo",
    27 to "Android 8.1 Oreo",
    28 to "Android 9.0 Pie",
    29 to "Android 10",
    30 to "Android 11",
    31 to "Android 12",
    32 to "Android 12L",
    33 to "Android 13",
    34 to "Android 14",
    35 to "Android 15",
)

private fun androidVersionOf(apiLevel: Int): String =
    SDNAMES[apiLevel] ?: "Android API $apiLevel"

@Composable
private fun AboutRow(
    label: String,
    value: String,
    subtitle: String? = null,
    last: Boolean = false,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = if (last) 0.dp else 12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            label,
            color = Mute,
            fontSize = 13.sp,
            modifier = Modifier.width(88.dp),
        )
        Column(Modifier.weight(1f)) {
            Text(
                value,
                color = Ink,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 20.sp,
            )
            if (subtitle != null) {
                Text(
                    subtitle,
                    color = Mute,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
            }
        }
    }
}
