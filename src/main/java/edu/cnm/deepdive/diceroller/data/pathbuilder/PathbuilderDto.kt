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
    @Json(name = "keyability") val keyAbility: String,
    val abilities: AbilitiesDto,
    val attributes: AttributesDto,
    val acTotal: AcTotalDto,
    val proficiencies: ProficienciesDto,
    val mods: Map<String, Map<String, Int>>? = null,
    val lores: List<LoreJson>? = null,
    val weapons: List<WeaponDto>? = null,
    val spellCasters: List<SpellCasterDto>? = null
)

@JsonClass(generateAdapter = true)
data class AbilitiesDto(
    val str: Int,
    val dex: Int,
    val con: Int,
    @Json(name = "int") val intelligence: Int,
    val wis: Int,
    val cha: Int,
    val ancestryhp: Int? = null,
    val classhp: Int? = null,
    val bonushp: Int? = null,
    val bonushpPerLevel: Int? = null
)

@JsonClass(generateAdapter = true)
data class AttributesDto(
    val speed: Int,
    val speedBonus: Int? = null,
    val ancestryhp: Int? = null,
    val classhp: Int? = null,
    val bonushp: Int? = null,
    val bonushpPerLevel: Int? = null
)

@JsonClass(generateAdapter = true)
data class AcTotalDto(
    val acTotal: Int,
    val shieldBonus: String? = null   // null when no shield equipped
)

@JsonClass(generateAdapter = true)
data class ProficienciesDto(
    val perception: Int? = null,
    val fortitude: Int? = null,
    val reflex: Int? = null,
    val will: Int? = null,
    val classDC: Int? = null,
    val acrobatics: Int? = null,
    val arcana: Int? = null,
    val athletics: Int? = null,
    val crafting: Int? = null,
    val deception: Int? = null,
    val diplomacy: Int? = null,
    val intimidation: Int? = null,
    val medicine: Int? = null,
    val nature: Int? = null,
    val occultism: Int? = null,
    val performance: Int? = null,
    val religion: Int? = null,
    val society: Int? = null,
    val stealth: Int? = null,
    val survival: Int? = null,
    val thievery: Int? = null,
    val castingArcane: Int? = null,
    val castingDivine: Int? = null,
    val castingOccult: Int? = null,
    val castingPrimal: Int? = null
)

@JsonClass(generateAdapter = true)
data class WeaponDto(
    val name: String,
    val display: String? = null,
    val prof: String? = null,
    val die: String? = null,
    @Json(name = "str") val strikingRune: String? = null,
    val attack: Int? = null,
    val damageBonus: Int? = null,
    val damageType: String? = null,
    val extraDamage: List<String>? = null,
    val runes: List<String>? = null,
    val pot: Int? = null,
    val traits: List<String>? = null
)

@JsonClass(generateAdapter = true)
data class SpellCasterDto(
    val name: String,
    val magicTradition: String,
    val spellcastingType: String,
    val ability: String,
    val proficiency: Int? = null,
    val innate: Boolean? = null,
    val perDay: List<Int>? = null,
    val spells: List<SpellListDto>? = null
)

@JsonClass(generateAdapter = true)
data class SpellListDto(
    val spellLevel: Int,
    val list: List<String>? = null
)
