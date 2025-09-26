package com.sixflags.kmp.gaming.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GamingSignupRequestApiModel(
    @SerialName("firstName")
    val firstName: String,
    @SerialName("lastName")
    val lastName: String,
    @SerialName("phone")
    val phone: String,
    @SerialName("email")
    val email: String,
    @SerialName("age")
    val age: Int,
    @SerialName("parentFirstName")
    val parentFirstName: String,
    @SerialName("parentLastName")
    val parentLastName: String,
    @SerialName("parentEmail")
    val parentEmail: String,
    @SerialName("parentPhone")
    val parentPhone: String,
    @SerialName("isTermAgreed")
    val isSweepstakesTermsAgreed: Boolean,
)
