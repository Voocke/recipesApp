package com.example.recipes.domain

import com.example.recipes.data.local.relations.RecipeFullDetails

private val WordSeparator = Regex("""[\s,;]+""")
private const val WORD_ENDINGS = "аяоеиыуюйь"

/**
 * Returns true if every word of [query] is found in the title, category, tags or ingredients.
 * An empty query matches everything.
 */
fun RecipeFullDetails.matchesSearch(query: String): Boolean {
    val words = query.normalized().split(WordSeparator).filter { it.isNotEmpty() }
    if (words.isEmpty()) return true

    val searchable = buildList {
        add(recipe.title)
        add(recipe.category)
        tags.forEach { add(it.name) }
        ingredients.forEach { add(it.text) }
    }.joinToString("\n").normalized()
    return words.all { it.withoutEnding() in searchable }
}

private fun String.normalized() = lowercase().replace('ё', 'е')

/** Drops the last vowel so that "курица" also finds "500 г курицы". */
private fun String.withoutEnding() =
    if (length > 3 && last() in WORD_ENDINGS) dropLast(1) else this
