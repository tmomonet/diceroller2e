package edu.cnm.deepdive.diceroller.domain.engine.model

data class TermResult(
    val expression: String,
    val rolls: List<Int>,
    val damageType: String,
    val subtotal: Int
)
