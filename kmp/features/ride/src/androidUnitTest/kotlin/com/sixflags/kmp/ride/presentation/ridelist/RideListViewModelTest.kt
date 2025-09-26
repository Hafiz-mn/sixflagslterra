package com.sixflags.kmp.ride.presentation.ridelist

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.ride.RideRepository
import com.sixflags.kmp.core.domain.ride.model.RideType
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakeRideFilterHandler
import com.sixflags.kmp.core.test.fakes.FakeRideRepository
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.model.RideTypeUiModel
import com.sixflags.kmp.core.util.RideFilterHandler
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler.Companion.insideParkLocation
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.ride.presentation.RideUiMapper
import com.sixflags.kmp.ride.presentation.ridelist.model.RideListAction
import com.sixflags.kmp.ride.presentation.ridelist.model.RideListAction.Refresh
import io.kotest.inspectors.shouldForAll
import io.kotest.inspectors.shouldForSome
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldBeEmpty
import io.kotest.matchers.string.shouldContainIgnoringCase
import kotlinx.coroutines.flow.MutableStateFlow
import org.koin.test.get
import kotlin.test.Test

internal class RideListViewModelTest : BaseTest<RideListViewModel>() {

    override lateinit var underTest: RideListViewModel
    private val fakeRideType = MutableStateFlow<RideType?>(null)
    private val fakeRideFilterHandler = FakeRideFilterHandler(fakeRideType)

    @Test
    fun `given user has passes loaded, on init, state is updated with header values and a list of rides`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = insideParkLocation,
            )
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            val rideRepo = FakeRideRepository(isError = false)

            createViewModel(
                parkRepository = parkRepo,
                rideRepository = rideRepo,
                rideFilterHandler = fakeRideFilterHandler,
            )

            // When
            parkRepo.setSelectedPark(1)

            // Then
            underTest.state.test {
                awaitItem().inProgress shouldBe true

                with(awaitItem()) {
                    inProgress shouldBe true
                    parkName shouldNotBe ""
                    rides.shouldBeEmpty()
                }

                with(awaitItem()) {
                    inProgress shouldBe false
                    rides.shouldNotBeEmpty()
                    errorMessage shouldBe null
                }
            }
        }

    @Test
    fun `given list rides previously loaded, on refresh, state is updated with updated list of rides`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = insideParkLocation,
            )
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            val rideRepo = FakeRideRepository(isError = false)

            createViewModel(
                parkRepository = parkRepo,
                rideRepository = rideRepo,
                rideFilterHandler = fakeRideFilterHandler,
            )

            // When
            parkRepo.setSelectedPark(1)

            // Then
            underTest.state.test {
                awaitItem().inProgress shouldBe true

                with(awaitItem()) {
                    inProgress shouldBe true
                    parkName shouldNotBe ""
                    rides.shouldBeEmpty()
                }

                with(awaitItem()) {
                    inProgress shouldBe false
                    rides.shouldNotBeEmpty()
                    errorMessage shouldBe null
                }

                underTest.onViewAction(Refresh)

                with(awaitItem()) {
                    inProgress shouldBe false
                    isRefreshing shouldBe true
                }

                with(awaitItem()) {
                    inProgress shouldBe false
                    isRefreshing shouldBe false
                }
            }
        }

    @Test
    fun `given user does not have passes loaded, on init, state is updated with header values and a list of rides`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = insideParkLocation,
            )
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            val rideRepo = FakeRideRepository(isError = false)

            createViewModel(
                parkRepository = parkRepo,
                rideRepository = rideRepo,
                rideFilterHandler = fakeRideFilterHandler,
            )

            // When
            parkRepo.setSelectedPark(1)

            // Then
            underTest.state.test {
                awaitItem().inProgress shouldBe true

                with(awaitItem()) {
                    inProgress shouldBe true
                    parkName shouldNotBe ""
                    rides.shouldBeEmpty()
                }

                with(awaitItem()) {
                    inProgress shouldBe false
                    rides.shouldNotBeEmpty()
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
        val rideRepo = FakeRideRepository(isError = true)

        createViewModel(
            parkRepository = parkRepo,
            rideRepository = rideRepo,
            rideFilterHandler = fakeRideFilterHandler,
        )

        // When
        parkRepo.setSelectedPark(1)

        // Then
        underTest.state.test {
            awaitItem().inProgress shouldBe true

            with(awaitItem()) {
                inProgress shouldBe true
                parkName shouldNotBe ""
                rides.shouldBeEmpty()
            }

            with(awaitItem()) {
                errorMessage shouldNotBe null
                inProgress shouldBe false
            }
        }
    }

    @Test
    fun `when user select ride type filter, then rides matches the selected type`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = insideParkLocation,
        )
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)
        val rideRepo = FakeRideRepository(isError = false)

        // When
        createViewModel(
            parkRepository = parkRepo,
            rideRepository = rideRepo,
            rideFilterHandler = fakeRideFilterHandler,
        )

        // Then
        underTest.state.test {
            with(awaitItem()) {
                inProgress shouldBe true
                selectedRideType.shouldBeNull()
            }

            awaitItem()

            val testRideType = RideTypeUiModel.FAMILY
            underTest.onViewAction(RideListAction.ToggleRideTypeFilter(testRideType))

            awaitItem()
            with(awaitItem()) {
                inProgress shouldBe false
                selectedRideType shouldBe testRideType
                rides.shouldNotBeEmpty()
                rides.shouldForAll { it.type shouldBe testRideType }
            }
        }
    }

    @Test
    fun `when user re-selects ride type filter, then rides type filter is deselected`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = insideParkLocation,
            )
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            parkRepo.setSelectedPark(1)
            val rideRepo = FakeRideRepository(isError = false)

            // When
            createViewModel(
                parkRepository = parkRepo,
                rideRepository = rideRepo,
                rideFilterHandler = fakeRideFilterHandler,
            )

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    inProgress shouldBe true
                    selectedRideType.shouldBeNull()
                }

                awaitItem()

                val testRideType = RideTypeUiModel.FAMILY
                underTest.onViewAction(RideListAction.ToggleRideTypeFilter(testRideType))

                awaitItem()
                with(awaitItem()) {
                    selectedRideType shouldBe testRideType
                }

                underTest.onViewAction(RideListAction.ToggleRideTypeFilter(testRideType))

                with(awaitItem()) {
                    selectedRideType.shouldBeNull()
                    rides.shouldForSome { it.type shouldBe testRideType }
                }
            }
        }

    @Test
    fun `when user enters a search query, then rides are filtered matching the query`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = insideParkLocation,
            )
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            parkRepo.setSelectedPark(1)
            val rideRepo = FakeRideRepository(isError = false)

            // When
            createViewModel(
                parkRepository = parkRepo,
                rideRepository = rideRepo,
                rideFilterHandler = fakeRideFilterHandler,
            )

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    inProgress shouldBe true
                    searchText.shouldBeEmpty()
                }

                awaitItem()

                val fakeSearchText = "Kids"
                underTest.onViewAction(RideListAction.SearchRides(fakeSearchText))
                with(awaitItem()) {
                    inProgress shouldBe false
                    searchText shouldBe fakeSearchText
                    rides.shouldNotBeEmpty()
                    rides.shouldForAll { it.name shouldContainIgnoringCase fakeSearchText }
                }
            }
        }

    @Test
    fun `when user clears search text, then state is updated`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = insideParkLocation,
        )
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)
        val rideRepo = FakeRideRepository(isError = false)

        // When
        createViewModel(
            parkRepository = parkRepo,
            rideRepository = rideRepo,
            rideFilterHandler = fakeRideFilterHandler,
        )

        // Then
        underTest.state.test {
            with(awaitItem()) {
                inProgress shouldBe true
                searchText.shouldBeEmpty()
            }

            awaitItem()

            underTest.onViewAction(RideListAction.ToggleSearch())

            with(awaitItem()) {
                isSearching shouldBe true
                searchText.shouldBeEmpty()
                rides.shouldNotBeEmpty()
            }

            val fakeSearchText = "Testing invalid search"
            underTest.onViewAction(RideListAction.SearchRides(fakeSearchText))

            with(awaitItem()) {
                isSearching shouldBe true
                searchText shouldBe fakeSearchText
                rides.shouldBeEmpty()
            }

            underTest.onViewAction(RideListAction.ToggleSearch())

            with(awaitItem()) {
                isSearching shouldBe false
                searchText.shouldBeEmpty()
                rides.shouldNotBeEmpty()
            }
        }
    }

    private fun createViewModel(
        parkRepository: ParkRepository,
        rideRepository: RideRepository,
        uiMapper: RideUiMapper = RideUiMapper(
            stringResolver = get(),
        ),
        errorHandler: ErrorHandler = get(),
        rideFilterHandler: RideFilterHandler,
        stringResolver: StringResolver = get(),
    ) {
        underTest = RideListViewModel(
            parkRepository = parkRepository,
            rideRepository = rideRepository,
            uiMapper = uiMapper,
            errorHandler = errorHandler,
            rideFilterHandler = rideFilterHandler,
            stringResolver = stringResolver,
            analyticsHandler = AnalyticsHandler(emptyList()),
        )
    }
}
