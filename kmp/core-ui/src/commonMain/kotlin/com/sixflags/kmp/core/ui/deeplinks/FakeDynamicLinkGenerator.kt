package com.sixflags.kmp.core.ui.deeplinks

import com.sixflags.kmp.core.ui.deeplinks.DynamicLinkGenerator.Companion.SIX_FLAGS_HOME
import com.sixflags.kmp.core.ui.deeplinks.model.SocialMetaData

class FakeDynamicLinkGenerator(
    val hasError: Boolean = false,
) : DynamicLinkGenerator {

    override fun generateShortLink(
        deepLink: String,
        linkMetaData: SocialMetaData,
        onGenerateSuccess: (String) -> Unit,
        onGenerateFailure: () -> Unit,
    ) {
        if (hasError) onGenerateFailure() else onGenerateSuccess(SIX_FLAGS_HOME)
    }
}
