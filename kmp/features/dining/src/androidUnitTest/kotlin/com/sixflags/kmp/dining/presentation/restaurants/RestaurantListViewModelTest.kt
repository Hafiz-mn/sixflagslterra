package com.sixflags.kmp.dining.presentation.restaurants

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.restaurant.RestaurantRepository
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantFilterType
import com.sixflags.kmp.core.model.WayFindingLocation
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.FakeWayFindingHandler
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakeRestaurantFilterHandler
import com.sixflags.kmp.core.test.fakes.FakeRestaurantRepository
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.util.RestaurantFilterHandler
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.core.utils.WayFindingHandler
import com.sixflags.kmp.dining.domain.FoodOrderRepository
import com.sixflags.kmp.dining.fakes.FakeFoodOrderRepository
import com.sixflags.kmp.dining.presentation.restaurants.model.CuisineUiModel
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantListAction
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantListAction.InitiateWayFinding
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantListAction.Refresh
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantListAction.ResetNavigationState
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantListAction.ToggleRestaurantOptionFilter
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantListAction.ToggleSearch
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantOptionFilter.DINING_PASS
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantOptionFilter.MOBILE_FOOD_ORDERING
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantUiModel
import io.kotest.inspectors.shouldForAll
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainInOrder
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Test
import org.koin.test.get

class RestaurantListViewModelTest : BaseTest<RestaurantListViewModel>() {

    override lateinit var underTest: RestaurantListViewModel
    private val fakeLocations = MutableStateFlow<WayFindingLocation?>(null)
    private val fakeWayFindingHandler = FakeWayFindingHandler(fakeLocations)
    private val fakeLocationHandler = FakeLocationHandler(
        permissionEnabled = true,
        currentLocation = FakeLocationHandler.insideParkLocation,
        locationSink = MutableSharedFlow(),
    )
    private val fakeRestaurantType = MutableStateFlow<RestaurantFilterType?>(null)
    private val fakeRestaurantFilterHandler = FakeRestaurantFilterHandler(fakeRestaurantType)

    @Test
    fun `given a user has passes, on init, state is updated header values and restaurants`() =
        startTest {
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
            val fakeParkRepo = FakeParkRepository(
                isError = false,
                locationHandler = fakeLocationHandler,
            )
            val orderRepository = FakeFoodOrderRepository(isError = false)

            createViewModel(
                restaurantRepository = fakeRestaurantRepo,
                parkRepository = fakeParkRepo,
                orderRepository = orderRepository,
                restaurantFilterHandler = fakeRestaurantFilterHandler,
            )

            // When
            fakeParkRepo.setSelectedPark(1)

            underTest.state.test {
                with(awaitItem()) {
                    inProgress shouldBe true
                    restaurants shouldBe emptyList()
                    errorMessage shouldBe null
                }

                with(awaitItem()) {
                    inProgress shouldBe true
                    restaurants shouldBe emptyList()
                    parkName shouldNotBe ""
                }

                with(awaitItem()) {
                    inProgress shouldBe false
                    restaurants.isNotEmpty()
                    errorMessage shouldBe null
                }
            }

            underTest.onCleared()
        }

    @Test
    fun `given a user does have passes added, on init, state is updated with header values and restaurants`() =
        startTest {
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
            val fakeParkRepo = FakeParkRepository(
                isError = false,
                locationHandler = fakeLocationHandler,
            )
            val orderRepository = FakeFoodOrderRepository(isError = false)

            createViewModel(
                restaurantRepository = fakeRestaurantRepo,
                parkRepository = fakeParkRepo,
                orderRepository = orderRepository,
                restaurantFilterHandler = fakeRestaurantFilterHandler,
            )

            // When
            fakeParkRepo.setSelectedPark(1)

            underTest.state.test {
                with(awaitItem()) {
                    inProgress shouldBe true
                    restaurants shouldBe emptyList()
                    errorMessage shouldBe null
                }

                with(awaitItem()) {
                    inProgress shouldBe true
                    restaurants shouldBe emptyList()
                    parkName shouldNotBe ""
                }

                with(awaitItem()) {
                    inProgress shouldBe false
                    restaurants.isNotEmpty()
                    errorMessage shouldBe null
                }
            }
            underTest.onCleared()
        }

    @Test
    fun `when user enters a search query, then restaurants are filtered matching the query`() =
        startTest {
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
            val fakeParkRepo = FakeParkRepository(
                isError = false,
                locationHandler = fakeLocationHandler,
            )
            val orderRepository = FakeFoodOrderRepository(isError = false)

            createViewModel(
                restaurantRepository = fakeRestaurantRepo,
                parkRepository = fakeParkRepo,
                orderRepository = orderRepository,
                restaurantFilterHandler = fakeRestaurantFilterHandler,
            )

            // When
            fakeParkRepo.setSelectedPark(1)

            underTest.state.test {
                with(awaitItem()) {
                    restaurants shouldBe emptyList()
                    isSearching shouldBe false
                }

                with(awaitItem()) {
                    inProgress shouldBe true
                    restaurants shouldBe emptyList()
                    parkName shouldNotBe ""
                }

                underTest.onViewAction(ToggleSearch(false))
                awaitItem().isSearching.shouldBe(true)

                val fakeSearchText = "Hole"
                underTest.onViewAction(RestaurantListAction.SearchRestaurant(fakeSearchText))
                with(awaitItem()) {
                    searchText.shouldBe(fakeSearchText)
                    restaurants.count().shouldBe(6)
                    restaurants.shouldForAll { it.shouldBeInstanceOf<RestaurantUiModel>() }
                    restaurants.shouldForAll {
                        it.name.contains(fakeSearchText, ignoreCase = true)
                    }
                }
            }
            underTest.onCleared()
        }

    @Test
    fun `when user clears search text, then state is updated`() = startTest {
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.awayFromParkLocation,
            locationSink = MutableSharedFlow(),
        )
        val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
        val fakeParkRepo = FakeParkRepository(
            isError = false,
            locationHandler = fakeLocationHandler,
        )
        fakeParkRepo.setSelectedPark(1)
        val orderRepository = FakeFoodOrderRepository(isError = false)

        createViewModel(
            restaurantRepository = fakeRestaurantRepo,
            parkRepository = fakeParkRepo,
            orderRepository = orderRepository,
            restaurantFilterHandler = fakeRestaurantFilterHandler,
        )

        underTest.state.test {
            with(awaitItem()) {
                restaurants shouldBe emptyList()
                isSearching shouldBe false
            }

            underTest.onViewAction(ToggleSearch())
            with(awaitItem()) {
                searchText.shouldBe("")
            }
        }
        underTest.onCleared()
    }

    @Test
    fun `when user enters filters by cuisine, then restaurant list matches the selected cuisine`() =
        startTest {
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
            val fakeParkRepo = FakeParkRepository(
                isError = false,
                locationHandler = fakeLocationHandler,
            )
            fakeParkRepo.setSelectedPark(1)
            val orderRepository = FakeFoodOrderRepository(isError = false)

            createViewModel(
                restaurantRepository = fakeRestaurantRepo,
                parkRepository = fakeParkRepo,
                orderRepository = orderRepository,
                restaurantFilterHandler = fakeRestaurantFilterHandler,
            )

            underTest.state.test {
                awaitItem()
                with(awaitItem()) {
                    restaurants shouldBe emptyList()
                    isSearching shouldBe false
                }

                awaitItem()

                val selectedCuisine = CuisineUiModel.HEALTHY
                underTest.onViewAction(RestaurantListAction.FilterByCuisine(selectedCuisine))
                with(awaitItem()) {
                    restaurants.count().shouldBe(1)
                    restaurants.shouldForAll { it.shouldBeInstanceOf<RestaurantUiModel>() }
                    restaurants.shouldForAll {
                        it.cuisines shouldContainInOrder listOf(selectedCuisine)
                    }
                }
            }
            underTest.onCleared()
        }

    @Test
    fun `given api fails when getting restaurants then error is returned`() = startTest {
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.awayFromParkLocation,
            locationSink = MutableSharedFlow(),
        )
        val fakeRestaurantRepo = FakeRestaurantRepository(isError = true)
        val fakeParkRepo = FakeParkRepository(
            isError = false,
            locationHandler = fakeLocationHandler,
        )
        fakeParkRepo.setSelectedPark(1)
        val orderRepository = FakeFoodOrderRepository(isError = false)

        createViewModel(
            restaurantRepository = fakeRestaurantRepo,
            parkRepository = fakeParkRepo,
            orderRepository = orderRepository,
            restaurantFilterHandler = fakeRestaurantFilterHandler,
        )

        underTest.state.test {
            with(awaitItem()) {
                inProgress shouldBe true
                restaurants shouldBe emptyList()
                errorMessage shouldBe null
            }

            with(awaitItem()) {
                inProgress shouldBe true
                restaurants shouldBe emptyList()
                parkName shouldNotBe ""
            }

            with(awaitItem()) {
                inProgress shouldBe false
                restaurants.isNotEmpty()
                errorMessage shouldNotBe null
            }
        }
        underTest.onCleared()
    }

    @Test
    fun `way finding is initiated successfully`() = startTest {
        // Given
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
        val orderRepository = FakeFoodOrderRepository(isError = false)

        createViewModel(
            parkRepository = parkRepo,
            restaurantRepository = fakeRestaurantRepo,
            orderRepository = orderRepository,
            restaurantFilterHandler = fakeRestaurantFilterHandler,
        )

        parkRepo.setSelectedPark(1)

        val fakeRestaurant = FakeRestaurantRepository.fakeRestaurants.first()

        // When
        underTest.onViewAction(
            InitiateWayFinding(
                locationName = fakeRestaurant.name,
                locationLat = fakeRestaurant.location.latitude,
                locationLong = fakeRestaurant.location.longitude,
            ),
        )

        // Then
        fakeWayFindingHandler.locations().test {
            awaitItem().shouldBeNull() // initial value

            with(awaitItem()) {
                this?.name shouldBe fakeRestaurant.name
                this?.latitude shouldBe fakeRestaurant.location.latitude
            }
        }

        underTest.state.test {
            awaitItem().shouldNavigateToWayFinding shouldBe true
        }

        underTest.onCleared()
    }

    @Test
    fun `given way finding has been initiated, nav state can be reset successfully`() = startTest {
        // Given
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        val fakeRestaurantRepo = FakeRestaurantRepository(isError = true)
        val orderRepository = FakeFoodOrderRepository(isError = false)
        createViewModel(
            parkRepository = parkRepo,
            restaurantRepository = fakeRestaurantRepo,
            orderRepository = orderRepository,
            restaurantFilterHandler = fakeRestaurantFilterHandler,
        )

        parkRepo.setSelectedPark(1)

        val fakeRestaurant = FakeRestaurantRepository.fakeRestaurants.first()

        underTest.onViewAction(
            InitiateWayFinding(
                locationName = fakeRestaurant.name,
                locationLat = fakeRestaurant.location.latitude,
                locationLong = fakeRestaurant.location.longitude,
            ),
        )

        underTest.state.test {
            awaitItem().shouldNavigateToWayFinding shouldBe true

            // When
            underTest.onViewAction(ResetNavigationState)

            // Then
            awaitItem().shouldNavigateToWayFinding shouldBe false
        }

        underTest.onCleared()
    }

    @Test
    fun `given restaurants on screen when pull refresh content is updated`() =
        startTest {
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
            val fakeParkRepo = FakeParkRepository(
                isError = false,
                locationHandler = fakeLocationHandler,
            )
            val orderRepository = FakeFoodOrderRepository(isError = false)

            createViewModel(
                restaurantRepository = fakeRestaurantRepo,
                parkRepository = fakeParkRepo,
                orderRepository = orderRepository,
                restaurantFilterHandler = fakeRestaurantFilterHandler,
            )

            // When
            fakeParkRepo.setSelectedPark(1)

            underTest.state.test {
                awaitItem() // loading state
                awaitItem() // park name state
                awaitItem() // content state

                underTest.onViewAction(Refresh)
                awaitItem().isRefreshing.shouldBeTrue()
                awaitItem().isRefreshing.shouldBeFalse()
            }

            underTest.onCleared()
        }

    @Test
    fun `given restaurant list, when filtered by option then restaurant list changes`() =
        startTest {
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeRestaurantRepo = FakeRestaurantRepository(isError = false)
            val fakeParkRepo = FakeParkRepository(
                isError = false,
                locationHandler = fakeLocationHandler,
            )
            val orderRepository = FakeFoodOrderRepository(isError = false)

            createViewModel(
                restaurantRepository = fakeRestaurantRepo,
                parkRepository = fakeParkRepo,
                orderRepository = orderRepository,
                restaurantFilterHandler = fakeRestaurantFilterHandler,
            )

            val fakeRestaurants = FakeRestaurantRepository.fakeRestaurants
            val diningPassCount = fakeRestaurants.count { it.acceptsDiningPass }
            val foodOrderingCount = fakeRestaurants.count { it.hasMobileFoodOrdering }

            // When
            fakeParkRepo.setSelectedPark(1)

            underTest.state.test {
                awaitItem() // loading state
                awaitItem() // park name state
                awaitItem().optionFilters.none { it.isEnabled }.shouldBeTrue()

                underTest.onViewAction(ToggleRestaurantOptionFilter(DINING_PASS))
                with(awaitItem()) {
                    optionFilters.first { it.isEnabled }.type shouldBe DINING_PASS
                    restaurants.count() shouldBe diningPassCount
                }
                underTest.onViewAction(ToggleRestaurantOptionFilter(DINING_PASS))
                awaitItem().optionFilters.none { it.isEnabled }.shouldBeTrue()
                awaitItem()
                awaitItem()
                underTest.onViewAction(ToggleRestaurantOptionFilter(MOBILE_FOOD_ORDERING))

                with(awaitItem()) {
                    optionFilters.first { it.isEnabled }.type shouldBe MOBILE_FOOD_ORDERING
                    restaurants.count() shouldBe foodOrderingCount
                }
            }

            underTest.onCleared()
        }

    private fun createViewModel(
        restaurantRepository: RestaurantRepository,
        uiMapper: RestaurantsUiMapper = RestaurantsUiMapper(get()),
        orderRepository: FoodOrderRepository,
        errorHandler: ErrorHandler = get(),
        parkRepository: ParkRepository,
        stringResolver: StringResolver = get(),
        locationHandler: LocationHandler = fakeLocationHandler,
        wayFindingHandler: WayFindingHandler = fakeWayFindingHandler,
        restaurantFilterHandler: RestaurantFilterHandler,
    ) {
        underTest = RestaurantListViewModel(
            restaurantRepository = restaurantRepository,
            uiMapper = uiMapper,
            errorHandler = errorHandler,
            parkRepository = parkRepository,
            foodOrderRepository = orderRepository,
            stringResolver = stringResolver,
            locationHandler = locationHandler,
            wayFindingHandler = wayFindingHandler,
            analyticsHandler = AnalyticsHandler(emptyList()),
            restaurantFilterHandler = restaurantFilterHandler,
        )
    }
}
