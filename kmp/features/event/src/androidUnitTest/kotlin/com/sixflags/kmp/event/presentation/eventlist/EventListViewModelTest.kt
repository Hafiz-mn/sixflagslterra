package com.sixflags.kmp.event.presentation.eventlist

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.event.EventRepository
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeEventRepository
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.EVENTS_TITLE
import com.sixflags.kmp.core.ui.model.event.EventUiModel
import com.sixflags.kmp.core.ui.presentation.event.EventUiMapper
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler.Companion.insideParkLocation
import com.sixflags.kmp.event.presentation.eventlist.model.EventListAction.Retry
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.koin.test.get
import kotlin.test.Test

internal class EventListViewModelTest : BaseTest<EventListViewModel>() {

    override lateinit var underTest: EventListViewModel

    @Test
    fun `on init, state is updated with a list of events`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = insideParkLocation,
        )
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)
        val eventRepo = FakeEventRepository(isError = false)

        // When
        createViewModel(
            parkRepository = parkRepo,
            eventRepository = eventRepo,
        )

        // Then
        underTest.state.test {
            awaitItem().inProgress shouldBe true

            with(awaitItem()) {
                inProgress shouldBe false
                events.shouldNotBeEmpty()
                titleText shouldBe EVENTS_TITLE
                errorMessage shouldBe null
            }
            underTest.logEventViewAnalyticsEvent(
                EventUiModel(1, "", "", "", "", null, true, null),
            )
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
        val eventRepo = FakeEventRepository(isError = true)

        // When
        createViewModel(
            parkRepository = parkRepo,
            eventRepository = eventRepo,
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
    fun `on retry after error, state is updated with a event list`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = insideParkLocation,
        )
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)
        val eventRepo = FakeEventRepository(isError = true)

        // When
        createViewModel(
            parkRepository = parkRepo,
            eventRepository = eventRepo,
        )

        // Then
        underTest.state.test {
            awaitItem().inProgress shouldBe true

            with(awaitItem()) {
                errorMessage shouldNotBe null
                inProgress shouldBe false
                events.shouldBeEmpty()
            }

            eventRepo.isError = false

            underTest.onViewAction(Retry)

            with(awaitItem()) {
                inProgress shouldBe true
                errorMessage shouldBe null
                events.shouldBeEmpty()
            }

            with(awaitItem()) {
                inProgress shouldBe false
                errorMessage shouldBe null
                events.shouldNotBeEmpty()
            }
        }
    }

    private fun createViewModel(
        parkRepository: ParkRepository,
        eventRepository: EventRepository,
        uiMapper: EventUiMapper = EventUiMapper(
            stringResolver = get(),
            localeProvider = get(),
        ),
        errorHandler: ErrorHandler = get(),
    ) {
        underTest = EventListViewModel(
            parkRepository = parkRepository,
            eventRepository = eventRepository,
            uiMapper = uiMapper,
            errorHandler = errorHandler,
            analyticsHandler = AnalyticsHandler(emptyList()),
        )
    }
}
