package com.sixflags.kmp.home.presentation.selectpark.list

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.model.Event
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.FakeEventBus
import com.sixflags.kmp.core.test.fakes.FakeLocaleProvider
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.ui.model.RootDestination.ParkHome
import com.sixflags.kmp.core.ui.model.RootDestinationChange
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.EventBus
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.home.presentation.selectpark.SelectParkUiMapper
import com.sixflags.kmp.home.presentation.selectpark.list.model.SelectParkListAction.ExplorePark
import com.sixflags.kmp.home.presentation.selectpark.list.model.SelectParkListAction.ToggleSearch
import com.sixflags.kmp.home.presentation.selectpark.list.model.SelectParkListAction.UpdateSearchTextFilterParks
import com.sixflags.kmp.home.presentation.selectpark.model.SelectParkItem.SelectParkUiModel
import io.kotest.inspectors.shouldForAll
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldBeEmpty
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableSharedFlow
import org.koin.test.get
import kotlin.test.Test

internal class SelectParkListViewModelTest : BaseTest<SelectParkListViewModel>() {

    private val fakeEvents = MutableSharedFlow<Event>()
    private val fakeEventBus: EventBus = FakeEventBus(fakeEvents)
    override lateinit var underTest: SelectParkListViewModel

    @Test
    fun `given location enabled and api succeeds when screen loads then parks are displayed`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeParkRepo = FakeParkRepository(isError = false, fakeLocationHandler)

            createViewModel(locationHandler = fakeLocationHandler, parkRepository = fakeParkRepo)

            underTest.state.test {
                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    listItems.shouldBeEmpty()
                    errorMessage.shouldBeNull()
                    isSearching.shouldBeFalse()
                    searchText.shouldBeEmpty()
                }
                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    listItems.shouldNotBeEmpty()
                    errorMessage.shouldBeNull()
                    isSearching.shouldBeFalse()
                    searchText.shouldBeEmpty()
                }
            }
        }

    @Test
    fun `given location disabled and api succeeds when screen loads then parks are displayed`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = false,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeParkRepo = FakeParkRepository(isError = false, fakeLocationHandler)

            createViewModel(locationHandler = fakeLocationHandler, parkRepository = fakeParkRepo)

            underTest.state.test {
                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    listItems.shouldBeEmpty()
                    errorMessage.shouldBeNull()
                    isSearching.shouldBeFalse()
                    searchText.shouldBeEmpty()
                }
                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    listItems.shouldNotBeEmpty()
                    errorMessage.shouldBeNull()
                    isSearching.shouldBeFalse()
                    searchText.shouldBeEmpty()
                }
            }
        }

    @Test
    fun `given api fails when screen loads then error is displayed`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeParkRepo = FakeParkRepository(isError = true, fakeLocationHandler)

            createViewModel(locationHandler = fakeLocationHandler, parkRepository = fakeParkRepo)

            underTest.state.test {
                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    listItems.shouldBeEmpty()
                    errorMessage.shouldBeNull()
                    isSearching.shouldBeFalse()
                    searchText.shouldBeEmpty()
                }
                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    listItems.shouldBeEmpty()
                    errorMessage.shouldNotBeNull()
                    isSearching.shouldBeFalse()
                    searchText.shouldBeEmpty()
                }
            }
        }

    @Test
    fun `given screen is loaded when search is focused and cancelled then ui updates`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeParkRepo = FakeParkRepository(isError = false, fakeLocationHandler)

            createViewModel(locationHandler = fakeLocationHandler, parkRepository = fakeParkRepo)

            underTest.state.test {
                awaitItem() // loading state
                awaitItem() // data state

                underTest.onViewAction(ToggleSearch(true))

                awaitItem().isSearching.shouldBeTrue()

                underTest.onViewAction(ToggleSearch())
                awaitItem().isSearching.shouldBeFalse()

                underTest.onViewAction(ToggleSearch(false))
                awaitItem().isSearching.shouldBeTrue()
            }
        }

    @Test
    fun `given screen is searching when search text is input then parks are filtered`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeParkRepo = FakeParkRepository(isError = false, fakeLocationHandler)

            createViewModel(locationHandler = fakeLocationHandler, parkRepository = fakeParkRepo)

            underTest.state.test {
                awaitItem() // loading state
                awaitItem() // data state

                underTest.onViewAction(ToggleSearch())

                awaitItem().isSearching.shouldBeTrue()

                val searchText = "texas"
                underTest.onViewAction(UpdateSearchTextFilterParks(searchText))
                with(awaitItem()) {
                    listItems.count() shouldBe 3
                    listItems.shouldForAll { it.shouldBeInstanceOf<SelectParkUiModel>() }
                    listItems.shouldForAll {
                        (it as SelectParkUiModel).name.contains(searchText, ignoreCase = true)
                    }
                }
            }
        }

    @Test
    fun `Given parks are displayed, when user clicks on park, then navigate to park home`() =
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeParkRepo = FakeParkRepository(isError = false, fakeLocationHandler)

            createViewModel(locationHandler = fakeLocationHandler, parkRepository = fakeParkRepo)
            val parkId = 1

            fakeEventBus.getEvents().test events@{
                underTest.state.test {
                    awaitItem() // Loading state
                    awaitItem() // Content state

                    // When
                    underTest.onViewAction(ExplorePark(parkId))

                    // Then
                    with(this@events.awaitItem()) {
                        shouldBeInstanceOf<RootDestinationChange>()
                        destination.shouldBeInstanceOf<ParkHome>()
                    }
                }
            }
        }

    private fun createViewModel(
        errorHandler: ErrorHandler = get(),
        parkRepository: ParkRepository,
        locationHandler: LocationHandler,
        uiMapper: SelectParkUiMapper = SelectParkUiMapper(
            locationHandler,
            get(),
            FakeLocaleProvider(),
        ),
        eventBus: EventBus = fakeEventBus,
    ) {
        underTest = SelectParkListViewModel(
            errorHandler = errorHandler,
            parkRepository = parkRepository,
            locationHandler = locationHandler,
            uiMapper = uiMapper,
            eventBus = eventBus,
        )
    }
}
