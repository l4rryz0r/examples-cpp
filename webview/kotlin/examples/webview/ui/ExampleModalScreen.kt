package examples.webview.ui

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject

class ExampleModalScreen(
    context: Context,
    activity: ScreenHost,
    api: LauncherApiPort,
    scope: CoroutineScope,
    json: Json,
) : Screen(context, activity, api, scope, json) {

    override fun handle(action: String, args: JsonArray): Boolean =
        when (action) {
            "Modal:Response" -> {
                handleModalResponse(args)
                true
            }
            else -> false
        }

    private fun handleModalResponse(args: JsonArray) {
        if (args.isEmpty()) {
            Log.w(TAG, "Modal:Response without args")
            return
        }
        val buttonId = args[0]
        val model = args.getOrNull(1)?.let { runCatching { it.jsonObject }.getOrNull() } ?: JsonObject(emptyMap())
        UiManagerCore.dispatchModalResponse(ModalResponse(buttonId, model))
    }

    private companion object {
        const val TAG = "ExampleModalScreen"
    }
}
