package edu.cnm.deepdive.diceroller.importmapper

import edu.cnm.deepdive.diceroller.data.pathbuilder.ImportMapper
import edu.cnm.deepdive.diceroller.domain.enums.CastingType
import edu.cnm.deepdive.diceroller.domain.enums.MagicTradition
import edu.cnm.deepdive.diceroller.domain.enums.ProficiencyRank
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class ImportMapperTest {

    private lateinit var json: String

    @BeforeEach
    fun loadFixture() {
        json = javaClass.classLoader!!
            .getResourceAsStream("fixture_pathbuilder.json")!!
            .bufferedReader()
            .readText()
    }

    // ── Character fields ─────────────────────────────────────────────────────

    @Test fun `character name is mapped`() {
        assertEquals("Zanril", ImportMapper.parse(json).character.name)
    }

    @Test fun `character class is mapped`() {
        assertEquals("Fighter", ImportMapper.parse(json).character.className)
    }

    @Test fun `character level is mapped`() {
        assertEquals(5, ImportMapper.parse(json).character.level)
    }

    @Test fun `ancestry is mapped`() {
        assertEquals("Human", ImportMapper.parse(json).character.ancestry)
    }

    @Test fun `keyAbility is mapped`() {
        assertEquals("str", ImportMapper.parse(json).character.keyAbility)
    }

    // ── HP formula ────────────────────────────────────────────────────────────

    @Test fun `HP formula ancestryhp + classhp times level`() {
        // ancestryhp=8, classhp=10, level=5, bonushp=0, bonushpPerLevel=0
        // 8 + (10 * 5) + 0 + (0 * 5) = 58
        assertEquals(58, ImportMapper.parse(json).character.maxHp)
    }

    @Test fun `HP formula with bonushp and bonushpPerLevel`() {
        val modified = json.replace("\"bonushp\": 0", "\"bonushp\": 4")
            .replace("\"bonushpPerLevel\": 0", "\"bonushpPerLevel\": 2")
        // 8 + (10 * 5) + 4 + (2 * 5) = 8 + 50 + 4 + 10 = 72
        assertEquals(72, ImportMapper.parse(modified).character.maxHp)
    }

    // ── Speed ─────────────────────────────────────────────────────────────────

    @Test fun `speed is sum of speed and speedBonus`() {
        assertEquals(25, ImportMapper.parse(json).character.speed)
    }

    // ── AC and shield bonus ───────────────────────────────────────────────────

    @Test fun `ac is mapped from acTotal`() {
        assertEquals(22, ImportMapper.parse(json).character.ac)
    }

    @Test fun `shieldBonus is parsed from string`() {
        assertEquals(2, ImportMapper.parse(json).character.shieldBonus)
    }

    @Test fun `shieldBonus defaults to 0 when not parseable`() {
        val modified = json.replace("\"shieldBonus\": \"2\"", "\"shieldBonus\": \"\"")
        assertEquals(0, ImportMapper.parse(modified).character.shieldBonus)
    }

    // ── Ability scores ────────────────────────────────────────────────────────

    @Test fun `str ability score is mapped`() {
        assertEquals(18, ImportMapper.parse(json).character.str)
    }

    @Test fun `dex ability score is mapped`() {
        assertEquals(14, ImportMapper.parse(json).character.dex)
    }

    @Test fun `con ability score is mapped`() {
        assertEquals(16, ImportMapper.parse(json).character.con)
    }

    @Test fun `intelligence ability score is mapped`() {
        assertEquals(10, ImportMapper.parse(json).character.intelligence)
    }

    // ── Proficiency ranks ─────────────────────────────────────────────────────

    @Test fun `profFortitude is MASTER (bonus 6)`() {
        assertEquals(ProficiencyRank.MASTER, ImportMapper.parse(json).character.profFortitude)
    }

    @Test fun `profAthletics is MASTER (bonus 6)`() {
        assertEquals(ProficiencyRank.MASTER, ImportMapper.parse(json).character.profAthletics)
    }

    @Test fun `profPerception is EXPERT (bonus 4)`() {
        assertEquals(ProficiencyRank.EXPERT, ImportMapper.parse(json).character.profPerception)
    }

    @Test fun `profArcana is UNTRAINED (bonus 0)`() {
        assertEquals(ProficiencyRank.UNTRAINED, ImportMapper.parse(json).character.profArcana)
    }

    // ── Lore skills — whitespace trimming ────────────────────────────────────

    @Test fun `lore skill name is trimmed`() {
        val pending = ImportMapper.parse(json)
        val loreJson = pending.character.loreSkillsJson
        assertFalse(loreJson.contains("Boneyard "), "Raw whitespace should be trimmed: $loreJson")
        assertTrue(loreJson.contains("Boneyard"))
    }

    @Test fun `two lore skills are imported`() {
        val loreJson = ImportMapper.parse(json).character.loreSkillsJson
        assertTrue(loreJson.contains("Boneyard"))
        assertTrue(loreJson.contains("Warfare"))
    }

    // ── Weapons ───────────────────────────────────────────────────────────────

    @Test fun `two weapons are imported`() {
        assertEquals(2, ImportMapper.parse(json).weapons.size)
    }

    @Test fun `greatsword die size is 12`() {
        val greatsword = ImportMapper.parse(json).weapons.first { it.name == "greatsword" }
        assertEquals(12, greatsword.dieSize)
    }

    @Test fun `striking rune gives numDice 2`() {
        val greatsword = ImportMapper.parse(json).weapons.first { it.name == "greatsword" }
        assertEquals(2, greatsword.numDice)
    }

    @Test fun `no striking rune gives numDice 1`() {
        val dagger = ImportMapper.parse(json).weapons.first { it.name == "dagger" }
        assertEquals(1, dagger.numDice)
    }

    @Test fun `weapon attack bonus is mapped`() {
        val greatsword = ImportMapper.parse(json).weapons.first { it.name == "greatsword" }
        assertEquals(13, greatsword.totalAttackBonus)
    }

    @Test fun `weapon damage type is mapped`() {
        val greatsword = ImportMapper.parse(json).weapons.first { it.name == "greatsword" }
        assertEquals("S", greatsword.damageType)
    }

    @Test fun `weapon extra damage is serialized`() {
        val dagger = ImportMapper.parse(json).weapons.first { it.name == "dagger" }
        assertTrue(dagger.extraDamageJson.contains("Spirit"))
    }

    @Test fun `characterId placeholder is 0`() {
        ImportMapper.parse(json).weapons.forEach { assertEquals(0L, it.characterId) }
    }

    // ── Striking rune mapping ─────────────────────────────────────────────────

    @Test fun `greaterStriking gives numDice 3`() {
        val modified = json.replace("\"str\": \"striking\"", "\"str\": \"greaterStriking\"")
        val greatsword = ImportMapper.parse(modified).weapons.first { it.name == "greatsword" }
        assertEquals(3, greatsword.numDice)
    }

    @Test fun `majorStriking gives numDice 4`() {
        val modified = json.replace("\"str\": \"striking\"", "\"str\": \"majorStriking\"")
        val greatsword = ImportMapper.parse(modified).weapons.first { it.name == "greatsword" }
        assertEquals(4, greatsword.numDice)
    }

    // ── Spell casters ─────────────────────────────────────────────────────────

    @Test fun `one spell caster is imported`() {
        assertEquals(1, ImportMapper.parse(json).spellCasters.size)
    }

    @Test fun `spell caster name is mapped`() {
        val caster = ImportMapper.parse(json).spellCasters.first().caster
        assertEquals("Well Awakening", caster.name)
    }

    @Test fun `spell caster tradition is DIVINE`() {
        val caster = ImportMapper.parse(json).spellCasters.first().caster
        assertEquals(MagicTradition.DIVINE, caster.tradition)
    }

    @Test fun `spell caster type is INNATE`() {
        val caster = ImportMapper.parse(json).spellCasters.first().caster
        assertEquals(CastingType.INNATE, caster.castingType)
    }

    @Test fun `spell caster innate flag is true`() {
        assertTrue(ImportMapper.parse(json).spellCasters.first().caster.innate)
    }

    @Test fun `spell caster proficiency rank is TRAINED`() {
        val caster = ImportMapper.parse(json).spellCasters.first().caster
        assertEquals(ProficiencyRank.TRAINED, caster.proficiencyRank)
    }

    @Test fun `two spells are imported for caster`() {
        val spells = ImportMapper.parse(json).spellCasters.first().spells
        assertEquals(2, spells.size)
    }

    @Test fun `spell names are mapped`() {
        val spells = ImportMapper.parse(json).spellCasters.first().spells
        val names = spells.map { it.name }
        assertTrue(names.contains("Calm Emotions"))
        assertTrue(names.contains("Paralyze"))
    }

    @Test fun `spell level is mapped`() {
        val spells = ImportMapper.parse(json).spellCasters.first().spells
        spells.forEach { assertEquals(2, it.spellLevel) }
    }

    @Test fun `spell caster id placeholder is 0`() {
        ImportMapper.parse(json).spellCasters.first().spells
            .forEach { assertEquals(0L, it.spellCasterId) }
    }

    // ── Null field handling ───────────────────────────────────────────────────

    @Test fun `shieldBonus null defaults to 0`() {
        val modified = json.replace("\"shieldBonus\": \"2\"", "\"shieldBonus\": null")
        assertEquals(0, ImportMapper.parse(modified).character.shieldBonus)
    }

    @Test fun `speedBonus null defaults to 0`() {
        val modified = json.replace("\"speedBonus\": 0", "\"speedBonus\": null")
        assertEquals(25, ImportMapper.parse(modified).character.speed)
    }

    @Test fun `null weapons array produces empty weapon list`() {
        // Lookahead on "spellCasters" identifies the correct closing ] for the weapons array
        // (naive [\s\S]*?] stops at the first ] inside the array, e.g. "extraDamage": []).
        val modified = json.replace(
            Regex(""""weapons"\s*:\s*\[[\s\S]*?\],\s*(?="spellCasters")"""),
            """"weapons": null,"""
        )
        assertEquals(0, ImportMapper.parse(modified).weapons.size)
    }

    @Test fun `null spellCasters array produces empty caster list`() {
        // spellCasters is the last key in build; splice in null by cutting from its start to end.
        val idx = json.indexOf("\"spellCasters\":")
        val modified = json.substring(0, idx) + "\"spellCasters\": null\n  }\n}"
        assertEquals(0, ImportMapper.parse(modified).spellCasters.size)
    }

    @Test fun `null traits on weapon does not crash`() {
        val modified = json.replace("\"traits\": []", "\"traits\": null")
        val result = ImportMapper.parse(modified)
        assertEquals(2, result.weapons.size)
    }

    @Test fun `null spell list does not crash`() {
        val modified = json.replace(
            Regex(""""list"\s*:\s*\[[\s\S]*?]"""),
            "\"list\": null"
        )
        val spells = ImportMapper.parse(modified).spellCasters.firstOrNull()?.spells
        assertTrue(spells?.isEmpty() ?: true)
    }

    // ── Deadly/fatal trait lookup ─────────────────────────────────────────────

    @Test fun `lookup fills fatalDie when traits absent`() {
        val modified = json.replace(
            Regex(""""weapons"\s*:\s*\[[\s\S]*?\],\s*(?="spellCasters")"""),
            """"weapons": [{"name":"arquebus","die":"d6","attack":10,"damageBonus":0,"damageType":"P"}],"""
        )
        val arquebus = ImportMapper.parse(modified).weapons.first()
        assertEquals("d12", arquebus.fatalDie)
        assertEquals("",    arquebus.deadlyDie)
    }

    @Test fun `explicit deadly trait overrides lookup`() {
        // crossbow lookup would give d10; explicit trait says d6 — trait must win.
        val modified = json.replace(
            Regex(""""weapons"\s*:\s*\[[\s\S]*?\],\s*(?="spellCasters")"""),
            """"weapons": [{"name":"crossbow","die":"d8","attack":10,"damageBonus":0,"damageType":"P","traits":["deadly-d6"]}],"""
        )
        val crossbow = ImportMapper.parse(modified).weapons.first()
        assertEquals("d6", crossbow.deadlyDie)
    }

    // ── Error cases ───────────────────────────────────────────────────────────

    @Test fun `success false throws`() {
        val bad = json.replace("\"success\": true", "\"success\": false")
        assertThrows(IllegalArgumentException::class.java) { ImportMapper.parse(bad) }
    }

    @Test fun `invalid json throws`() {
        assertThrows(Exception::class.java) { ImportMapper.parse("not json") }
    }
}
