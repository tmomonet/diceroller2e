package edu.cnm.deepdive.diceroller.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.diceroller.databinding.FragmentCharacterDetailBinding
import edu.cnm.deepdive.diceroller.ui.viewmodel.CharacterDetailViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.CharacterViewModel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CharacterDetailFragment : Fragment() {

    private var _binding: FragmentCharacterDetailBinding? = null
    private val binding get() = _binding!!
    private val characterVm: CharacterViewModel by activityViewModels()
    private val vm: CharacterDetailViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCharacterDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                characterVm.character.collect { c ->
                    if (c == null) return@collect
                    val sheet = vm.buildSheet(c)

                    binding.detailName.text = sheet.name
                    binding.detailSubtitle.text = "${sheet.className} Level ${sheet.level}"

                    binding.detailCombatStats.text =
                        "AC ${sheet.ac}   HP ${sheet.maxHp}   Speed ${sheet.speed}ft   Perception ${fmtMod(sheet.perception)}"

                    binding.detailAbilities.text = listOf(
                        "STR ${sheet.str} (${fmtMod(sheet.strMod)})",
                        "DEX ${sheet.dex} (${fmtMod(sheet.dexMod)})",
                        "CON ${sheet.con} (${fmtMod(sheet.conMod)})",
                        "INT ${sheet.int} (${fmtMod(sheet.intMod)})",
                        "WIS ${sheet.wis} (${fmtMod(sheet.wisMod)})",
                        "CHA ${sheet.cha} (${fmtMod(sheet.chaMod)})"
                    ).joinToString("   ")

                    binding.detailSaves.text =
                        "Fort ${fmtMod(sheet.fortitude)}   Reflex ${fmtMod(sheet.reflex)}   Will ${fmtMod(sheet.will)}"

                    binding.detailSkills.text = sheet.skills
                        .joinToString("\n") { "%-14s %s".format(it.name, fmtMod(it.total)) }
                }
            }
        }
    }

    private fun fmtMod(mod: Int) = if (mod >= 0) "+$mod" else "$mod"

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
