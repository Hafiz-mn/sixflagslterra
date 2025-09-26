package com.sixflags.kmp.home.presentation.awayfrompark

import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeLocaleProvider
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakePassRepository
import com.sixflags.kmp.core.ui.presentation.event.EventUiMapper
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.MutableSharedFlow
import org.junit.Test
import org.koin.test.get

internal class AwayFromParkUiMapperTest : BaseTest<AwayFromParkUiMapper>() {
    override lateinit var underTest: AwayFromParkUiMapper

    @Test
    fun `a list of parks are mapped correctly to their UI model`() {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.awayFromParkLocation,
            locationSink = MutableSharedFlow(),
        )
        val parks = FakeParkRepository.fakeParks
        val folios = FakePassRepository.fakeFolios

        createMapper(locationHandler = fakeLocationHandler)

        // When
        val uiModels = underTest.mapParks(
            parks,
            showMap = false,
            folios = folios,
            qmSID = "123",
            qmUID = "456",
        )

        // Then
        uiModels[0].isPassAvailable shouldBe true
        uiModels[1].isPassAvailable shouldBe false
        uiModels[2].isPassAvailable shouldBe false
    }

    @Test
    fun `a list of parks are mapped correctly to their UI model with localization baked in`() {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.awayFromParkLocation,
            locationSink = MutableSharedFlow(),
        )
        val parks = FakeParkRepository.fakeParks
        val folios = FakePassRepository.fakeFolios

        createMapper(
            locationHandler = fakeLocationHandler,
            localeProvider = FakeLocaleProvider(locale = "es"),
        )

        // When
        val uiModels = underTest.mapParks(
            parks,
            showMap = false,
            folios = folios,
            qmSID = "123",
            qmUID = "456",
        )

        // Then
        uiModels[0].isPassAvailable shouldBe true
        uiModels[1].isPassAvailable shouldBe false
        uiModels[2].isPassAvailable shouldBe false
    }

    private fun createMapper(
        locationHandler: LocationHandler,
        stringResolver: StringResolver = get(),
        dateTimeProvider: DateTimeProvider = get(),
        localeProvider: LocaleProvider = get(),
    ) {
        underTest = AwayFromParkUiMapper(
            locationHandler = locationHandler,
            stringResolver = stringResolver,
            dateTimeProvider = dateTimeProvider,
            eventUiMapper = EventUiMapper(
                stringResolver = get(),
                localeProvider = localeProvider,
            ),
            localeProvider = localeProvider,
        )
    }
}
