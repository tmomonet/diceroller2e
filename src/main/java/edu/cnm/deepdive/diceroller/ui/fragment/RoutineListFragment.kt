package edu.cnm.deepdive.diceroller.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.diceroller.R
import edu.cnm.deepdive.diceroller.databinding.FragmentRoutineListBinding
import edu.cnm.deepdive.diceroller.ui.adapter.RoutineListAdapter
import edu.cnm.deepdive.diceroller.ui.viewmodel.RoutineListViewModel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RoutineListFragment : Fragment() {

    private var _binding: FragmentRoutineListBinding? = null
    private val binding get() = _binding!!
    private val vm: RoutineListViewModel by viewModels()
    private lateinit var adapter: RoutineListAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRoutineListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = RoutineListAdapter(
            onRun = { routine ->
                requireParentFragment().findNavController()
                    .navigate(R.id.routineRunFragment, bundleOf("routineId" to routine.id))
            },
            onEdit = { routine ->
                requireParentFragment().findNavController()
                    .navigate(R.id.routineBuilderFragment, bundleOf("routineId" to routine.id))
            },
            onDelete = { routine -> vm.delete(routine) }
        )

        binding.routineRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.routineRecycler.adapter = adapter

        binding.fabAddRoutine.setOnClickListener {
            requireParentFragment().findNavController().navigate(R.id.routineBuilderFragment)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.routines.collect { routines ->
                    adapter.submitList(routines)
                    binding.emptyRoutinesText.visibility = if (routines.isEmpty()) View.VISIBLE else View.GONE
                    binding.routineRecycler.visibility = if (routines.isEmpty()) View.GONE else View.VISIBLE
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
