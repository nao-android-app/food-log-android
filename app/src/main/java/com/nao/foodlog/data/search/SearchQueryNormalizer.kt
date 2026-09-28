package com.nao.foodlog.data.search

import java.text.Normalizer
import java.util.Locale

fun normalizeSearchQuery(query: String): String {
    val normalized = Normalizer.normalize(
        query.trim(),
        Normalizer.Form.NFKC
    )

    return convertHiraganaToKatakana(
        normalized.lowercase(Locale.ROOT)
    )
}

private fun convertHiraganaToKatakana(value: String): String {
    return value.map { char ->
        if (char in '\u3041'..'\u3096') {
            (char.code + 0x60).toChar()
        } else {
            char
        }
    }.joinToString("")
}
