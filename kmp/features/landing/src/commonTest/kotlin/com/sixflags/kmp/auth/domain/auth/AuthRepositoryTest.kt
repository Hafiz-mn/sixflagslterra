package com.sixflags.kmp.auth.domain.auth

import com.russhwolf.settings.MapSettings
import com.russhwolf.settings.Settings
import com.sixflags.kmp.auth.data.api.auth.AuthApi
import com.sixflags.kmp.auth.fakes.FakeAuthApi
import com.sixflags.kmp.core.data.local.AuthDao
import com.sixflags.kmp.core.data.local.AuthDao.Companion.KEY_AUTH_TOKEN
import com.sixflags.kmp.core.data.local.AuthDao.Companion.KEY_TOKEN_EXPIRE_TIMESTAMP
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.soywiz.klock.DateTimeSpan
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.string.shouldBeEqualIgnoringCase
import io.kotest.matchers.string.shouldNotBeEqualIgnoringCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.koin.test.inject
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class AuthRepositoryTest : BaseTest<AuthRepository>() {

    private val fakeSettings: Settings = MapSettings()
    private val fakeDateTimeProvider: DateTimeProvider by inject()
    override lateinit var underTest: AuthRepository

    @Test
    fun `given api succeeds when user authenticates then the auth token is stored`() = startTest {
        // Given
        val fakeApi = FakeAuthApi(isError = false)
        createRepository(fakeApi)

        // When
        underTest.authenticate()

        // Then
        fakeSettings.getStringOrNull(KEY_AUTH_TOKEN).shouldNotBeNull()
    }

    @Test
    fun `given api fails when user authenticates auth token is not stored`() = startTest {
        // Given
        val fakeApi = FakeAuthApi(isError = true)
        createRepository(fakeApi)

        // When
        underTest.authenticate()

        // Then
        fakeSettings.getStringOrNull(KEY_AUTH_TOKEN).shouldBeNull()
    }

    @Test
    fun `given authToken has not expired when user authenticates then token is not updated`() = startTest {
        // Given
        val fakeApi = FakeAuthApi(isError = false)
        val now = fakeDateTimeProvider.now()
        val currentToken = "my_fancy_token"
        val expiredMillis = now.plus(DateTimeSpan(minutes = 1)).unixMillisLong
        with(fakeSettings) {
            putLong(KEY_TOKEN_EXPIRE_TIMESTAMP, expiredMillis)
            putString(KEY_AUTH_TOKEN, currentToken)
        }
        createRepository(fakeApi)

        // When
        underTest.authenticate()

        // Then
        val updatedToken = fakeSettings.getStringOrNull(KEY_AUTH_TOKEN)
        updatedToken.shouldNotBeNull()
        updatedToken.shouldBeEqualIgnoringCase(currentToken)
    }

    @Test
    fun `given authToken has expired when user authenticates new token is stored`() = startTest {
        // Given
        val fakeApi = FakeAuthApi(isError = false)
        val now = fakeDateTimeProvider.now()
        val currentToken = "my_fancy_token"
        val expiredMillis = now.minus(DateTimeSpan(minutes = 1)).unixMillisLong
        with(fakeSettings) {
            putLong(KEY_TOKEN_EXPIRE_TIMESTAMP, expiredMillis)
            putString(KEY_AUTH_TOKEN, currentToken)
        }
        createRepository(fakeApi)

        // When
        underTest.authenticate()

        // Then
        val updatedToken = fakeSettings.getStringOrNull(KEY_AUTH_TOKEN)
        updatedToken.shouldNotBeNull()
        updatedToken.shouldNotBeEqualIgnoringCase(currentToken)
    }

    private fun createRepository(
        authApi: AuthApi,
    ) {
        underTest = DefaultAuthRepository(
            dispatcherProvider = dispatcherProvider,
            authApi = authApi,
            authDao = AuthDao(fakeSettings),
            dateTimeProvider = fakeDateTimeProvider,
        )
    }
}
