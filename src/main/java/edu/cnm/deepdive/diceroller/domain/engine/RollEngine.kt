package edu.cnm.deepdive.diceroller.domain.engine

import edu.cnm.deepdive.diceroller.domain.db.entity.WeaponEntity
import edu.cnm.deepdive.diceroller.domain.engine.model.RollResult
import edu.cnm.deepdive.diceroller.domain.enums.BonusType
import edu.cnm.deepdive.diceroller.domain.enums.ProficiencyRank
import edu.cnm.deepdive.diceroller.domain.formula.Pf2eFormulas

class RollEngine(private val roller: DiceRoller = DiceRoller()) {

    data class AttackRollResult(
        val rollResult: RollResult,
        val weapon: WeaponEntity,
        val totalModifier: Int
    )

    data class DamageRollResult(
        val regular: RollResult,
        val critTotal: Int
    )

    fun rollAttack(
        weapon: WeaponEntity,
        buffPairs: List<Pair<BonusType, Int>>,
        extraBonus: Int = 0
    ): AttackRollResult {
        val buffBonus = Pf2eFormulas.buffStack(buffPairs)
        val totalModifier = weapon.totalAttackBonus + buffBonus + extraBonus
        return AttackRollResult(roller.rollAttackCheck(totalModifier), weapon, totalModifier)
    }

    fun rollSkill(
        abilityScore: Int,
        rank: ProficiencyRank,
        level: Int,
        itemBonus: Int,
        buffPairs: List<Pair<BonusType, Int>>
    ): RollResult {
        val modifier = Pf2eFormulas.skillTotal(abilityScore, rank, level, itemBonus, buffPairs)
        return roller.rollCheckD20(modifier)
    }

    fun rollManualCheck(modifier: Int): RollResult = roller.rollCheckD20(modifier)

    fun rollDamage(expression: String, defaultType: String = ""): DamageRollResult {
        val result = roller.roll(expression, defaultType)
        return DamageRollResult(result, roller.critTotal(result.total))
    }
}
