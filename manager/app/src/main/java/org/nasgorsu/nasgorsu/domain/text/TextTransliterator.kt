package org.nasgorsu.nasgorsu.domain.text

fun interface TextTransliterator {
    fun transliterate(value: String): String
}
