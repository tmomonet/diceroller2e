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
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.diceroller.databinding.FragmentSpellRollBinding
import edu.cnm.deepdive.diceroller.ui.viewmodel.CharacterViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.SpellRollViewModel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SpellRollFragment : Fragment() {

    private var _binding: FragmentSpellRollBinding? = null
    private val binding get() = _binding!!

    private val characterVm: CharacterViewModel by activityViewModels()
    private val vm: SpellRollViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSpellRollBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val levels = (1..10).map { "Level $it" }
        val levelAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, levels)
        levelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.castLevelSpinner.adapter = levelAdapter
        binding.castLevelSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, v: View?, pos: Int, id: Long) {
                vm.setCastLevel(pos + 1)
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    characterVm.spellCasters.collect { casters ->
                        val names = casters.map { it.name }
                        val casterAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, names)
                        casterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        binding.casterSpinner.adapter = casterAdapter
                        binding.casterSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                            override fun onItemSelected(parent: AdapterView<*>, v: View?, pos: Int, id: Long) {
                                if (casters.isNotEmpty()) vm.selectCaster(casters[pos])
                            }
                            override fun onNothingSelected(parent: AdapterView<*>) {}
                        }
                        if (casters.isNotEmpty()) vm.selectCaster(casters[0])
                    }
                }
                launch {
                    vm.spells.collect { spells ->
                        val names = spells.map { "${it.name} (L${it.spellLevel})" }
                        val spellAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, names)
                        spellAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        binding.spellSpinner.adapter = spellAdapter
                        binding.spellSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                            override fun onItemSelected(parent: AdapterView<*>, v: View?, pos: Int, id: Long) {
                                if (spells.isNotEmpty()) vm.selectSpell(spells[pos])
                            }
                            override fun onNothingSelected(parent: AdapterView<*>) {}
                        }
                        if (spells.isNotEmpty()) vm.selectSpell(spells[0])
                    }
                }
                launch {
                    vm.error.collect { msg ->
                        if (msg != null) Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
                    }
                }
                launch {
                    vm.result.collect { state ->
                        if (state == null) { binding.resultCard.visibility = View.GONE; return@collect }
                        binding.resultCard.visibility = View.VISIBLE
                        binding.resultTitle.text = "${state.spellName} (L${state.castLevel})"
                        binding.resultExpression.text = state.expression
                        binding.resultRegular.text = "Regular: ${state.regular}"
                        binding.resultCrit.text = "Crit:    ${state.critTotal}"
                        if (state.isBasicSave && state.savingThrow != null) {
                            binding.basicSaveTable.visibility = View.VISIBLE
                            binding.basicSaveInfo.text = "${state.savingThrow} save:"
                            binding.basicSaveCritSuccess.text = "Critical Success │ No damage"
                            binding.basicSaveSuccess.text     = "Success          │ ${state.regular / 2} (÷2)"
                            binding.basicSaveFailure.text     = "Failure          │ ${state.regular}"
                            binding.basicSaveCritFail.text    = "Critical Failure │ ${state.critTotal} (×2)"
                        } else {
                            binding.basicSaveTable.visibility = View.GONE
                        }
                    }
                }
            }
        }

        binding.rollButton.setOnClickListener { vm.roll() }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
