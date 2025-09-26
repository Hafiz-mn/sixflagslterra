package com.sixflags.kmp.core.api.data.api.core

import com.sixflags.kmp.core.api.data.api.core.ApiKeys.KEY_LANGUAGE
import com.sixflags.kmp.core.api.data.api.core.ApiPath.MOBILE_API
import com.sixflags.kmp.core.api.data.api.core.LanguageInterceptor.Language.CANADIAN_FRENCH
import com.sixflags.kmp.core.api.data.api.core.LanguageInterceptor.Language.ENGLISH_US
import com.sixflags.kmp.core.api.data.api.core.LanguageInterceptor.Language.MEXICAN_SPANISH
import com.sixflags.kmp.core.api.data.api.core.LanguageInterceptor.Language.MEXICAN_SPANISH_IOS
import com.sixflags.kmp.core.utils.LocaleProvider
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.plugin
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header

class LanguageInterceptor internal constructor(
    private val client: HttpClient,
    private val localeProvider: LocaleProvider,
) {

    fun install() {
        client.plugin(HttpSend).intercept { request ->
            if (request.url.pathSegments[1] == MOBILE_API) {
                val deviceLanguage = localeProvider.getLocaleCode()
                when (deviceLanguage) {
                    CANADIAN_FRENCH -> {
                        request.appendLang(deviceLanguage)
                    }

                    MEXICAN_SPANISH -> {
                        request.appendLang(deviceLanguage)
                    }

                    MEXICAN_SPANISH_IOS -> {
                        request.appendLang(MEXICAN_SPANISH)
                    }

                    else -> {
                        request.appendLang(ENGLISH_US)
                    }
                }
            }
            execute(request)
        }
    }

    /**
     * Appends the `Accept-Language` with the passed in [lang] value
     */
    private fun HttpRequestBuilder.appendLang(lang: String): HttpRequestBuilder = apply {
        header(
            key = KEY_LANGUAGE,
            value = lang,
        )
    }

    internal object Language {
        const val ENGLISH_US = "en-US"
        const val CANADIAN_FRENCH = "fr-CA"
        const val MEXICAN_SPANISH = "es-MX"
        const val MEXICAN_SPANISH_IOS = "es-419"
    }
}
