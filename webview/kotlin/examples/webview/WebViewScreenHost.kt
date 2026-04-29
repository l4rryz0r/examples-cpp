package examples.webview

import android.util.Log
import android.webkit.WebView
import examples.webview.ui.ScreenHost
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.encodeToString

/**
 * Реализация [ScreenHost] через [WebView.evaluateJavascript] — как `HybridActivity.send`
 * в dev_apk (`window.receiveFromNative(action, JSON.stringify(args))` с двойной сериализацией второго аргумента).
 */
class WebViewScreenHost(
    private val webView: WebView,
    private val json: Json,
) : ScreenHost {

    override fun send(action: String, vararg args: Any?) {
        try {
            val jsonArgs = buildJsonArray {
                args.forEach { arg ->
                    when (arg) {
                        null -> add(JsonNull)
                        is JsonElement -> add(arg)
                        is Boolean -> add(arg)
                        is Number -> add(arg)
                        is String -> add(arg)
                        else -> {
                            Log.w(TAG, "Unserialized object: ${arg::class.simpleName}")
                            add(arg.toString())
                        }
                    }
                }
            }
            val argsWire = json.encodeToString(jsonArgs)
            val script =
                "javascript:window.receiveFromNative(${json.encodeToString(action)}, ${json.encodeToString(argsWire)})"
            webView.post { webView.evaluateJavascript(script, null) }
        } catch (e: Exception) {
            Log.e(TAG, "Error sending to WebView: $action", e)
        }
    }

    private companion object {
        const val TAG = "WebViewScreenHost"
    }
}
