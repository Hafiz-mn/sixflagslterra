package com.sixflags.kmp.core.ui.extensions

import com.sixflags.kmp.core.domain.model.Sponsor
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDES_SPONSOR_LABEL
import com.sixflags.kmp.core.ui.model.SponsorUiModel
import com.sixflags.kmp.core.utils.StringResolver

fun Sponsor.toUiModel(stringResolver: StringResolver) = if (logoUrl != null) {
    SponsorUiModel(
        caption = stringResolver.resolve(RIDES_SPONSOR_LABEL),
        logoUrl = logoUrl.orEmpty(),
    )
} else {
    null
}
