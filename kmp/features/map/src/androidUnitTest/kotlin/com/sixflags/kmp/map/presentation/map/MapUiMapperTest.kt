package com.sixflags.kmp.map.presentation.map

import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeEventRepository
import com.sixflags.kmp.core.test.fakes.FakeRestaurantRepository
import com.sixflags.kmp.core.test.fakes.FakeRideRepository
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.map.presentation.map.model.MapLocationTypeUiModel.EVENT
import com.sixflags.kmp.map.presentation.map.model.MapLocationTypeUiModel.RESTAURANT
import com.sixflags.kmp.map.presentation.map.model.MapLocationTypeUiModel.RIDE
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.junit.Test
import org.koin.test.get

internal class MapUiMapperTest : BaseTest<MapUiMapper>() {

    override lateinit var underTest: MapUiMapper

    @Test
    fun `given Restaurant is mapped correctly to MapLocationUiModel`() {
        // Given
        createMapper()
        val fakeRestaurant = FakeRestaurantRepository.fakeRestaurants.first()

        // When
        val result = underTest.mapRestaurant(fakeRestaurant)

        // Then
        with(result) {
            type shouldBe RESTAURANT
            captionText shouldNotBe ""
            titleText shouldBe fakeRestaurant.name
            imageUrl shouldBe fakeRestaurant.thumbnailUrl
        }
    }

    @Test
    fun `given Ride is mapped correctly to MapLocationUiModel`() {
        // Given
        createMapper()
        val fakeRide = FakeRideRepository.fakeRide

        // When
        val result = underTest.mapRide(fakeRide)

        // Then
        with(result) {
            type shouldBe RIDE
            captionText shouldNotBe ""
            titleText shouldBe fakeRide.name
            imageUrl shouldBe fakeRide.thumbnailUrl
        }
    }

    @Test
    fun `given Event is mapped correctly to MapLocationUiModel`() {
        // Given
        createMapper()
        val fakeEvent = FakeEventRepository.fakeEvents.first()

        // When
        val result = underTest.mapEvent(fakeEvent)

        // Then
        with(result) {
            type shouldBe EVENT
            captionText shouldNotBe ""
            titleText shouldBe fakeEvent.name
            imageUrl shouldBe fakeEvent.imageUrl
        }
    }

    private fun createMapper(
        stringResolver: StringResolver = get(),
        dateTimeProvider: DateTimeProvider = get(),
        localeProvider: LocaleProvider = get(),
    ) {
        underTest = MapUiMapper(
            stringResolver = stringResolver,
            dateTimeProvider = dateTimeProvider,
            localeProvider = localeProvider,
        )
    }
}
