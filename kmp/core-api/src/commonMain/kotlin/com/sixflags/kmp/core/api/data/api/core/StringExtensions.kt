package com.sixflags.kmp.core.api.data.api.core

private val HTML_REGEX = Regex("<[^>]*>")

fun String.stripHtmlTags() = HTML_REGEX.replace(this, "")
    .replace("&nbsp;", "")

fun String.ifNotEmpty(mapper: (String) -> String) = if (isNotEmpty()) mapper(this) else this

fun String.containsWholeWord(word: String): Boolean {
    val regex = "\\b${word.lowercase()}\\b".toRegex()
    return this.lowercase().contains(regex)
}
