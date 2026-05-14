package edu.cnm.deepdive.diceroller.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.diceroller.databinding.FragmentSpellEnrichmentBinding
import edu.cnm.deepdive.diceroller.ui.viewmodel.SpellEnrichmentViewModel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SpellEnrichmentFragment : Fragment() {

    private var _binding: FragmentSpellEnrichmentBinding? = null
    private val binding get() = _binding!!
    private val vm: SpellEnrichmentViewModel by viewModels()

    private var casterId: Long = 0L

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSpellEnrichmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        casterId = arguments?.getLong("casterId") ?: 0L

        binding.urlInput.doAfterTextChanged { t -> vm.setUrl(t?.toString() ?: "") }
        binding.btnFetch.setOnClickListener { vm.fetch() }

        binding.manualNameInput.doAfterTextChanged { t ->
            vm.setManualName(t?.toString() ?: "")
            binding.btnSaveEnrich.isEnabled = !t.isNullOrBlank()
        }
        binding.manualSpellLevelInput.doAfterTextChanged { t ->
            vm.setManualSpellLevel(t?.toString()?.toIntOrNull() ?: 1)
        }
        binding.manualDamageInput.doAfterTextChanged { t -> vm.setManualDamage(t?.toString() ?: "") }
        binding.heightenIntervalInput.doAfterTextChanged { t -> vm.setManualHeightenInterval(t?.toString() ?: "1") }
        binding.heightenDmgInput.doAfterTextChanged { t -> vm.setManualHeightenDmg(t?.toString() ?: "") }

        binding.btnSaveEnrich.setOnClickListener { vm.save(casterId) }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    vm.loading.collect { loading ->
                        binding.fetchProgress.visibility = if (loading) View.VISIBLE else View.GONE
                        binding.btnFetch.isEnabled = !loading
                    }
                }
                launch {
                    vm.preview.collect { preview ->
                        if (preview == null) {
                            binding.enrichPreviewCard.visibility = View.GONE
                        } else {
                            binding.enrichPreviewCard.visibility = View.VISIBLE
                            binding.enrichPreviewName.text = preview.name
                            binding.enrichPreviewDetails.text = buildString {
                                preview.savingThrow?.let {
                                    appendLine("Saving Throw: $it${if (preview.isBasicSave) " (basic)" else ""}")
                                }
                                preview.baseDamageExpression?.let { appendLine("Damage (scraped): $it") }
                                if (!preview.heightenRulesJson.isNullOrBlank()) appendLine("Heighten rules found")
                            }.trimEnd()
                        }
                    }
                }
                launch {
                    vm.manualName.collect { name ->
                        if (binding.manualNameInput.text?.toString() != name)
                            binding.manualNameInput.setText(name)
                        binding.btnSaveEnrich.isEnabled = name.isNotBlank()
                    }
                }
                launch {
                    vm.manualDamage.collect { dmg ->
                        if (binding.manualDamageInput.text?.toString() != dmg)
                            binding.manualDamageInput.setText(dmg)
                    }
                }
                launch {
                    vm.error.collect { msg ->
                        if (msg != null) Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
                    }
                }
                launch {
                    vm.saved.collect { done ->
                        if (done) { vm.resetSaved(); findNavController().navigateUp() }
                    }
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
