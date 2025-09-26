package com.sixflags.kmp.core.ui.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class FormInput<ID>(
    val id: ID,
    val inputType: InputType = InputType.TEXT,
    val label: String,
    val value: String = "",
    val error: String? = null,
    val validationEnabled: Boolean = true,
    val validator: Validator = noValidation(),
) {
    fun validate() = if (validationEnabled) validator.invoke(value) else null
}

enum class InputType {
    NUMBER,
    PHONE,
    EMAIL,
    NAME,
    TEXT,
}
