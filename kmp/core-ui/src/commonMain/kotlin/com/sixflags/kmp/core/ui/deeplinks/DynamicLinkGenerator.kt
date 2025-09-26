package com.sixflags.kmp.core.ui.deeplinks

import com.sixflags.kmp.core.ui.deeplinks.model.SocialMetaData

interface DynamicLinkGenerator {

    fun generateShortLink(
        deepLink: String,
        linkMetaData: SocialMetaData,
        onGenerateSuccess: (String) -> Unit,
        onGenerateFailure: () -> Unit,
    )

    companion object {
        const val SIX_FLAGS_HOME = "https://sixflags.com"
        const val DYNAMIC_LINK_DOMAIN = "https://deeplink.sixflags.com/mobile"
    }
}
