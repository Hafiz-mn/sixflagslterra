package com.sixflags.kmp.core.ui.model

const val EMAIL_REGEX =
    "[a-zA-Z\\d+._%\\-]{1,256}@[a-zA-Z\\d][a-zA-Z\\d\\-]{0,64}(\\.[a-zA-Z\\d][a-zA-Z\\d\\-]{0,25})"

const val PHONE_REGEX = "^\\+?[(]?\\d{3}[)]?[-\\s.]?\\d{3}[-\\s.]?\\d{4,6}\$"

typealias Validator = (String) -> String?

inline operator fun Validator.plus(crossinline other: Validator): Validator {
    return {
        this(it) ?: other(it)
    }
}

inline fun notEmptyValidator(error: String): Validator {
    return { if (it.isEmpty()) error else null }
}

inline fun emailValidator(error: String): Validator {
    return { if (it.isNotEmpty() && !it.matches(EMAIL_REGEX.toRegex())) error else null }
}

inline fun phoneValidator(error: String): Validator {
    return { if (it.isNotEmpty() && !it.matches(PHONE_REGEX.toRegex())) error else null }
}

inline fun licensePlateValidator(error: String): Validator {
    return {
        if (it.isNotEmpty() && it.contains('-') || it.contains(" ")) error else null
    }
}

inline fun noValidation(): Validator {
    return { null }
}
