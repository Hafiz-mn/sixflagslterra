package com.sixflags.kmp.core.utils

import java.util.Locale

class AndroidLocaleProvider : LocaleProvider {

    override fun getLocaleCode(): String {
        return Locale.getDefault().toLanguageTag()
    }
}
