package com.sixflags.kmp.core.test.fakes

import com.sixflags.kmp.core.utils.LocaleProvider

class FakeLocaleProvider(
    private val locale: String = "en-us",
) : LocaleProvider {

    override fun getLocaleCode(): String {
        return locale
    }
}
