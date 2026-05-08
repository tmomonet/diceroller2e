package edu.cnm.deepdive.diceroller.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import edu.cnm.deepdive.diceroller.domain.db.AppDatabase
import edu.cnm.deepdive.diceroller.domain.db.Converters
import edu.cnm.deepdive.diceroller.domain.db.dao.CharacterDao
import edu.cnm.deepdive.diceroller.domain.db.entity.CharacterEntity
import edu.cnm.deepdive.diceroller.domain.enums.ProficiencyRank
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CharacterDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: CharacterDao

    @Before
    fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).addTypeConverter(Converters()).build()
        dao = db.characterDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun insertAndRetrieveCharacter() = runTest {
        val character = buildTestCharacter()
        dao.insert(character)

        val result = dao.getAll().first()
        assertEquals(1, result.size)
        assertEquals("Zanril", result[0].name)
        assertEquals(5, result[0].level)
    }

    @Test
    fun deleteCharacter() = runTest {
        val character = buildTestCharacter()
        val id = dao.insert(character)
        dao.deleteById(id)

        val result = dao.getAll().first()
        assertTrue(result.isEmpty())
    }

    @Test
    fun updateCharacter() = runTest {
        val character = buildTestCharacter()
        val id = dao.insert(character)

        val updated = character.copy(id = id, name = "Zanril Updated")
        dao.update(updated)

        val result = dao.getById(id).first()
        assertEquals("Zanril Updated", result?.name)
    }

    @Test
    fun getAllReturnsEmpty_whenNothingInserted() = runTest {
        val result = dao.getAll().first()
        assertTrue(result.isEmpty())
    }

    @Test
    fun getById_returnsNull_whenNotFound() = runTest {
        val result = dao.getById(999L).first()
        assertNull(result)
    }

    private fun buildTestCharacter(): CharacterEntity = CharacterEntity(
        name = "Zanril",
        className = "Fighter",
        level = 5,
        ancestry = "Human",
        heritage = "Skilled Heritage",
        background = "Bounty Hunter",
        keyAbility = "str",
        str = 18, dex = 14, con = 16, intelligence = 10, wis = 12, cha = 10,
        maxHp = 58,
        speed = 25,
        ac = 22,
        shieldBonus = 2,
        profPerception = ProficiencyRank.EXPERT,
        profFortitude = ProficiencyRank.MASTER,    // bonus=6
        profReflex = ProficiencyRank.EXPERT,
        profWill = ProficiencyRank.EXPERT,
        profClassDC = ProficiencyRank.EXPERT,
        profAcrobatics = ProficiencyRank.EXPERT,
        profArcana = ProficiencyRank.UNTRAINED,
        profAthletics = ProficiencyRank.MASTER,
        profCrafting = ProficiencyRank.UNTRAINED,
        profDeception = ProficiencyRank.UNTRAINED,
        profDiplomacy = ProficiencyRank.UNTRAINED,
        profIntimidation = ProficiencyRank.EXPERT,
        profMedicine = ProficiencyRank.UNTRAINED,
        profNature = ProficiencyRank.UNTRAINED,
        profOccultism = ProficiencyRank.UNTRAINED,
        profPerformance = ProficiencyRank.UNTRAINED,
        profReligion = ProficiencyRank.UNTRAINED,
        profSociety = ProficiencyRank.UNTRAINED,
        profStealth = ProficiencyRank.UNTRAINED,
        profSurvival = ProficiencyRank.UNTRAINED,
        profThievery = ProficiencyRank.UNTRAINED,
        profCastingArcane = ProficiencyRank.UNTRAINED,
        profCastingDivine = ProficiencyRank.UNTRAINED,
        profCastingOccult = ProficiencyRank.UNTRAINED,
        profCastingPrimal = ProficiencyRank.UNTRAINED,
        modsJson = "{}",
        loreSkillsJson = "[]",
        rawJson = "{}"
    )
}
