package edu.cnm.deepdive.diceroller.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.diceroller.databinding.FragmentRoutineRunBinding
import edu.cnm.deepdive.diceroller.databinding.ItemStepResultBinding
import edu.cnm.deepdive.diceroller.ui.viewmodel.RoutineRunViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.StepResult
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RoutineRunFragment : Fragment() {

    private var _binding: FragmentRoutineRunBinding? = null
    private val binding get() = _binding!!
    private val vm: RoutineRunViewModel by viewModels()

    private var routineId: Long = 0L

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRoutineRunBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        routineId = arguments?.getLong("routineId") ?: 0L

        val adapter = StepResultAdapter()
        binding.stepResultsRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.stepResultsRecycler.adapter = adapter

        binding.btnReRunRoutine.setOnClickListener { vm.runRoutine(routineId) }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    vm.loading.collect { loading ->
                        binding.runProgress.visibility = if (loading) View.VISIBLE else View.GONE
                    }
                }
                launch {
                    vm.stepResults.collect { results -> adapter.submitList(results) }
                }
                launch {
                    vm.combinedDamage.collect { total -> binding.combinedDamageText.text = "$total" }
                }
            }
        }

        vm.runRoutine(routineId)
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }

    private inner class StepResultAdapter :
        androidx.recyclerview.widget.ListAdapter<StepResult, StepResultAdapter.VH>(DIFF) {

        inner class VH(private val b: ItemStepResultBinding) : RecyclerView.ViewHolder(b.root) {
            fun bind(result: StepResult) {
                b.stepResultLabel.text = result.label
                if (result.attackTotal != null) {
                    val nat = when {
                        result.isNat20 -> " NAT 20!"
                        result.isNat1 -> " NAT 1"
                        else -> ""
                    }
                    b.stepResultAttack.text = "Attack: ${result.attackTotal} (d20: ${result.dieface})$nat"
                    b.stepResultAttack.visibility = View.VISIBLE
                } else {
                    b.stepResultAttack.visibility = View.GONE
                }
                b.stepResultDamage.text = "Hit: ${result.regularDamage}  Crit: ${result.critDamage}  [${result.damageBreakdown}]"
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
            ItemStepResultBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )

        override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))
    }

    companion object {
        private val DIFF = object : androidx.recyclerview.widget.DiffUtil.ItemCallback<StepResult>() {
            override fun areItemsTheSame(a: StepResult, b: StepResult) = a.label == b.label
            override fun areContentsTheSame(a: StepResult, b: StepResult) = a == b
        }
    }
}
