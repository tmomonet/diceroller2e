package edu.cnm.deepdive.diceroller.engine

import edu.cnm.deepdive.diceroller.domain.engine.DiceParser
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class DiceParserTest {

    // ── Valid expressions ──────────────────────────────────────────────────────

    @Test
    fun `simple dice term parses count and sides`() {
        val terms = DiceParser.parse("2d8")
        assertEquals(1, terms.size)
        assertTrue(terms[0].isDice)
        assertEquals(2, terms[0].count)
        assertEquals(8, terms[0].sides)
        assertNull(terms[0].typeTag)
    }

    @Test
    fun `dice term with type tag`() {
        val terms = DiceParser.parse("1d6(fire)")
        assertEquals(1, terms.size)
        assertEquals(1, terms[0].count)
        assertEquals(6, terms[0].sides)
        assertEquals("fire", terms[0].typeTag)
    }

    @Test
    fun `flat term without type tag`() {
        val terms = DiceParser.parse("4")
        assertEquals(1, terms.size)
        assertFalse(terms[0].isDice)
        assertEquals(4, terms[0].flatValue)
        assertNull(terms[0].typeTag)
    }

    @Test
    fun `flat term with type tag`() {
        val terms = DiceParser.parse("3(spirit)")
        assertEquals(1, terms.size)
        assertFalse(terms[0].isDice)
        assertEquals(3, terms[0].flatValue)
        assertEquals("spirit", terms[0].typeTag)
    }

    @Test
    fun `multi-term expression 2d8+4+1d6(fire)`() {
        val terms = DiceParser.parse("2d8+4+1d6(fire)")
        assertEquals(3, terms.size)

        assertTrue(terms[0].isDice);  assertEquals(2, terms[0].count); assertEquals(8, terms[0].sides); assertNull(terms[0].typeTag)
        assertFalse(terms[1].isDice); assertEquals(4, terms[1].flatValue)
        assertTrue(terms[2].isDice);  assertEquals(1, terms[2].count); assertEquals(6, terms[2].sides); assertEquals("fire", terms[2].typeTag)
    }

    @Test
    fun `spec example 3d12+9+1d6(spirit)`() {
        val terms = DiceParser.parse("3d12+9+1d6(spirit)")
        assertEquals(3, terms.size)
        assertEquals(3, terms[0].count); assertEquals(12, terms[0].sides)
        assertEquals(9, terms[1].flatValue)
        assertEquals("spirit", terms[2].typeTag)
    }

    @Test
    fun `spec example 10d6(fire) full explicit type`() {
        val terms = DiceParser.parse("10d6(fire)")
        assertEquals(1, terms.size)
        assertEquals(10, terms[0].count); assertEquals(6, terms[0].sides); assertEquals("fire", terms[0].typeTag)
    }

    @Test
    fun `uppercase D is accepted`() {
        val terms = DiceParser.parse("1D20")
        assertEquals(1, terms.size); assertEquals(1, terms[0].count); assertEquals(20, terms[0].sides)
    }

    @Test
    fun `single flat value zero`() {
        val terms = DiceParser.parse("0")
        assertEquals(1, terms.size); assertEquals(0, terms[0].flatValue)
    }

    // ── Malformed inputs ───────────────────────────────────────────────────────

    @Test
    fun `empty string throws`() {
        assertThrows(IllegalArgumentException::class.java) { DiceParser.parse("") }
    }

    @Test
    fun `whitespace-only string throws`() {
        assertThrows(IllegalArgumentException::class.java) { DiceParser.parse("   ") }
    }

    @Test
    fun `alphabetic token throws`() {
        assertThrows(IllegalArgumentException::class.java) { DiceParser.parse("abc") }
    }

    @Test
    fun `consecutive plus throws`() {
        assertThrows(IllegalArgumentException::class.java) { DiceParser.parse("2d8++4") }
    }

    @Test
    fun `trailing plus throws`() {
        assertThrows(IllegalArgumentException::class.java) { DiceParser.parse("2d8+") }
    }

    @Test
    fun `leading plus throws`() {
        assertThrows(IllegalArgumentException::class.java) { DiceParser.parse("+2d8") }
    }

    @Test
    fun `bare dice without count defaults to count 1`() {
        val terms = DiceParser.parse("d8")
        assertEquals(1, terms.size)
        assertEquals(1, terms[0].count)
        assertEquals(8, terms[0].sides)
    }

    @Test
    fun `bare dice with type tag defaults to count 1`() {
        val terms = DiceParser.parse("d6(fire)")
        assertEquals(1, terms.size)
        assertEquals(1, terms[0].count)
        assertEquals(6, terms[0].sides)
        assertEquals("fire", terms[0].typeTag)
    }

    @Test
    fun `bare dice in multi-term expression`() {
        val terms = DiceParser.parse("d20+25")
        assertEquals(2, terms.size)
        assertEquals(1, terms[0].count)
        assertEquals(20, terms[0].sides)
        assertEquals(25, terms[1].flatValue)
    }
}
