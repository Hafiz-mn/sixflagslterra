package com.sixflags.kmp.core.domain.gaming.model

data class GamingSignupRequest(
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String,
    val age: Int,
    val parentFirstName: String,
    val parentLastName: String,
    val parentEmail: String,
    val parentPhone: String,
    val isSweepstakesTermsAgreed: Boolean,
)
