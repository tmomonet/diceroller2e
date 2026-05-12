package edu.cnm.deepdive.diceroller.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.diceroller.R
import edu.cnm.deepdive.diceroller.databinding.FragmentAttackRollBinding
import edu.cnm.deepdive.diceroller.domain.engine.AcBandClassifier
import edu.cnm.deepdive.diceroller.ui.viewmodel.AttackRollViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.BuffViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.CharacterViewModel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AttackRollFragment : Fragment() {

    private var _binding: FragmentAttackRollBinding? = null
    private val binding get() = _binding!!

    private val characterVm: CharacterViewModel by activityViewModels()
    private val buffVm: BuffViewModel by activityViewModels()
    private val vm: AttackRollViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAttackRollBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    characterVm.character.collect { c ->
                        if (c != null) buffVm.setCharacterId(c.id)
                    }
                }
                launch {
                    characterVm.weapons.collect { weapons ->
                        val names = weapons.map { it.displayName }
                        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, names)
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        binding.weaponSpinner.adapter = adapter
                        binding.weaponSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                            override fun onItemSelected(parent: AdapterView<*>, v: View?, pos: Int, id: Long) {
                                vm.selectWeapon(weapons[pos])
                            }
                            override fun onNothingSelected(parent: AdapterView<*>) {}
                        }
                        if (weapons.isNotEmpty()) vm.selectWeapon(weapons[0])
                    }
                }
                launch {
                    vm.result.collect { state ->
                        if (state == null) { binding.resultCard.visibility = View.GONE; return@collect }
                        binding.resultCard.visibility = View.VISIBLE
                        binding.rollTotal.text = "Roll: ${state.rollTotal}"
                        binding.rollDetail.text = "d20: ${state.dieface}  +${state.totalModifier - state.dieface} mod"
                        if (state.isNat20) binding.natBanner.text = "NAT 20!" else
                        if (state.isNat1)  binding.natBanner.text = "NAT 1"   else
                        binding.natBanner.text = ""

                        val r = state.rollTotal
                        binding.critRow.text    = "AC ≤ ${AcBandClassifier.critSuccessMaxAc(r)}   │  CRIT  │  ${state.critDamage} dmg"
                        binding.hitRow.text     = "AC ${r - 9}–${r}   │  HIT   │  ${state.regularDamage} dmg  [${state.damageBreakdown}]"
                        binding.missRow.text    = "AC ${r + 1}–${r + 10}   │  MISS  │  —"
                        binding.critMissRow.text = "AC ≥ ${AcBandClassifier.critFailureMinAc(r)}   │  C.MISS │  —"
                    }
                }
            }
        }

        binding.rollButton.setOnClickListener {
            vm.roll(buffVm.buffs.value.filter { it.active })
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
