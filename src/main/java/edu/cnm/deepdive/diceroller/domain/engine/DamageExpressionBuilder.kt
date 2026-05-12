package edu.cnm.deepdive.diceroller.domain.engine

import edu.cnm.deepdive.diceroller.domain.db.entity.WeaponEntity

object DamageExpressionBuilder {

    fun buildWeaponExpression(weapon: WeaponEntity): String {
        val base = "${weapon.numDice}d${weapon.dieSize}+${weapon.damageBonus}"
        val extras = parseSimpleStringArray(weapon.extraDamageJson)
            .map { convertExtraDamage(it) }
        return if (extras.isEmpty()) base else "$base+${extras.joinToString("+")}"
    }

    // Converts Pathbuilder format "1d6 Spirit" → "1d6(Spirit)"
    internal fun convertExtraDamage(s: String): String {
        val trimmed = s.trim()
        val spaceIdx = trimmed.indexOf(' ')
        return if (spaceIdx > 0) {
            val dice = trimmed.substring(0, spaceIdx)
            val type = trimmed.substring(spaceIdx + 1).trim()
            "$dice($type)"
        } else trimmed
    }

    // Minimal JSON string-array parser for ["item1","item2"] — no library dependency needed.
    internal fun parseSimpleStringArray(json: String): List<String> {
        val trimmed = json.trim()
        if (trimmed == "[]") return emptyList()
        return Regex(""""([^"]*?)"""").findAll(trimmed)
            .map { it.groupValues[1] }
            .filter { it.isNotEmpty() }
            .toList()
    }
}
