/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.data.dialer

import java.text.Normalizer

/**
 * Pure Kotlin T9 keypad matcher supporting ranked digit/name matching, NFD diacritic stripping,
 * and leading '+' preservation for international prefixes.
 */
object DialerT9Matcher {

    const val SCORE_EXACT_MATCH = 100
    const val SCORE_FULL_NAME_PREFIX = 90
    const val SCORE_WORD_PREFIX = 80
    const val SCORE_NUMBER_PREFIX = 60
    const val SCORE_SUBSTRING = 30

    private val COMBINING_MARKS_REGEX = Regex("\\p{M}+")
    private val WORD_DELIMITERS = charArrayOf(' ', '-', '_', '.')

    fun stripDiacritics(input: String): String {
        if (input.isEmpty()) return ""
        val decomposed = Normalizer.normalize(input, Normalizer.Form.NFD)
        return COMBINING_MARKS_REGEX.replace(decomposed, "")
    }

    fun letterToT9Digit(ch: Char): Char? {
        val base = when {
            ch in 'A'..'Z' || ch in 'a'..'z' || ch in '0'..'9' -> ch
            else -> stripDiacritics(ch.toString()).firstOrNull() ?: return null
        }
        return when (base.uppercaseChar()) {
            'A', 'B', 'C' -> '2'
            'D', 'E', 'F' -> '3'
            'G', 'H', 'I' -> '4'
            'J', 'K', 'L' -> '5'
            'M', 'N', 'O' -> '6'
            'P', 'Q', 'R', 'S' -> '7'
            'T', 'U', 'V' -> '8'
            'W', 'X', 'Y', 'Z' -> '9'
            in '0'..'9' -> base
            else -> null
        }
    }

    fun encodeNameToT9(name: String): String {
        val clean = stripDiacritics(name)
        val sb = StringBuilder(clean.length)
        for (ch in clean) {
            letterToT9Digit(ch)?.let { sb.append(it) }
        }
        return sb.toString()
    }

    fun encodeWordsToT9(name: String): List<String> {
        return stripDiacritics(name)
            .split(*WORD_DELIMITERS)
            .map { encodeNameToT9(it) }
            .filter { it.isNotEmpty() }
    }

    /**
     * Normalizes a dial string to digits, '*', '#', and at most one leading '+'.
     */
    fun normalizeDialDigits(query: String): String {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return ""
        val sb = StringBuilder(trimmed.length)
        trimmed.forEachIndexed { index, ch ->
            when {
                ch == '+' && index == 0 -> sb.append(ch)
                ch.isDigit() || ch == '*' || ch == '#' -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    /**
     * Computes a relevance score for [query] against [contactName] and [phoneNumbers]:
     * 100 exact T9 name or exact number -> 90 full name prefix -> 80 word prefix ->
     * 60 number prefix -> 30 substring -> 0 no match.
     */
    fun matchScore(query: String, contactName: String, phoneNumbers: List<String>): Int {
        val cleanQuery = stripDiacritics(query.trim())
        if (cleanQuery.isEmpty()) return 1

        val dialQuery = normalizeDialDigits(cleanQuery)
        val queryDigits = dialQuery.filter { it.isDigit() }
        val numberScore = phoneNumbers.maxOfOrNull { numberScore(dialQuery, it) } ?: 0
        if (dialQuery.any { it == '*' || it == '#' }) return numberScore

        var bestScore = 0
        val cleanName = stripDiacritics(contactName.trim())

        if (queryDigits.isNotEmpty() && !dialQuery.startsWith("+") && cleanName.isNotEmpty()) {
            val fullT9 = encodeNameToT9(cleanName)
            val t9Score = when {
                fullT9 == queryDigits -> SCORE_EXACT_MATCH
                fullT9.startsWith(queryDigits) -> SCORE_FULL_NAME_PREFIX
                encodeWordsToT9(cleanName).any { it.startsWith(queryDigits) } -> SCORE_WORD_PREFIX
                else -> 0
            }
            if (t9Score > bestScore) bestScore = t9Score
        }

        if (cleanName.isNotEmpty()) {
            val textScore = when {
                cleanName.equals(cleanQuery, ignoreCase = true) -> SCORE_EXACT_MATCH
                cleanName.startsWith(cleanQuery, ignoreCase = true) -> SCORE_FULL_NAME_PREFIX
                cleanName.split(*WORD_DELIMITERS).any {
                    it.isNotEmpty() && it.startsWith(cleanQuery, ignoreCase = true)
                } -> SCORE_WORD_PREFIX
                cleanName.contains(cleanQuery, ignoreCase = true) -> SCORE_SUBSTRING
                else -> 0
            }
            if (textScore > bestScore) bestScore = textScore
        }

        return maxOf(bestScore, numberScore)
    }

    private fun numberScore(dialQuery: String, phone: String): Int {
        if (dialQuery.isEmpty()) return 0
        val normalized = normalizeDialDigits(phone)
        val target = if (dialQuery.all { it.isDigit() }) normalized.filter { it.isDigit() } else normalized
        return when {
            target == dialQuery -> SCORE_EXACT_MATCH
            target.startsWith(dialQuery) -> SCORE_NUMBER_PREFIX
            target.contains(dialQuery) -> SCORE_SUBSTRING
            else -> 0
        }
    }

    /** Each suggestion has a specific destination. A name alone may match several labelled numbers. */
    fun suggestions(query: String, contacts: List<DeviceContact>): List<DialSuggestion> {
        val dial = normalizeDialDigits(query)
        if (dial.isBlank()) return emptyList()
        val results = mutableListOf<Pair<DialSuggestion, Int>>()
        for (contact in contacts) {
            val numbers = contact.phoneNumbers.ifEmpty { listOfNotNull(contact.primaryPhone) }
            val nameScore = matchScore(dial, contact.displayName, emptyList())
            val start = results.size
            for (number in numbers) {
                val score = numberScore(dial, number)
                if (score > 0) results.add(DialSuggestion(contact, number) to maxOf(score, nameScore))
            }
            if (nameScore > 0 && results.size == start) {
                for (number in numbers) {
                    if (number.isNotBlank()) results.add(DialSuggestion(contact, number) to nameScore)
                }
            }
        }
        return results.sortedWith(
            compareByDescending<Pair<DialSuggestion, Int>> { it.second }
                .thenBy(String.CASE_INSENSITIVE_ORDER) { it.first.contact.displayName }
        ).take(4).map { it.first }
    }

    fun matchScore(query: String, contactName: String, phoneNumber: String): Int {
        val numbers = if (phoneNumber.isBlank()) emptyList() else listOf(phoneNumber)
        return matchScore(query, contactName, numbers)
    }

    fun matches(query: String, contactName: String, phoneNumber: String): Boolean {
        return matchScore(query, contactName, phoneNumber) > 0
    }

    fun matches(query: String, contactName: String, phoneNumbers: List<String>): Boolean {
        return matchScore(query, contactName, phoneNumbers) > 0
    }
}
