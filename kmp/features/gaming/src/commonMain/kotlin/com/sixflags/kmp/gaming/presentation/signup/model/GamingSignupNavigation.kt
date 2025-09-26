package com.sixflags.kmp.gaming.presentation.signup.model

sealed class GamingSignupNavigation {

    data object None : GamingSignupNavigation()

    data class SlotSelection(
        val firstName: String,
        val lastName: String,
        val age: Int,
        val email: String,
        val phone: String,
        val stationType: Int,
    ) : GamingSignupNavigation()
}
