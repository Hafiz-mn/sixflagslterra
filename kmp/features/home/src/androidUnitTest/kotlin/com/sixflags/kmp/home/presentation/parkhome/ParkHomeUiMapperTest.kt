package com.sixflags.kmp.home.presentation.parkhome

import com.sixflags.kmp.core.domain.event.model.EventPreview
import com.sixflags.kmp.core.domain.model.Sponsor
import com.sixflags.kmp.core.domain.restaurant.model.Cuisine
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantPreview
import com.sixflags.kmp.core.model.Location
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeEventRepository
import com.sixflags.kmp.core.test.fakes.FakeGamingRepository
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakePassRepository
import com.sixflags.kmp.core.test.fakes.FakeRestaurantRepository
import com.sixflags.kmp.core.test.fakes.FakeRetailRepository
import com.sixflags.kmp.core.test.fakes.FakeRideRepository
import com.sixflags.kmp.core.test.fakes.FakeShowRepository
import com.sixflags.kmp.core.ui.presentation.event.EventUiMapper
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.home.presentation.parkhome.model.MapTypeUiModel.INTERACTIVE
import com.sixflags.kmp.home.presentation.parkhome.model.MapUiModel
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.AddOnsRowComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.GamingReservationComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.MapComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.MyPassesComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.RidesComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.TicketPassComponent
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldBeEmpty
import io.kotest.matchers.types.shouldBeInstanceOf
import org.koin.test.get
import kotlin.test.Test

internal class ParkHomeUiMapperTest : BaseTest<ParkHomeUiMapper>() {

    override lateinit var underTest: ParkHomeUiMapper

    @Test
    fun `given a list of events, when mapped, then ui models are returned`() {
        // Given
        val events = FakeEventRepository.fakeEvents

        // When
        createMapper()
        val uiModels = underTest.mapEvents(events)

        // Then
        uiModels.count() shouldBe events.count()
    }

    @Test
    fun `given a list of rides, a list of ride ui models is created`() {
        // Given
        val rides = FakeRideRepository.fakeRides

        // When
        createMapper()
        val uiModels = underTest.mapRides(rides, isWayFindingAvailable = false)

        // Then
        uiModels.first().rideId shouldBe rides.first().id
        uiModels.first().imageUrl shouldBe rides.first().imageUrl
    }

    @Test
    fun `given a list of restaurants, a list of restaurant ui models is created`() {
        // Given
        val restaurants = FakeRestaurantRepository.fakeRestaurantPreviews

        // When
        createMapper()
        val uiModels = underTest.mapRestaurants(restaurants)

        // Then
        uiModels.first().restaurantId shouldBe restaurants.first().id
        uiModels.first().imageUrl shouldBe restaurants.first().thumbnailUrl
    }

    @Test
    fun `given a list of restaurants, cuisines are all mapped correctly`() {
        // Given
        val cuisines = Cuisine.values()
        val fakeRestaurant = RestaurantPreview(
            id = 1,
            name = "All American Cafe",
            cuisines = listOf(Cuisine.SNACKS),
            thumbnailUrl = "",
            hasMobileFoodOrdering = false,
            isFeatured = true,
            sponsor = Sponsor(
                logoUrl = "https://staging-static.6flags.com/wp-content/uploads/2020/08/partner_Coke.png",
            ),
        )
        val restaurants = cuisines.map { fakeRestaurant.copy(cuisines = listOf(it)) }

        // When
        createMapper()
        val uiModels = underTest.mapRestaurants(restaurants)

        // Then
        uiModels.map { it.cuisineTypeText }.count() shouldBe 12
    }

    @Test
    fun `events with date = null are mapped to a UI model with an empty string for their date string`() {
        // Given
        val event = EventPreview(
            id = 3,
            name = "Lone Star Coasterthon",
            description = "",
            isFeatured = false,
            location = Location(38.515001, -90.675783),
            imageUrl = "",
            thumbnailUrl = "",
            date = null,
            eventUrl = null,
            isGamingHouse = false,
            sponsor = null,
        )
        createMapper()

        // When
        val uiModel = underTest.mapEvents(listOf(event)).first()

        // Then
        uiModel.date.isBlank()
        uiModel.sponsor shouldBe null
    }

    @Test
    fun `given a park with a flash pass url and loaded passes, add ons include flash pass`() {
        // Given
        val fakePark = FakeParkRepository.fakeParks.first { !it.bookFlashPassUrl.isNullOrEmpty() }
        val fakeFolios = FakePassRepository.fakeFolios
        val fakeReservations = FakeGamingRepository.fakeGamingReservations
        createMapper()

        // When
        val components = underTest.buildComponentBlocks(
            park = fakePark,
            showMapBanner = true,
            totalPassCount = fakeFolios.count(),
            fetchFeaturedEvents = {},
            fetchFeaturedRestaurants = {},
            fetchFeaturedRides = { },
            fetchFeaturedShops = {},
            fetchFeaturedShows = {},
            gamingReservations = fakeReservations,
            existingComponentList = emptyList(),
        )

        // Then
        with(components[7]) {
            shouldBeInstanceOf<AddOnsRowComponent>()
            addOns.size shouldBe 5
            storeUrl shouldBe fakePark.storeUrl
        }
    }

    @Test
    fun `given a park without a flash pass url and loaded passes, add ons don't include flash pass`() {
        // Given
        val fakePark = FakeParkRepository.fakeParks.first { it.bookFlashPassUrl == null }
        val fakeFolios = FakePassRepository.fakeFolios
        val fakeReservations = FakeGamingRepository.fakeGamingReservations
        createMapper()

        // When
        val components = underTest.buildComponentBlocks(
            park = fakePark,
            showMapBanner = true,
            totalPassCount = fakeFolios.count(),
            fetchFeaturedEvents = {},
            fetchFeaturedRestaurants = {},
            fetchFeaturedRides = {},
            fetchFeaturedShops = {},
            fetchFeaturedShows = {},
            gamingReservations = fakeReservations,
            existingComponentList = emptyList(),
        )

        // Then
        with(components[7]) {
            shouldBeInstanceOf<AddOnsRowComponent>()
            addOns.size shouldBe 4
            storeUrl shouldBe fakePark.storeUrl
        }
    }

    @Test
    fun `given a park without speedy url, add ons don't include speedy`() {
        // Given
        val fakePark = FakeParkRepository.fakeParks.first { it.speedyDailyStoreUrl == null }
        val fakeFolios = FakePassRepository.fakeFolios
        val fakeReservations = FakeGamingRepository.fakeGamingReservations
        createMapper()

        // When
        val components = underTest.buildComponentBlocks(
            park = fakePark,
            showMapBanner = true,
            totalPassCount = fakeFolios.count(),
            fetchFeaturedEvents = {},
            fetchFeaturedRestaurants = {},
            fetchFeaturedRides = {},
            fetchFeaturedShops = {},
            fetchFeaturedShows = {},
            gamingReservations = fakeReservations,
            existingComponentList = emptyList(),
        )

        // Then
        with(components[7]) {
            shouldBeInstanceOf<AddOnsRowComponent>()
            addOns.size shouldBe 5
            storeUrl.isEmpty()
        }
    }

    @Test
    fun `given a list of shops, a list of shop ui models is created`() {
        // Given
        val shops = FakeRetailRepository.fakeShopPreviews

        // When
        createMapper()
        val uiModels = underTest.mapShops(shops, true)

        // Then
        uiModels.first().id shouldBe shops.first().id
        uiModels.first().name shouldBe shops.first().name
        uiModels.first().thumbnailUrl shouldBe shops.first().imageUrl
    }

    @Test
    fun `given a list of shows, a list of show ui models is created`() {
        // Given
        val shows = FakeShowRepository.fakeShows

        // When
        createMapper()
        val uiModels = underTest.mapShows(shows)

        // Then
        uiModels.first().id shouldBe shows.first().id
        uiModels.first().name shouldBe shows.first().name
        uiModels.first().locationInPark shouldBe shows.first().locationInPark
        uiModels.first().thumbnailUrl shouldBe shows.first().landscapeImageUrl
    }

    @Test
    fun `given a list of content on screen, when reload, carousels are retained`() {
        // Given
        val fakePark = FakeParkRepository.fakeParks.first { it.bookFlashPassUrl == null }
        val fakeFolios = FakePassRepository.fakeFolios
        val fakeReservations = FakeGamingRepository.fakeGamingReservations
        createMapper()

        val existingComponents = listOf(
            MapComponent(
                map = MapUiModel(INTERACTIVE, ""),
                bannerText = "",
                showMapBanner = true,
            ),
            TicketPassComponent(),
            AddOnsRowComponent(
                inProgress = false,
                errorMessage = "",
                title = "",
                caption = "",
                showSeeAllCta = true,
                addOns = emptyList(),
                storeUrl = "",
            ),
            RidesComponent(
                inProgress = false,
                errorMessage = null,
                title = "",
                caption = "",
                showSeeAllCta = true,
                rides = emptyList(),
            ),
        )

        // When
        val components = underTest.buildComponentBlocks(
            park = fakePark,
            showMapBanner = true,
            totalPassCount = fakeFolios.count(),
            fetchFeaturedEvents = {},
            fetchFeaturedRestaurants = {},
            fetchFeaturedRides = {},
            fetchFeaturedShops = {},
            fetchFeaturedShows = {},
            gamingReservations = fakeReservations,
            existingComponentList = existingComponents,
        )

        // Then
        components[1].shouldBeInstanceOf<GamingReservationComponent>()
        components[2].shouldBeInstanceOf<MyPassesComponent>()
        with(components[7]) {
            shouldBeInstanceOf<AddOnsRowComponent>()
            inProgress.shouldBeFalse()
        }
        with(components[8]) {
            shouldBeInstanceOf<RidesComponent>()
            inProgress.shouldBeFalse()
        }
    }

    @Test
    fun `given park has no opening hours, when mapped then returns empty string`() {
        val fakePark = FakeParkRepository.fakeParks.first().copy(openingHours = null)
        createMapper()
        val result = underTest.generateParkHours(fakePark)
        result.shouldBeEmpty()
    }

    @Test
    fun `given park has no opening hours, when isParkOpen then returns false`() {
        val fakePark = FakeParkRepository.fakeParks.first().copy(openingHours = null)
        createMapper()
        val result = underTest.isParkOpen(fakePark)
        result.shouldBeFalse()
    }

    private fun createMapper(
        stringResolver: StringResolver = get(),
        dateTimeProvider: DateTimeProvider = get(),
        localeProvider: LocaleProvider = get(),
        eventUiMapper: EventUiMapper = EventUiMapper(
            stringResolver = stringResolver,
            localeProvider = localeProvider,
        ),
    ) {
        underTest = ParkHomeUiMapper(
            stringResolver = stringResolver,
            dateTimeProvider = dateTimeProvider,
            eventUiMapper = eventUiMapper,
            localeProvider = localeProvider,
        )
    }
}
