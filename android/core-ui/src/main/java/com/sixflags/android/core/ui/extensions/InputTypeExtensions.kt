package com.sixflags.android.core.ui.extensions

import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardCapitalization.Companion.None
import androidx.compose.ui.text.input.KeyboardCapitalization.Companion.Sentences
import androidx.compose.ui.text.input.KeyboardCapitalization.Companion.Words
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.KeyboardType.Companion.Email
import androidx.compose.ui.text.input.KeyboardType.Companion.Number
import androidx.compose.ui.text.input.KeyboardType.Companion.Phone
import androidx.compose.ui.text.input.KeyboardType.Companion.Text
import com.sixflags.kmp.core.ui.model.InputType
import com.sixflags.kmp.core.ui.model.InputType.EMAIL
import com.sixflags.kmp.core.ui.model.InputType.NAME
import com.sixflags.kmp.core.ui.model.InputType.NUMBER
import com.sixflags.kmp.core.ui.model.InputType.PHONE
import com.sixflags.kmp.core.ui.model.InputType.TEXT

fun InputType.asKeyboardType(): KeyboardType = when (this) {
    NUMBER -> Number
    PHONE -> Phone
    EMAIL -> Email
    NAME -> Text
    TEXT -> Text
}

fun InputType.asKeyboardCapitalization(): KeyboardCapitalization = when (this) {
    NUMBER -> None
    PHONE -> None
    EMAIL -> None
    NAME -> Words
    TEXT -> Sentences
}
