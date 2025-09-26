package com.sixflags.kmp.core.utils

import platform.Foundation.NSLocale
import platform.Foundation.preferredLanguages

class IosLocaleProvider : LocaleProvider {

    override fun getLocaleCode(): String {
        return NSLocale.preferredLanguages.first().toString()
    }
}
