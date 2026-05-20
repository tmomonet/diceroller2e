package edu.cnm.deepdive.diceroller.data

import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import org.jsoup.nodes.Document

data class ScrapedSpell(
    val name: String,
    val savingThrow: String?,
    val isBasicSave: Boolean,
    val baseDamageExpression: String?,
    val heightenRulesJson: String?
)

class AonprdScraper(private val client: OkHttpClient = OkHttpClient()) {

    fun scrape(url: String): ScrapedSpell {
        val request = Request.Builder().url(url).build()
        val html = client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw Exception("HTTP ${response.code}")
            response.body?.string() ?: throw Exception("Empty response")
        }
        return parse(Jsoup.parse(html, url))
    }

    internal fun parse(doc: Document): ScrapedSpell {
        val name = doc.selectFirst("h1.title")?.text()?.trim() ?: ""

        val bodyText = doc.selectFirst("div#ctl00_RadDrawer1_Content_MainContent_DetailedOutput")?.text() ?: ""

        val savingThrow = extractSavingThrow(bodyText)
        val isBasicSave = bodyText.contains("basic", ignoreCase = true) && savingThrow != null

        val baseDamageExpression = extractDamageExpression(bodyText)
        val heightenRulesJson = extractHeightenRules(bodyText)

        return ScrapedSpell(
            name = name,
            savingThrow = savingThrow,
            isBasicSave = isBasicSave,
            baseDamageExpression = baseDamageExpression,
            heightenRulesJson = heightenRulesJson
        )
    }

    private fun extractSavingThrow(text: String): String? {
        val savingThrowPattern = Regex("Saving Throw\\s+(Fortitude|Reflex|Will)", RegexOption.IGNORE_CASE)
        return savingThrowPattern.find(text)?.groupValues?.get(1)
    }

    internal fun extractDamageExpression(text: String): String? {
        // Prefer explicit "Damage XdY" label (most AoN spell pages use this)
        val labeled = Regex("""Damage\s+(\d+d\d+(?:[+-]\d+)?)""", RegexOption.IGNORE_CASE)
        labeled.find(text)?.let { return it.groupValues[1] }

        // Fallback: dice expression followed by a recognised damage-type keyword
        val types = "fire|cold|electricity|acid|sonic|positive|negative|mental|poison|persistent|" +
                "bludgeoning|piercing|slashing|force|chaotic|evil|good|lawful|spirit|void|vitality"
        val typed = Regex("""(\d+d\d+(?:[+-]\d+)?)\s+(?:$types)""", RegexOption.IGNORE_CASE)
        return typed.find(text)?.groupValues?.get(1)
    }

    private fun extractHeightenRules(text: String): String? {
        val rules = mutableListOf<String>()

        // Heightened (+N) — per-level pattern
        val perLevelPattern = Regex("""Heightened \(\+(\d+)\)\s+([^.]+)""")
        perLevelPattern.findAll(text).forEach { match ->
            val interval = match.groupValues[1].toIntOrNull() ?: return@forEach
            val ruleText = match.groupValues[2].trim()
            val addExpr = extractDamageExpression(ruleText)
            rules.add("""{"type":"PER_LEVEL","levelInterval":$interval,"additionalDamage":${jsonStr(addExpr)},"rawText":${jsonStr(ruleText)}}""")
        }

        // Heightened (Nth) — specific level pattern
        val specificPattern = Regex("""Heightened \((\d+)(?:st|nd|rd|th)\)\s+([^.]+)""")
        specificPattern.findAll(text).forEach { match ->
            val level = match.groupValues[1].toIntOrNull() ?: return@forEach
            val ruleText = match.groupValues[2].trim()
            val addExpr = extractDamageExpression(ruleText)
            rules.add("""{"type":"SPECIFIC","atLevel":$level,"additionalDamage":${jsonStr(addExpr)},"rawText":${jsonStr(ruleText)}}""")
        }

        return if (rules.isEmpty()) null else "[${rules.joinToString(",")}]"
    }

    private fun jsonStr(s: String?): String = if (s == null) "null" else "\"${s.replace("\"", "\\\"")}\""
}
