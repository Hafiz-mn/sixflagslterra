package com.sixflags.kmp.show.presentation.showdetail

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.show.ShowRepository
import com.sixflags.kmp.core.model.WayFindingLocation
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.FakeWayFindingHandler
import com.sixflags.kmp.core.test.fakes.FakeDateTimeProvider
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakeRideRepository
import com.sixflags.kmp.core.test.fakes.FakeShowRepository
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.deeplinks.DynamicLinkGenerator
import com.sixflags.kmp.core.ui.deeplinks.FakeDynamicLinkGenerator
import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.WayFindingHandler
import com.sixflags.kmp.show.presentation.ShowUiMapper
import com.sixflags.kmp.show.presentation.showdetail.ShowDetailViewModel.Args
import com.sixflags.kmp.show.presentation.showdetail.model.ShowDetailAction.InitiateWayFinding
import com.sixflags.kmp.show.presentation.showdetail.model.ShowDetailAction.ResetNavigationState
import com.sixflags.kmp.show.presentation.showdetail.model.ShowDetailAction.Retry
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Test
import org.koin.test.get

internal class ShowDetailViewModelTest : BaseTest<ShowDetailViewModel>() {

    private companion object {
        const val TEST_SHOW_ID = 1
    }

    private val fakeLocations = MutableStateFlow<WayFindingLocation?>(null)
    private val fakeWayFindingHandler: WayFindingHandler = FakeWayFindingHandler(fakeLocations)

    override lateinit var underTest: ShowDetailViewModel

    @Test
    fun `on init, state is updated with a show details`() = startTest {
        // Given
        val fakeDynamicLinkGenerator = FakeDynamicLinkGenerator()
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
        )
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(FakeParkRepository.INTERACTIVE_MAP_PARK_ID)
        val showRepo = FakeShowRepository(isError = false)

        // When
        createViewModel(
            parkRepository = parkRepo,
            showRepository = showRepo,
            locationHandler = fakeLocationHandler,
            wayFindingHandler = fakeWayFindingHandler,
            dynamicLinkGenerator = fakeDynamicLinkGenerator,
        )

        // Then
        underTest.state.test {
            awaitItem().inProgress shouldBe true

            with(awaitItem()) {
                inProgress shouldBe false
                errorMessage shouldBe null
                isDirectionsEnabled shouldBe true
                shareUrl shouldNotBe ""
                showDetailContent?.sponsor.shouldNotBeNull()
            }
        }
    }

    @Test
    fun `on init, share CTA is hidden if a share url cannot be generated`() = startTest {
        // Given
        val fakeDynamicLinkGenerator = FakeDynamicLinkGenerator(hasError = true)
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
        )
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(FakeParkRepository.INTERACTIVE_MAP_PARK_ID)
        val showRepo = FakeShowRepository(isError = false)

        // When
        createViewModel(
            parkRepository = parkRepo,
            showRepository = showRepo,
            locationHandler = fakeLocationHandler,
            wayFindingHandler = fakeWayFindingHandler,
            dynamicLinkGenerator = fakeDynamicLinkGenerator,
        )

        // Then
        underTest.state.test {
            awaitItem().inProgress shouldBe true

            with(awaitItem()) {
                inProgress shouldBe false
                errorMessage shouldBe null
                isDirectionsEnabled shouldBe true
                shareUrl shouldBe ""
            }
        }
    }

    @Test
    fun `on init, if there is an error, state is updated with the error`() = startTest {
        // Given
        val fakeDynamicLinkGenerator = FakeDynamicLinkGenerator()
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
        )
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(FakeParkRepository.INTERACTIVE_MAP_PARK_ID)
        val showRepo = FakeShowRepository(isError = true)

        // When
        createViewModel(
            parkRepository = parkRepo,
            showRepository = showRepo,
            locationHandler = fakeLocationHandler,
            wayFindingHandler = fakeWayFindingHandler,
            dynamicLinkGenerator = fakeDynamicLinkGenerator,
        )

        // Then
        underTest.state.test {
            awaitItem().inProgress shouldBe true

            with(awaitItem()) {
                errorMessage shouldNotBe null
                inProgress shouldBe false
                showDetailContent shouldBe null
                showDetailContent?.sponsor.shouldBeNull()
            }
        }
    }

    @Test
    fun `on init, if user outside park directions should be disabled`() = startTest {
        // Given
        val fakeDynamicLinkGenerator = FakeDynamicLinkGenerator()
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.awayFromParkLocation,
        )
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(FakeParkRepository.INTERACTIVE_MAP_PARK_ID)
        val showRepo = FakeShowRepository(isError = false)

        // When
        createViewModel(
            parkRepository = parkRepo,
            showRepository = showRepo,
            locationHandler = fakeLocationHandler,
            wayFindingHandler = fakeWayFindingHandler,
            dynamicLinkGenerator = fakeDynamicLinkGenerator,
        )

        // Then
        underTest.state.test {
            awaitItem().inProgress shouldBe true

            with(awaitItem()) {
                inProgress shouldBe false
                errorMessage shouldBe null
                isDirectionsEnabled shouldBe false

                showDetailContent.shouldNotBeNull()
                showDetailContent?.sponsor.shouldNotBeNull()
            }
        }
    }

    @Test
    fun `on init, if park doesn't support interactive map directions should be disabled`() =
        startTest {
            // Given
            val fakeDynamicLinkGenerator = FakeDynamicLinkGenerator()
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.insideParkLocation,
            )
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            parkRepo.setSelectedPark(FakeParkRepository.NONE_INTERACTIVE_MAP_PARK_ID)
            val showRepo = FakeShowRepository(isError = false)

            // When
            createViewModel(
                parkRepository = parkRepo,
                showRepository = showRepo,
                locationHandler = fakeLocationHandler,
                wayFindingHandler = fakeWayFindingHandler,
                dynamicLinkGenerator = fakeDynamicLinkGenerator,
            )

            // Then
            underTest.state.test {
                awaitItem().inProgress shouldBe true

                with(awaitItem()) {
                    inProgress shouldBe false
                    errorMessage shouldBe null
                    isDirectionsEnabled shouldBe false

                    showDetailContent.shouldNotBeNull()
                }
            }
        }

    @Test
    fun `on retry after error, state is updated with a show details`() = startTest {
        // Given
        val fakeDynamicLinkGenerator = FakeDynamicLinkGenerator()
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
        )
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(FakeParkRepository.INTERACTIVE_MAP_PARK_ID)
        val showRepo = FakeShowRepository(isError = true)

        // When
        createViewModel(
            parkRepository = parkRepo,
            showRepository = showRepo,
            locationHandler = fakeLocationHandler,
            wayFindingHandler = fakeWayFindingHandler,
            dynamicLinkGenerator = fakeDynamicLinkGenerator,
        )

        // Then
        underTest.state.test {
            awaitItem().inProgress shouldBe true

            with(awaitItem()) {
                errorMessage shouldNotBe null
                inProgress shouldBe false
                showDetailContent shouldBe null
            }

            showRepo.isError = false

            underTest.onViewAction(Retry)

            with(awaitItem()) {
                inProgress shouldBe true
                errorMessage shouldBe null
                showDetailContent shouldBe null
            }

            with(awaitItem()) {
                inProgress shouldBe false
                errorMessage shouldBe null
                showDetailContent shouldNotBe null
            }
        }
    }

    @Test
    fun `way finding is initiated successfully`() = startTest {
        // Given
        val fakeDynamicLinkGenerator = FakeDynamicLinkGenerator()
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
        )
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(FakeParkRepository.INTERACTIVE_MAP_PARK_ID)
        val showRepo = FakeShowRepository(isError = false)

        createViewModel(
            parkRepository = parkRepo,
            showRepository = showRepo,
            locationHandler = fakeLocationHandler,
            wayFindingHandler = fakeWayFindingHandler,
            dynamicLinkGenerator = fakeDynamicLinkGenerator,
        )

        val fakeRide = FakeRideRepository.fakeRide

        // When
        underTest.onViewAction(
            InitiateWayFinding(
                locationName = fakeRide.name,
                location = LocationUiModel(
                    latitude = fakeRide.location.latitude,
                    longitude = fakeRide.location.longitude,
                ),
            ),
        )

        // Then
        fakeWayFindingHandler.locations().test {
            awaitItem().shouldBeNull() // initial value

            with(awaitItem()) {
                this!!.name shouldBe fakeRide.name
                this.latitude shouldBe fakeRide.location.latitude
                this.longitude shouldBe fakeRide.location.longitude
            }
        }

        underTest.state.test {
            awaitItem().shouldNavigateToWayFinding shouldBe true
        }
    }

    @Test
    fun `given way finding has been initiated, nav state can be reset successfully`() = startTest {
        // Given
        val fakeDynamicLinkGenerator = FakeDynamicLinkGenerator()
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
        )
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(FakeParkRepository.INTERACTIVE_MAP_PARK_ID)
        val showRepo = FakeShowRepository(isError = false)

        createViewModel(
            parkRepository = parkRepo,
            showRepository = showRepo,
            locationHandler = fakeLocationHandler,
            wayFindingHandler = fakeWayFindingHandler,
            dynamicLinkGenerator = fakeDynamicLinkGenerator,
        )

        val fakeRide = FakeRideRepository.fakeRide

        underTest.onViewAction(
            InitiateWayFinding(
                locationName = fakeRide.name,
                location = LocationUiModel(
                    latitude = fakeRide.location.latitude,
                    longitude = fakeRide.location.longitude,
                ),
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
        showRepository: ShowRepository,
        uiMapper: ShowUiMapper = ShowUiMapper(
            stringResolver = get(),
            dateTimeProvider = FakeDateTimeProvider(),
            localeProvider = get(),
        ),
        errorHandler: ErrorHandler = get(),
        locationHandler: LocationHandler,
        wayFindingHandler: WayFindingHandler,
        dynamicLinkGenerator: DynamicLinkGenerator,
    ) {
        underTest = ShowDetailViewModel(
            args = Args(showId = TEST_SHOW_ID),
            parkRepository = parkRepository,
            showRepository = showRepository,
            uiMapper = uiMapper,
            errorHandler = errorHandler,
            locationHandler = locationHandler,
            wayFindingHandler = wayFindingHandler,
            dynamicLinkGenerator = dynamicLinkGenerator,
            analyticsHandler = AnalyticsHandler(emptyList()),
        )
    }
}
