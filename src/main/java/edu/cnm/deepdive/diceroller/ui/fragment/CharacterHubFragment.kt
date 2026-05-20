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
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.google.android.material.tabs.TabLayoutMediator
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.diceroller.databinding.FragmentCharacterHubBinding
import edu.cnm.deepdive.diceroller.ui.viewmodel.CharacterViewModel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CharacterHubFragment : Fragment() {

    private var _binding: FragmentCharacterHubBinding? = null
    private val binding get() = _binding!!
    private val characterVm: CharacterViewModel by activityViewModels()

    private val tabLabels = listOf("Attack", "Saves", "Spells", "Damage", "Buffs", "Routines")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCharacterHubBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.viewPager.adapter = PagerAdapter()
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, pos ->
            tab.text = tabLabels[pos]
        }.attach()

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                characterVm.character.collect { c ->
                    binding.hubCharacterName.text = c?.name ?: "Character"
                    binding.hubCharacterSubtitle.text =
                        if (c != null) "${c.className} · Level ${c.level}" else ""
                }
            }
        }
    }

    private inner class PagerAdapter : FragmentStateAdapter(this) {
        override fun getItemCount() = tabLabels.size
        override fun createFragment(position: Int): Fragment = when (position) {
            0 -> AttackRollFragment()
            1 -> SaveRollFragment()
            2 -> SpellRollFragment()
            3 -> DamageRollFragment()
            4 -> BuffsFragment()
            5 -> RoutineListFragment()
            else -> error("Unknown tab: $position")
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
