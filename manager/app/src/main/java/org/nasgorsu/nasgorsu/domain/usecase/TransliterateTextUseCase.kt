package org.nasgorsu.nasgorsu.domain.usecase

import org.nasgorsu.nasgorsu.domain.text.TextTransliterator

class TransliterateTextUseCase(private val transliterator: TextTransliterator) {
    operator fun invoke(value: String): String = transliterator.transliterate(value)
}
