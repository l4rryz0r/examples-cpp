package examples.webview.ui

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable
data class ToastPayload(
    val message: String,
    val type: String = "info",
)

@Serializable
data class ModalResponse(
    val buttonId: JsonElement,
    val model: JsonObject,
)

@Serializable
data class ModalButton(
    val id: Int,
    val color: String,
    val children: String,
)

@Serializable
data class ModalPayload(
    val title: String? = null,
    val blocks: List<ModalBlock>,
    val buttons: List<ModalButton>,
)

@Serializable
sealed class ModalBlock

@Serializable
@SerialName("text")
data class TextBlock(
    val value: String,
    val label: String? = null,
) : ModalBlock()
