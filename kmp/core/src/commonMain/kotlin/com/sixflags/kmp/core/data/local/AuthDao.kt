package com.sixflags.kmp.core.data.local

import com.russhwolf.settings.Settings
import com.sixflags.kmp.core.data.EnvironmentChangeListener
import com.sixflags.kmp.core.data.delegates.LongPreferenceDelegate
import com.sixflags.kmp.core.data.delegates.StringPreferenceDelegate
import com.soywiz.klock.DateTime
import com.soywiz.klock.milliseconds

class AuthDao(
    settings: Settings,
) : EnvironmentChangeListener {

    var authToken: String? by StringPreferenceDelegate(settings, KEY_AUTH_TOKEN)

    private var tokenExpireTimestamp: Long by LongPreferenceDelegate(
        settings,
        KEY_TOKEN_EXPIRE_TIMESTAMP,
    )

    override fun onEnvironmentChange() {
        authToken = null
    }

    fun isTokenExpired(now: DateTime): Boolean {
        val expiryDateTime = DateTime.fromUnixMillis(tokenExpireTimestamp)
        return now >= expiryDateTime
    }

    fun cacheToken(
        now: DateTime,
        accessToken: String,
        expiresIn: Long,
    ) {
        val expiryMilliseconds = (expiresIn * MILLIS_PER_SECOND).milliseconds
        authToken = accessToken
        tokenExpireTimestamp = now.plus(expiryMilliseconds).unixMillisLong
    }

    fun clear() {
        authToken = null
        tokenExpireTimestamp = 0L
    }

    companion object {
        const val KEY_AUTH_TOKEN = "SixFlags:AuthToken"
        const val KEY_TOKEN_EXPIRE_TIMESTAMP = "SixFlags:TokenExpireTimestamp"
        private const val MILLIS_PER_SECOND = 1000
    }
}
