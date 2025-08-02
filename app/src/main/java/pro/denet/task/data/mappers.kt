package pro.denet.task.data

import pro.denet.task.data.local.dto.NodeDto
import pro.denet.task.domain.entity.NodeModel

fun NodeModel.toDto(): NodeDto {
    return NodeDto(
        id = this.id,
        name = this.name,
        parentId = this.parentId
    )
}

fun NodeDto.toNode(): NodeModel {
    return NodeModel(
        id = this.id,
        name = this.name,
        parentId = this.parentId,
        children = mutableListOf()
    )
}