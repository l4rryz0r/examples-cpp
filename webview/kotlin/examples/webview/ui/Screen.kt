package examples.webview.ui

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray

abstract class Screen(
    protected val context: Context,
    protected val activity: ScreenHost,
    protected val api: LauncherApiPort,
    protected val scope: CoroutineScope,
    protected val json: Json,
) {
    abstract fun handle(action: String, args: JsonArray): Boolean

    protected fun send(action: String, vararg args: Any?) {
        activity.send(action, *args)
    }
}
