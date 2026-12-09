package io.github.anto.pokemon

import com.google.gson.Gson

data class PokemonEntry(
    val type: String,
    val name: String,
    val id: Int,
    val generation: String,
    val originalSpriteSize: Int,
    val possibleColors: List<String>,
)

/** Catalog generated from upstream `src/common/pokemon-data.ts`. */
object PokemonCatalog {
    val entries: List<PokemonEntry> by lazy {
        val json = PokemonCatalog::class.java
            .getResourceAsStream("/pokemon/pokemon-catalog.json")!!
            .bufferedReader()
            .readText()
        Gson().fromJson(json, Array<PokemonEntry>::class.java).toList()
    }

    /** Pseudo-type for a default-roster slot that spawns a random Pokemon (upstream `"type": "random"`). */
    const val RANDOM_TYPE = "random"

    /** Picker entry standing for [RANDOM_TYPE]; never part of [entries]. */
    val randomEntry = PokemonEntry(RANDOM_TYPE, "Random Pokemon", 0, "", 32, listOf("default"))

    fun find(type: String): PokemonEntry? = entries.find { it.type == type }

    fun colorsOf(entry: PokemonEntry): List<String> = entry.possibleColors.filter { it != "null" }

    /** Same odds as upstream's maybeMakeShiny (1 in 8192, the authentic game odds). */
    fun maybeMakeShiny(entry: PokemonEntry): String {
        val colors = colorsOf(entry)
        if ("shiny" in colors && (0 until 8192).random() == 0) {
            return "shiny"
        }
        return colors.firstOrNull() ?: "default"
    }
}
