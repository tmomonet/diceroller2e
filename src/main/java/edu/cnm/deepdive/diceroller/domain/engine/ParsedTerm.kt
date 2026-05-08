package edu.cnm.deepdive.diceroller.domain.engine

internal data class ParsedTerm(
    val count: Int,      // number of dice; 0 for flat terms
    val sides: Int,      // die size; 0 for flat terms
    val flatValue: Int,  // constant value; 0 for dice terms
    val typeTag: String? // explicit damage type; null = use caller-supplied default
) {
    val isDice: Boolean get() = sides > 0
}
