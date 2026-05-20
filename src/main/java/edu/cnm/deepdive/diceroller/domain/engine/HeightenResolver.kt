package edu.cnm.deepdive.diceroller.domain.engine

import edu.cnm.deepdive.diceroller.domain.db.entity.HeightenRule
import edu.cnm.deepdive.diceroller.domain.enums.HeightenType

object HeightenResolver {

    fun resolve(
        baseExpression: String?,
        rules: List<HeightenRule>,
        baseSpellLevel: Int,
        castLevel: Int
    ): String? {
        if (baseExpression == null) return null
        if (castLevel <= baseSpellLevel || rules.isEmpty()) return baseExpression

        val perLevel = rules.firstOrNull { it.type == HeightenType.PER_LEVEL }
        if (perLevel != null && perLevel.levelInterval != null && perLevel.additionalDamage != null) {
            val effectiveBase = baseSpellLevel.coerceAtLeast(1)
            val intervals = (castLevel - effectiveBase) / perLevel.levelInterval
            if (intervals > 0) {
                val extra = scaleExpression(perLevel.additionalDamage, intervals)
                if (extra != null) return "$baseExpression+$extra"
            }
        }

        val specific = rules
            .filter { it.type == HeightenType.SPECIFIC && it.atLevel != null && it.atLevel <= castLevel }
            .maxByOrNull { it.atLevel!! }
        if (specific?.additionalDamage != null) {
            return "$baseExpression+${specific.additionalDamage}"
        }

        return baseExpression
    }

    private fun scaleExpression(expr: String, multiplier: Int): String? {
        val m = Regex("""^(\d+)[dD](\d+)(.*)$""").matchEntire(expr.trim()) ?: return null
        return "${m.groupValues[1].toInt() * multiplier}d${m.groupValues[2]}${m.groupValues[3]}"
    }
}
