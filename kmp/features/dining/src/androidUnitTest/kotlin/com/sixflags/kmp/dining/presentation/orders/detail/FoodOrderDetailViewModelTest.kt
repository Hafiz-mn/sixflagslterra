package com.sixflags.kmp.dining.presentation.orders.detail

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.restaurant.RestaurantRepository
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.FakeWayFindingHandler
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakeRestaurantRepository
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler.Companion.closeToParkLocation
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.dining.domain.FoodOrderRepository
import com.sixflags.kmp.dining.fakes.FakeFoodOrderRepository
import com.sixflags.kmp.dining.presentation.orders.detail.model.FoodOrderDetailAction.StartWayFinding
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Test
import org.koin.core.component.get

@Suppress("ktlint:standard:max-line-length")
internal class FoodOrderDetailViewModelTest : BaseTest<FoodOrderDetailViewModel>() {

    private val wayFindingHandler = FakeWayFindingHandler(MutableStateFlow(null))
    override lateinit var underTest: FoodOrderDetailViewModel

    @Test
    fun `Given repository success and user is in park, when screen loads, then order and directions cta is displayed`() =
        startTest {
            // Given
            val locationHandler = FakeLocationHandler(
                hasLocationServices = true,
                currentLocation = closeToParkLocation,
            )
            val foodOrderRepo = FakeFoodOrderRepository(isError = false)
            val restaurantRepo = FakeRestaurantRepository(isError = false)
            val parkRepository = FakeParkRepository(isError = false, locationHandler)
            parkRepository.setSelectedPark(1)

            // When
            createViewModel(
                orderId = "123",
                foodOrderRepository = foodOrderRepo,
                restaurantRepository = restaurantRepo,
                locationHandler = locationHandler,
                parkRepository = parkRepository,
            )

            // Then
            underTest.state.test {
                awaitItem() // Init State
                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    showDirectionsCta.shouldBeTrue()
                    items.shouldNotBeEmpty()
                }
            }
        }

    @Test
    fun `Given repository success and user does not have location, when screen loads, then directions cta is hidden`() =
        startTest {
            // Given
            val locationHandler = FakeLocationHandler(hasLocationServices = false)
            val foodOrderRepo = FakeFoodOrderRepository(isError = false)
            val restaurantRepo = FakeRestaurantRepository(isError = false)
            val parkRepository = FakeParkRepository(isError = false, locationHandler)
            parkRepository.setSelectedPark(1)

            // When
            createViewModel(
                orderId = "123",
                foodOrderRepository = foodOrderRepo,
                restaurantRepository = restaurantRepo,
                locationHandler = locationHandler,
                parkRepository = parkRepository,
            )

            // Then
            underTest.state.test {
                awaitItem() // Init State
                awaitItem().showDirectionsCta.shouldBeFalse()
            }
        }

    @Test
    fun `Given repository fails, when screen loads, then error is displayed`() =
        startTest {
            // Given
            val locationHandler = FakeLocationHandler(hasLocationServices = false)
            val foodOrderRepo = FakeFoodOrderRepository(isError = true)
            val restaurantRepo = FakeRestaurantRepository(isError = false)
            val parkRepository = FakeParkRepository(isError = false, locationHandler)
            parkRepository.setSelectedPark(1)

            // When
            createViewModel(
                orderId = "123",
                foodOrderRepository = foodOrderRepo,
                restaurantRepository = restaurantRepo,
                locationHandler = locationHandler,
                parkRepository = parkRepository,
            )

            // Then
            underTest.state.test {
                awaitItem().error.shouldBeNull()
                awaitItem().error.shouldNotBeNull()
            }
        }

    @Test
    fun `Given user has location and order is displayed, when way finding is started, then way finding handler is updated`() =
        startTest {
            // Given
            val locationHandler = FakeLocationHandler(
                hasLocationServices = true,
                currentLocation = closeToParkLocation,
            )
            val foodOrderRepo = FakeFoodOrderRepository(isError = false)
            val restaurantRepo = FakeRestaurantRepository(isError = false)
            val parkRepository = FakeParkRepository(isError = false, locationHandler)
            parkRepository.setSelectedPark(1)

            createViewModel(
                orderId = "123",
                foodOrderRepository = foodOrderRepo,
                restaurantRepository = restaurantRepo,
                locationHandler = locationHandler,
                parkRepository = parkRepository,
            )

            underTest.state.test state@{
                awaitItem() // Init state
                awaitItem() // Content state

                wayFindingHandler.locations().test wayFinding@{
                    this@wayFinding.awaitItem().shouldBeNull()
                    // When
                    underTest.onViewAction(StartWayFinding)

                    // Then
                    this@wayFinding.awaitItem().shouldNotBeNull()
                }
            }
        }

    @Test
    fun `Given user has location and error is displayed, when way finding is started, then way finding handler does not update`() =
        startTest {
            // Given
            val locationHandler = FakeLocationHandler(
                hasLocationServices = true,
                currentLocation = closeToParkLocation,
            )
            val foodOrderRepo = FakeFoodOrderRepository(isError = true)
            val restaurantRepo = FakeRestaurantRepository(isError = true)
            val parkRepository = FakeParkRepository(isError = false, locationHandler)
            parkRepository.setSelectedPark(1)

            createViewModel(
                orderId = "123",
                foodOrderRepository = foodOrderRepo,
                restaurantRepository = restaurantRepo,
                locationHandler = locationHandler,
                parkRepository = parkRepository,
            )

            underTest.state.test state@{
                awaitItem() // Init state
                awaitItem() // Content state

                wayFindingHandler.locations().test wayFinding@{
                    this@wayFinding.awaitItem().shouldBeNull()
                    // When
                    underTest.onViewAction(StartWayFinding)

                    // Then
                    expectNoEvents()
                }
            }
        }

    private fun createViewModel(
        orderId: String,
        foodOrderRepository: FoodOrderRepository,
        restaurantRepository: RestaurantRepository,
        parkRepository: ParkRepository,
        locationHandler: LocationHandler,
    ) {
        underTest = FoodOrderDetailViewModel(
            args = FoodOrderDetailViewModel.Args(orderId),
            foodOrderRepository = foodOrderRepository,
            restaurantRepository = restaurantRepository,
            errorHandler = get(),
            stringResolver = get(),
            wayFindingHandler = wayFindingHandler,
            locationHandler = locationHandler,
            uiMapper = FoodOrderDetailUiMapper(get()),
            parkRepository = parkRepository,
        )
    }
}
