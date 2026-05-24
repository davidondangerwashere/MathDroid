package com.mathdroid.app.engine.cas

import javax.inject.Inject
import javax.inject.Singleton

data class CasResult(val output: String)

@Singleton
class CasEngine @Inject constructor() {
    fun evaluate(expression: String): CasResult = CasResult("0")
}
