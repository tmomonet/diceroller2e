package edu.cnm.deepdive.diceroller.domain.formula

import edu.cnm.deepdive.diceroller.domain.enums.BonusType
import edu.cnm.deepdive.diceroller.domain.enums.ProficiencyRank

/**
 * Pure PF2e math functions. No Android imports; fully JVM-testable.
 */
object Pf2eFormulas {

    /** Standard ability modifier formula: floor((score - 10) / 2). Uses floorDiv for correct negative rounding. */
    fun abilityMod(score: Int): Int = Math.floorDiv(score - 10, 2)

    /** Proficiency bonus for a rank at a given character level. */
    fun proficiencyBonus(rank: ProficiencyRank, level: Int): Int = rank.totalBonus(level)

    /**
     * Applies PF2e typed buff stacking rules (spec §8.1):
     *  - STATUS, CIRCUMSTANCE, ITEM: highest bonus + most-negative penalty (they don't combine)
     *  - UNTYPED: all values stack (sum)
     *
     * @param buffs Pairs of (BonusType, signed value). Caller filters by scope before passing.
     */
    fun buffStack(buffs: List<Pair<BonusType, Int>>): Int {
        if (buffs.isEmpty()) return 0

        var total = 0

        // UNTYPED: every value stacks
        total += buffs.filter { it.first == BonusType.UNTYPED }.sumOf { it.second }

        // STATUS / CIRCUMSTANCE / ITEM: best bonus + worst penalty per type
        for (type in listOf(BonusType.STATUS, BonusType.CIRCUMSTANCE, BonusType.ITEM)) {
            val ofType = buffs.filter { it.first == type }
            if (ofType.isEmpty()) continue
            val bonuses  = ofType.filter { it.second > 0 }
            val penalties = ofType.filter { it.second < 0 }
            if (bonuses.isNotEmpty())   total += bonuses.maxOf  { it.second }
            if (penalties.isNotEmpty()) total += penalties.minOf { it.second }
        }

        return total
    }

    /**
     * Full skill/lore/perception check modifier (d20 not included).
     *
     * @param abilityScore Raw ability score (e.g. 16 for STR 16).
     * @param rank         Character's proficiency rank for this skill.
     * @param level        Character level.
     * @param itemBonus    Equipment item bonus from modsJson "Item Bonus" subkey; 0 if absent.
     * @param activeBuffs  Active buffs already filtered to apply to this skill.
     */
    fun skillTotal(
        abilityScore: Int,
        rank: ProficiencyRank,
        level: Int,
        itemBonus: Int,
        activeBuffs: List<Pair<BonusType, Int>>
    ): Int = abilityMod(abilityScore) + proficiencyBonus(rank, level) + itemBonus + buffStack(activeBuffs)
}
