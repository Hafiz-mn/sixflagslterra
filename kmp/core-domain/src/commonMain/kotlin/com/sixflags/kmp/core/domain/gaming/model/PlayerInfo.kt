package com.sixflags.kmp.core.domain.gaming.model

data class PlayerInfo(
    val firstName: String,
    val lastName: String,
    val age: Int,
    val email: String,
    val phone: String,
) {
    val fullName: String
        get() = "$firstName $lastName".trim()
}
