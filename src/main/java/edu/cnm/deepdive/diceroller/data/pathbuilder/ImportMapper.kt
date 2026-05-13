package edu.cnm.deepdive.diceroller.data.pathbuilder

import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import edu.cnm.deepdive.diceroller.domain.db.entity.CharacterEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.SpellCasterEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.SpellEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.WeaponEntity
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
        val response = responseAdapter.fromJson(json)
            ?: throw IllegalArgumentException("Invalid Pathbuilder JSON")
        require(response.success) { "Pathbuilder export has success=false" }
        val build = response.build

        val character = mapCharacter(build, json)
        val weapons = mapWeapons(build.weapons)
        val spellCasters = mapSpellCasters(build.spellCasters)

        return PendingImport(
            character = character,
            weapons = weapons,
            spellCasters = spellCasters
        )
    }

    private fun mapCharacter(build: BuildDto, rawJson: String): CharacterEntity {
        val ab = build.abilities
        val maxHp = ab.ancestryhp + (ab.classhp * build.level) +
            ab.bonushp + (ab.bonushpPerLevel * build.level)
        val speed = build.attributes.speed + build.attributes.speedBonus
        val shieldBonus = build.acTotal.shieldBonus.toIntOrNull() ?: 0
        val p = build.proficiencies

        val mods = build.mods ?: emptyMap()
        val modsJson = modsAdapter.toJson(mods)

        val lores = build.lores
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
            profPerception = ProficiencyRank.fromBonus(p.perception),
            profFortitude = ProficiencyRank.fromBonus(p.fortitude),
            profReflex = ProficiencyRank.fromBonus(p.reflex),
            profWill = ProficiencyRank.fromBonus(p.will),
            profClassDC = ProficiencyRank.fromBonus(p.classDC),
            profAcrobatics = ProficiencyRank.fromBonus(p.acrobatics),
            profArcana = ProficiencyRank.fromBonus(p.arcana),
            profAthletics = ProficiencyRank.fromBonus(p.athletics),
            profCrafting = ProficiencyRank.fromBonus(p.crafting),
            profDeception = ProficiencyRank.fromBonus(p.deception),
            profDiplomacy = ProficiencyRank.fromBonus(p.diplomacy),
            profIntimidation = ProficiencyRank.fromBonus(p.intimidation),
            profMedicine = ProficiencyRank.fromBonus(p.medicine),
            profNature = ProficiencyRank.fromBonus(p.nature),
            profOccultism = ProficiencyRank.fromBonus(p.occultism),
            profPerformance = ProficiencyRank.fromBonus(p.performance),
            profReligion = ProficiencyRank.fromBonus(p.religion),
            profSociety = ProficiencyRank.fromBonus(p.society),
            profStealth = ProficiencyRank.fromBonus(p.stealth),
            profSurvival = ProficiencyRank.fromBonus(p.survival),
            profThievery = ProficiencyRank.fromBonus(p.thievery),
            profCastingArcane = ProficiencyRank.fromBonus(p.castingArcane),
            profCastingDivine = ProficiencyRank.fromBonus(p.castingDivine),
            profCastingOccult = ProficiencyRank.fromBonus(p.castingOccult),
            profCastingPrimal = ProficiencyRank.fromBonus(p.castingPrimal),
            modsJson = modsJson,
            loreSkillsJson = loreStorageJson,
            rawJson = rawJson
        )
    }

    private fun mapWeapons(dtos: List<WeaponDto>): List<WeaponEntity> =
        dtos.map { dto ->
            WeaponEntity(
                characterId = 0L,
                name = dto.name,
                displayName = dto.display.ifBlank { dto.name },
                prof = dto.prof,
                dieSize = parseDieSize(dto.die),
                numDice = strikingRuneToNumDice(dto.strikingRune),
                damageType = dto.damageType,
                damageBonus = dto.damageBonus,
                totalAttackBonus = dto.attack,
                extraDamageJson = stringListAdapter.toJson(dto.extraDamage),
                runesJson = stringListAdapter.toJson(dto.runes),
                potency = dto.pot,
                isAgile = dto.traits.any { it.equals("agile", ignoreCase = true) },
                deadlyDie = dto.traits.firstOrNull { it.startsWith("deadly-", ignoreCase = true) }
                    ?.removePrefix("deadly-") ?: "",
                fatalDie = dto.traits.firstOrNull { it.startsWith("fatal-", ignoreCase = true) }
                    ?.removePrefix("fatal-") ?: ""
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
                proficiencyRank = ProficiencyRank.fromBonus(dto.proficiency),
                innate = dto.innate,
                perDayJson = intListAdapter.toJson(dto.perDay)
            )
            val spells = dto.spells.flatMap { spellList ->
                spellList.list.map { name ->
                    SpellEntity(
                        spellCasterId = 0L,
                        spellLevel = spellList.spellLevel,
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
}
