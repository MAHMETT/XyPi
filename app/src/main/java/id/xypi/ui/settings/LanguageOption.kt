package id.xypi.ui.settings

import java.text.Normalizer
import java.util.Locale

data class LanguageOption(
    val languageTag: String,
    val endonym: String,
)

// Harus sama dengan values-* yang dirilis + fallback values/; divalidasi di step 9.
val LANGUAGE_OPTIONS = listOf(
    LanguageOption("id", "Bahasa Indonesia"),
    LanguageOption("en", "English"),
)

fun canonicalLanguageTag(tag: String): String =
    Locale.forLanguageTag(tag).toLanguageTag()

fun languageTagMatches(selectedTag: String?, optionTag: String): Boolean {
    if (selectedTag.isNullOrBlank()) return false
    val selected = Locale.forLanguageTag(selectedTag)
    val option = Locale.forLanguageTag(optionTag)
    if (selected.language.isEmpty() || option.language.isEmpty()) return false
    return selected.toLanguageTag().equals(option.toLanguageTag(), ignoreCase = true) ||
        selected.language.equals(option.language, ignoreCase = true)
}

private val DiacriticMarks = Regex("\\p{Mn}+")

fun normalizeLanguageSearch(text: String): String =
    Normalizer.normalize(text, Normalizer.Form.NFD)
        .replace(DiacriticMarks, "")
        .lowercase(Locale.ROOT)
        .trim()
