package edu.cnm.deepdive.diceroller.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.diceroller.databinding.FragmentRollHistoryBinding
import edu.cnm.deepdive.diceroller.ui.adapter.RollHistoryAdapter
import edu.cnm.deepdive.diceroller.ui.viewmodel.RollHistoryViewModel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RollHistoryFragment : Fragment() {

    private var _binding: FragmentRollHistoryBinding? = null
    private val binding get() = _binding!!
    private val historyVm: RollHistoryViewModel by activityViewModels()
    private val adapter = RollHistoryAdapter()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRollHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.historyRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.historyRecycler.adapter = adapter

        binding.btnClearHistory.setOnClickListener { historyVm.clear() }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                historyVm.entries.collect { entries ->
                    adapter.submitList(entries)
                    binding.emptyHistoryText.visibility = if (entries.isEmpty()) View.VISIBLE else View.GONE
                    binding.historyRecycler.visibility = if (entries.isEmpty()) View.GONE else View.VISIBLE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
