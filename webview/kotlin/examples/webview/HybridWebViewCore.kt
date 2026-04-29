package examples.webview

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Build
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import androidx.appcompat.app.AppCompatActivity
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewClientCompat
import org.json.JSONArray
import org.json.JSONObject

/**
 * Короткий выжимок по мотивам лаунчера **Verba / dev_apk**:
 * исходник — `com.verba.online.HybridActivity` (`setupWebView`, мост `AndroidBridge`, загрузка с
 * `https://appassets.androidplatform.net/assets/...` через [WebViewAssetLoader]).
 *
 * Зависимости модуля: `androidx.webkit:webkit`, AppCompat, стандартный `org.json` на Android.
 */
object HybridWebViewCore {

    /**
     * Создаёт [WebView]: прозрачный фон, JS + DOM, [WebViewAssetLoader] на `/assets/`,
     * [WebViewClientCompat.shouldInterceptRequest], [JavascriptInterface] `AndroidBridge.postMessage`.
     */
    @SuppressLint("SetJavaScriptEnabled")
    fun create(
        activity: AppCompatActivity,
        enableRemoteDebugging: Boolean,
        onFromWeb: (action: String, jsonPayload: String) -> Unit,
    ): WebView {
        val assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(activity))
            .build()

        return WebView(activity).apply {
            setBackgroundColor(Color.TRANSPARENT)
            fitsSystemWindows = false
            settings.useWideViewPort = true
            settings.builtInZoomControls = false
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true

            if (enableRemoteDebugging && Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                WebView.setWebContentsDebuggingEnabled(true)
            }

            webViewClient = object : WebViewClientCompat() {
                override fun shouldInterceptRequest(
                    view: WebView,
                    request: WebResourceRequest,
                ): WebResourceResponse? = assetLoader.shouldInterceptRequest(request.url)
            }

            addJavascriptInterface(
                AndroidBridge(activity, onFromWeb),
                "AndroidBridge",
            )
        }
    }

    /**
     * Упрощённый аналог `HybridActivity.send`: вызывает в странице
     * `window.receiveFromNative(<json-строка action>, <json-строка массива args>)`.
     * В полном проекте второй аргумент дополнительно сериализуется через kotlinx.serialization.
     */
    fun sendToPage(webView: WebView, action: String, args: JSONArray) {
        val actionLiteral = JSONObject.quote(action)
        val argsLiteral = JSONObject.quote(args.toString())
        val script = "javascript:window.receiveFromNative($actionLiteral, $argsLiteral)"
        webView.evaluateJavascript(script, null)
    }

    /** Стартовый URL как в dev_apk: виртуальный хост Android для `assets/`. */
    fun defaultLauncherUrl(): String =
        "https://appassets.androidplatform.net/assets/launcher/index.html"

    private class AndroidBridge(
        private val activity: AppCompatActivity,
        private val onFromWeb: (action: String, jsonPayload: String) -> Unit,
    ) {
        @JavascriptInterface
        fun postMessage(action: String, jsonPayload: String) {
            activity.runOnUiThread { onFromWeb(action, jsonPayload) }
        }
    }
}
