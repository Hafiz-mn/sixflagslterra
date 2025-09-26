package com.sixflags.kmp.ride.presentation.ridedetail

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.ride.RideRepository
import com.sixflags.kmp.core.model.WayFindingLocation
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.FakeWayFindingHandler
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakeParkRepository.Companion.INTERACTIVE_MAP_PARK_ID
import com.sixflags.kmp.core.test.fakes.FakeParkRepository.Companion.NONE_INTERACTIVE_MAP_PARK_ID
import com.sixflags.kmp.core.test.fakes.FakeRideRepository
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.deeplinks.DynamicLinkGenerator
import com.sixflags.kmp.core.ui.deeplinks.FakeDynamicLinkGenerator
import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.WayFindingHandler
import com.sixflags.kmp.ride.presentation.RideUiMapper
import com.sixflags.kmp.ride.presentation.ridedetail.RideDetailViewModel.Args
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailAction.InitiateWayFinding
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailAction.Refresh
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailAction.ResetNavigationState
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailAction.Retry
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailContent.InfoComponent
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailContent.StatsGridComponent
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailContent.StatsListComponent
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailContent.TextComponent
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailContent.VideoComponent
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel.OPEN
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Test
import org.koin.test.get

internal class RideDetailViewModelTest : BaseTest<RideDetailViewModel>() {

    private companion object {
        const val TEST_RIDE_ID = 1
    }

    private val fakeLocations = MutableStateFlow<WayFindingLocation?>(null)
    private val fakeWayFindingHandler: WayFindingHandler = FakeWayFindingHandler(fakeLocations)

    override lateinit var underTest: RideDetailViewModel

    @Test
    fun `on init, state is updated with a ride detail components`() = startTest {
        // Given
        val fakeDynamicLinkGenerator = FakeDynamicLinkGenerator()
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
        )
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(INTERACTIVE_MAP_PARK_ID)
        val rideRepo = FakeRideRepository(isError = false)

        // When
        createViewModel(
            parkRepository = parkRepo,
            rideRepository = rideRepo,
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
                showDirectionsCta shouldBe true
                shareUrl shouldNotBe ""
                rideStatus shouldBe OPEN

                detailsComponents.map { it::class }.shouldContainExactly(
                    InfoComponent::class,
                    StatsListComponent::class,
                    TextComponent::class,
                    StatsGridComponent::class,
                    VideoComponent::class,
                )
            }
        }
    }

    @Test
    fun `on refresh after initial load, state updated with ride details components`() = startTest {
        // Given
        val fakeDynamicLinkGenerator = FakeDynamicLinkGenerator()
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
        )
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(INTERACTIVE_MAP_PARK_ID)
        val rideRepo = FakeRideRepository(isError = false)

        // When
        createViewModel(
            parkRepository = parkRepo,
            rideRepository = rideRepo,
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
                showDirectionsCta shouldBe true
                shareUrl shouldNotBe ""
                rideStatus shouldBe OPEN

                detailsComponents.map { it::class }.shouldContainExactly(
                    InfoComponent::class,
                    StatsListComponent::class,
                    TextComponent::class,
                    StatsGridComponent::class,
                    VideoComponent::class,
                )

                underTest.onViewAction(Refresh)

                with(awaitItem()) {
                    inProgress shouldBe false
                    isRefreshing shouldBe true

                    detailsComponents.map { it::class }.shouldContainExactly(
                        InfoComponent::class,
                        StatsListComponent::class,
                        TextComponent::class,
                        StatsGridComponent::class,
                        VideoComponent::class,
                    )
                }

                with(awaitItem()) {
                    inProgress shouldBe false
                    isRefreshing shouldBe false

                    detailsComponents.map { it::class }.shouldContainExactly(
                        InfoComponent::class,
                        StatsListComponent::class,
                        TextComponent::class,
                        StatsGridComponent::class,
                        VideoComponent::class,
                    )
                }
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
        parkRepo.setSelectedPark(INTERACTIVE_MAP_PARK_ID)
        val rideRepo = FakeRideRepository(isError = false)

        // When
        createViewModel(
            parkRepository = parkRepo,
            rideRepository = rideRepo,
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
                showDirectionsCta shouldBe true
                shareUrl shouldBe ""

                detailsComponents.map { it::class }.shouldContainExactly(
                    InfoComponent::class,
                    StatsListComponent::class,
                    TextComponent::class,
                    StatsGridComponent::class,
                    VideoComponent::class,
                )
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
        parkRepo.setSelectedPark(INTERACTIVE_MAP_PARK_ID)
        val rideRepo = FakeRideRepository(isError = true)

        // When
        createViewModel(
            parkRepository = parkRepo,
            rideRepository = rideRepo,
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
                detailsComponents.shouldBeEmpty()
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
        parkRepo.setSelectedPark(INTERACTIVE_MAP_PARK_ID)
        val rideRepo = FakeRideRepository(isError = false)

        // When
        createViewModel(
            parkRepository = parkRepo,
            rideRepository = rideRepo,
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
                showDirectionsCta shouldBe false

                detailsComponents.shouldNotBeEmpty()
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
            parkRepo.setSelectedPark(NONE_INTERACTIVE_MAP_PARK_ID)
            val rideRepo = FakeRideRepository(isError = false)

            // When
            createViewModel(
                parkRepository = parkRepo,
                rideRepository = rideRepo,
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
                    showDirectionsCta shouldBe false

                    detailsComponents.shouldNotBeEmpty()
                }
            }
        }

    @Test
    fun `on retry after error, state is updated with a ride detail components`() = startTest {
        // Given
        val fakeDynamicLinkGenerator = FakeDynamicLinkGenerator()
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
        )
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(INTERACTIVE_MAP_PARK_ID)
        val rideRepo = FakeRideRepository(isError = true)

        // When
        createViewModel(
            parkRepository = parkRepo,
            rideRepository = rideRepo,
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
                detailsComponents.shouldBeEmpty()
            }

            rideRepo.isError = false

            underTest.onViewAction(Retry)

            with(awaitItem()) {
                inProgress shouldBe true
                errorMessage shouldBe null
                detailsComponents.shouldBeEmpty()
            }

            with(awaitItem()) {
                inProgress shouldBe false
                errorMessage shouldBe null
                detailsComponents.shouldNotBeEmpty()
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
        parkRepo.setSelectedPark(INTERACTIVE_MAP_PARK_ID)
        val rideRepo = FakeRideRepository(isError = false)

        createViewModel(
            parkRepository = parkRepo,
            rideRepository = rideRepo,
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
        parkRepo.setSelectedPark(INTERACTIVE_MAP_PARK_ID)
        val rideRepo = FakeRideRepository(isError = false)

        createViewModel(
            parkRepository = parkRepo,
            rideRepository = rideRepo,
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
        rideRepository: RideRepository,
        uiMapper: RideUiMapper = RideUiMapper(
            stringResolver = get(),
        ),
        errorHandler: ErrorHandler = get(),
        locationHandler: LocationHandler,
        wayFindingHandler: WayFindingHandler,
        dynamicLinkGenerator: DynamicLinkGenerator,
    ) {
        underTest = RideDetailViewModel(
            args = Args(rideId = TEST_RIDE_ID),
            parkRepository = parkRepository,
            rideRepository = rideRepository,
            uiMapper = uiMapper,
            errorHandler = errorHandler,
            locationHandler = locationHandler,
            wayFindingHandler = wayFindingHandler,
            dynamicLinkGenerator = dynamicLinkGenerator,
            analyticsHandler = AnalyticsHandler(emptyList()),
        )
    }
}
