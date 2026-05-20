package edu.cnm.deepdive.diceroller.viewmodel

import edu.cnm.deepdive.diceroller.domain.enums.ProficiencyRank
import edu.cnm.deepdive.diceroller.domain.model.SkillEntry
import edu.cnm.deepdive.diceroller.ui.viewmodel.AttackRollViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.SaveRollViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.SkillRollViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelNullGuardTest {

    @Test
    fun skillRoll_withNullCharacter_doesNotEmitResult() = runTest(StandardTestDispatcher()) {
        val vm = SkillRollViewModel()
        vm.selectSkill(SkillEntry("Acrobatics", 10, ProficiencyRank.TRAINED, 0))
        vm.roll(null, emptyList())
        advanceUntilIdle()
        assertNull(vm.result.value, "roll(null) should not emit a result")
    }

    @Test
    fun saveRoll_withNullCharacter_doesNotEmitResult() = runTest(StandardTestDispatcher()) {
        val vm = SaveRollViewModel()
        vm.roll(null, emptyList())
        advanceUntilIdle()
        assertNull(vm.result.value, "roll(null) should not emit a result")
    }

    @Test
    fun attackRoll_withoutWeaponSelected_doesNotEmitResult() = runTest(StandardTestDispatcher()) {
        val vm = AttackRollViewModel()
        vm.roll(emptyList()) // no selectWeapon called
        advanceUntilIdle()
        assertNull(vm.result.value, "roll() with no weapon should not emit a result")
        assertNull(vm.error.value, "roll() with no weapon should not emit an error")
    }

    @Test
    fun attackRoll_manualRollWithEmptyExpression_emitsError() = runTest(StandardTestDispatcher()) {
        val vm = AttackRollViewModel()
        vm.setManualDamageExpr("")
        vm.rollManual()
        advanceUntilIdle()
        assertNull(vm.result.value, "rollManual() with empty expr should not emit result")
        // error should be set
        val err = vm.error.value
        assert(err != null && err.isNotBlank()) { "Expected non-blank error, got: $err" }
    }
}
