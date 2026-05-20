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
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.diceroller.R
import edu.cnm.deepdive.diceroller.databinding.FragmentCharacterListBinding
import edu.cnm.deepdive.diceroller.domain.db.entity.CharacterEntity
import edu.cnm.deepdive.diceroller.ui.adapter.CharacterListAdapter
import edu.cnm.deepdive.diceroller.ui.viewmodel.CharacterViewModel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CharacterListFragment : Fragment() {

    private var _binding: FragmentCharacterListBinding? = null
    private val binding get() = _binding!!
    private val characterVm: CharacterViewModel by activityViewModels()

    private val adapter = CharacterListAdapter(
        onSelect = { character ->
            characterVm.selectCharacter(character.id)
            findNavController().navigateUp()
        },
        onEdit = { character ->
            characterVm.selectCharacter(character.id)
            findNavController().navigate(R.id.action_characterList_to_characterDetail)
        },
        onDelete = { character -> showDeleteConfirm(character) }
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCharacterListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.characterRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.characterRecycler.addItemDecoration(
            DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL)
        )
        binding.characterRecycler.adapter = adapter

        binding.btnAddCharacter.setOnClickListener { showAddCharacterDialog() }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    characterVm.allCharacters.collect { characters ->
                        adapter.submitList(characters)
                        binding.emptyText.visibility = if (characters.isEmpty()) View.VISIBLE else View.GONE
                        binding.characterRecycler.visibility = if (characters.isEmpty()) View.GONE else View.VISIBLE
                    }
                }
                launch {
                    characterVm.character.collect { active ->
                        adapter.activeCharacterId = active?.id ?: 0L
                    }
                }
            }
        }
    }

    private fun showAddCharacterDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Add Character")
            .setItems(arrayOf("Manual Setup", "Import from Pathbuilder")) { _, i ->
                when (i) {
                    0 -> findNavController().navigate(R.id.action_characterList_to_createCharacter)
                    1 -> findNavController().navigate(R.id.action_characterList_to_import)
                }
            }
            .show()
    }

    private fun showDeleteConfirm(character: CharacterEntity) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.delete_character))
            .setMessage(getString(R.string.delete_character_confirm, character.name))
            .setPositiveButton(getString(R.string.delete)) { _, _ ->
                characterVm.deleteCharacter(character)
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
