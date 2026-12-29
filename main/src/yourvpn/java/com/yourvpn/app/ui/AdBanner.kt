package com.yourvpn.app.ui

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Message
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay

// Adsterra mein jo website add ki hai us ka address yahan likhen
private const val SITE_URL = "https://localhost/"

private const val AD_HTML = """<!DOCTYPE html>
<html><head><meta name="viewport" content="width=device-width,initial-scale=1">
<style>html,body{margin:0;padding:0;overflow:hidden;background:transparent}</style></head><body>
<script>
  atOptions = { 'key' : '605a5d5c39d3cde87d2041cbfdb42cb0', 'format' : 'iframe', 'height' : 50, 'width' : 320, 'params' : {} };
</script>
<script data-cfasync="false" src="https://bellnewyork.org/22/605a5d5c39d3cde87d2041cbfdb42cb0"></script>
</body></html>"""

// Sirf user ke tap par browser khulta hai, khud se koi redirect ya popup nahi
private fun openOutside(c: Context, uri: Uri) {
    if (uri.scheme != "https" && uri.scheme != "http" && uri.scheme != "market") return
    try { c.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun AdBanner(network: Any) {
    var web by remember { mutableStateOf<WebView?>(null) }
    // Ad na aaya ho (internet der se mila ya VPN badla) to chand dafa dobara koshish
    LaunchedEffect(web, network) {
        val w = web ?: return@LaunchedEffect
        for (i in 1..5) {
            delay(8000L * i)
            w.evaluateJavascript("document.getElementsByTagName('iframe').length") { n ->
                if (n == "0" && w.isAttachedToWindow) w.loadDataWithBaseURL(SITE_URL, AD_HTML, "text/html", "utf-8", null)
            }
        }
    }
    Box(Modifier.fillMaxWidth().height(50.dp), contentAlignment = Alignment.Center) {
        AndroidView(
            modifier = Modifier.width(320.dp).height(50.dp),
            factory = { ctx ->
                WebView(ctx).apply {
                    setBackgroundColor(0)
                    isVerticalScrollBarEnabled = false
                    isHorizontalScrollBarEnabled = false
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.setSupportMultipleWindows(true)
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                            if (!request.isForMainFrame) return false
                            if (request.hasGesture()) openOutside(view.context, request.url)
                            return true
                        }
                    }
                    webChromeClient = object : WebChromeClient() {
                        override fun onCreateWindow(view: WebView, isDialog: Boolean, isUserGesture: Boolean, resultMsg: Message): Boolean {
                            if (!isUserGesture) return false
                            val temp = WebView(view.context)
                            temp.webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(v: WebView, request: WebResourceRequest): Boolean {
                                    openOutside(view.context, request.url)
                                    v.destroy()
                                    return true
                                }
                            }
                            (resultMsg.obj as WebView.WebViewTransport).webView = temp
                            resultMsg.sendToTarget()
                            return true
                        }
                    }
                    loadDataWithBaseURL(SITE_URL, AD_HTML, "text/html", "utf-8", null)
                    web = this
                }
            },
            onRelease = { web = null; it.destroy() },
        )
    }
}
