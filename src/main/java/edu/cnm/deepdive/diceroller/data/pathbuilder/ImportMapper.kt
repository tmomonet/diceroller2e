package edu.cnm.deepdive.diceroller.data.pathbuilder

import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import edu.cnm.deepdive.diceroller.domain.db.entity.CharacterEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.SpellCasterEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.SpellEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.WeaponEntity
import edu.cnm.deepdive.diceroller.domain.engine.WeaponTraitLookup
import edu.cnm.deepdive.diceroller.domain.enums.CastingType
import edu.cnm.deepdive.diceroller.domain.enums.MagicTradition
import edu.cnm.deepdive.diceroller.domain.enums.ProficiencyRank

object ImportMapper {

    private val moshi: Moshi = Moshi.Builder()
        .add(LoreAdapter())
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val responseAdapter = moshi.adapter(PathbuilderResponse::class.java)

    private val stringListType = Types.newParameterizedType(List::class.java, String::class.java)
    private val stringListAdapter = moshi.adapter<List<String>>(stringListType)

    private val intListType = Types.newParameterizedType(List::class.java, Integer::class.java)
    private val intListAdapter = moshi.adapter<List<Int>>(intListType)

    private val loreListType = Types.newParameterizedType(List::class.java, LoreJson::class.java)
    private val loreListAdapter = moshi.adapter<List<LoreJson>>(loreListType)

    private val modsType = Types.newParameterizedType(
        Map::class.java,
        String::class.java,
        Types.newParameterizedType(Map::class.java, String::class.java, Integer::class.java)
    )
    private val modsAdapter = moshi.adapter<Map<String, Map<String, Int>>>(modsType)

    fun parse(json: String): PendingImport {
        val response = responseAdapter.fromJson(normalizeFieldCasing(json))
            ?: throw IllegalArgumentException("Invalid Pathbuilder JSON")
        require(response.success) { "Pathbuilder export has success=false" }
        val build = response.build

        val character = mapCharacter(build, json)
        val weapons = mapWeapons(build.weapons ?: emptyList())
        val spellCasters = mapSpellCasters(build.spellCasters ?: emptyList())

        return PendingImport(
            character = character,
            weapons = weapons,
            spellCasters = spellCasters
        )
    }

    private fun mapCharacter(build: BuildDto, rawJson: String): CharacterEntity {
        val ab = build.abilities
        val attr = build.attributes
        val maxHp = (attr.ancestryhp ?: 0) + ((attr.classhp ?: 0) * build.level) +
            (attr.bonushp ?: 0) + ((attr.bonushpPerLevel ?: 0) * build.level)
        val speed = attr.speed + (attr.speedBonus ?: 0)
        val shieldBonus = build.acTotal.shieldBonus?.toIntOrNull() ?: 0
        val p = build.proficiencies

        val mods = build.mods ?: emptyMap()
        val modsJson = modsAdapter.toJson(mods)

        val lores = build.lores ?: emptyList()
        val loreStorageJson = loreListAdapter.toJson(lores)

        return CharacterEntity(
            name = build.name,
            className = build.className,
            level = build.level,
            ancestry = build.ancestry,
            heritage = build.heritage,
            background = build.background,
            keyAbility = build.keyAbility,
            str = ab.str,
            dex = ab.dex,
            con = ab.con,
            intelligence = ab.intelligence,
            wis = ab.wis,
            cha = ab.cha,
            maxHp = maxHp,
            speed = speed,
            ac = build.acTotal.acTotal,
            shieldBonus = shieldBonus,
            profPerception  = ProficiencyRank.fromBonus(p.perception  ?: 0),
            profFortitude   = ProficiencyRank.fromBonus(p.fortitude   ?: 0),
            profReflex      = ProficiencyRank.fromBonus(p.reflex      ?: 0),
            profWill        = ProficiencyRank.fromBonus(p.will        ?: 0),
            profClassDC     = ProficiencyRank.fromBonus(p.classDC     ?: 0),
            profAcrobatics  = ProficiencyRank.fromBonus(p.acrobatics  ?: 0),
            profArcana      = ProficiencyRank.fromBonus(p.arcana      ?: 0),
            profAthletics   = ProficiencyRank.fromBonus(p.athletics   ?: 0),
            profCrafting    = ProficiencyRank.fromBonus(p.crafting    ?: 0),
            profDeception   = ProficiencyRank.fromBonus(p.deception   ?: 0),
            profDiplomacy   = ProficiencyRank.fromBonus(p.diplomacy   ?: 0),
            profIntimidation= ProficiencyRank.fromBonus(p.intimidation?: 0),
            profMedicine    = ProficiencyRank.fromBonus(p.medicine    ?: 0),
            profNature      = ProficiencyRank.fromBonus(p.nature      ?: 0),
            profOccultism   = ProficiencyRank.fromBonus(p.occultism   ?: 0),
            profPerformance = ProficiencyRank.fromBonus(p.performance ?: 0),
            profReligion    = ProficiencyRank.fromBonus(p.religion    ?: 0),
            profSociety     = ProficiencyRank.fromBonus(p.society     ?: 0),
            profStealth     = ProficiencyRank.fromBonus(p.stealth     ?: 0),
            profSurvival    = ProficiencyRank.fromBonus(p.survival    ?: 0),
            profThievery    = ProficiencyRank.fromBonus(p.thievery    ?: 0),
            profCastingArcane = ProficiencyRank.fromBonus(p.castingArcane ?: 0),
            profCastingDivine = ProficiencyRank.fromBonus(p.castingDivine ?: 0),
            profCastingOccult = ProficiencyRank.fromBonus(p.castingOccult ?: 0),
            profCastingPrimal = ProficiencyRank.fromBonus(p.castingPrimal ?: 0),
            modsJson = modsJson,
            loreSkillsJson = loreStorageJson,
            rawJson = rawJson
        )
    }

    private fun mapWeapons(dtos: List<WeaponDto>): List<WeaponEntity> =
        dtos.map { dto ->
            val traits = dto.traits ?: emptyList()
            WeaponEntity(
                characterId = 0L,
                name = dto.name,
                displayName = dto.display?.ifBlank { dto.name } ?: dto.name,
                prof = dto.prof ?: "martial",
                dieSize = parseDieSize(dto.die ?: "d4"),
                numDice = strikingRuneToNumDice(dto.strikingRune ?: ""),
                damageType = dto.damageType ?: "B",
                damageBonus = dto.damageBonus ?: 0,
                totalAttackBonus = dto.attack ?: 0,
                extraDamageJson = stringListAdapter.toJson(dto.extraDamage ?: emptyList()),
                runesJson = stringListAdapter.toJson(dto.runes ?: emptyList()),
                potency = dto.pot ?: 0,
                isAgile = traits.any { it.equals("agile", ignoreCase = true) },
                deadlyDie = run {
                    val fromTraits = traits.firstOrNull { it.startsWith("deadly-", ignoreCase = true) }?.removePrefix("deadly-")
                    fromTraits ?: WeaponTraitLookup.traitsFor(dto.name)?.first ?: ""
                },
                fatalDie = run {
                    val fromTraits = traits.firstOrNull { it.startsWith("fatal-", ignoreCase = true) }?.removePrefix("fatal-")
                    fromTraits ?: WeaponTraitLookup.traitsFor(dto.name)?.second ?: ""
                }
            )
        }

    private fun mapSpellCasters(dtos: List<SpellCasterDto>): List<PendingCasterImport> =
        dtos.map { dto ->
            val caster = SpellCasterEntity(
                characterId = 0L,
                name = dto.name,
                tradition = parseTradition(dto.magicTradition),
                castingType = parseCastingType(dto.spellcastingType),
                ability = dto.ability,
                proficiencyRank = ProficiencyRank.fromBonus(dto.proficiency ?: 0),
                innate = dto.innate ?: false,
                perDayJson = intListAdapter.toJson(dto.perDay ?: emptyList())
            )
            val spells = (dto.spells ?: emptyList()).flatMap { spellList ->
                val storedLevel = maxOf(1, spellList.spellLevel)
                (spellList.list ?: emptyList()).map { name ->
                    SpellEntity(
                        spellCasterId = 0L,
                        spellLevel = storedLevel,
                        name = name
                    )
                }
            }
            PendingCasterImport(caster, spells)
        }

    private fun parseDieSize(die: String): Int =
        die.removePrefix("d").removePrefix("D").toIntOrNull() ?: 4

    private fun strikingRuneToNumDice(str: String): Int = when (str) {
        "striking" -> 2
        "greaterStriking" -> 3
        "majorStriking" -> 4
        else -> 1
    }

    private fun parseTradition(value: String): MagicTradition = when (value.lowercase()) {
        "arcane" -> MagicTradition.ARCANE
        "divine" -> MagicTradition.DIVINE
        "occult" -> MagicTradition.OCCULT
        "primal" -> MagicTradition.PRIMAL
        else -> MagicTradition.ARCANE
    }

    private fun parseCastingType(value: String): CastingType = when (value.lowercase()) {
        "prepared" -> CastingType.PREPARED
        "spontaneous" -> CastingType.SPONTANEOUS
        else -> CastingType.INNATE
    }

    // Pathbuilder exports vary between lowercase (API) and camelCase (app share).
    // Normalize HP field names before Moshi sees them.
    private fun normalizeFieldCasing(json: String): String = json
        .replace("\"ancestryHP\"", "\"ancestryhp\"")
        .replace("\"classHP\"", "\"classhp\"")
        .replace("\"bonusHP\"", "\"bonushp\"")
        .replace("\"bonusHPPerLevel\"", "\"bonushpPerLevel\"")
}
