package edu.cnm.deepdive.diceroller.domain.engine

/**
 * Parses dice expressions conforming to the spec §5.1 grammar:
 *
 *   expression := term ('+' term)*
 *   term       := dice_term | flat_term
 *   dice_term  := INT 'd' INT type_tag?
 *   flat_term  := INT type_tag?
 *   type_tag   := '(' WORD ')'
 *
 * Only '+' is supported as a separator; subtraction is not part of the grammar.
 */
object DiceParser {

    private val DICE_WITH_TAG      = Regex("""^(\d+)[dD](\d+)\((\w+)\)$""")
    private val DICE_NO_TAG        = Regex("""^(\d+)[dD](\d+)$""")
    private val BARE_DICE_WITH_TAG = Regex("""^[dD](\d+)\((\w+)\)$""")
    private val BARE_DICE_NO_TAG   = Regex("""^[dD](\d+)$""")
    private val FLAT_WITH_TAG      = Regex("""^(\d+)\((\w+)\)$""")
    private val FLAT_NO_TAG        = Regex("""^\d+$""")

    internal fun parse(expression: String): List<ParsedTerm> {
        val cleaned = expression.trim().replace("\\s+".toRegex(), "")
        if (cleaned.isEmpty()) throw IllegalArgumentException("Expression must not be empty")

        val parts = cleaned.split("+")
        return parts.map { part ->
            if (part.isEmpty()) throw IllegalArgumentException(
                "Malformed expression '$expression': empty term (consecutive '+' or trailing '+')"
            )
            parseTerm(part, expression)
        }
    }

    private fun parseTerm(token: String, fullExpr: String): ParsedTerm {
        DICE_WITH_TAG.matchEntire(token)?.let { m ->
            return ParsedTerm(
                count    = m.groupValues[1].toInt(),
                sides    = m.groupValues[2].toInt(),
                flatValue = 0,
                typeTag  = m.groupValues[3]
            )
        }
        DICE_NO_TAG.matchEntire(token)?.let { m ->
            return ParsedTerm(
                count    = m.groupValues[1].toInt(),
                sides    = m.groupValues[2].toInt(),
                flatValue = 0,
                typeTag  = null
            )
        }
        BARE_DICE_WITH_TAG.matchEntire(token)?.let { m ->
            return ParsedTerm(
                count    = 1,
                sides    = m.groupValues[1].toInt(),
                flatValue = 0,
                typeTag  = m.groupValues[2]
            )
        }
        BARE_DICE_NO_TAG.matchEntire(token)?.let { m ->
            return ParsedTerm(
                count    = 1,
                sides    = m.groupValues[1].toInt(),
                flatValue = 0,
                typeTag  = null
            )
        }
        FLAT_WITH_TAG.matchEntire(token)?.let { m ->
            return ParsedTerm(
                count    = 0,
                sides    = 0,
                flatValue = m.groupValues[1].toInt(),
                typeTag  = m.groupValues[2]
            )
        }
        if (FLAT_NO_TAG.matches(token)) {
            return ParsedTerm(count = 0, sides = 0, flatValue = token.toInt(), typeTag = null)
        }
        throw IllegalArgumentException("Malformed term '$token' in expression '$fullExpr'")
    }
}
