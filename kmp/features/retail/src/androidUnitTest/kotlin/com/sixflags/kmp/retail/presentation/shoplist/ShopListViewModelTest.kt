package com.sixflags.kmp.retail.presentation.shoplist

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.retail.RetailRepository
import com.sixflags.kmp.core.model.WayFindingLocation
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.FakeWayFindingHandler
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakeRetailRepository
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler.Companion.insideParkLocation
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.WayFindingHandler
import com.sixflags.kmp.retail.presentation.RetailUiMapper
import com.sixflags.kmp.retail.presentation.shoplist.model.ShopListAction.InitiateWayFinding
import com.sixflags.kmp.retail.presentation.shoplist.model.ShopListAction.ResetNavigationState
import com.sixflags.kmp.retail.presentation.shoplist.model.ShopListAction.Retry
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Test
import org.koin.test.get

internal class ShopListViewModelTest : BaseTest<ShopListViewModel>() {

    private val fakeLocations = MutableStateFlow<WayFindingLocation?>(null)
    private val fakeWayFindingHandler: WayFindingHandler = FakeWayFindingHandler(fakeLocations)
    private val fakeLocationHandler = FakeLocationHandler(
        permissionEnabled = true,
        currentLocation = insideParkLocation,
        locationSink = MutableSharedFlow(),
    )

    override lateinit var underTest: ShopListViewModel

    @Test
    fun `on init, given user is inside a park, state is updated with a list of shops`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = insideParkLocation,
        )
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)
        val retailRepo = FakeRetailRepository(isError = false)

        // When
        createViewModel(
            parkRepository = parkRepo,
            retailRepository = retailRepo,
            wayFindingHandler = fakeWayFindingHandler,
        )

        // Then
        underTest.state.test {
            awaitItem().inProgress shouldBe true

            with(awaitItem()) {
                inProgress shouldBe false
                shops.shouldNotBeEmpty()
                titleText shouldNotBe ""
                errorMessage shouldBe null
            }
        }
    }

    @Test
    fun `on init, given user is away from a park, state is updated with a list of shops`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = insideParkLocation,
        )
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(2)
        val retailRepo = FakeRetailRepository(isError = false)

        // When
        createViewModel(
            parkRepository = parkRepo,
            retailRepository = retailRepo,
            wayFindingHandler = fakeWayFindingHandler,
        )

        // Then
        underTest.state.test {
            awaitItem().inProgress shouldBe true

            with(awaitItem()) {
                inProgress shouldBe false
                shops.shouldNotBeEmpty()
                titleText shouldNotBe ""
                errorMessage shouldBe null
            }
        }
    }

    @Test
    fun `on init, if there is an error, state is updated with the error`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = insideParkLocation,
        )
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)
        val retailRepo = FakeRetailRepository(isError = true)

        // When
        createViewModel(
            parkRepository = parkRepo,
            retailRepository = retailRepo,
            wayFindingHandler = fakeWayFindingHandler,
        )

        // Then
        underTest.state.test {
            awaitItem().inProgress shouldBe true

            with(awaitItem()) {
                errorMessage shouldNotBe null
                inProgress shouldBe false
            }
        }
    }

    @Test
    fun `on retry after error, state is updated with a list of shops`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = insideParkLocation,
        )
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)
        val retailRepo = FakeRetailRepository(isError = true)

        // When
        createViewModel(
            parkRepository = parkRepo,
            retailRepository = retailRepo,
            wayFindingHandler = fakeWayFindingHandler,
        )

        // Then
        underTest.state.test {
            awaitItem().inProgress shouldBe true

            with(awaitItem()) {
                errorMessage shouldNotBe null
                inProgress shouldBe false
            }

            retailRepo.isError = false
            underTest.onViewAction(Retry)

            with(awaitItem()) {
                inProgress shouldBe true
                errorMessage shouldBe null
            }
            with(awaitItem()) {
                inProgress shouldBe false
                shops.shouldNotBeEmpty()
                titleText shouldNotBe ""
                errorMessage shouldBe null
            }
        }
    }

    @Test
    fun `way finding is initiated successfully`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)

        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)
        val retailRepo = FakeRetailRepository(isError = false)

        createViewModel(
            parkRepository = parkRepo,
            retailRepository = retailRepo,
            wayFindingHandler = fakeWayFindingHandler,
        )

        val fakeShop = FakeRetailRepository.fakeShops.first()

        // When
        underTest.onViewAction(
            InitiateWayFinding(
                locationName = fakeShop.name,
                locationLat = fakeShop.location.latitude,
                locationLong = fakeShop.location.longitude,
            ),
        )

        // Then
        fakeWayFindingHandler.locations().test {
            awaitItem().shouldBeNull() // initial value

            with(awaitItem()) {
                this!!.name shouldBe fakeShop.name
                this.latitude shouldBe fakeShop.location.latitude
            }
        }

        underTest.state.test {
            awaitItem().shouldNavigateToWayFinding shouldBe true
        }
    }

    @Test
    fun `given way finding has been initiated, nav state can be reset successfully`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(permissionEnabled = true)

        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)
        val retailRepo = FakeRetailRepository(isError = false)

        createViewModel(
            parkRepository = parkRepo,
            retailRepository = retailRepo,
            wayFindingHandler = fakeWayFindingHandler,
        )

        val fakeShop = FakeRetailRepository.fakeShops.first()

        underTest.onViewAction(
            InitiateWayFinding(
                locationName = fakeShop.name,
                locationLat = fakeShop.location.latitude,
                locationLong = fakeShop.location.longitude,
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

    private fun createViewModel(
        parkRepository: ParkRepository,
        retailRepository: RetailRepository,
        uiMapper: RetailUiMapper = RetailUiMapper(
            stringResolver = get(),
        ),
        errorHandler: ErrorHandler = get(),
        wayFindingHandler: WayFindingHandler,
        locationHandler: LocationHandler = fakeLocationHandler,
    ) {
        underTest = ShopListViewModel(
            parkRepository = parkRepository,
            retailRepository = retailRepository,
            uiMapper = uiMapper,
            errorHandler = errorHandler,
            wayFindingHandler = wayFindingHandler,
            locationHandler = locationHandler,
        )
    }
}
