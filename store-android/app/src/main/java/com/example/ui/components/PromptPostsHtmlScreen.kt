package com.example.ui.components

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.app.DownloadManager
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import com.example.ui.theme.AppColors
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.TextMain
import com.example.ui.viewmodel.AppViewModel

class AndroidPromptBridge(
    private val context: Context,
    private val getPostsJsonProvider: () -> String,
    private val onPostsUpdatedCallback: (String) -> Unit,
    private val onCloseCallback: () -> Unit,
    private val initialMode: String,
    private val initialPostId: String?,
    private val onPostViewedCallback: ((String) -> Unit)? = null
) {
    @JavascriptInterface
    fun getPostsJson(): String = getPostsJsonProvider()

    @JavascriptInterface
    fun getInitialMode(): String = initialMode

    @JavascriptInterface
    fun getInitialPostId(): String = initialPostId ?: ""

    @JavascriptInterface
    fun recordPostView(postId: String) {
        if (postId.isNotBlank()) {
            Handler(Looper.getMainLooper()).post {
                onPostViewedCallback?.invoke(postId)
            }
        }
    }

    @JavascriptInterface
    fun onPostsUpdated(postsJson: String) {
        if (initialMode != "admin") {
            // Only admin is authorized to create, edit, or publish posts!
            return
        }
        Handler(Looper.getMainLooper()).post {
            onPostsUpdatedCallback(postsJson)
        }
    }

    @JavascriptInterface
    fun copyText(text: String) {
        Handler(Looper.getMainLooper()).post {
            try {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                val clip = ClipData.newPlainText("Copied Prompt", text)
                clipboard?.setPrimaryClip(clip)
                Toast.makeText(context, "Prompt copied to clipboard!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Copied!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    @JavascriptInterface
    fun close() {
        Handler(Looper.getMainLooper()).post {
            onCloseCallback()
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PromptPostsHtmlScreen(
    viewModel: AppViewModel,
    initialMode: String = "user",
    initialPostId: String? = null,
    onDismiss: () -> Unit,
    showNativeHeader: Boolean = false
) {
    val context = LocalContext.current
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    val appSettings by viewModel.appSettings.collectAsState()
    val promptPostsWebsiteUrl = appSettings.promptPostsUrl.trim()
        .ifBlank { "https://mraarifxv.github.io/mraarif-prompts/" }
    val promptPosts by viewModel.promptPosts.collectAsState()
    val promptPostsJson = remember(promptPosts) { viewModel.getPromptPostsJson() }

    androidx.compose.runtime.LaunchedEffect(promptPostsJson) {
        webViewRef?.evaluateJavascript("if (typeof window.reloadPostsFromBridge === 'function') window.reloadPostsFromBridge();", null)
    }

    // Hardware and gesture Back handling
    BackHandler(enabled = true) {
        val wv = webViewRef
        if (initialMode != "admin" && wv != null && wv.canGoBack()) {
            wv.goBack()
        } else if (wv != null && initialMode == "admin") {
            wv.evaluateJavascript("window.canGoBackInApp ? window.canGoBackInApp() : false") { result ->
                val handled = result?.trim('"', '\'') == "true"
                if (!handled) {
                    onDismiss()
                }
            }
        } else {
            onDismiss()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = AppColors.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (showNativeHeader) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppColors.surface)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            val wv = webViewRef
                            if (wv != null) {
                                wv.evaluateJavascript("window.canGoBackInApp ? window.canGoBackInApp() : false") { result ->
                                    val handled = result?.trim('"', '\'') == "true"
                                    if (!handled) onDismiss()
                                }
                            } else {
                                onDismiss()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextMain
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (initialMode == "admin") "Admin • Prompt & Posts" else "Prompt & Posts",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMain
                        )
                        Text(
                            text = if (initialMode == "admin") "Create & Manage Prompts" else "Live Community Prompts",
                            fontSize = 11.sp,
                            color = Color(0xFF71717A)
                        )
                    }

                    IconButton(
                        onClick = {
                            webViewRef?.reload()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reload",
                            tint = Color(0xFF71717A)
                        )
                    }

                    IconButton(
                        onClick = onDismiss
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = TextMain
                        )
                    }
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            webViewRef = this

                            // Smooth hardware acceleration & scrolling optimization
                            setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)
                            overScrollMode = android.view.View.OVER_SCROLL_NEVER
                            isVerticalScrollBarEnabled = true
                            isHorizontalScrollBarEnabled = false

                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                databaseEnabled = true
                                allowFileAccess = true
                                allowContentAccess = true
                                cacheMode = WebSettings.LOAD_DEFAULT
                                loadWithOverviewMode = true
                                useWideViewPort = true
                                setSupportZoom(false)
                                offscreenPreRaster = true
                            }

                            val bridge = AndroidPromptBridge(
                                context = ctx,
                                getPostsJsonProvider = { viewModel.getPromptPostsJson() },
                                onPostsUpdatedCallback = { json -> viewModel.savePromptPostsJson(json) },
                                onCloseCallback = onDismiss,
                                initialMode = initialMode,
                                initialPostId = initialPostId,
                                onPostViewedCallback = { postId -> viewModel.recordPromptPostView(postId) }
                            )
                            if (!initialPostId.isNullOrBlank()) {
                                viewModel.recordPromptPostView(initialPostId)
                            }
                            addJavascriptInterface(bridge, "AndroidPromptBridge")

                            webViewClient = object : WebViewClient() {
                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    isLoading = false

                                    // Secondary guarantee to trigger initial mode or post if needed
                                    if (initialMode == "admin") {
                                        view?.evaluateJavascript("if (typeof switchMode === 'function') switchMode('admin');", null)
                                    } else {
                                        view?.evaluateJavascript("if (typeof switchMode === 'function') switchMode('user');", null)
                                    }

                                    if (!initialPostId.isNullOrBlank()) {
                                        view?.evaluateJavascript("if (typeof openUserPostDetail === 'function') openUserPostDetail('$initialPostId');", null)
                                    }
                                }

                                override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                                    if (url != null && (url.startsWith("http://") || url.startsWith("https://"))) {
                                        return false // Website hamesha app ke andar hi khulegi
                                    }
                                    if (url != null && !url.startsWith("file:///android_asset/")) {
                                        try {
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            }
                                            ctx.startActivity(intent)
                                            return true
                                        } catch (_: Exception) {}
                                    }
                                    return false
                                }
                            }

                            webChromeClient = WebChromeClient()

                            setDownloadListener { downloadUrl, _, contentDisposition, mimeType, _ ->
                                try {
                                    val request = DownloadManager.Request(Uri.parse(downloadUrl)).apply {
                                        setMimeType(mimeType)
                                        setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                        setDestinationInExternalPublicDir(
                                            android.os.Environment.DIRECTORY_DOWNLOADS,
                                            android.webkit.URLUtil.guessFileName(downloadUrl, contentDisposition, mimeType)
                                        )
                                    }
                                    (ctx.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
                                    Toast.makeText(ctx, "Download started", Toast.LENGTH_SHORT).show()
                                } catch (_: Exception) {}
                            }

                            val queryParams = buildString {
                                append("?mode=").append(initialMode)
                                if (!initialPostId.isNullOrBlank()) {
                                    append("&postId=").append(initialPostId)
                                }
                            }
                            if (initialMode == "admin") {
                                loadUrl("file:///android_asset/prompt_posts.html$queryParams")
                            } else {
                                // User: Prompt & Posts = MrAarif Prompts website,
                                // full-screen, bina kisi heading/header ke, app ke andar.
                                loadUrl(promptPostsWebsiteUrl)
                            }
                        }
                    },
                    update = { _ ->
                        // State is retained in factory; no redundant recomposition
                    }
                )

                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(AppColors.surface),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = BrandPrimary,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PromptPostsWebViewDialog(
    viewModel: AppViewModel,
    initialMode: String = "user",
    initialPostId: String? = null,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false // Back handled inside PromptPostsHtmlScreen
        )
    ) {
        PromptPostsHtmlScreen(
            viewModel = viewModel,
            initialMode = initialMode,
            initialPostId = initialPostId,
            onDismiss = onDismiss,
            showNativeHeader = false
        )
    }
}
