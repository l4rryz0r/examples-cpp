package examples.webview.ui

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.JsonElement

object UiManagerCore {

    private val _uiEvents = MutableSharedFlow<UiEvent>(extraBufferCapacity = 16)
    val uiEvents = _uiEvents.asSharedFlow()

    private val _currentRoute = MutableStateFlow<String?>(null)
    val currentRoute = _currentRoute.asStateFlow()

    private val _modalResponses = MutableSharedFlow<ModalResponse>(extraBufferCapacity = 8)
    val modalResponses = _modalResponses.asSharedFlow()

    private val modalMutex = Mutex()

    fun showToast(message: String, type: String = "info") {
        _uiEvents.tryEmit(UiEvent.ShowToast(ToastPayload(message, type)))
    }

    fun navigateTo(route: String) {
        _currentRoute.value = route
        _uiEvents.tryEmit(UiEvent.Navigate(route))
    }

    fun setStore(routing: String, payload: JsonElement) {
        _uiEvents.tryEmit(UiEvent.SetStore(routing, payload))
    }

    fun openModal(payload: ModalPayload) {
        _uiEvents.tryEmit(UiEvent.ShowModal(payload))
    }

    fun closeModal() {
        _uiEvents.tryEmit(UiEvent.CloseModal)
    }

    suspend fun showModalAndWait(payload: ModalPayload, timeoutMillis: Long = 600_000L): ModalResponse? =
        modalMutex.withLock {
            openModal(payload)
            withTimeoutOrNull(timeoutMillis) { _modalResponses.first() }
        }

    fun dispatchModalResponse(response: ModalResponse) {
        _modalResponses.tryEmit(response)
    }
}
