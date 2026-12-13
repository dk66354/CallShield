package com.deepak.callshield

import android.content.Context

data class PrefixRule(val digits: String, val enabled: Boolean = true)

object PrefixStore {
    private const val PREFS = "call_shield_settings"
    private const val RULES = "prefix_rules"
    private const val HISTORY = "blocked_history"
    private const val GLOBAL_ENABLED = "global_enabled"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun getRules(context: Context): List<PrefixRule> {
        val raw = prefs(context).getStringSet(RULES, null)
        if (raw == null) {
            val initial = setOf("919791|1")
            prefs(context).edit().putStringSet(RULES, initial).apply()
            return listOf(PrefixRule("919791", true))
        }
        return raw.mapNotNull { item ->
            val parts = item.split("|")
            if (parts.size != 2 || parts[0].isBlank()) null
            else PrefixRule(parts[0], parts[1] == "1")
        }.sortedBy { it.digits }
    }

    fun saveRules(context: Context, rules: List<PrefixRule>) {
        val values = rules.map { "${it.digits}|${if (it.enabled) 1 else 0}" }.toSet()
        prefs(context).edit().putStringSet(RULES, values).apply()
    }

    fun isGloballyEnabled(context: Context): Boolean =
        prefs(context).getBoolean(GLOBAL_ENABLED, true)

    fun setGloballyEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(GLOBAL_ENABLED, enabled).apply()
    }

    fun addPrefix(context: Context, input: String): Boolean {
        val digits = input.filter { it.isDigit() }
        if (digits.length !in 4..15) return false
        val current = getRules(context).toMutableList()
        if (current.any { it.digits == digits }) return false
        current.add(PrefixRule(digits, true))
        saveRules(context, current)
        return true
    }

    fun setRuleEnabled(context: Context, digits: String, enabled: Boolean) {
        saveRules(context, getRules(context).map {
            if (it.digits == digits) it.copy(enabled = enabled) else it
        })
    }

    fun removePrefix(context: Context, digits: String) {
        saveRules(context, getRules(context).filterNot { it.digits == digits })
    }

    fun matchingRule(context: Context, incoming: String): String? {
        if (!isGloballyEnabled(context)) return null
        val number = incoming.filter { it.isDigit() }
        if (number.isEmpty()) return null

        for (rule in getRules(context).filter { it.enabled }) {
            val p = rule.digits
            val variants = mutableSetOf(p)
            if (p.startsWith("91") && p.length > 2) variants.add(p.drop(2))
            if (number.startsWith("91") && number.length > 2) {
                variants.add("91$p")
                if (p.startsWith("91")) variants.add(p)
            }
            if (variants.any { variant -> variant.isNotEmpty() && number.startsWith(variant) }) {
                return p
            }
            // Also compare national-format and +91-format versions.
            if (p.startsWith("91") && number.startsWith(p.drop(2))) return p
            if (!p.startsWith("91") && number.startsWith("91$p")) return p
        }
        return null
    }

    fun addHistory(context: Context, number: String, matchedPrefix: String) {
        val prefs = prefs(context)
        val old = prefs.getStringSet(HISTORY, emptySet())?.toMutableSet() ?: mutableSetOf()
        val stamp = java.text.SimpleDateFormat(
            "dd-MM-yyyy HH:mm:ss", java.util.Locale.getDefault()
        ).format(java.util.Date())
        old.add("$stamp | $number | matched: $matchedPrefix")
        while (old.size > 300) old.remove(old.minOrNull())
        prefs.edit().putStringSet(HISTORY, old).apply()
    }

    fun getHistory(context: Context): List<String> =
        prefs(context).getStringSet(HISTORY, emptySet())?.toList()?.sortedDescending().orEmpty()

    fun clearHistory(context: Context) {
        prefs(context).edit().remove(HISTORY).apply()
    }
}
