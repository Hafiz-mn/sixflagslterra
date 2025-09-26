package com.sixflags.kmp.home.presentation.selectpark.map

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.model.Event
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.FakeEventBus
import com.sixflags.kmp.core.test.fakes.FakeLocaleProvider
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.model.RootDestination
import com.sixflags.kmp.core.ui.model.RootDestinationChange
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.EventBus
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.home.presentation.selectpark.SelectParkUiMapper
import com.sixflags.kmp.home.presentation.selectpark.map.model.SelectParkMapAction.ClearSelectedPark
import com.sixflags.kmp.home.presentation.selectpark.map.model.SelectParkMapAction.ExplorePark
import com.sixflags.kmp.home.presentation.selectpark.map.model.SelectParkMapAction.SelectPark
import com.sixflags.kmp.home.presentation.selectpark.model.SelectParkItem.SelectParkUiModel
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableSharedFlow
import org.koin.test.get
import kotlin.test.Test

internal class SelectParkMapViewModelTest : BaseTest<SelectParkMapViewModel>() {

    override lateinit var underTest: SelectParkMapViewModel
    private val fakeEvents = MutableSharedFlow<Event>()
    private val fakeEventBus = FakeEventBus(fakeEvents)

    @Test
    fun ` given location is enabled and api call is successful then parks are displayed`() {
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )

            val fakeParkRepo = FakeParkRepository(isError = false, fakeLocationHandler)

            createViewModel(
                parkRepository = fakeParkRepo,
                locationHandler = fakeLocationHandler,
                eventBus = fakeEventBus,
            )

            underTest.state.test {
                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    errorMessage.shouldBeNull()
                    parks.shouldBeEmpty()
                    selectedPark.shouldBeNull()
                }
                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    errorMessage.shouldBeNull()
                    parks.shouldNotBeEmpty()
                    selectedPark.shouldBeNull()
                }
            }
        }
    }

    @Test
    fun `given location is disabled when screen loads then parks are displayed`() {
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = false,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )

            val fakeParkRepo = FakeParkRepository(isError = false, fakeLocationHandler)

            createViewModel(
                parkRepository = fakeParkRepo,
                locationHandler = fakeLocationHandler,
                eventBus = fakeEventBus,
            )

            underTest.state.test {
                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    errorMessage.shouldBeNull()
                    parks.shouldBeEmpty()
                    selectedPark.shouldBeNull()
                }
                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    errorMessage.shouldBeNull()
                    parks.shouldNotBeEmpty()
                    selectedPark.shouldBeNull()
                }
            }
        }
    }

    @Test
    fun `given api call fails when screen loads then error is displayed`() {
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )

            val fakeParkRepo = FakeParkRepository(isError = true, fakeLocationHandler)
            val fakeEventBus = FakeEventBus(MutableSharedFlow())

            createViewModel(
                parkRepository = fakeParkRepo,
                locationHandler = fakeLocationHandler,
                eventBus = fakeEventBus,
            )

            underTest.state.test {
                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    errorMessage.shouldBeNull()
                    parks.shouldBeEmpty()
                    selectedPark.shouldBeNull()
                }
                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    errorMessage.shouldNotBeNull()
                    parks.shouldBeEmpty()
                    selectedPark.shouldBeNull()
                }
            }
        }
    }

    @Test
    fun `given park is selected then selected park is set`() {
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )

            val fakeParkRepo = FakeParkRepository(isError = false, fakeLocationHandler)

            createViewModel(
                parkRepository = fakeParkRepo,
                locationHandler = fakeLocationHandler,
                eventBus = fakeEventBus,
            )

            underTest.state.test {
                awaitItem() // init state
                val state = awaitItem() // content state
                val selectedPark = state.parks.first { uiModel ->
                    uiModel is SelectParkUiModel
                } as SelectParkUiModel
                underTest.onViewAction(SelectPark(selectedPark))
                awaitItem().selectedPark shouldBe selectedPark
            }
        }
    }

    @Test
    fun `given explore park is clicked then navigate Home`() {
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )

            val fakeParkRepo = FakeParkRepository(isError = false, fakeLocationHandler)

            createViewModel(
                parkRepository = fakeParkRepo,
                locationHandler = fakeLocationHandler,
                eventBus = fakeEventBus,
            )
            underTest.state.test {
                awaitItem() // init state
                val state = awaitItem() // content state
                val selectedPark = state.parks.first { uiModel ->
                    uiModel is SelectParkUiModel
                } as SelectParkUiModel
                fakeEvents.test {
                    underTest.onViewAction(ExplorePark(selectedPark))
                    val event = awaitItem()
                    (event as RootDestinationChange).destination.shouldBeInstanceOf<RootDestination.ParkHome>()
                }
            }
        }
    }

    @Test
    fun `when clear selected park, park dialog disappears`() {
        startTest {
            // Given
            val fakeLocationHandler = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )

            val fakeParkRepo = FakeParkRepository(isError = false, fakeLocationHandler)

            createViewModel(
                parkRepository = fakeParkRepo,
                locationHandler = fakeLocationHandler,
                eventBus = fakeEventBus,
            )
            underTest.state.test {
                awaitItem() // init state
                val state = awaitItem() // content state
                val selectedPark = state.parks.first { uiModel ->
                    uiModel is SelectParkUiModel
                } as SelectParkUiModel
                underTest.onViewAction(SelectPark(selectedPark))
                awaitItem()
                // When
                underTest.onViewAction(ClearSelectedPark)
                // Then
                awaitItem().selectedPark.shouldBeNull()
            }
        }
    }

    private fun createViewModel(
        parkRepository: ParkRepository,
        errorHandler: ErrorHandler = get(),
        locationHandler: LocationHandler,
        eventBus: EventBus,
        uiMapper: SelectParkUiMapper = SelectParkUiMapper(
            locationHandler,
            get(),
            FakeLocaleProvider(),
        ),
    ) {
        underTest = SelectParkMapViewModel(
            parkRepository = parkRepository,
            errorHandler = errorHandler,
            locationHandler = locationHandler,
            eventBus = eventBus,
            uiMapper = uiMapper,
            analyticsHandler = AnalyticsHandler(emptyList()),
        )
    }
}
