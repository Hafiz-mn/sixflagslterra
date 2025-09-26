package com.sixflags.kmp.gaming.presentation.signup.model

enum class GamingSignupInputId {
    FIRST_NAME,
    LAST_NAME,
    AGE,
    EMAIL,
    PHONE,
    PARENT_EMAIL,
    PARENT_PHONE,
    PARENT_FIRST_NAME,
    PARENT_LAST_NAME,
    ;

    companion object {
        val PARENT_INPUT_FIELDS = listOf(
            PARENT_EMAIL,
            PARENT_PHONE,
            PARENT_FIRST_NAME,
            PARENT_LAST_NAME,
        )
    }
}
