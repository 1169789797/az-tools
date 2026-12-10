package com.qyan.aznews

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.qyan.aznews.obfuscate.ObfuscateActivity
import com.qyan.aznews.toolbox.AdminModeStore
import com.qyan.aznews.ui.AboutScreen
import com.qyan.aznews.ui.ChatMockScreen
import com.qyan.aznews.ui.CommuneScreen
import com.qyan.aznews.ui.DevAiScreen
import com.qyan.aznews.ui.GuardScreen
import com.qyan.aznews.ui.HardwareScreen
import com.qyan.aznews.ui.HomeScreen
import com.qyan.aznews.ui.HomeViewModel
import com.qyan.aznews.ui.NewsHistoryScreen
import com.qyan.aznews.ui.NewsManualEditorScreen
import com.qyan.aznews.ui.PosterPalettePreviewScreen
import com.qyan.aznews.ui.PreviewScreen
import com.qyan.aznews.ui.RogueScreen
import com.qyan.aznews.ui.TheaterScreen
import com.qyan.aznews.ui.ToolboxScreen
import com.qyan.aznews.ui.WeChatGrabScreen
import com.qyan.aznews.ui.WellnessScreen
import com.qyan.aznews.ui.theme.AzNewsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AzNewsTheme {
                val vm: HomeViewModel = viewModel()
                val context = LocalContext.current
                var page by rememberSaveable { mutableStateOf("toolbox") }
                var adminMode by remember { mutableStateOf(AdminModeStore.isAdmin(context)) }
                when (page) {
                    "news" -> AppRoot(vm, onLeave = { page = "toolbox" })
                    "wellness" -> WellnessScreen(onBack = { page = "toolbox" })
                    "commune" -> CommuneScreen(onBack = { page = "toolbox" })
                    "rogue" -> RogueScreen(onBack = { page = "toolbox" })
                    "guard" -> GuardScreen(onBack = { page = "toolbox" })
                    "theater" -> TheaterScreen(onBack = { page = "toolbox" })
                    "hardware" -> HardwareScreen(onBack = { page = "toolbox" })
                    "dev-ai" -> DevAiScreen(onBack = { page = "toolbox" })
                    "wechat-grab" -> WeChatGrabScreen(onBack = { page = "toolbox" })
                    "chatmock" -> ChatMockScreen(onBack = { page = "toolbox" })
                    "about" -> AboutScreen(
                        adminMode = adminMode,
                        onAdminModeChange = { adminMode = it },
                        onBack = { page = "toolbox" },
                    )
                    else -> ToolboxScreen(adminMode = adminMode) { id ->
                        when (id) {
                            "news" -> page = "news"
                            "wellness" -> page = "wellness"
                            "commune" -> page = "commune"
                            "rogue" -> page = "rogue"
                            "guard" -> page = "guard"
                            "theater" -> page = "theater"
                            "hardware" -> page = "hardware"
                            "dev-ai" -> page = "dev-ai"
                            "wechat-grab" -> page = "wechat-grab"
                            "chatmock" -> page = "chatmock"
                            "about" -> page = "about"
                            "obfuscate" -> context.startActivity(
                                Intent(context, ObfuscateActivity::class.java),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppRoot(vm: HomeViewModel, onLeave: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(vm) {
        vm.messages.collect { snackbar.showSnackbar(it) }
    }
    val preview = state.preview
    val palettePreview = state.palettePreview
    Box(Modifier.fillMaxSize()) {
        when {
            preview != null -> PreviewScreen(vm, preview)
            palettePreview != null -> PosterPalettePreviewScreen(
                state = palettePreview,
                onBack = { vm.closePalettePreview() },
            )
            state.manualNewsEditor != null -> NewsManualEditorScreen(vm)
            state.historyOpen -> NewsHistoryScreen(state.newsInfo.history) { vm.closeHistory() }
            else -> HomeScreen(vm, onBack = onLeave)
        }
        SnackbarHost(
            hostState = snackbar,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (preview == null) 88.dp else 80.dp, start = 16.dp, end = 16.dp),
        )
    }
}
