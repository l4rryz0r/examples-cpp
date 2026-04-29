package examples.webview.ui

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.jsonPrimitive

class ExampleDemoScreen(
    context: Context,
    activity: ScreenHost,
    api: LauncherApiPort,
    scope: CoroutineScope,
    json: Json,
) : Screen(context, activity, api, scope, json) {

    override fun handle(action: String, args: JsonArray): Boolean =
        when (action) {
            "Demo:Ping" -> {
                val msg = args.getOrNull(0)?.jsonPrimitive?.content ?: "ping"
                Log.d(TAG, "Demo:Ping $msg")
                UiManagerCore.showToast(msg, "info")
                true
            }
            "Demo:GoHome" -> {
                UiManagerCore.navigateTo("launcher/main/home")
                true
            }
            else -> false
        }

    private companion object {
        const val TAG = "ExampleDemoScreen"
    }
}
