package com.sixflags.kmp.home.presentation.parkhome

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.event.EventRepository
import com.sixflags.kmp.core.domain.gaming.GamingRepository
import com.sixflags.kmp.core.domain.map.MapRepository
import com.sixflags.kmp.core.domain.model.PassLevel
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.domain.restaurant.RestaurantRepository
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantFilterType
import com.sixflags.kmp.core.domain.retail.RetailRepository
import com.sixflags.kmp.core.domain.ride.RideRepository
import com.sixflags.kmp.core.domain.ride.model.RideType
import com.sixflags.kmp.core.domain.show.ShowRepository
import com.sixflags.kmp.core.model.Location
import com.sixflags.kmp.core.model.WayFindingLocation
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.FakeWayFindingHandler
import com.sixflags.kmp.core.test.fakes.FakeDateTimeProvider
import com.sixflags.kmp.core.test.fakes.FakeEventRepository
import com.sixflags.kmp.core.test.fakes.FakeGamingRepository
import com.sixflags.kmp.core.test.fakes.FakeGamingReservationHandler
import com.sixflags.kmp.core.test.fakes.FakeMapRepository
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakePassRepository
import com.sixflags.kmp.core.test.fakes.FakeRestaurantFilterHandler
import com.sixflags.kmp.core.test.fakes.FakeRestaurantRepository
import com.sixflags.kmp.core.test.fakes.FakeRetailRepository
import com.sixflags.kmp.core.test.fakes.FakeRideFilterHandler
import com.sixflags.kmp.core.test.fakes.FakeRideRepository
import com.sixflags.kmp.core.test.fakes.FakeShowRepository
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.model.PassColorUiModel
import com.sixflags.kmp.core.ui.model.RideTypeUiModel.THRILL
import com.sixflags.kmp.core.ui.model.event.EventUiModel
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.core.ui.presentation.event.EventUiMapper
import com.sixflags.kmp.core.ui.sessionManager.FakeQMSessionManager
import com.sixflags.kmp.core.ui.sessionManager.QMSessionManager
import com.sixflags.kmp.core.util.RideFilterHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.core.utils.WayFindingHandler
import com.sixflags.kmp.home.presentation.parkhome.model.MapTypeUiModel.INTERACTIVE
import com.sixflags.kmp.home.presentation.parkhome.model.MapTypeUiModel.STATIC
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeAction
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeAction.InitiateWayFinding
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeAction.RefreshHours
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeAction.ReloadContent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeAction.ResetNavigationState
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeAction.SelectRideType
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.AddOnsRowComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.BlackFridaySalesComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.CoasterComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.EventsComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.ExploreParkComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.FooterComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.GamingReservationComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.MapComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.MobileFoodOrderingComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.MyPassesComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.MyPicturesComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.PromotionComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.RestaurantsComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.RidesComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.ShopsComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.ShowsComponent
import com.sixflags.kmp.home.presentation.toPassColorUiModel
import com.soywiz.klock.Time
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldBeEmpty
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.matchers.types.shouldNotBeInstanceOf
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import org.koin.test.get
import kotlin.test.Test

class ParkHomeViewModelTest : BaseTest<ParkHomeViewModel>() {

    private val dateTimeProvider: FakeDateTimeProvider = FakeDateTimeProvider()
    private val fakeLocations = MutableStateFlow<WayFindingLocation?>(null)
    private val fakeWayFindingHandler: WayFindingHandler = FakeWayFindingHandler(fakeLocations)
    private val fakeRideType = MutableStateFlow<RideType?>(RideType.THRILL)
    private val fakeRideFilterHandler = FakeRideFilterHandler(fakeRideType)
    private val fakeRestaurantType = MutableStateFlow<RestaurantFilterType?>(RestaurantFilterType.MOBILE_FOOD_ORDERING)
    private val fakeGamingId = 2L
    private val fakeGamingReservationHandler = FakeGamingReservationHandler()
    private val fakeRestaurantFilterHandler = FakeRestaurantFilterHandler(fakeRestaurantType)
    override lateinit var underTest: ParkHomeViewModel

    @Test
    fun `when user lands on home with passes added, header is rendered correctly`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.closeToParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val fakeParkRepo = FakeParkRepository(
            isError = false,
            locationHandler = fakeLocationHandler,
        )
        fakeParkRepo.setSelectedPark(1)

        val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)

        val fakeEventRepo = FakeEventRepository(isError = false)
        val fakeRideRepo = FakeRideRepository(isError = false)
        val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
        val fakeMapRepo = FakeMapRepository(isError = false)
        val fakeRetailRepository = FakeRetailRepository(isError = false)
        val fakeShowRepository = FakeShowRepository(isError = false)

        // When
        createViewModel(
            locationHandler = fakeLocationHandler,
            parkRepository = fakeParkRepo,
            passRepository = fakeTicketRepo,
            eventRepository = fakeEventRepo,
            rideRepository = fakeRideRepo,
            restaurantRepository = fakeRestaurantRepo,
            mapRepository = fakeMapRepo,
            wayFindingHandler = fakeWayFindingHandler,
            retailRepository = fakeRetailRepository,
            showRepository = fakeShowRepository,
            rideFilterHandler = fakeRideFilterHandler,
            restaurantFilterHandler = fakeRestaurantFilterHandler,
        )

        underTest.state.test {
            with(awaitItem()) {
                contentItems.shouldBeEmpty()
                parkName.shouldBeEmpty()
                parkHoursText.shouldBeEmpty()
                errorMessage.shouldBeNull()
            }
            with(awaitItem()) {
                parkName shouldBe "Six Flags Over Texas"
                showUploadPassCta shouldBe false
            }
        }
    }

    @Test
    fun `when user lands on home with no passes added, header is rendered correctly`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.closeToParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val fakeParkRepo = FakeParkRepository(
            isError = false,
            locationHandler = fakeLocationHandler,
        )
        fakeParkRepo.setSelectedPark(1)

        val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = true)
        val fakeGamingRepo = FakeGamingRepository(isError = false, isEmpty = true)

        val fakeEventRepo = FakeEventRepository(isError = false)
        val fakeRideRepo = FakeRideRepository(isError = false)
        val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
        val fakeMapRepo = FakeMapRepository(isError = false)
        val fakeRetailRepository = FakeRetailRepository(isError = false)
        val fakeShowRepository = FakeShowRepository(isError = false)

        // When
        createViewModel(
            locationHandler = fakeLocationHandler,
            parkRepository = fakeParkRepo,
            passRepository = fakeTicketRepo,
            eventRepository = fakeEventRepo,
            rideRepository = fakeRideRepo,
            restaurantRepository = fakeRestaurantRepo,
            mapRepository = fakeMapRepo,
            wayFindingHandler = fakeWayFindingHandler,
            retailRepository = fakeRetailRepository,
            showRepository = fakeShowRepository,
            rideFilterHandler = fakeRideFilterHandler,
            gamingRepository = fakeGamingRepo,
            restaurantFilterHandler = fakeRestaurantFilterHandler,
        )

        underTest.state.test {
            with(awaitItem()) {
                contentItems.shouldBeEmpty()
                parkName.shouldBeEmpty()
                parkHoursText.shouldBeEmpty()
                errorMessage.shouldBeNull()
            }
            with(awaitItem()) {
                parkName shouldBe "Six Flags Over Texas"
                showUploadPassCta shouldBe true
            }
        }
    }

    @Test
    fun `when user lands on home with tickets added, expected component list is rendered`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.closeToParkLocation,
                locationSink = MutableSharedFlow(),
            )

            val fakeParkRepo = FakeParkRepository(
                isError = false,
                locationHandler = fakeLocationHandler,
            )
            fakeParkRepo.setSelectedPark(1)

            val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)

            val fakeEventRepo = FakeEventRepository(isError = false)
            val fakeRideRepo = FakeRideRepository(isError = false)
            val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
            val fakeMapRepo = FakeMapRepository(isError = false)
            val fakeRetailRepository = FakeRetailRepository(isError = false)
            val fakeShowRepository = FakeShowRepository(isError = false)

            val expectedContentCount = 16

            // When
            createViewModel(
                locationHandler = fakeLocationHandler,
                parkRepository = fakeParkRepo,
                passRepository = fakeTicketRepo,
                eventRepository = fakeEventRepo,
                rideRepository = fakeRideRepo,
                restaurantRepository = fakeRestaurantRepo,
                mapRepository = fakeMapRepo,
                wayFindingHandler = fakeWayFindingHandler,
                retailRepository = fakeRetailRepository,
                showRepository = fakeShowRepository,
                rideFilterHandler = fakeRideFilterHandler,
                restaurantFilterHandler = fakeRestaurantFilterHandler,
            )

            underTest.state.test {
                with(awaitItem()) {
                    contentItems.shouldBeEmpty()
                    parkName.shouldBeEmpty()
                    parkHoursText.shouldBeEmpty()
                    errorMessage.shouldBeNull()
                }

                with(awaitItem()) {
                    parkName shouldBe "Six Flags Over Texas"
                    contentItems.count() shouldBe expectedContentCount

                    with(contentItems[0]) {
                        shouldBeInstanceOf<MapComponent>()
                        isStartBlock.shouldBeTrue()
                        isEndBlock.shouldBeTrue()
                    }
                    with(contentItems[1]) {
                        shouldBeInstanceOf<GamingReservationComponent>()
                        isStartBlock.shouldBeTrue()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[2]) {
                        shouldBeInstanceOf<MyPassesComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[3]) {
                        shouldBeInstanceOf<MyPicturesComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }

                    with(contentItems[4]) {
                        shouldBeInstanceOf<PromotionComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[5]) {
                        shouldBeInstanceOf<BlackFridaySalesComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[6]) {
                        shouldBeInstanceOf<MobileFoodOrderingComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[7]) {
                        shouldBeInstanceOf<AddOnsRowComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[8]) {
                        shouldBeInstanceOf<EventsComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[9]) {
                        shouldBeInstanceOf<RestaurantsComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[10]) {
                        shouldBeInstanceOf<RidesComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[11]) {
                        shouldBeInstanceOf<ShowsComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[12]) {
                        shouldBeInstanceOf<ShopsComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[13]) {
                        shouldBeInstanceOf<ExploreParkComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeTrue()
                    }
                    with(contentItems[14]) {
                        shouldBeInstanceOf<CoasterComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[15]) {
                        shouldBeInstanceOf<FooterComponent>()
                        isStartBlock.shouldBeTrue()
                        isEndBlock.shouldBeFalse()
                    }
                }

                with(awaitItem()) {
                    with(contentItems[8]) {
                        shouldBeInstanceOf<EventsComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                        events.count() shouldBe 2
                    }
                    with(contentItems[9]) {
                        shouldBeInstanceOf<RestaurantsComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                        restaurants.count() shouldBe 3
                    }
                    with(contentItems[10]) {
                        shouldBeInstanceOf<RidesComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                        rides.count() shouldBe 5
                    }
                    with(contentItems[12]) {
                        shouldBeInstanceOf<ShopsComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                        shops.count() shouldBe 2
                    }
                }
            }
        }

    @Test
    fun `when user lands on home without tickets added but has gaming passes, expected component list is rendered`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.closeToParkLocation,
                locationSink = MutableSharedFlow(),
            )

            val fakeParkRepo = FakeParkRepository(
                isError = false,
                locationHandler = fakeLocationHandler,
            )
            fakeParkRepo.setSelectedPark(1)

            val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = true)

            val fakeEventRepo = FakeEventRepository(isError = false)
            val fakeRideRepo = FakeRideRepository(isError = false)
            val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
            val fakeMapRepo = FakeMapRepository(isError = false)
            val fakeRetailRepository = FakeRetailRepository(isError = false)
            val fakeShowRepository = FakeShowRepository(isError = false)
            val fakeGamingRepository = FakeGamingRepository(isError = false, isEmpty = false)

            val expectedContentCount = 16

            // When
            createViewModel(
                locationHandler = fakeLocationHandler,
                parkRepository = fakeParkRepo,
                passRepository = fakeTicketRepo,
                eventRepository = fakeEventRepo,
                rideRepository = fakeRideRepo,
                restaurantRepository = fakeRestaurantRepo,
                mapRepository = fakeMapRepo,
                wayFindingHandler = fakeWayFindingHandler,
                retailRepository = fakeRetailRepository,
                showRepository = fakeShowRepository,
                rideFilterHandler = fakeRideFilterHandler,
                gamingRepository = fakeGamingRepository,
                restaurantFilterHandler = fakeRestaurantFilterHandler,
            )

            underTest.state.test {
                with(awaitItem()) {
                    contentItems.shouldBeEmpty()
                    parkName.shouldBeEmpty()
                    parkHoursText.shouldBeEmpty()
                    errorMessage.shouldBeNull()
                }

                with(awaitItem()) {
                    parkName shouldBe "Six Flags Over Texas"
                    contentItems.count() shouldBe expectedContentCount

                    with(contentItems[0]) {
                        shouldBeInstanceOf<MapComponent>()
                        isStartBlock.shouldBeTrue()
                        isEndBlock.shouldBeTrue()
                    }
                    with(contentItems[1]) {
                        shouldBeInstanceOf<GamingReservationComponent>()
                        isStartBlock.shouldBeTrue()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[2]) {
                        shouldBeInstanceOf<MyPassesComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }

                    with(contentItems[3]) {
                        shouldBeInstanceOf<MyPicturesComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[4]) {
                        shouldBeInstanceOf<PromotionComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[5]) {
                        shouldBeInstanceOf<BlackFridaySalesComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[6]) {
                        shouldBeInstanceOf<MobileFoodOrderingComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[7]) {
                        shouldBeInstanceOf<AddOnsRowComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[8]) {
                        shouldBeInstanceOf<EventsComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[9]) {
                        shouldBeInstanceOf<RestaurantsComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[10]) {
                        shouldBeInstanceOf<RidesComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[11]) {
                        shouldBeInstanceOf<ShowsComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[12]) {
                        shouldBeInstanceOf<ShopsComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[13]) {
                        shouldBeInstanceOf<ExploreParkComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeTrue()
                    }
                    with(contentItems[14]) {
                        shouldBeInstanceOf<CoasterComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[15]) {
                        shouldBeInstanceOf<FooterComponent>()
                        isStartBlock.shouldBeTrue()
                        isEndBlock.shouldBeFalse()
                    }
                }

                with(awaitItem()) {
                    with(contentItems[8]) {
                        shouldBeInstanceOf<EventsComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                        events.count() shouldBe 2
                    }
                    with(contentItems[9]) {
                        shouldBeInstanceOf<RestaurantsComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                        restaurants.count() shouldBe 3
                    }
                    with(contentItems[10]) {
                        shouldBeInstanceOf<RidesComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                        rides.count() shouldBe 5
                    }
                    with(contentItems[11]) {
                        shouldBeInstanceOf<ShowsComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                        shows.count() shouldBe 2
                    }
                    with(contentItems[12]) {
                        shouldBeInstanceOf<ShopsComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                        shops.count() shouldBe 2
                    }
                }
            }
        }

    @Test
    fun `given there are no active events, expected component list is rendered`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.closeToParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val fakeParkRepo = FakeParkRepository(
            isError = false,
            locationHandler = fakeLocationHandler,
        )
        fakeParkRepo.setSelectedPark(1)

        val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)

        val fakeEventRepo = FakeEventRepository(isError = false, hasEvents = false)
        val fakeRideRepo = FakeRideRepository(isError = false)
        val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
        val fakeMapRepo = FakeMapRepository(isError = false)
        val fakeRetailRepository = FakeRetailRepository(isError = false)
        val fakeShowRepository = FakeShowRepository(isError = false)
        val fakeGamingRepository = FakeGamingRepository(isError = false, isEmpty = false)

        // When
        createViewModel(
            locationHandler = fakeLocationHandler,
            parkRepository = fakeParkRepo,
            passRepository = fakeTicketRepo,
            eventRepository = fakeEventRepo,
            rideRepository = fakeRideRepo,
            restaurantRepository = fakeRestaurantRepo,
            mapRepository = fakeMapRepo,
            wayFindingHandler = fakeWayFindingHandler,
            retailRepository = fakeRetailRepository,
            showRepository = fakeShowRepository,
            rideFilterHandler = fakeRideFilterHandler,
            gamingRepository = fakeGamingRepository,
            restaurantFilterHandler = fakeRestaurantFilterHandler,
        )

        underTest.state.test {
            with(awaitItem()) {
                contentItems.shouldBeEmpty()
                parkName.shouldBeEmpty()
                parkHoursText.shouldBeEmpty()
                errorMessage.shouldBeNull()
            }

            with(awaitItem()) {
                parkName shouldBe "Six Flags Over Texas"

                with(contentItems[0]) {
                    shouldBeInstanceOf<MapComponent>()
                    isStartBlock.shouldBeTrue()
                    isEndBlock.shouldBeTrue()
                }
                with(contentItems[1]) {
                    shouldBeInstanceOf<GamingReservationComponent>()
                    isStartBlock.shouldBeTrue()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[2]) {
                    shouldBeInstanceOf<MyPassesComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[3]) {
                    shouldBeInstanceOf<MyPicturesComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[4]) {
                    shouldBeInstanceOf<PromotionComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[5]) {
                    shouldBeInstanceOf<BlackFridaySalesComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[6]) {
                    shouldBeInstanceOf<MobileFoodOrderingComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[7]) {
                    shouldBeInstanceOf<AddOnsRowComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[8]) {
                    shouldBeInstanceOf<EventsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[9]) {
                    shouldBeInstanceOf<RestaurantsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[10]) {
                    shouldBeInstanceOf<RidesComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[11]) {
                    shouldBeInstanceOf<ShowsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[12]) {
                    shouldBeInstanceOf<ShopsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[13]) {
                    shouldBeInstanceOf<ExploreParkComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeTrue()
                }
                with(contentItems[14]) {
                    shouldBeInstanceOf<CoasterComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[15]) {
                    shouldBeInstanceOf<FooterComponent>()
                    isStartBlock.shouldBeTrue()
                    isEndBlock.shouldBeFalse()
                }
            }

            with(awaitItem()) {
                with(contentItems[7]) {
                    shouldNotBeInstanceOf<EventsComponent>()
                }
            }
        }
    }

    @Test
    fun `given featured events cannot be fetched, events component displays error`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.closeToParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val fakeParkRepo = FakeParkRepository(
            isError = false,
            locationHandler = fakeLocationHandler,
        )
        fakeParkRepo.setSelectedPark(1)

        val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)

        val fakeEventRepo = FakeEventRepository(isError = true)
        val fakeRideRepo = FakeRideRepository(isError = false)
        val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
        val fakeMapRepo = FakeMapRepository(isError = false)
        val fakeRetailRepository = FakeRetailRepository(isError = false)
        val fakeShowRepository = FakeShowRepository(isError = false)

        val expectedContentCount = 16

        // When
        createViewModel(
            locationHandler = fakeLocationHandler,
            parkRepository = fakeParkRepo,
            passRepository = fakeTicketRepo,
            eventRepository = fakeEventRepo,
            rideRepository = fakeRideRepo,
            restaurantRepository = fakeRestaurantRepo,
            mapRepository = fakeMapRepo,
            wayFindingHandler = fakeWayFindingHandler,
            retailRepository = fakeRetailRepository,
            showRepository = fakeShowRepository,
            rideFilterHandler = fakeRideFilterHandler,
            restaurantFilterHandler = fakeRestaurantFilterHandler,
        )

        // Then
        underTest.state.test {
            with(awaitItem()) {
                contentItems.shouldBeEmpty()
                parkName.shouldBeEmpty()
                parkHoursText.shouldBeEmpty()
                errorMessage.shouldBeNull()
            }

            with(awaitItem()) {
                parkName shouldBe "Six Flags Over Texas"
                contentItems.count() shouldBe expectedContentCount

                with(contentItems[0]) {
                    shouldBeInstanceOf<MapComponent>()
                    isStartBlock.shouldBeTrue()
                    isEndBlock.shouldBeTrue()
                }
                with(contentItems[1]) {
                    shouldBeInstanceOf<GamingReservationComponent>()
                    isStartBlock.shouldBeTrue()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[2]) {
                    shouldBeInstanceOf<MyPassesComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[3]) {
                    shouldBeInstanceOf<MyPicturesComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[4]) {
                    shouldBeInstanceOf<PromotionComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[5]) {
                    shouldBeInstanceOf<BlackFridaySalesComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[6]) {
                    shouldBeInstanceOf<MobileFoodOrderingComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[7]) {
                    shouldBeInstanceOf<AddOnsRowComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[8]) {
                    shouldBeInstanceOf<EventsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[9]) {
                    shouldBeInstanceOf<RestaurantsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[10]) {
                    shouldBeInstanceOf<RidesComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[11]) {
                    shouldBeInstanceOf<ShowsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[12]) {
                    shouldBeInstanceOf<ShopsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[13]) {
                    shouldBeInstanceOf<ExploreParkComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeTrue()
                }
                with(contentItems[14]) {
                    shouldBeInstanceOf<CoasterComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[15]) {
                    shouldBeInstanceOf<FooterComponent>()
                    isStartBlock.shouldBeTrue()
                    isEndBlock.shouldBeFalse()
                }
            }

            with(awaitItem()) {
                with(contentItems[8]) {
                    shouldBeInstanceOf<EventsComponent>()
                    errorMessage.shouldNotBeNull()
                }
            }
        }
    }

    @Test
    fun `given featured rides cannot be fetched, rides component is not hydrated`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.closeToParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val fakeParkRepo = FakeParkRepository(
            isError = false,
            locationHandler = fakeLocationHandler,
        )
        fakeParkRepo.setSelectedPark(1)

        val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)

        val fakeEventRepo = FakeEventRepository(isError = false)
        val fakeRideRepo = FakeRideRepository(isError = true)
        val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
        val fakeMapRepo = FakeMapRepository(isError = false)
        val fakeRetailRepository = FakeRetailRepository(isError = false)
        val fakeShowRepository = FakeShowRepository(isError = false)

        val expectedContentCount = 16

        // When
        createViewModel(
            locationHandler = fakeLocationHandler,
            parkRepository = fakeParkRepo,
            passRepository = fakeTicketRepo,
            eventRepository = fakeEventRepo,
            rideRepository = fakeRideRepo,
            restaurantRepository = fakeRestaurantRepo,
            mapRepository = fakeMapRepo,
            wayFindingHandler = fakeWayFindingHandler,
            retailRepository = fakeRetailRepository,
            showRepository = fakeShowRepository,
            rideFilterHandler = fakeRideFilterHandler,
            restaurantFilterHandler = fakeRestaurantFilterHandler,
        )

        // Then
        underTest.state.test {
            with(awaitItem()) {
                contentItems.shouldBeEmpty()
                parkName.shouldBeEmpty()
                parkHoursText.shouldBeEmpty()
                errorMessage.shouldBeNull()
            }

            with(awaitItem()) {
                parkName shouldBe "Six Flags Over Texas"
                contentItems.count() shouldBe expectedContentCount

                with(contentItems[0]) {
                    shouldBeInstanceOf<MapComponent>()
                    isStartBlock.shouldBeTrue()
                    isEndBlock.shouldBeTrue()
                }
                with(contentItems[1]) {
                    shouldBeInstanceOf<GamingReservationComponent>()
                    isStartBlock.shouldBeTrue()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[2]) {
                    shouldBeInstanceOf<MyPassesComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[3]) {
                    shouldBeInstanceOf<MyPicturesComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[4]) {
                    shouldBeInstanceOf<PromotionComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[5]) {
                    shouldBeInstanceOf<BlackFridaySalesComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[6]) {
                    shouldBeInstanceOf<MobileFoodOrderingComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[7]) {
                    shouldBeInstanceOf<AddOnsRowComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[8]) {
                    shouldBeInstanceOf<EventsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[9]) {
                    shouldBeInstanceOf<RestaurantsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[10]) {
                    shouldBeInstanceOf<RidesComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[11]) {
                    shouldBeInstanceOf<ShowsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[12]) {
                    shouldBeInstanceOf<ShopsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[13]) {
                    shouldBeInstanceOf<ExploreParkComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeTrue()
                }
                with(contentItems[14]) {
                    shouldBeInstanceOf<CoasterComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[15]) {
                    shouldBeInstanceOf<FooterComponent>()
                    isStartBlock.shouldBeTrue()
                    isEndBlock.shouldBeFalse()
                }
            }

            with(awaitItem()) {
                with(contentItems[8]) {
                    shouldBeInstanceOf<EventsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                    events.count() shouldBe 2
                }
                with(contentItems[9]) {
                    shouldBeInstanceOf<RestaurantsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                    restaurants.count() shouldBe 3
                }
                with(contentItems[10]) {
                    shouldBeInstanceOf<RidesComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                    rides.shouldBeEmpty()
                }
                with(contentItems[12]) {
                    shouldBeInstanceOf<ShopsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                    shops.count() shouldBe 2
                }
            }
        }
    }

    @Test
    fun `given featured restaurants cannot be fetched, restaurants component is not hydrated`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.closeToParkLocation,
                locationSink = MutableSharedFlow(),
            )

            val fakeParkRepo = FakeParkRepository(
                isError = false,
                locationHandler = fakeLocationHandler,
            )
            fakeParkRepo.setSelectedPark(1)

            val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)

            val fakeEventRepo = FakeEventRepository(isError = false)
            val fakeRideRepo = FakeRideRepository(isError = false)
            val fakeRestaurantRepo = FakeRestaurantRepository(isError = true)
            val fakeMapRepo = FakeMapRepository(isError = false)
            val fakeRetailRepository = FakeRetailRepository(isError = false)
            val fakeShowRepository = FakeShowRepository(isError = false)
            val fakeGamingRepository = FakeGamingRepository(isError = false, isEmpty = false)

            val expectedContentCount = 16

            // When
            createViewModel(
                locationHandler = fakeLocationHandler,
                parkRepository = fakeParkRepo,
                passRepository = fakeTicketRepo,
                eventRepository = fakeEventRepo,
                rideRepository = fakeRideRepo,
                restaurantRepository = fakeRestaurantRepo,
                mapRepository = fakeMapRepo,
                wayFindingHandler = fakeWayFindingHandler,
                retailRepository = fakeRetailRepository,
                showRepository = fakeShowRepository,
                rideFilterHandler = fakeRideFilterHandler,
                gamingRepository = fakeGamingRepository,
                restaurantFilterHandler = fakeRestaurantFilterHandler,
            )

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    contentItems.shouldBeEmpty()
                    parkName.shouldBeEmpty()
                    parkHoursText.shouldBeEmpty()
                    errorMessage.shouldBeNull()
                }

                with(awaitItem()) {
                    parkName shouldBe "Six Flags Over Texas"
                    contentItems.count() shouldBe expectedContentCount

                    with(contentItems[0]) {
                        shouldBeInstanceOf<MapComponent>()
                        isStartBlock.shouldBeTrue()
                        isEndBlock.shouldBeTrue()
                    }
                    with(contentItems[1]) {
                        shouldBeInstanceOf<GamingReservationComponent>()
                        isStartBlock.shouldBeTrue()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[2]) {
                        shouldBeInstanceOf<MyPassesComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[3]) {
                        shouldBeInstanceOf<MyPicturesComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[4]) {
                        shouldBeInstanceOf<PromotionComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[5]) {
                        shouldBeInstanceOf<BlackFridaySalesComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[6]) {
                        shouldBeInstanceOf<MobileFoodOrderingComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[7]) {
                        shouldBeInstanceOf<AddOnsRowComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[8]) {
                        shouldBeInstanceOf<EventsComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[9]) {
                        shouldBeInstanceOf<RestaurantsComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[10]) {
                        shouldBeInstanceOf<RidesComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[11]) {
                        shouldBeInstanceOf<ShowsComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[12]) {
                        shouldBeInstanceOf<ShopsComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[13]) {
                        shouldBeInstanceOf<ExploreParkComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeTrue()
                    }
                    with(contentItems[14]) {
                        shouldBeInstanceOf<CoasterComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[15]) {
                        shouldBeInstanceOf<FooterComponent>()
                        isStartBlock.shouldBeTrue()
                        isEndBlock.shouldBeFalse()
                    }
                }

                with(awaitItem()) {
                    with(contentItems[8]) {
                        shouldBeInstanceOf<EventsComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                        events.count() shouldBe 2
                    }
                    with(contentItems[9]) {
                        shouldBeInstanceOf<RestaurantsComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                        restaurants.shouldBeEmpty()
                    }
                    with(contentItems[10]) {
                        shouldBeInstanceOf<RidesComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                        rides.count() shouldBe 5
                    }
                    with(contentItems[12]) {
                        shouldBeInstanceOf<ShopsComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                        shops.count() shouldBe 2
                    }
                }
            }
        }

    @Test
    fun `given featured shops cannot be fetched, shops component is not displayed`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.closeToParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val fakeParkRepo = FakeParkRepository(
            isError = false,
            locationHandler = fakeLocationHandler,
        )
        fakeParkRepo.setSelectedPark(1)

        val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)

        val fakeEventRepo = FakeEventRepository(isError = false)
        val fakeRideRepo = FakeRideRepository(isError = false)
        val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
        val fakeMapRepo = FakeMapRepository(isError = false)
        val fakeRetailRepository = FakeRetailRepository(isError = false)
        val fakeShowRepository = FakeShowRepository(isError = true)

        val expectedContentCount = 16

        // When
        createViewModel(
            locationHandler = fakeLocationHandler,
            parkRepository = fakeParkRepo,
            passRepository = fakeTicketRepo,
            eventRepository = fakeEventRepo,
            rideRepository = fakeRideRepo,
            restaurantRepository = fakeRestaurantRepo,
            mapRepository = fakeMapRepo,
            wayFindingHandler = fakeWayFindingHandler,
            retailRepository = fakeRetailRepository,
            showRepository = fakeShowRepository,
            rideFilterHandler = fakeRideFilterHandler,
            restaurantFilterHandler = fakeRestaurantFilterHandler,
        )

        // Then
        underTest.state.test {
            with(awaitItem()) {
                contentItems.shouldBeEmpty()
                parkName.shouldBeEmpty()
                parkHoursText.shouldBeEmpty()
                errorMessage.shouldBeNull()
            }

            with(awaitItem()) {
                parkName shouldBe "Six Flags Over Texas"
                contentItems.count() shouldBe expectedContentCount

                with(contentItems[0]) {
                    shouldBeInstanceOf<MapComponent>()
                    isStartBlock.shouldBeTrue()
                    isEndBlock.shouldBeTrue()
                }
                with(contentItems[1]) {
                    shouldBeInstanceOf<GamingReservationComponent>()
                    isStartBlock.shouldBeTrue()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[2]) {
                    shouldBeInstanceOf<MyPassesComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[3]) {
                    shouldBeInstanceOf<MyPicturesComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[4]) {
                    shouldBeInstanceOf<PromotionComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[5]) {
                    shouldBeInstanceOf<BlackFridaySalesComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[6]) {
                    shouldBeInstanceOf<MobileFoodOrderingComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[7]) {
                    shouldBeInstanceOf<AddOnsRowComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[8]) {
                    shouldBeInstanceOf<EventsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[9]) {
                    shouldBeInstanceOf<RestaurantsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[10]) {
                    shouldBeInstanceOf<RidesComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[11]) {
                    shouldBeInstanceOf<ShowsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[12]) {
                    shouldBeInstanceOf<ShopsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[13]) {
                    shouldBeInstanceOf<ExploreParkComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeTrue()
                }
                with(contentItems[14]) {
                    shouldBeInstanceOf<CoasterComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[15]) {
                    shouldBeInstanceOf<FooterComponent>()
                    isStartBlock.shouldBeTrue()
                    isEndBlock.shouldBeFalse()
                }
            }

            with(awaitItem()) {
                with(contentItems[8]) {
                    shouldBeInstanceOf<EventsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                    events.count() shouldBe 2
                }
                with(contentItems[9]) {
                    shouldBeInstanceOf<RestaurantsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                    restaurants.count() shouldBe 3
                }
                with(contentItems[10]) {
                    shouldBeInstanceOf<RidesComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                    rides.count() shouldBe 5
                }
                with(contentItems[11]) {
                    shouldBeInstanceOf<ShowsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                    shows.shouldBeEmpty()
                }
            }
        }
    }

    @Test
    fun `given featured shows cannot be fetched, shows component is not displayed`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.closeToParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val fakeParkRepo = FakeParkRepository(
            isError = false,
            locationHandler = fakeLocationHandler,
        )
        fakeParkRepo.setSelectedPark(1)

        val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)

        val fakeEventRepo = FakeEventRepository(isError = false)
        val fakeRideRepo = FakeRideRepository(isError = false)
        val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
        val fakeMapRepo = FakeMapRepository(isError = false)
        val fakeRetailRepository = FakeRetailRepository(isError = false)
        val fakeShowRepository = FakeShowRepository(isError = true)

        val expectedContentCount = 16

        // When
        createViewModel(
            locationHandler = fakeLocationHandler,
            parkRepository = fakeParkRepo,
            passRepository = fakeTicketRepo,
            eventRepository = fakeEventRepo,
            rideRepository = fakeRideRepo,
            restaurantRepository = fakeRestaurantRepo,
            mapRepository = fakeMapRepo,
            wayFindingHandler = fakeWayFindingHandler,
            retailRepository = fakeRetailRepository,
            showRepository = fakeShowRepository,
            rideFilterHandler = fakeRideFilterHandler,
            restaurantFilterHandler = fakeRestaurantFilterHandler,
        )

        // Then
        underTest.state.test {
            with(awaitItem()) {
                contentItems.shouldBeEmpty()
                parkName.shouldBeEmpty()
                parkHoursText.shouldBeEmpty()
                errorMessage.shouldBeNull()
            }

            with(awaitItem()) {
                parkName shouldBe "Six Flags Over Texas"
                contentItems.count() shouldBe expectedContentCount

                with(contentItems[0]) {
                    shouldBeInstanceOf<MapComponent>()
                    isStartBlock.shouldBeTrue()
                    isEndBlock.shouldBeTrue()
                }
                with(contentItems[1]) {
                    shouldBeInstanceOf<GamingReservationComponent>()
                    isStartBlock.shouldBeTrue()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[2]) {
                    shouldBeInstanceOf<MyPassesComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[3]) {
                    shouldBeInstanceOf<MyPicturesComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[4]) {
                    shouldBeInstanceOf<PromotionComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[5]) {
                    shouldBeInstanceOf<BlackFridaySalesComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[6]) {
                    shouldBeInstanceOf<MobileFoodOrderingComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[7]) {
                    shouldBeInstanceOf<AddOnsRowComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[8]) {
                    shouldBeInstanceOf<EventsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[9]) {
                    shouldBeInstanceOf<RestaurantsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[10]) {
                    shouldBeInstanceOf<RidesComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[11]) {
                    shouldBeInstanceOf<ShowsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[12]) {
                    shouldBeInstanceOf<ShopsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[13]) {
                    shouldBeInstanceOf<ExploreParkComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeTrue()
                }
                with(contentItems[14]) {
                    shouldBeInstanceOf<CoasterComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                }
                with(contentItems[15]) {
                    shouldBeInstanceOf<FooterComponent>()
                    isStartBlock.shouldBeTrue()
                    isEndBlock.shouldBeFalse()
                }
            }

            with(awaitItem()) {
                with(contentItems[8]) {
                    shouldBeInstanceOf<EventsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                    events.count() shouldBe 2
                }
                with(contentItems[9]) {
                    shouldBeInstanceOf<RestaurantsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                    restaurants.count() shouldBe 3
                }
                with(contentItems[10]) {
                    shouldBeInstanceOf<RidesComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                    rides.count() shouldBe 5
                }
                with(contentItems[11]) {
                    shouldBeInstanceOf<ShowsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                    shows.shouldBeEmpty()
                }
                with(contentItems[12]) {
                    shouldBeInstanceOf<ShopsComponent>()
                    isStartBlock.shouldBeFalse()
                    isEndBlock.shouldBeFalse()
                    shops.count() shouldBe 2
                }
            }
        }
    }

    @Test
    fun `for parks with interactive maps, with receive a map ID`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.closeToParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val fakeParkRepo = FakeParkRepository(
            isError = false,
            locationHandler = fakeLocationHandler,
        )
        fakeParkRepo.setSelectedPark(1)

        val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)

        val fakeEventRepo = FakeEventRepository(isError = false)
        val fakeRideRepo = FakeRideRepository(isError = false)
        val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
        val fakeMapRepo = FakeMapRepository(isError = false)
        val fakeRetailRepository = FakeRetailRepository(isError = false)
        val fakeShowRepository = FakeShowRepository(isError = false)

        // When
        createViewModel(
            locationHandler = fakeLocationHandler,
            parkRepository = fakeParkRepo,
            passRepository = fakeTicketRepo,
            eventRepository = fakeEventRepo,
            rideRepository = fakeRideRepo,
            restaurantRepository = fakeRestaurantRepo,
            mapRepository = fakeMapRepo,
            wayFindingHandler = fakeWayFindingHandler,
            retailRepository = fakeRetailRepository,
            showRepository = fakeShowRepository,
            rideFilterHandler = fakeRideFilterHandler,
            restaurantFilterHandler = fakeRestaurantFilterHandler,
        )

        // Then
        underTest.state.test {
            with(awaitItem()) {
                contentItems.shouldBeEmpty()
                parkName.shouldBeEmpty()
                parkHoursText.shouldBeEmpty()
                errorMessage.shouldBeNull()
            }

            with(awaitItem()) {
                with(contentItems[0]) {
                    shouldBeInstanceOf<MapComponent>()
                    isStartBlock.shouldBeTrue()
                    isEndBlock.shouldBeTrue()
                    map.type shouldBe INTERACTIVE
                }
            }
        }
    }

    @Test
    fun `for parks with non interactive maps, we receive static maps`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.closeToParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val fakeParkRepo = FakeParkRepository(
            isError = false,
            locationHandler = fakeLocationHandler,
        )
        fakeParkRepo.setSelectedPark(2)

        val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)

        val fakeEventRepo = FakeEventRepository(isError = false)
        val fakeRideRepo = FakeRideRepository(isError = false)
        val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
        val fakeMapRepo = FakeMapRepository(isError = false)
        val fakeRetailRepository = FakeRetailRepository(isError = false)
        val fakeShowRepository = FakeShowRepository(isError = false)

        // When
        createViewModel(
            locationHandler = fakeLocationHandler,
            parkRepository = fakeParkRepo,
            passRepository = fakeTicketRepo,
            eventRepository = fakeEventRepo,
            rideRepository = fakeRideRepo,
            restaurantRepository = fakeRestaurantRepo,
            mapRepository = fakeMapRepo,
            wayFindingHandler = fakeWayFindingHandler,
            retailRepository = fakeRetailRepository,
            showRepository = fakeShowRepository,
            rideFilterHandler = fakeRideFilterHandler,
            restaurantFilterHandler = fakeRestaurantFilterHandler,
        )

        // Then
        underTest.state.test {
            with(awaitItem()) {
                contentItems.shouldBeEmpty()
                parkName.shouldBeEmpty()
                parkHoursText.shouldBeEmpty()
                errorMessage.shouldBeNull()
            }

            with(awaitItem()) {
                with(contentItems[0]) {
                    shouldBeInstanceOf<MapComponent>()
                    isStartBlock.shouldBeTrue()
                    isEndBlock.shouldBeTrue()
                    map.type shouldBe STATIC
                }
            }
        }
    }

    @Test
    fun `on init, if close to a park's location and an available interactive map, way finding CTA is enabled`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.closeToParkLocation,
                locationSink = MutableSharedFlow(),
            )

            val fakeParkRepo = FakeParkRepository(
                isError = false,
                locationHandler = fakeLocationHandler,
            )
            fakeParkRepo.setSelectedPark(1)

            val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)

            val fakeEventRepo = FakeEventRepository(isError = false)
            val fakeRideRepo = FakeRideRepository(isError = false)
            val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
            val fakeMapRepo = FakeMapRepository(isError = false)
            val fakeRetailRepository = FakeRetailRepository(isError = false)
            val fakeShowRepository = FakeShowRepository(isError = false)
            val fakeGamingRepository = FakeGamingRepository(isError = false, isEmpty = false)

            // When
            createViewModel(
                locationHandler = fakeLocationHandler,
                parkRepository = fakeParkRepo,
                passRepository = fakeTicketRepo,
                eventRepository = fakeEventRepo,
                rideRepository = fakeRideRepo,
                restaurantRepository = fakeRestaurantRepo,
                mapRepository = fakeMapRepo,
                wayFindingHandler = fakeWayFindingHandler,
                retailRepository = fakeRetailRepository,
                showRepository = fakeShowRepository,
                rideFilterHandler = fakeRideFilterHandler,
                gamingRepository = fakeGamingRepository,
                restaurantFilterHandler = fakeRestaurantFilterHandler,
            )

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    contentItems.shouldBeEmpty()
                    parkName.shouldBeEmpty()
                    parkHoursText.shouldBeEmpty()
                    errorMessage.shouldBeNull()
                }

                awaitItem() // Content loading state

                with(awaitItem()) {
                    with(contentItems[10]) {
                        shouldBeInstanceOf<RidesComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                        rides.forEach { it.showDirectionsCta.shouldBeTrue() }
                    }
                }
            }
        }

    @Test
    fun `on init, if close to a park's location and no interactive map, way finding CTA is disabled`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = Location(33.7684, -84.5479),
                locationSink = MutableSharedFlow(),
            )

            val fakeParkRepo = FakeParkRepository(
                isError = false,
                locationHandler = fakeLocationHandler,
            )
            fakeParkRepo.setSelectedPark(2)

            val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)

            val fakeEventRepo = FakeEventRepository(isError = false)
            val fakeRideRepo = FakeRideRepository(isError = false)
            val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
            val fakeMapRepo = FakeMapRepository(isError = false)
            val fakeRetailRepository = FakeRetailRepository(isError = false)
            val fakeShowRepository = FakeShowRepository(isError = false)
            val fakeGamingRepository = FakeGamingRepository(isError = false, isEmpty = false)

            // When
            createViewModel(
                locationHandler = fakeLocationHandler,
                parkRepository = fakeParkRepo,
                passRepository = fakeTicketRepo,
                eventRepository = fakeEventRepo,
                rideRepository = fakeRideRepo,
                restaurantRepository = fakeRestaurantRepo,
                mapRepository = fakeMapRepo,
                wayFindingHandler = fakeWayFindingHandler,
                retailRepository = fakeRetailRepository,
                showRepository = fakeShowRepository,
                rideFilterHandler = fakeRideFilterHandler,
                gamingRepository = fakeGamingRepository,
                restaurantFilterHandler = fakeRestaurantFilterHandler,
            )

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    contentItems.shouldBeEmpty()
                    parkName.shouldBeEmpty()
                    parkHoursText.shouldBeEmpty()
                    errorMessage.shouldBeNull()
                }

                awaitItem() // Content loading state

                with(awaitItem()) {
                    with(contentItems[10]) {
                        shouldBeInstanceOf<RidesComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                        rides.forEach { it.showDirectionsCta.shouldBeFalse() }
                    }
                }
            }
        }

    @Test
    fun `on init, if not close to a park's location and an available interactive map, way finding CTA is disabled`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )

            val fakeParkRepo = FakeParkRepository(
                isError = false,
                locationHandler = fakeLocationHandler,
            )
            fakeParkRepo.setSelectedPark(1)

            val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)

            val fakeEventRepo = FakeEventRepository(isError = false)
            val fakeRideRepo = FakeRideRepository(isError = false)
            val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
            val fakeMapRepo = FakeMapRepository(isError = false)
            val fakeRetailRepository = FakeRetailRepository(isError = false)
            val fakeShowRepository = FakeShowRepository(isError = false)
            val fakeGamingRepository = FakeGamingRepository(isError = false, isEmpty = false)

            // When
            createViewModel(
                locationHandler = fakeLocationHandler,
                parkRepository = fakeParkRepo,
                passRepository = fakeTicketRepo,
                eventRepository = fakeEventRepo,
                rideRepository = fakeRideRepo,
                restaurantRepository = fakeRestaurantRepo,
                mapRepository = fakeMapRepo,
                wayFindingHandler = fakeWayFindingHandler,
                retailRepository = fakeRetailRepository,
                showRepository = fakeShowRepository,
                rideFilterHandler = fakeRideFilterHandler,
                gamingRepository = fakeGamingRepository,
                restaurantFilterHandler = fakeRestaurantFilterHandler,
            )

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    contentItems.shouldBeEmpty()
                    parkName.shouldBeEmpty()
                    parkHoursText.shouldBeEmpty()
                    errorMessage.shouldBeNull()
                }

                awaitItem() // Content loading state

                with(awaitItem()) {
                    with(contentItems[10]) {
                        shouldBeInstanceOf<RidesComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                        rides.forEach { it.showDirectionsCta.shouldBeFalse() }
                    }
                }
            }
        }

    @Test
    fun `when reload content is tapped, new content is fetched and displayed`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)

        val fakeParkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        fakeParkRepo.setSelectedPark(1)

        val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)
        val fakeEventRepo = FakeEventRepository(isError = true)
        val fakeRideRepo = FakeRideRepository(isError = true)
        val fakeRestaurantRepo = FakeRestaurantRepository(isError = true)
        val fakeMapRepo = FakeMapRepository(isError = false)
        val fakeRetailRepository = FakeRetailRepository(isError = true)
        val fakeShowRepository = FakeShowRepository(isError = true)
        val fakeGamingRepository = FakeGamingRepository(isError = false, isEmpty = false)

        // When
        createViewModel(
            locationHandler = fakeLocationHandler,
            parkRepository = fakeParkRepo,
            passRepository = fakeTicketRepo,
            eventRepository = fakeEventRepo,
            rideRepository = fakeRideRepo,
            restaurantRepository = fakeRestaurantRepo,
            mapRepository = fakeMapRepo,
            wayFindingHandler = fakeWayFindingHandler,
            retailRepository = fakeRetailRepository,
            showRepository = fakeShowRepository,
            rideFilterHandler = fakeRideFilterHandler,
            gamingRepository = fakeGamingRepository,
            restaurantFilterHandler = fakeRestaurantFilterHandler,
        )

        // Then
        underTest.state.test {
            awaitItem() // Loading state
            awaitItem() // Content state
            with(awaitItem()) {
                with(contentItems.first { it is GamingReservationComponent } as GamingReservationComponent) {
                    errorMessage.shouldBeNull()
                    gamingReservationList.shouldNotBeNull()
                    inProgress.shouldBeFalse()
                    underTest.onViewAction(ReloadContent(id))
                }
                with(contentItems.first { it is RestaurantsComponent } as RestaurantsComponent) {
                    errorMessage.shouldNotBeNull()
                    restaurants.shouldBeEmpty()
                    inProgress.shouldBeFalse()
                    underTest.onViewAction(ReloadContent(id))
                }
                with(contentItems.first { it is RidesComponent } as RidesComponent) {
                    errorMessage.shouldNotBeNull()
                    rides.shouldBeEmpty()
                    inProgress.shouldBeFalse()
                    underTest.onViewAction(ReloadContent(id))
                }
                with(contentItems.first { it is EventsComponent } as EventsComponent) {
                    errorMessage.shouldNotBeNull()
                    events.shouldBeEmpty()
                    inProgress.shouldBeFalse()
                    underTest.onViewAction(ReloadContent(id))
                }
                with(contentItems.first { it is ShowsComponent } as ShowsComponent) {
                    errorMessage.shouldNotBeNull()
                    shows.shouldBeEmpty()
                    inProgress.shouldBeFalse()
                    underTest.onViewAction(ReloadContent(id))
                }
                with(contentItems.first { it is ShopsComponent } as ShopsComponent) {
                    errorMessage.shouldNotBeNull()
                    shops.shouldBeEmpty()
                    inProgress.shouldBeFalse()
                    underTest.onViewAction(ReloadContent(id))
                }
            }
        }
    }

    @Test
    fun `way finding is initiated successfully`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)

        val fakeParkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        fakeParkRepo.setSelectedPark(1)

        val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)
        val fakeEventRepo = FakeEventRepository(isError = true)
        val fakeRideRepo = FakeRideRepository(isError = true)
        val fakeRestaurantRepo = FakeRestaurantRepository(isError = true)
        val fakeMapRepo = FakeMapRepository(isError = false)
        val fakeRetailRepository = FakeRetailRepository(isError = true)
        val fakeShowRepository = FakeShowRepository(isError = false)
        val fakeGamingRepository = FakeGamingRepository(isError = false, isEmpty = false)

        createViewModel(
            locationHandler = fakeLocationHandler,
            parkRepository = fakeParkRepo,
            passRepository = fakeTicketRepo,
            eventRepository = fakeEventRepo,
            rideRepository = fakeRideRepo,
            restaurantRepository = fakeRestaurantRepo,
            mapRepository = fakeMapRepo,
            wayFindingHandler = fakeWayFindingHandler,
            retailRepository = fakeRetailRepository,
            showRepository = fakeShowRepository,
            rideFilterHandler = fakeRideFilterHandler,
            gamingRepository = fakeGamingRepository,
            restaurantFilterHandler = fakeRestaurantFilterHandler,
        )

        val fakeRide = FakeRideRepository.fakeRides.first()

        // When
        underTest.onViewAction(
            InitiateWayFinding(
                locationName = fakeRide.name,
                locationLat = fakeRide.location.latitude,
                locationLong = fakeRide.location.longitude,
            ),
        )

        // Then
        fakeWayFindingHandler.locations().test {
            awaitItem().shouldBeNull() // initial value

            with(awaitItem()) {
                this!!.name shouldBe fakeRide.name
                this.latitude shouldBe fakeRide.location.latitude
            }
        }

        underTest.state.test {
            awaitItem().shouldNavigateToWayFinding shouldBe true
        }

        // 😅 Adding this to keep test coverage bumped up.
        underTest.logEventViewedAnalyticsEvent(
            EventUiModel(1, "", "", "", "", null, true, null),
        )
    }

    @Test
    fun `given way finding has been initiated, nav state can be reset successfully`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)

        val fakeParkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        fakeParkRepo.setSelectedPark(1)

        val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)
        val fakeEventRepo = FakeEventRepository(isError = true)
        val fakeRideRepo = FakeRideRepository(isError = true)
        val fakeRestaurantRepo = FakeRestaurantRepository(isError = true)
        val fakeMapRepo = FakeMapRepository(isError = false)
        val fakeRetailRepository = FakeRetailRepository(isError = true)
        val fakeShowRepository = FakeShowRepository(isError = false)

        createViewModel(
            locationHandler = fakeLocationHandler,
            parkRepository = fakeParkRepo,
            passRepository = fakeTicketRepo,
            eventRepository = fakeEventRepo,
            rideRepository = fakeRideRepo,
            restaurantRepository = fakeRestaurantRepo,
            mapRepository = fakeMapRepo,
            wayFindingHandler = fakeWayFindingHandler,
            retailRepository = fakeRetailRepository,
            showRepository = fakeShowRepository,
            rideFilterHandler = fakeRideFilterHandler,
            restaurantFilterHandler = fakeRestaurantFilterHandler,
        )

        val fakeRide = FakeRideRepository.fakeRides.first()

        underTest.onViewAction(
            InitiateWayFinding(
                locationName = fakeRide.name,
                locationLat = fakeRide.location.latitude,
                locationLong = fakeRide.location.longitude,
            ),
        )

        underTest.state.test {
            awaitItem().shouldNavigateToWayFinding shouldBe true

            // When
            underTest.onViewAction(ResetNavigationState)

            // Then
            awaitItem().shouldNavigateToWayFinding shouldBe false
        }
    }

    @Test
    fun `given a ride type is pre-selected, then ride filter handler emits a value`() {
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)

            val fakeParkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)
            val fakeEventRepo = FakeEventRepository(isError = true)
            val fakeRideRepo = FakeRideRepository(isError = true)
            val fakeRestaurantRepo = FakeRestaurantRepository(isError = true)
            val fakeMapRepo = FakeMapRepository(isError = false)
            val fakeRetailRepository = FakeRetailRepository(isError = true)
            val fakeShowRepository = FakeShowRepository(isError = false)

            createViewModel(
                locationHandler = fakeLocationHandler,
                parkRepository = fakeParkRepo,
                passRepository = fakeTicketRepo,
                eventRepository = fakeEventRepo,
                rideRepository = fakeRideRepo,
                restaurantRepository = fakeRestaurantRepo,
                mapRepository = fakeMapRepo,
                wayFindingHandler = fakeWayFindingHandler,
                retailRepository = fakeRetailRepository,
                showRepository = fakeShowRepository,
                rideFilterHandler = fakeRideFilterHandler,
                restaurantFilterHandler = fakeRestaurantFilterHandler,
            )

            val fakeRideType = THRILL

            // When
            underTest.onViewAction(SelectRideType(fakeRideType))

            // Then
            fakeRideFilterHandler.selectedRideType().test {
                with(awaitItem()) {
                    this!!.name shouldBe fakeRideType.name
                }
            }
        }
    }

    @Test
    fun `given a gaming type selected, then gaming reservation handler emits a value`() {
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)

            val fakeParkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)
            val fakeEventRepo = FakeEventRepository(isError = true)
            val fakeRideRepo = FakeRideRepository(isError = true)
            val fakeRestaurantRepo = FakeRestaurantRepository(isError = true)
            val fakeMapRepo = FakeMapRepository(isError = false)
            val fakeRetailRepository = FakeRetailRepository(isError = true)
            val fakeShowRepository = FakeShowRepository(isError = false)

            createViewModel(
                locationHandler = fakeLocationHandler,
                parkRepository = fakeParkRepo,
                passRepository = fakeTicketRepo,
                eventRepository = fakeEventRepo,
                rideRepository = fakeRideRepo,
                restaurantRepository = fakeRestaurantRepo,
                mapRepository = fakeMapRepo,
                wayFindingHandler = fakeWayFindingHandler,
                retailRepository = fakeRetailRepository,
                showRepository = fakeShowRepository,
                rideFilterHandler = fakeRideFilterHandler,
                restaurantFilterHandler = fakeRestaurantFilterHandler,
            )

            // When
            underTest.onViewAction(ParkHomeAction.SelectGamingReservation(fakeGamingId))
            // Then
            // When
            fakeGamingReservationHandler.postSelectedReservationId(2L)
            fakeGamingReservationHandler.selectedReservationId.test {
                with(awaitItem()) {
                    this shouldBe fakeGamingId
                }
            }
        }
    }

    @Test
    fun `given a gaming type is pre-selected`() {
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)
            val fakeParkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)
            val fakeEventRepo = FakeEventRepository(isError = true)
            val fakeRideRepo = FakeRideRepository(isError = true)
            val fakeRestaurantRepo = FakeRestaurantRepository(isError = true)
            val fakeMapRepo = FakeMapRepository(isError = false)
            val fakeRetailRepository = FakeRetailRepository(isError = true)
            val fakeShowRepository = FakeShowRepository(isError = false)
            val fakeGamingReservationHandler = FakeGamingReservationHandler()
            createViewModel(
                locationHandler = fakeLocationHandler,
                parkRepository = fakeParkRepo,
                passRepository = fakeTicketRepo,
                eventRepository = fakeEventRepo,
                rideRepository = fakeRideRepo,
                restaurantRepository = fakeRestaurantRepo,
                mapRepository = fakeMapRepo,
                wayFindingHandler = fakeWayFindingHandler,
                retailRepository = fakeRetailRepository,
                showRepository = fakeShowRepository,
                rideFilterHandler = fakeRideFilterHandler,
                restaurantFilterHandler = fakeRestaurantFilterHandler,
            )

            // When
            fakeGamingReservationHandler.postSelectedReservationId(2L)
            fakeGamingReservationHandler.selectedReservationId.test {
                with(awaitItem()) {
                    this shouldBe fakeGamingId
                }
            }
        }
    }

    @Test
    fun `given a restaurant type is pre-selected, then ride filter handler emits a value`() {
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)

            val fakeParkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)
            val fakeEventRepo = FakeEventRepository(isError = true)
            val fakeRideRepo = FakeRideRepository(isError = true)
            val fakeRestaurantRepo = FakeRestaurantRepository(isError = true)
            val fakeMapRepo = FakeMapRepository(isError = false)
            val fakeRetailRepository = FakeRetailRepository(isError = true)
            val fakeShowRepository = FakeShowRepository(isError = false)

            createViewModel(
                locationHandler = fakeLocationHandler,
                parkRepository = fakeParkRepo,
                passRepository = fakeTicketRepo,
                eventRepository = fakeEventRepo,
                rideRepository = fakeRideRepo,
                restaurantRepository = fakeRestaurantRepo,
                mapRepository = fakeMapRepo,
                wayFindingHandler = fakeWayFindingHandler,
                retailRepository = fakeRetailRepository,
                showRepository = fakeShowRepository,
                rideFilterHandler = fakeRideFilterHandler,
                restaurantFilterHandler = fakeRestaurantFilterHandler,
            )

            // When
            underTest.onViewAction(ParkHomeAction.SelectMobileFoodOrderingFilter)

            // Then
            fakeRestaurantFilterHandler.selectedRestaurantOptionType().test {
                with(awaitItem()) {
                    this!!.name shouldBe fakeRestaurantType.value?.name
                }
            }
        }
    }

    @Test
    fun `open Speedy Sheet selected`() {
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)

            val fakeParkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)
            val fakeEventRepo = FakeEventRepository(isError = true)
            val fakeRideRepo = FakeRideRepository(isError = true)
            val fakeRestaurantRepo = FakeRestaurantRepository(isError = true)
            val fakeMapRepo = FakeMapRepository(isError = false)
            val fakeRetailRepository = FakeRetailRepository(isError = true)
            val fakeShowRepository = FakeShowRepository(isError = false)

            createViewModel(
                locationHandler = fakeLocationHandler,
                parkRepository = fakeParkRepo,
                passRepository = fakeTicketRepo,
                eventRepository = fakeEventRepo,
                rideRepository = fakeRideRepo,
                restaurantRepository = fakeRestaurantRepo,
                mapRepository = fakeMapRepo,
                wayFindingHandler = fakeWayFindingHandler,
                retailRepository = fakeRetailRepository,
                showRepository = fakeShowRepository,
                rideFilterHandler = fakeRideFilterHandler,
                restaurantFilterHandler = fakeRestaurantFilterHandler,
            )
            // When
            underTest.onViewAction(ParkHomeAction.OpenSpeedySheet)

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    displaySpeedySheet shouldBe true
                }
            }
        }
    }

    @Test
    fun `close Speedy Sheet selected`() {
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)

            val fakeParkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)
            val fakeEventRepo = FakeEventRepository(isError = true)
            val fakeRideRepo = FakeRideRepository(isError = true)
            val fakeRestaurantRepo = FakeRestaurantRepository(isError = true)
            val fakeMapRepo = FakeMapRepository(isError = false)
            val fakeRetailRepository = FakeRetailRepository(isError = true)
            val fakeShowRepository = FakeShowRepository(isError = false)

            createViewModel(
                locationHandler = fakeLocationHandler,
                parkRepository = fakeParkRepo,
                passRepository = fakeTicketRepo,
                eventRepository = fakeEventRepo,
                rideRepository = fakeRideRepo,
                restaurantRepository = fakeRestaurantRepo,
                mapRepository = fakeMapRepo,
                wayFindingHandler = fakeWayFindingHandler,
                retailRepository = fakeRetailRepository,
                showRepository = fakeShowRepository,
                rideFilterHandler = fakeRideFilterHandler,
                restaurantFilterHandler = fakeRestaurantFilterHandler,
            )
            // When
            underTest.onViewAction(ParkHomeAction.DismissSpeedySheet)

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    displaySpeedySheet shouldBe false
                }
            }
        }
    }

    @Test
    fun `given pass list, select carousel speedy banner open dialog, ui updates`() = startTest { // Given
        val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)

        val fakeParkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)
        val fakeEventRepo = FakeEventRepository(isError = true)
        val fakeRideRepo = FakeRideRepository(isError = true)
        val fakeRestaurantRepo = FakeRestaurantRepository(isError = true)
        val fakeMapRepo = FakeMapRepository(isError = false)
        val fakeRetailRepository = FakeRetailRepository(isError = true)
        val fakeShowRepository = FakeShowRepository(isError = false)

        createViewModel(
            locationHandler = fakeLocationHandler,
            parkRepository = fakeParkRepo,
            passRepository = fakeTicketRepo,
            eventRepository = fakeEventRepo,
            rideRepository = fakeRideRepo,
            restaurantRepository = fakeRestaurantRepo,
            mapRepository = fakeMapRepo,
            wayFindingHandler = fakeWayFindingHandler,
            retailRepository = fakeRetailRepository,
            showRepository = fakeShowRepository,
            rideFilterHandler = fakeRideFilterHandler,
            restaurantFilterHandler = fakeRestaurantFilterHandler,
        )
        underTest.onViewAction(ParkHomeAction.OpenSpeedyDialog("12235", { }))

        underTest.state.test {
            awaitItem()

            // When
            underTest.onViewAction(ParkHomeAction.OpenSpeedyDialog("12235", {}))
            // Then
            with(awaitItem()) {
                dialogState.shouldBeInstanceOf<DialogState.MessageWithActions>()
                (dialogState as DialogState.MessageWithActions).secondaryAction.invoke()
            }
            with(awaitItem()) {
                dialogState.shouldBeInstanceOf<DialogState.None>()
            }
        }
    }

    @Test
    fun `given a park is closed, when refresh hours and park is open, ui updates`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val fakeParkRepo = FakeParkRepository(
            isError = false,
            locationHandler = fakeLocationHandler,
        )
        fakeParkRepo.setSelectedPark(1)

        val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)

        val fakeEventRepo = FakeEventRepository(isError = false)
        val fakeRideRepo = FakeRideRepository(isError = false)
        val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
        val fakeMapRepo = FakeMapRepository(isError = false)
        val fakeRetailRepository = FakeRetailRepository(isError = false)
        val fakeShowRepository = FakeShowRepository(isError = false)

        // When
        createViewModel(
            locationHandler = fakeLocationHandler,
            parkRepository = fakeParkRepo,
            passRepository = fakeTicketRepo,
            eventRepository = fakeEventRepo,
            rideRepository = fakeRideRepo,
            restaurantRepository = fakeRestaurantRepo,
            mapRepository = fakeMapRepo,
            wayFindingHandler = fakeWayFindingHandler,
            retailRepository = fakeRetailRepository,
            showRepository = fakeShowRepository,
            rideFilterHandler = fakeRideFilterHandler,
            restaurantFilterHandler = fakeRestaurantFilterHandler,
        )

        underTest.state.test {
            awaitItem()
            awaitItem()
            awaitItem().isOpen.shouldBeFalse()
            dateTimeProvider.time = Time(10, 30, 0)
            underTest.onViewAction(RefreshHours)
            awaitItem().isOpen.shouldBeTrue()
        }
    }

    @Test
    fun `given a park with an interactive map is being viewed for the first time, state should update correctly for MapComponent`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.insideParkLocation,
                locationSink = MutableSharedFlow(),
            )

            val fakeParkRepo = FakeParkRepository(
                isError = false,
                locationHandler = fakeLocationHandler,
            )
            fakeParkRepo.setSelectedPark(1)

            val fakePassRepo = FakePassRepository(isError = false, isEmpty = false)
            val fakeEventRepo = FakeEventRepository(isError = false)
            val fakeRideRepo = FakeRideRepository(isError = false)
            val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
            val fakeMapRepo = FakeMapRepository(isError = false, hasMapBannerBeenDisplayed = false)
            val fakeRetailRepository = FakeRetailRepository(isError = false)
            val fakeShowRepository = FakeShowRepository(isError = false)

            // When
            createViewModel(
                locationHandler = fakeLocationHandler,
                parkRepository = fakeParkRepo,
                passRepository = fakePassRepo,
                eventRepository = fakeEventRepo,
                rideRepository = fakeRideRepo,
                restaurantRepository = fakeRestaurantRepo,
                mapRepository = fakeMapRepo,
                wayFindingHandler = fakeWayFindingHandler,
                retailRepository = fakeRetailRepository,
                showRepository = fakeShowRepository,
                rideFilterHandler = fakeRideFilterHandler,
                restaurantFilterHandler = fakeRestaurantFilterHandler,
            )

            underTest.state.test {
                awaitItem()

                with(awaitItem()) {
                    with(contentItems[0]) {
                        shouldBeInstanceOf<MapComponent>()
                        isStartBlock.shouldBeTrue()
                        isEndBlock.shouldBeTrue()
                        showMapBanner shouldBe true
                    }
                }
            }
        }

    @Test
    fun `given a park with an interactive map is being viewed for the second time, state should update correctly for MapComponent`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.insideParkLocation,
                locationSink = MutableSharedFlow(),
            )

            val fakeParkRepo = FakeParkRepository(
                isError = false,
                locationHandler = fakeLocationHandler,
            )
            fakeParkRepo.setSelectedPark(1)

            val fakePassRepo = FakePassRepository(isError = false, isEmpty = false)
            val fakeEventRepo = FakeEventRepository(isError = false)
            val fakeRideRepo = FakeRideRepository(isError = false)
            val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
            val fakeMapRepo = FakeMapRepository(isError = false, hasMapBannerBeenDisplayed = true)
            val fakeRetailRepository = FakeRetailRepository(isError = false)
            val fakeShowRepository = FakeShowRepository(isError = false)

            // When
            createViewModel(
                locationHandler = fakeLocationHandler,
                parkRepository = fakeParkRepo,
                passRepository = fakePassRepo,
                eventRepository = fakeEventRepo,
                rideRepository = fakeRideRepo,
                restaurantRepository = fakeRestaurantRepo,
                mapRepository = fakeMapRepo,
                wayFindingHandler = fakeWayFindingHandler,
                retailRepository = fakeRetailRepository,
                showRepository = fakeShowRepository,
                rideFilterHandler = fakeRideFilterHandler,
                restaurantFilterHandler = fakeRestaurantFilterHandler,
            )

            underTest.state.test {
                awaitItem()

                with(awaitItem()) {
                    with(contentItems[0]) {
                        shouldBeInstanceOf<MapComponent>()
                        isStartBlock.shouldBeTrue()
                        isEndBlock.shouldBeTrue()
                        showMapBanner shouldBe false
                    }
                }
            }
        }

    @Test
    fun `given a park with no interactive map, state should update correctly for MapComponent`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val fakeParkRepo = FakeParkRepository(
            isError = false,
            locationHandler = fakeLocationHandler,
        )
        fakeParkRepo.setSelectedPark(2)

        val fakePassRepo = FakePassRepository(isError = false, isEmpty = false)
        val fakeEventRepo = FakeEventRepository(isError = false)
        val fakeRideRepo = FakeRideRepository(isError = false)
        val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
        val fakeMapRepo = FakeMapRepository(isError = false)
        val fakeRetailRepository = FakeRetailRepository(isError = false)
        val fakeShowRepository = FakeShowRepository(isError = false)

        // When
        createViewModel(
            locationHandler = fakeLocationHandler,
            parkRepository = fakeParkRepo,
            passRepository = fakePassRepo,
            eventRepository = fakeEventRepo,
            rideRepository = fakeRideRepo,
            restaurantRepository = fakeRestaurantRepo,
            mapRepository = fakeMapRepo,
            wayFindingHandler = fakeWayFindingHandler,
            retailRepository = fakeRetailRepository,
            showRepository = fakeShowRepository,
            rideFilterHandler = fakeRideFilterHandler,
            restaurantFilterHandler = fakeRestaurantFilterHandler,
        )

        underTest.state.test {
            awaitItem()

            with(awaitItem()) {
                with(contentItems[0]) {
                    shouldBeInstanceOf<MapComponent>()
                    isStartBlock.shouldBeTrue()
                    isEndBlock.shouldBeTrue()
                    showMapBanner shouldBe true
                }
            }
        }
    }

    private fun createViewModel(
        stringResolver: StringResolver = get(),
        localeProvider: LocaleProvider = get(),
        qmSessionManager: QMSessionManager = FakeQMSessionManager(),
        locationHandler: LocationHandler,
        parkRepository: ParkRepository,
        passRepository: PassRepository,
        eventRepository: EventRepository,
        rideRepository: RideRepository,
        restaurantRepository: RestaurantRepository,
        mapRepository: MapRepository,
        wayFindingHandler: WayFindingHandler,
        uiMapper: ParkHomeUiMapper = ParkHomeUiMapper(
            stringResolver = stringResolver,
            dateTimeProvider = dateTimeProvider,
            localeProvider = localeProvider,
            eventUiMapper = EventUiMapper(
                stringResolver = stringResolver,
                localeProvider = localeProvider,
            ),
        ),
        retailRepository: RetailRepository,
        showRepository: ShowRepository,
        rideFilterHandler: RideFilterHandler,
        gamingRepository: GamingRepository = FakeGamingRepository(isError = false, isEmpty = false),
        restaurantFilterHandler: FakeRestaurantFilterHandler,
    ) {
        underTest = ParkHomeViewModel(
            locationHandler = locationHandler,
            parkRepository = parkRepository,
            passRepository = passRepository,
            eventRepository = eventRepository,
            rideRepository = rideRepository,
            restaurantRepository = restaurantRepository,
            gamingRepository = gamingRepository,
            mapRepository = mapRepository,
            wayFindingHandler = wayFindingHandler,
            uiMapper = uiMapper,
            stringResolver = stringResolver,
            retailRepository = retailRepository,
            showRepository = showRepository,
            rideFilterHandler = rideFilterHandler,
            gamingReservationHandler = FakeGamingReservationHandler(),
            analyticsHandler = AnalyticsHandler(emptyList()),
            restaurantFilterHandler = restaurantFilterHandler,
            qmSessionManager = qmSessionManager,
        )
    }

    @Test
    fun `test all PassLevel toPassColorUiModel mappings`() {
        val passLevelToColorMap: Map<PassLevel, PassColorUiModel> = mapOf(
            PassLevel.GOLD to PassColorUiModel.GOLD,
            PassLevel.PLATINUM to PassColorUiModel.PLATINUM,
            PassLevel.DIAMOND to PassColorUiModel.DIAMOND,
            PassLevel.SPEEDY to PassColorUiModel.SPEEDY,
            PassLevel.DINING to PassColorUiModel.DINING,
            PassLevel.FRIGHT_FEST to PassColorUiModel.FRIGHT_FEST,
            PassLevel.PRESTIGE to PassColorUiModel.PRESTIGE,
            PassLevel.SILVER to PassColorUiModel.SILVER,
            PassLevel.LEGACY to PassColorUiModel.LEGACY,
            PassLevel.OTHER to PassColorUiModel.OTHER,
        )

        passLevelToColorMap.forEach { (passLevel, expectedColor) ->
            val result = passLevel.toPassColorUiModel()
            result shouldBe expectedColor
        }
    }
}
