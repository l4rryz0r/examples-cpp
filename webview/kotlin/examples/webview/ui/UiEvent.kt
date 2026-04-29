package examples.webview.ui

import kotlinx.serialization.json.JsonElement

sealed class UiEvent {
    data class ShowToast(val payload: ToastPayload) : UiEvent()
    data class ShowModal(val payload: ModalPayload) : UiEvent()
    object CloseModal : UiEvent()
    data class Navigate(val route: String) : UiEvent()
    data class SetStore(val routing: String, val payload: JsonElement) : UiEvent()
}
