package com.sixflags.kmp.auth.domain.onboarding

import com.russhwolf.settings.MapSettings
import com.russhwolf.settings.Settings
import com.sixflags.kmp.core.data.local.SettingsDao
import com.sixflags.kmp.core.data.local.SettingsDao.Companion.KEY_ONBOARDING_COMPLETE
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.utils.StringResolver
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.comparables.shouldBeEqualComparingTo
import io.kotest.matchers.nulls.shouldNotBeNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.koin.test.inject
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class OnboardingRepositoryTest : BaseTest<OnboardingRepository>() {

    override lateinit var underTest: OnboardingRepository

    private val fakeStringResolver: StringResolver by inject()
    private val fakeSettings: Settings = MapSettings()

    @Test
    fun `returns hasOnboarded status appropriately`() {
        // Given
        createRepository()
        fakeSettings.putBoolean(KEY_ONBOARDING_COMPLETE, false)

        // When
        val hasOnboarded = underTest.hasOnboarded()

        // Then
        hasOnboarded.shouldBeFalse()
    }

    @Test
    fun `sets hasOnboarded to true successfully`() {
        // Given
        createRepository()
        fakeSettings.putBoolean(KEY_ONBOARDING_COMPLETE, false)

        // When
        underTest.setOnboardingComplete()

        // Then
        fakeSettings.getBooleanOrNull(KEY_ONBOARDING_COMPLETE)?.shouldBeTrue()
    }

    @Test
    fun `returns list of value props successfully`() = startTest {
        // Given
        createRepository()

        // When
        val steps = underTest.getValuePropSteps().result

        // Then
        steps.shouldNotBeNull()
        steps.size.shouldBeEqualComparingTo(3)
    }

    private fun createRepository() {
        underTest = LocalOnboardingRepository(
            stringResolver = fakeStringResolver,
            settingsDao = SettingsDao(fakeSettings),
        )
    }
}
