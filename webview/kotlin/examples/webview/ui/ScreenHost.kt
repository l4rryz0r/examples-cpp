package examples.webview.ui

fun interface ScreenHost {
    fun send(action: String, vararg args: Any?)
}
