package com.sixflags.kmp.retail.presentation.shopdetail

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.retail.RetailRepository
import com.sixflags.kmp.core.model.WayFindingLocation
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.FakeWayFindingHandler
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakeRetailRepository
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.WayFindingHandler
import com.sixflags.kmp.retail.presentation.RetailUiMapper
import com.sixflags.kmp.retail.presentation.shopdetail.ShopDetailViewModel.Args
import com.sixflags.kmp.retail.presentation.shopdetail.model.ShopDetailAction.InitiateWayFinding
import com.sixflags.kmp.retail.presentation.shopdetail.model.ShopDetailAction.ResetNavigationState
import com.sixflags.kmp.retail.presentation.shopdetail.model.ShopDetailAction.Retry
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Test
import org.koin.test.get

internal class ShopDetailViewModelTest : BaseTest<ShopDetailViewModel>() {

    private val fakeLocations = MutableStateFlow<WayFindingLocation?>(null)
    private val fakeWayFindingHandler: WayFindingHandler = FakeWayFindingHandler(fakeLocations)

    private val fakeLocationHandler = FakeLocationHandler(
        permissionEnabled = true,
        currentLocation = FakeLocationHandler.insideParkLocation,
        locationSink = MutableSharedFlow(),
    )

    override lateinit var underTest: ShopDetailViewModel

    @Test
    fun `on init, state is updated with a shop`() = startTest {
        // Given
        val fakeParkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        fakeParkRepo.setSelectedPark(1)
        val retailRepo = FakeRetailRepository(isError = false)

        // When
        createViewModel(
            parkRepository = fakeParkRepo,
            retailRepository = retailRepo,
            wayFindingHandler = fakeWayFindingHandler,
        )

        // Then
        underTest.state.test {
            awaitItem().inProgress shouldBe true

            with(awaitItem()) {
                inProgress shouldBe false
                shop shouldNotBe null
                errorMessage shouldBe null
            }
        }
    }

    @Test
    fun `on init, if there is an error, state is updated with the error`() = startTest {
        // Given
        val fakeParkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        fakeParkRepo.setSelectedPark(1)
        val retailRepo = FakeRetailRepository(isError = true)

        // When
        createViewModel(
            parkRepository = fakeParkRepo,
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
    fun `on retry after error, state is updated with a shop`() = startTest {
        // Given
        val fakeParkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        fakeParkRepo.setSelectedPark(1)
        val retailRepo = FakeRetailRepository(isError = true)

        // When
        createViewModel(
            parkRepository = fakeParkRepo,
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
                shop shouldNotBe null
                errorMessage shouldBe null
            }
        }
    }

    @Test
    fun `way finding is initiated successfully`() = startTest {
        // Given
        val fakeParkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        fakeParkRepo.setSelectedPark(1)
        val retailRepo = FakeRetailRepository(isError = false)

        createViewModel(
            parkRepository = fakeParkRepo,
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
        val fakeParkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        fakeParkRepo.setSelectedPark(1)
        val retailRepo = FakeRetailRepository(isError = false)

        createViewModel(
            parkRepository = fakeParkRepo,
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
        underTest = ShopDetailViewModel(
            args = Args(shopId = 1),
            parkRepository = parkRepository,
            retailRepository = retailRepository,
            uiMapper = uiMapper,
            errorHandler = errorHandler,
            wayFindingHandler = wayFindingHandler,
            locationHandler = locationHandler,
            analyticsHandler = AnalyticsHandler(emptyList()),
        )
    }
}
