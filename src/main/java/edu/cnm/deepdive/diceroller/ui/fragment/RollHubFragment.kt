package edu.cnm.deepdive.diceroller.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.diceroller.R
import edu.cnm.deepdive.diceroller.databinding.FragmentRollHubBinding

@AndroidEntryPoint
class RollHubFragment : Fragment() {

    private var _binding: FragmentRollHubBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRollHubBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.cardAttack.setOnClickListener { findNavController().navigate(R.id.action_rollHub_to_attackRoll) }
        binding.cardSkill.setOnClickListener  { findNavController().navigate(R.id.action_rollHub_to_skillRoll) }
        binding.cardSave.setOnClickListener   { findNavController().navigate(R.id.action_rollHub_to_saveRoll) }
        binding.cardDamage.setOnClickListener { findNavController().navigate(R.id.action_rollHub_to_damageRoll) }
        binding.cardSpell.setOnClickListener  { findNavController().navigate(R.id.action_rollHub_to_spellRoll) }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
