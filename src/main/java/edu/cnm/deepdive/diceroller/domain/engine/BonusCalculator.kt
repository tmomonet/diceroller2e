package edu.cnm.deepdive.diceroller.domain.engine

import edu.cnm.deepdive.diceroller.domain.db.entity.BuffEntity
import edu.cnm.deepdive.diceroller.domain.enums.AppliesTo
import edu.cnm.deepdive.diceroller.domain.enums.BonusType

object BonusCalculator {

    fun forSkill(skillDisplayName: String, buffs: List<BuffEntity>): List<Pair<BonusType, Int>> =
        buffs.filter { it.active && scopeMatchesSkill(it, skillDisplayName) }
            .map { it.bonusType to it.value }

    fun forSave(saveAppliesTo: AppliesTo, buffs: List<BuffEntity>): List<Pair<BonusType, Int>> =
        buffs.filter { it.active && scopeMatchesSave(it, saveAppliesTo) }
            .map { it.bonusType to it.value }

    fun forAttacks(buffs: List<BuffEntity>): List<Pair<BonusType, Int>> =
        buffs.filter { it.active && (it.appliesTo == AppliesTo.ALL || it.appliesTo == AppliesTo.ALL_ATTACKS) }
            .map { it.bonusType to it.value }

    fun forDamage(buffs: List<BuffEntity>): List<Pair<BonusType, Int>> =
        buffs.filter { it.active && (it.appliesTo == AppliesTo.ALL || it.appliesTo == AppliesTo.ALL_DAMAGE) }
            .map { it.bonusType to it.value }

    private fun scopeMatchesSkill(buff: BuffEntity, skillDisplayName: String): Boolean =
        buff.appliesTo == AppliesTo.ALL ||
        (buff.appliesTo == AppliesTo.SPECIFIC_SKILL &&
            buff.specificTarget.equals(skillDisplayName, ignoreCase = true))

    private fun scopeMatchesSave(buff: BuffEntity, saveAppliesTo: AppliesTo): Boolean =
        buff.appliesTo == AppliesTo.ALL ||
        buff.appliesTo == AppliesTo.ALL_SAVES ||
        buff.appliesTo == saveAppliesTo
}
