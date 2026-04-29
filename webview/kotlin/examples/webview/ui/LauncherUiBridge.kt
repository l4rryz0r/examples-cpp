package examples.webview.ui

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.encodeToJsonElement

fun ScreenHost.dispatchLauncherUiEvent(event: UiEvent, json: Json) {
    when (event) {
        is UiEvent.ShowToast -> send("Global:ShowToast", json.encodeToJsonElement(event.payload))
        is UiEvent.ShowModal -> send("Global:OpenModal", json.encodeToJsonElement(event.payload))
        UiEvent.CloseModal -> send("Global:CloseModal")
        is UiEvent.Navigate -> send("Global:SetRoute", event.route)
        is UiEvent.SetStore -> send("Global:SetStore", event.routing, event.payload)
    }
}

fun routeWebMessageToScreens(
    action: String,
    jsonPayload: String,
    json: Json,
    screens: List<Screen>,
): Boolean {
    val element = json.parseToJsonElement(jsonPayload)
    val args: JsonArray =
        if (element is JsonArray) element
        else JsonArray(listOf(element))
    return screens.any { it.handle(action, args) }
}
