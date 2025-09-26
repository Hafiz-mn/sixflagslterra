package com.sixflags.kmp.core.ui.extensions

import com.sixflags.kmp.core.domain.show.model.ShowType
import com.sixflags.kmp.core.domain.show.model.ShowType.ENTERTAINMENT
import com.sixflags.kmp.core.domain.show.model.ShowType.MEET_AND_GREET
import com.sixflags.kmp.core.domain.show.model.ShowType.SHOWS
import com.sixflags.kmp.core.domain.show.model.ShowType.UNKNOWN
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.SHOW_TYPE_ENTERTAINMENT_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.SHOW_TYPE_MEETANDGREET_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.SHOW_TYPE_SHOWS_LABEL
import com.sixflags.kmp.core.utils.StringResolver

fun ShowType.labelText(stringResolver: StringResolver): String {
    return when (this) {
        ENTERTAINMENT -> stringResolver.resolve(SHOW_TYPE_ENTERTAINMENT_LABEL)
        MEET_AND_GREET -> stringResolver.resolve(SHOW_TYPE_MEETANDGREET_LABEL)
        SHOWS -> stringResolver.resolve(SHOW_TYPE_SHOWS_LABEL)
        UNKNOWN -> ""
    }
}
