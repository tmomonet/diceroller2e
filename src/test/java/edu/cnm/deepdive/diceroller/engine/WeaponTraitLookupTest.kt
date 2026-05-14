package edu.cnm.deepdive.diceroller.engine

import edu.cnm.deepdive.diceroller.domain.engine.WeaponTraitLookup
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class WeaponTraitLookupTest {

    @Test fun `arquebus has fatalDie d12 and no deadlyDie`() {
        val traits = WeaponTraitLookup.traitsFor("arquebus")!!
        assertEquals("d12", traits.second)
        assertEquals("",    traits.first)
    }

    @Test fun `crossbow has deadlyDie d10 and no fatalDie`() {
        val traits = WeaponTraitLookup.traitsFor("crossbow")!!
        assertEquals("d10", traits.first)
        assertEquals("",    traits.second)
    }

    @Test fun `hand crossbow has deadlyDie d6`() {
        assertEquals("d6", WeaponTraitLookup.traitsFor("hand crossbow")?.first)
    }

    @Test fun `gnome hooked hammer has fatalDie d10`() {
        val traits = WeaponTraitLookup.traitsFor("gnome hooked hammer")!!
        assertEquals("d10", traits.second)
        assertEquals("",    traits.first)
    }

    @Test fun `clan dagger has fatalDie d6`() {
        assertEquals("d6", WeaponTraitLookup.traitsFor("clan dagger")?.second)
    }

    @Test fun `katana has deadlyDie d8`() {
        assertEquals("d8", WeaponTraitLookup.traitsFor("katana")?.first)
    }

    @Test fun `lookup is case-insensitive`() {
        assertEquals("d10", WeaponTraitLookup.traitsFor("Crossbow")?.first)
        assertEquals("d12", WeaponTraitLookup.traitsFor("ARQUEBUS")?.second)
    }

    @Test fun `leading and trailing whitespace is ignored`() {
        assertEquals("d10", WeaponTraitLookup.traitsFor("  crossbow  ")?.first)
    }

    @Test fun `greatsword is not in lookup`() {
        assertNull(WeaponTraitLookup.traitsFor("greatsword"))
    }

    @Test fun `dagger is not in lookup`() {
        assertNull(WeaponTraitLookup.traitsFor("dagger"))
    }
}
