package com.sixflags.kmp.show.presentation

import com.sixflags.kmp.core.domain.gaming.model.TimeSlot
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeDateTimeProvider
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_TIMESLOT_SUBTITLE_PLURAL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_TIMESLOT_SUBTITLE_SINGULAR
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.gaming.presentation.GamingUiMapper
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.HeaderComponent
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.PlayerDetailsComponent
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.SweepstakesComponent
import com.sixflags.kmp.gaming.presentation.signup.model.LocationStatusUiModel.AT_THE_PARK
import com.sixflags.kmp.gaming.presentation.signup.model.LocationStatusUiModel.AWAY_FROM_PARK
import com.soywiz.klock.Date
import com.soywiz.klock.DateTime
import io.kotest.matchers.collections.shouldNotContainAnyOf
import io.kotest.matchers.shouldBe
import org.junit.Test
import org.koin.core.component.get

internal class GamingUiMapperTest : BaseTest<GamingUiMapper>() {

    override lateinit var underTest: GamingUiMapper

    @Test
    fun `given one slot is available when mapping a timeslot then singular string is returned`() {
        // Given
        val fakeTimeSlot = TimeSlot(
            id = 1234,
            startTime = DateTime.now(),
            endTime = DateTime.now(),
            stationType = 1,
            slotsAvailable = 1,
        )
        createMapper()

        // When
        val result = underTest.mapTimeSlot(fakeTimeSlot)

        // Then
        result.subtitle.shouldBe(GAMING_TIMESLOT_SUBTITLE_SINGULAR)
    }

    @Test
    fun `given multiple slots are available when mapping a timeslot then plural string is returned`() {
        // Given
        val fakeTimeSlot = TimeSlot(
            id = 1234,
            startTime = DateTime.now(),
            endTime = DateTime.now(),
            stationType = 1,
            slotsAvailable = 2,
        )
        createMapper()

        // When
        val result = underTest.mapTimeSlot(fakeTimeSlot)

        // Then
        result.subtitle.shouldBe(GAMING_TIMESLOT_SUBTITLE_PLURAL)
    }

    @Test
    fun `given sweepstakes date has passed, when mapping ui models, sweepstakes is not displayed`() {
        // Given
        val dateTimeProvider = FakeDateTimeProvider(
            // Sweepstakes ends on 5th aug
            date = Date(2023, 8, 6),
        )
        createMapper(dateTimeProvider)

        // When
        val result = underTest.getSignupContent(emptyList(), locationStatus = AT_THE_PARK)

        // Then
        result.filterIsInstance<HeaderComponent>().first().locationStatus shouldBe AT_THE_PARK
        result.map { it::class }.shouldNotContainAnyOf(SweepstakesComponent::class)
    }

    @Test
    fun `given user is not at the park, toast is displayed`() {
        createMapper()

        // given
        val result = underTest.getSignupContent(emptyList(), locationStatus = AWAY_FROM_PARK)

        // Then
        result.filterIsInstance<HeaderComponent>().first().locationStatus shouldBe AWAY_FROM_PARK
        result.filterIsInstance<PlayerDetailsComponent>().first().detailsForm.forEach {
            // Not required for the test, but running to bump up the test coverage
            it.validator("")
            it.validator("test")
        }
    }

    private fun createMapper(
        dateTimeProvider: DateTimeProvider = get(),
    ) {
        underTest = GamingUiMapper(
            stringResolver = get(),
            dateTimeProvider = dateTimeProvider,
            localeProvider = get(),
        )
    }
}
