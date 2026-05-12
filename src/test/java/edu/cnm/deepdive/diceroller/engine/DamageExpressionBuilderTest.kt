package edu.cnm.deepdive.diceroller.engine

import edu.cnm.deepdive.diceroller.domain.db.entity.WeaponEntity
import edu.cnm.deepdive.diceroller.domain.engine.DamageExpressionBuilder
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class DamageExpressionBuilderTest {

    private fun weapon(numDice: Int, dieSize: Int, damageBonus: Int, extraJson: String) =
        WeaponEntity(
            id = 0, characterId = 1, name = "w", displayName = "W",
            prof = "martial", dieSize = dieSize, numDice = numDice,
            damageType = "S", damageBonus = damageBonus,
            totalAttackBonus = 10,
            extraDamageJson = extraJson, runesJson = "[]", potency = 1
        )

    @Test fun `builds base expression with no extra damage`() {
        assertEquals("2d12+6",
            DamageExpressionBuilder.buildWeaponExpression(weapon(2, 12, 6, "[]")))
    }

    @Test fun `appends extra damage converted to type-tag format`() {
        val expr = DamageExpressionBuilder.buildWeaponExpression(
            weapon(1, 4, 4, """["1d6 Spirit"]"""))
        assertEquals("1d4+4+1d6(Spirit)", expr)
    }

    @Test fun `appends multiple extra damage entries`() {
        val expr = DamageExpressionBuilder.buildWeaponExpression(
            weapon(1, 6, 3, """["1d6 Fire","1d4 Cold"]"""))
        assertEquals("1d6+3+1d6(Fire)+1d4(Cold)", expr)
    }

    @Test fun `extra damage without space is not wrapped in parentheses`() {
        assertEquals("+1d6",
            DamageExpressionBuilder.convertExtraDamage("+1d6"))
    }

    @Test fun `convertExtraDamage wraps type in parentheses`() {
        assertEquals("2d6(Spirit)",
            DamageExpressionBuilder.convertExtraDamage("2d6 Spirit"))
    }

    @Test fun `parseSimpleStringArray handles empty array`() {
        assertTrue(DamageExpressionBuilder.parseSimpleStringArray("[]").isEmpty())
    }

    @Test fun `parseSimpleStringArray parses two elements`() {
        val result = DamageExpressionBuilder.parseSimpleStringArray("""["1d6 Fire","2d4"]""")
        assertEquals(listOf("1d6 Fire", "2d4"), result)
    }
}
