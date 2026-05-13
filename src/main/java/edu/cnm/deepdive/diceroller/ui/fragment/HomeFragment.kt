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
import androidx.navigation.fragment.findNavController
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.diceroller.R
import edu.cnm.deepdive.diceroller.databinding.FragmentHomeBinding
import edu.cnm.deepdive.diceroller.ui.viewmodel.CharacterViewModel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val characterVm: CharacterViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                characterVm.character.collect { character ->
                    if (character == null) {
                        binding.characterName.text = getString(R.string.no_character_loaded)
                        binding.characterSubtitle.text = ""
                        binding.chipBuffs.isEnabled = false
                        binding.btnImportPathbuilder.visibility = View.VISIBLE
                        binding.btnRollManually.visibility = View.VISIBLE
                        binding.characterCard.isClickable = false
                    } else {
                        binding.characterName.text = character.name
                        binding.characterSubtitle.text = "${character.className} ${character.level}"
                        binding.chipBuffs.isEnabled = true
                        binding.btnImportPathbuilder.visibility = View.GONE
                        binding.btnRollManually.visibility = View.GONE
                        binding.characterCard.isClickable = true
                    }
                }
            }
        }

        binding.characterCard.setOnClickListener {
            if (characterVm.character.value != null) {
                findNavController().navigate(R.id.action_home_to_characterDetail)
            }
        }
        binding.chipRolls.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_rollHub)
        }
        binding.chipBuffs.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_buffs)
        }
        binding.chipRoutines.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_routines)
        }
        binding.chipSavedRolls.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_savedRolls)
        }
        binding.chipHistory.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_history)
        }
        binding.btnRollManually.setOnClickListener {
            val bundle = Bundle().apply { putBoolean("startInManualMode", true) }
            findNavController().navigate(R.id.action_home_to_rollHub, bundle)
        }
        binding.btnImportPathbuilder.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_import)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
