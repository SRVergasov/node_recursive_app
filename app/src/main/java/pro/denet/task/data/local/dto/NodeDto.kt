package pro.denet.task.data.local.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NodeDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("parentId") val parentId: String?,
)