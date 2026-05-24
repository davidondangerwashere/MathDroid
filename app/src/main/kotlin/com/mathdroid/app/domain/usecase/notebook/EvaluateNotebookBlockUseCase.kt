package com.mathdroid.app.domain.usecase.notebook

import com.mathdroid.app.domain.model.BlockType
import com.mathdroid.app.domain.model.NotebookBlock
import com.mathdroid.app.domain.calculator.CalculatorEngine

class EvaluateNotebookBlockUseCase {
    operator fun invoke(block: NotebookBlock): NotebookBlock {
        if (block.blockType != BlockType.EXPRESSION && block.blockType != BlockType.MATH) {
            return block
        }
        
        val result = CalculatorEngine.evaluate(block.content, true)
        return block.copy(result = result)
    }
}
