package edu.cnm.deepdive.diceroller.data.pathbuilder

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class PathbuilderResponse(
    val success: Boolean,
    val build: BuildDto
)

@JsonClass(generateAdapter = true)
data class BuildDto(
    val name: String,
    @Json(name = "class") val className: String,
    val level: Int,
    val ancestry: String,
    val heritage: String,
    val background: String,
    val keyAbility: String,
    val abilities: AbilitiesDto,
    val attributes: AttributesDto,
    val acTotal: AcTotalDto,
    val proficiencies: ProficienciesDto,
    val mods: Map<String, Map<String, Int>>? = null,
    val lores: List<LoreJson> = emptyList(),
    val weapons: List<WeaponDto> = emptyList(),
    val spellCasters: List<SpellCasterDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AbilitiesDto(
    val str: Int,
    val dex: Int,
    val con: Int,
    @Json(name = "int") val intelligence: Int,
    val wis: Int,
    val cha: Int,
    val ancestryhp: Int,
    val classhp: Int,
    val bonushp: Int,
    val bonushpPerLevel: Int
)

@JsonClass(generateAdapter = true)
data class AttributesDto(
    val speed: Int,
    val speedBonus: Int = 0
)

@JsonClass(generateAdapter = true)
data class AcTotalDto(
    val acTotal: Int,
    val shieldBonus: String = "0"
)

@JsonClass(generateAdapter = true)
data class ProficienciesDto(
    val perception: Int = 0,
    val fortitude: Int = 0,
    val reflex: Int = 0,
    val will: Int = 0,
    val classDC: Int = 0,
    val acrobatics: Int = 0,
    val arcana: Int = 0,
    val athletics: Int = 0,
    val crafting: Int = 0,
    val deception: Int = 0,
    val diplomacy: Int = 0,
    val intimidation: Int = 0,
    val medicine: Int = 0,
    val nature: Int = 0,
    val occultism: Int = 0,
    val performance: Int = 0,
    val religion: Int = 0,
    val society: Int = 0,
    val stealth: Int = 0,
    val survival: Int = 0,
    val thievery: Int = 0,
    val castingArcane: Int = 0,
    val castingDivine: Int = 0,
    val castingOccult: Int = 0,
    val castingPrimal: Int = 0
)

@JsonClass(generateAdapter = true)
data class WeaponDto(
    val name: String,
    val display: String = "",
    val prof: String = "martial",
    val die: String = "d4",
    @Json(name = "str") val strikingRune: String = "",
    val attack: Int = 0,
    val damageBonus: Int = 0,
    val damageType: String = "B",
    val extraDamage: List<String> = emptyList(),
    val runes: List<String> = emptyList(),
    val pot: Int = 0,
    val traits: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SpellCasterDto(
    val name: String,
    val magicTradition: String,
    val spellcastingType: String,
    val ability: String,
    val proficiency: Int = 0,
    val innate: Boolean = false,
    val perDay: List<Int> = emptyList(),
    val spells: List<SpellListDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SpellListDto(
    val spellLevel: Int,
    val list: List<String> = emptyList()
)
