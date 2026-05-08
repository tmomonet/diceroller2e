package edu.cnm.deepdive.diceroller.data.pathbuilder

import edu.cnm.deepdive.diceroller.domain.db.entity.BuffEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.CharacterEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.SpellCasterEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.SpellEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.WeaponEntity

data class PendingImport(
    val character: CharacterEntity,
    val weapons: List<WeaponEntity>,
    val spellCasters: List<PendingCasterImport>,
    val buffs: List<BuffEntity> = emptyList()
)

data class PendingCasterImport(
    val caster: SpellCasterEntity,
    val spells: List<SpellEntity>
)
