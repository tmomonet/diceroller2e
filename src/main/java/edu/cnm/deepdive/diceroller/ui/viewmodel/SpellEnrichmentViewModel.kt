package edu.cnm.deepdive.diceroller.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.cnm.deepdive.diceroller.data.AonprdScraper
import edu.cnm.deepdive.diceroller.data.ScrapedSpell
import edu.cnm.deepdive.diceroller.domain.repository.SpellRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class SpellEnrichmentViewModel @Inject constructor(
    private val spellRepo: SpellRepository
) : ViewModel() {

    private val scraper = AonprdScraper()

    private val _url = MutableStateFlow("")
    val url: StateFlow<String> = _url

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _preview = MutableStateFlow<ScrapedSpell?>(null)
    val preview: StateFlow<ScrapedSpell?> = _preview

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved

    fun setUrl(u: String) { _url.value = u }

    fun fetch() {
        val url = _url.value.trim()
        if (url.isBlank()) { _error.value = "Enter a URL"; return }
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                val result = withContext(Dispatchers.IO) { scraper.scrape(url) }
                _preview.value = result
            } catch (e: Exception) {
                _error.value = "Fetch failed: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun save(casterId: Long) {
        val scraped = _preview.value ?: return
        viewModelScope.launch {
            try {
                val existing = spellRepo.getSpellByName(casterId, scraped.name)
                if (existing != null) {
                    spellRepo.updateSpell(
                        existing.copy(
                            savingThrow = scraped.savingThrow,
                            isBasicSave = scraped.isBasicSave,
                            baseDamageExpression = scraped.baseDamageExpression,
                            heightenRulesJson = scraped.heightenRulesJson
                        )
                    )
                }
                _saved.value = true
            } catch (e: Exception) {
                _error.value = "Save failed: ${e.message}"
            }
        }
    }

    fun resetSaved() { _saved.value = false }
}
