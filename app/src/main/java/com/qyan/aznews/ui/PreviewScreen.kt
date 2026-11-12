package com.qyan.aznews.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.qyan.aznews.ui.theme.Ink
import com.qyan.aznews.ui.theme.Paper
import com.qyan.aznews.ui.theme.Red

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviewScreen(vm: HomeViewModel, preview: PreviewState, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    BackHandler { vm.closePreview() }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) vm.save() else vm.notify("没有存储权限，没法保存到相册")
    }
    Column(modifier.fillMaxSize().statusBarsPadding()) {
        TopAppBar(
            title = { Text("阿Z早报", color = Ink, fontWeight = FontWeight.SemiBold) },
            navigationIcon = {
                IconButton(onClick = { vm.closePreview() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = Ink)
                }
            },
            windowInsets = WindowInsets(0),
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Paper),
        )
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            if (preview.warnings.isNotEmpty()) {
                Surface(color = Color(0xFFFFF4E5), shape = RoundedCornerShape(12.dp)) {
                    Text(
                        preview.warnings.joinToString("\n"),
                        color = Color(0xFF8A5A00),
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(12.dp),
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
            Surface(
                shadowElevation = 8.dp,
                shape = RoundedCornerShape(4.dp),
                color = Color.White,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Image(
                    bitmap = preview.bitmap.asImageBitmap(),
                    contentDescription = "阿Z早报图片",
                    modifier = Modifier.fillMaxWidth(),
                    contentScale = ContentScale.FillWidth,
                )
            }
            Spacer(Modifier.height(16.dp))
        }
        Surface(color = Paper, shadowElevation = 8.dp) {
            Row(
                Modifier
                    .navigationBarsPadding()
                    .padding(16.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        val needsPermission = Build.VERSION.SDK_INT <= 28 &&
                            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
                            android.content.pm.PackageManager.PERMISSION_GRANTED
                        if (needsPermission) {
                            permission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        } else {
                            vm.save()
                        }
                    },
                    enabled = !preview.saving,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    if (preview.saving) {
                        CircularProgressIndicator(Modifier.height(16.dp), strokeWidth = 2.dp, color = Red)
                    } else {
                        Text("保存到相册")
                    }
                }
                Button(
                    onClick = { vm.share(context) },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Red, contentColor = Color.White),
                ) {
                    Text("分享", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
