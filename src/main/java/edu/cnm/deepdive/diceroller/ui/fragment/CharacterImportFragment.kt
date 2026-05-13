package edu.cnm.deepdive.diceroller.ui.fragment

import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.diceroller.databinding.FragmentCharacterImportBinding
import edu.cnm.deepdive.diceroller.ui.viewmodel.CharacterImportViewModel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CharacterImportFragment : Fragment() {

    private var _binding: FragmentCharacterImportBinding? = null
    private val binding get() = _binding!!
    private val vm: CharacterImportViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCharacterImportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnPasteClipboard.setOnClickListener {
            val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val text = clipboard.primaryClip?.getItemAt(0)?.text?.toString()
            if (!text.isNullOrBlank()) {
                binding.jsonInput.setText(text)
            } else {
                Snackbar.make(binding.root, "Clipboard is empty", Snackbar.LENGTH_SHORT).show()
            }
        }

        binding.btnParse.setOnClickListener {
            val json = binding.jsonInput.text?.toString().orEmpty().trim()
            if (json.isBlank()) {
                Snackbar.make(binding.root, "Enter or paste Pathbuilder JSON first", Snackbar.LENGTH_SHORT).show()
            } else {
                vm.parseJson(json)
            }
        }

        binding.btnConfirmImport.setOnClickListener { vm.confirmImport() }
        binding.btnCancelImport.setOnClickListener { findNavController().navigateUp() }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    vm.preview.collect { preview ->
                        if (preview == null) {
                            binding.previewCard.visibility = View.GONE
                            binding.btnConfirmImport.isEnabled = false
                        } else {
                            binding.previewCard.visibility = View.VISIBLE
                            binding.previewName.text = preview.name
                            binding.previewDetails.text =
                                "${preview.className} level ${preview.level} · " +
                                "${preview.weaponCount} weapon(s) · ${preview.casterCount} caster(s)"
                            binding.btnConfirmImport.isEnabled = true
                        }
                    }
                }
                launch {
                    vm.error.collect { msg ->
                        if (msg != null) Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
                    }
                }
                launch {
                    vm.imported.collect { done ->
                        if (done) {
                            vm.resetImportedFlag()
                            findNavController().navigateUp()
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
