package io.github.anto.pokemon

import com.intellij.ui.SimpleListCellRenderer
import javax.swing.JList
import javax.swing.ListCellRenderer

/**
 * List renderer that shows [text] for each non-null item. Subclasses SimpleListCellRenderer
 * directly because its `create(...)` factory methods are deprecated in recent platforms.
 */
fun <T> textRenderer(text: (T) -> String): ListCellRenderer<T> =
    object : SimpleListCellRenderer<T>() {
        override fun customize(list: JList<out T>, value: T?, index: Int, selected: Boolean, hasFocus: Boolean) {
            this.text = if (value == null) "" else text(value)
        }
    }

/** Popup label for a catalog entry, e.g. "#494  Victini  (Gen 5)". */
fun PokemonEntry.displayLabel(): String =
    if (type == PokemonCatalog.RANDOM_TYPE) "\u2728 $name" else "#$id  $name  (Gen ${generation.removePrefix("gen")})"
