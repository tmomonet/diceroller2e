package edu.cnm.deepdive.diceroller.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.diceroller.databinding.FragmentDamageRollBinding
import edu.cnm.deepdive.diceroller.ui.viewmodel.CharacterViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.DamageRollViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.RollHistoryViewModel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class DamageRollFragment : Fragment() {

    private var _binding: FragmentDamageRollBinding? = null
    private val binding get() = _binding!!

    private val characterVm: CharacterViewModel by activityViewModels()
    private val historyVm: RollHistoryViewModel by activityViewModels()
    private val vm: DamageRollViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDamageRollBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.customExprInput.addTextChangedListener { text ->
            vm.setCustomExpression(text.toString())
            if (text.isNullOrBlank()) vm.selectWeapon(null)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    characterVm.weapons.collect { weapons ->
                        val labels = listOf("Custom expression…") + weapons.map { it.displayName }
                        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, labels)
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        binding.weaponSpinner.adapter = adapter
                        binding.weaponSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                            override fun onItemSelected(parent: AdapterView<*>, v: View?, pos: Int, id: Long) {
                                if (pos == 0) {
                                    vm.selectWeapon(null)
                                    binding.customExprInput.visibility = View.VISIBLE
                                } else {
                                    vm.selectWeapon(weapons[pos - 1])
                                    binding.customExprInput.visibility = View.GONE
                                }
                            }
                            override fun onNothingSelected(parent: AdapterView<*>) {}
                        }
                    }
                }
                launch {
                    vm.error.collect { msg ->
                        if (msg != null) Snackbar.make(binding.root, msg, Snackbar.LENGTH_SHORT).show()
                    }
                }
                launch {
                    vm.result.collect { state ->
                        if (state == null) { binding.resultCard.visibility = View.GONE; return@collect }
                        binding.resultCard.visibility = View.VISIBLE
                        binding.resultExpression.text = state.expression
                        binding.resultRegular.text = "Regular: ${state.regular}"
                        binding.resultCrit.text = "Crit:    ${state.critTotal}"
                        binding.resultBreakdown.text = state.breakdown
                    }
                }
            }
        }

        binding.rollButton.setOnClickListener { vm.roll(historyVm) }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
