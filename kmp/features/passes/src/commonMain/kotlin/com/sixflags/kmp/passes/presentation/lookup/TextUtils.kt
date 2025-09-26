package com.sixflags.kmp.passes.presentation.lookup

fun String.isValidEmail(): Boolean {
    val emailRegex =
        "[a-zA-Z\\d+._%\\-]{1,256}@[a-zA-Z\\d][a-zA-Z\\d\\-]{0,64}(\\.[a-zA-Z\\d][a-zA-Z\\d\\-]{0,25})"
    return this.matches(emailRegex.toRegex())
}

fun String.isValidPhone(): Boolean {
    val phoneRegex = "^\\+?[(]?\\d{3}[)]?[-\\s.]?\\d{3}[-\\s.]?\\d{4,6}\$"
    return this.matches(phoneRegex.toRegex())
}
