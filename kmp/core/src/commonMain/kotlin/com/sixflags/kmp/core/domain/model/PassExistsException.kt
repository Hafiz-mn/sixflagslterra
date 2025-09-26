package com.sixflags.kmp.core.domain.model

class PassExistsException(
    val hasSameMedia: Boolean,
    val reason: String,
    val folioId: String,
) : Exception(reason)
