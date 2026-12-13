package io.github.rimo.warda.player

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import io.github.rimo.warda.MainActivity
import io.github.rimo.warda.core.EmbeddedPlayer

/** `.invalid` never resolves: this address only exists inside the app. */
private const val HOST = "warda.invalid"
private const val HOST_ORIGIN = "https://$HOST"

/**
 * A WebView holding only the embed player. The page is served from memory, player messages are
 * accepted from that page alone, and it can never navigate the view somewhere else.
 */
@SuppressLint("SetJavaScriptEnabled")
fun createPlayerWebView(
    context: Context,
    player: EmbeddedPlayer,
    videoId: String,
    onMessage: (String) -> Unit,
    onUnsupported: () -> Unit,
    onCrashed: () -> Unit,
): WebView = WebView(context).apply {
    layoutParams = ViewGroup.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.MATCH_PARENT,
    )
    setBackgroundColor(Color.BLACK)
    settings.javaScriptEnabled = true
    settings.domStorageEnabled = true
    settings.allowFileAccess = false
    settings.allowContentAccess = false
    settings.mediaPlaybackRequiresUserGesture = false
    CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)

    if (!WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) {
        onUnsupported()
        return@apply
    }
    // Unlike addJavascriptInterface, this is not exposed to the frames of other origins.
    WebViewCompat.addWebMessageListener(this, "wardaBridge", setOf(HOST_ORIGIN)) { _, message, _, isMainFrame, _ ->
        if (isMainFrame) message.data?.let(onMessage)
    }

    webViewClient = object : WebViewClient() {
        override fun shouldInterceptRequest(
            view: WebView,
            request: WebResourceRequest,
        ): WebResourceResponse? {
            if (request.url.host != HOST) return null
            val body = if (request.url.path == "/player") player.page(videoId) else ""
            return WebResourceResponse("text/html", "utf-8", body.byteInputStream())
        }

        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
            val isWeb = request.url.scheme == "https" || request.url.scheme == "http"
            if (!request.isForMainFrame) return !isWeb // Blocks deep links into other apps.
            if (isWeb && request.hasGesture()) openOutside(view.context, request.url)
            return true
        }

        override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
            onCrashed()
            return true
        }
    }
    loadUrl("$HOST_ORIGIN/player")
}

/** Opens a link in another app; Warda is left out so it does not just open itself again. */
fun openOutside(context: Context, uri: Uri) {
    val chooser = Intent.createChooser(Intent(Intent.ACTION_VIEW, uri), null)
        .putExtra(
            Intent.EXTRA_EXCLUDE_COMPONENTS,
            arrayOf(ComponentName(context, MainActivity::class.java)),
        )
    try {
        context.startActivity(chooser)
    } catch (_: ActivityNotFoundException) {
        // Nothing can show web pages; there is nothing useful to do.
    }
}
