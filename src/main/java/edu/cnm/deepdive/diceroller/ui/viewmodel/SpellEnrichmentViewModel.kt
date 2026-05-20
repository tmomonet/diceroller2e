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

    // Manual overrides — set by UI fields; take priority over scraped values
    private val _manualName = MutableStateFlow("")
    val manualName: StateFlow<String> = _manualName

    private val _manualSpellLevel = MutableStateFlow(1)
    val manualSpellLevel: StateFlow<Int> = _manualSpellLevel

    private val _manualDamage = MutableStateFlow("")
    val manualDamage: StateFlow<String> = _manualDamage

    private val _manualHeightenDmg = MutableStateFlow("")
    val manualHeightenDmg: StateFlow<String> = _manualHeightenDmg

    private val _manualHeightenInterval = MutableStateFlow("1")
    val manualHeightenInterval: StateFlow<String> = _manualHeightenInterval

    fun setUrl(u: String) { _url.value = u }
    fun setManualName(s: String) { _manualName.value = s }
    fun setManualSpellLevel(level: Int) { _manualSpellLevel.value = level.coerceAtLeast(1) }
    fun setManualDamage(s: String) { _manualDamage.value = s }
    fun setManualHeightenDmg(s: String) { _manualHeightenDmg.value = s }
    fun setManualHeightenInterval(s: String) { _manualHeightenInterval.value = s }

    fun fetch() {
        val url = _url.value.trim()
        if (url.isBlank()) { _error.value = "Enter a URL"; return }
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                val result = withContext(Dispatchers.IO) { scraper.scrape(url) }
                _preview.value = result
                // Pre-fill manual fields from scrape so user can correct them
                if (_manualName.value.isBlank()) _manualName.value = result.name
                if (_manualDamage.value.isBlank() && result.baseDamageExpression != null)
                    _manualDamage.value = result.baseDamageExpression
            } catch (e: Exception) {
                _error.value = "Fetch failed: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun save(casterId: Long) {
        val scraped = _preview.value
        val spellName = _manualName.value.ifBlank { scraped?.name ?: "" }
        if (spellName.isBlank()) { _error.value = "Enter a spell name or fetch first"; return }
        if (casterId == 0L) { _error.value = "No spell caster selected"; return }

        val damage = _manualDamage.value.ifBlank { scraped?.baseDamageExpression }
        val heightenJson = buildManualHeightenJson() ?: scraped?.heightenRulesJson
        val savingThrow = scraped?.savingThrow
        val isBasicSave = scraped?.isBasicSave ?: false

        viewModelScope.launch {
            try {
                val existing = spellRepo.getSpellByName(casterId, spellName)
                if (existing != null) {
                    spellRepo.updateSpell(
                        existing.copy(
                            savingThrow = savingThrow,
                            isBasicSave = isBasicSave,
                            baseDamageExpression = damage,
                            heightenRulesJson = heightenJson
                        )
                    )
                } else {
                    spellRepo.insertSpell(
                        edu.cnm.deepdive.diceroller.domain.db.entity.SpellEntity(
                            spellCasterId = casterId,
                            spellLevel = _manualSpellLevel.value,
                            name = spellName,
                            savingThrow = savingThrow,
                            isBasicSave = isBasicSave,
                            baseDamageExpression = damage,
                            heightenRulesJson = heightenJson
                        )
                    )
                }
                _saved.value = true
            } catch (e: Exception) {
                _error.value = "Save failed: ${e.message}"
            }
        }
    }

    private fun buildManualHeightenJson(): String? {
        val dmg = _manualHeightenDmg.value.trim().ifBlank { return null }
        val interval = _manualHeightenInterval.value.trim().toIntOrNull()?.coerceAtLeast(1) ?: 1
        return """[{"type":"PER_LEVEL","levelInterval":$interval,"additionalDamage":"$dmg","rawText":"Heightened (+$interval) The damage increases by $dmg"}]"""
    }

    fun resetSaved() { _saved.value = false }
}
