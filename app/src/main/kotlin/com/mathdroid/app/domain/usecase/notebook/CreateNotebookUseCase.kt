package com.mathdroid.app.domain.usecase.notebook

import com.mathdroid.app.domain.model.Notebook
import com.mathdroid.app.domain.repository.NotebookRepository
import javax.inject.Inject

class CreateNotebookUseCase @Inject constructor(private val repo: NotebookRepository) {
    suspend operator fun invoke(notebook: Notebook) = repo.insertNotebook(notebook)
}
