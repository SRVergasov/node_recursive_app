package pro.denet.task.domain.entity

import java.security.MessageDigest
import java.util.UUID

data class NodeModel(
    val id: String = UUID.randomUUID().toString(),
    val name: String = generateName(id),
    val parentId: String? = null, // null if root
    var children: MutableList<NodeModel> = mutableListOf()
) {

    companion object {
        fun generateName(id: String): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(id.toByteArray())
            val last20Bytes = digest.takeLast(20).toByteArray()
            return "0x" + last20Bytes.joinToString("") { "%02x".format(it) }
        }
    }
}