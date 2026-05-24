package com.mathdroid.app.domain.model

enum class BlockType { MATH, TEXT, GRAPH, EXPRESSION }

data class NotebookBlock(
    val id: Long = 0,
    val notebookId: Long,
    val blockType: BlockType,
    val content: String,
    val result: String = "",
    val position: Int = 0
)
