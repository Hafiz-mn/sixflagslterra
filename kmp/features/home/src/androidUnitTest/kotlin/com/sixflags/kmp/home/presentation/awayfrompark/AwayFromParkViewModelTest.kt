package com.sixflags.kmp.home.presentation.awayfrompark

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.event.EventRepository
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.model.Event
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.FakeEventBus
import com.sixflags.kmp.core.test.fakes.FakeEventRepository
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakePassRepository
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.model.RootDestination.ParkHome
import com.sixflags.kmp.core.ui.model.RootDestinationChange
import com.sixflags.kmp.core.ui.presentation.event.EventUiMapper
import com.sixflags.kmp.core.ui.sessionManager.FakeQMSessionManager
import com.sixflags.kmp.core.ui.sessionManager.QMSessionManager
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.EventBus
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkAction
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkAction.DismissLocationBanner
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkAction.ExplorePark
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkAction.RefreshLocationPermissions
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkAction.ReloadContent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.CoasterComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.EventsComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.MyPassesComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.ParksRowComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.SelectParkComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.TicketPassComponent
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableSharedFlow
import org.koin.test.get
import org.koin.test.inject
import kotlin.test.Test

class AwayFromParkViewModelTest : BaseTest<AwayFromParkViewModel>() {
    private val dateTimeProvider: DateTimeProvider by inject()
    private val fakeEvents = MutableSharedFlow<Event>()
    private val fakeEventBus: EventBus = FakeEventBus(fakeEvents)
    override lateinit var underTest: AwayFromParkViewModel

    @Test
    fun `Given user has location and has pass, expected component list is rendered`() =
        startTest {
            // Given
            val fakeLocationHandler =
                FakeLocationHandler(
                    permissionEnabled = true,
                    currentLocation = FakeLocationHandler.closeToParkLocation,
                    locationSink = MutableSharedFlow(),
                )
            val fakeParkRepo =
                FakeParkRepository(
                    isError = false,
                    locationHandler = fakeLocationHandler,
                )
            val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)
            val eventRepo = FakeEventRepository(isError = false)
            val expectedContentCount = 5

            // When
            createViewModel(
                parkRepository = fakeParkRepo,
                locationHandler = fakeLocationHandler,
                passRepository = fakeTicketRepo,
                eventRepository = eventRepo,
            )

            underTest.state.test {
                with(awaitItem()) {
                    contentItems.shouldBeEmpty()
                    errorMessage.shouldBeNull()
                }
                with(awaitItem()) {
                    showEnableLocation.shouldBeFalse()
                    showUploadPassCta.shouldBeFalse()
                    showViewPassesCta.shouldBeTrue()
                    contentItems.count() shouldBe expectedContentCount
                    with(contentItems[0]) {
                        shouldBeInstanceOf<ParksRowComponent>()
                        isStartBlock.shouldBeTrue()
                        isEndBlock.shouldBeFalse()
                        parks.count() shouldBe 1
                    }
                    with(contentItems[1]) {
                        shouldBeInstanceOf<MyPassesComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[2]) {
                        shouldBeInstanceOf<CoasterComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[3]) {
                        shouldBeInstanceOf<ParksRowComponent>()
                        isStartBlock.shouldBeTrue()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[4]) {
                        shouldBeInstanceOf<EventsComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                }
            }
        }

    @Test
    fun `Given user has location and NO pass, expected component list is rendered`() =
        startTest {
            // Given
            val fakeLocationHandler =
                FakeLocationHandler(
                    permissionEnabled = true,
                    currentLocation = FakeLocationHandler.closeToParkLocation,
                    locationSink = MutableSharedFlow(),
                )
            val fakeParkRepo =
                FakeParkRepository(
                    isError = false,
                    locationHandler = fakeLocationHandler,
                )
            val eventRepo = FakeEventRepository(isError = false)
            val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = true)
            val expectedContentCount = 4

            // When
            createViewModel(
                parkRepository = fakeParkRepo,
                locationHandler = fakeLocationHandler,
                passRepository = fakeTicketRepo,
                eventRepository = eventRepo,
            )

            underTest.state.test {
                with(awaitItem()) {
                    contentItems.shouldBeEmpty()
                    errorMessage.shouldBeNull()
                }
                with(awaitItem()) {
                    showEnableLocation.shouldBeFalse()
                    showUploadPassCta.shouldBeTrue()
                    showViewPassesCta.shouldBeFalse()
                    contentItems.count() shouldBe expectedContentCount
                    with(contentItems[0]) {
                        shouldBeInstanceOf<TicketPassComponent>()
                        isStartBlock.shouldBeTrue()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[1]) {
                        shouldBeInstanceOf<SelectParkComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[2]) {
                        shouldBeInstanceOf<ParksRowComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeTrue()
                    }
                    with(contentItems[3]) {
                        shouldBeInstanceOf<EventsComponent>()
                        isStartBlock.shouldBeTrue()
                        isEndBlock.shouldBeFalse()
                    }
                }
            }
        }

    @Test
    fun `Given user has NO location and has pass, expected component list is rendered`() =
        startTest {
            // Given
            val fakeLocationHandler =
                FakeLocationHandler(
                    permissionEnabled = false,
                    currentLocation = FakeLocationHandler.closeToParkLocation,
                    locationSink = MutableSharedFlow(),
                )
            val fakeParkRepo =
                FakeParkRepository(
                    isError = false,
                    locationHandler = fakeLocationHandler,
                )
            val eventRepo = FakeEventRepository(isError = false)
            val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)
            val expectedContentCount = 5

            // When
            createViewModel(
                parkRepository = fakeParkRepo,
                locationHandler = fakeLocationHandler,
                passRepository = fakeTicketRepo,
                eventRepository = eventRepo,
            )

            underTest.state.test {
                with(awaitItem()) {
                    contentItems.shouldBeEmpty()
                    errorMessage.shouldBeNull()
                }
                with(awaitItem()) {
                    showEnableLocation.shouldBeTrue()
                    showUploadPassCta.shouldBeFalse()
                    contentItems.count() shouldBe expectedContentCount
                    with(contentItems[0]) {
                        shouldBeInstanceOf<ParksRowComponent>()
                        isStartBlock.shouldBeTrue()
                        isEndBlock.shouldBeFalse()
                        parks.count() shouldBe 1
                    }
                    with(contentItems[1]) {
                        shouldBeInstanceOf<MyPassesComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[2]) {
                        shouldBeInstanceOf<CoasterComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[3]) {
                        shouldBeInstanceOf<ParksRowComponent>()
                        isStartBlock.shouldBeTrue()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[4]) {
                        shouldBeInstanceOf<EventsComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeFalse()
                    }
                }
            }
        }

    @Test
    fun `Given user has NO location and NO pass, expected component list is rendered`() =
        startTest {
            // Given
            val fakeLocationHandler =
                FakeLocationHandler(
                    permissionEnabled = false,
                    currentLocation = FakeLocationHandler.closeToParkLocation,
                    locationSink = MutableSharedFlow(),
                )
            val fakeParkRepo =
                FakeParkRepository(
                    isError = false,
                    locationHandler = fakeLocationHandler,
                )
            val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = true)
            val eventRepo = FakeEventRepository(isError = false)
            val expectedContentCount = 3

            // When
            createViewModel(
                parkRepository = fakeParkRepo,
                locationHandler = fakeLocationHandler,
                passRepository = fakeTicketRepo,
                eventRepository = eventRepo,
            )

            underTest.state.test {
                with(awaitItem()) {
                    contentItems.shouldBeEmpty()
                    errorMessage.shouldBeNull()
                }
                with(awaitItem()) {
                    showEnableLocation.shouldBeTrue()
                    showUploadPassCta.shouldBeTrue()
                    contentItems.count() shouldBe expectedContentCount
                    with(contentItems[0]) {
                        shouldBeInstanceOf<TicketPassComponent>()
                        isStartBlock.shouldBeTrue()
                        isEndBlock.shouldBeFalse()
                    }
                    with(contentItems[1]) {
                        shouldBeInstanceOf<ParksRowComponent>()
                        isStartBlock.shouldBeFalse()
                        isEndBlock.shouldBeTrue()
                    }
                    with(contentItems[2]) {
                        shouldBeInstanceOf<EventsComponent>()
                        isStartBlock.shouldBeTrue()
                        isEndBlock.shouldBeFalse()
                    }
                }
            }
        }

    @Test
    fun `given parks call fails then error is displayed`() =
        startTest {
            // Given
            val fakeLocationHandler =
                FakeLocationHandler(
                    permissionEnabled = false,
                    currentLocation = FakeLocationHandler.closeToParkLocation,
                    locationSink = MutableSharedFlow(),
                )
            val fakeParkRepo =
                FakeParkRepository(
                    isError = true,
                    locationHandler = fakeLocationHandler,
                )
            val eventRepo = FakeEventRepository(isError = false)
            val fakeTicketRepo = FakePassRepository(isError = true, isEmpty = true)

            // When
            createViewModel(
                parkRepository = fakeParkRepo,
                locationHandler = fakeLocationHandler,
                passRepository = fakeTicketRepo,
                eventRepository = eventRepo,
            )

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    contentItems.shouldBeEmpty()
                    errorMessage.shouldBeNull()
                }
                with(awaitItem()) {
                    errorMessage.shouldNotBeNull()
                    showUploadPassCta.shouldBeTrue()
                }
            }
        }

    @Test
    fun `When a user clicks explore park, we navigate to park home`() =
        startTest {
            // Given
            val fakeLocationHandler =
                FakeLocationHandler(
                    permissionEnabled = true,
                    currentLocation = FakeLocationHandler.closeToParkLocation,
                    locationSink = MutableSharedFlow(),
                )
            val fakeParkRepo =
                FakeParkRepository(
                    isError = false,
                    locationHandler = fakeLocationHandler,
                )
            val eventRepo = FakeEventRepository(isError = false)
            val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)

            createViewModel(
                parkRepository = fakeParkRepo,
                locationHandler = fakeLocationHandler,
                passRepository = fakeTicketRepo,
                eventRepository = eventRepo,
            )
            val parkId = 1
            fakeEventBus.getEvents().test events@{
                underTest.state.test {
                    awaitItem() // loading state
                    awaitItem() // header state
                    awaitItem() // content state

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

    @Test
    fun `When refresh content state is updated`() =
        startTest {
            // Given
            val fakeLocationHandler =
                FakeLocationHandler(
                    permissionEnabled = true,
                    currentLocation = FakeLocationHandler.closeToParkLocation,
                    locationSink = MutableSharedFlow(),
                )
            val fakeParkRepo =
                FakeParkRepository(
                    isError = false,
                    locationHandler = fakeLocationHandler,
                )
            val eventRepo = FakeEventRepository(isError = false)
            val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)

            createViewModel(
                parkRepository = fakeParkRepo,
                locationHandler = fakeLocationHandler,
                passRepository = fakeTicketRepo,
                eventRepository = eventRepo,
            )
            underTest.state.test {
                awaitItem() // loading state
                awaitItem() // content state

                // When
                underTest.onViewAction(AwayFromParkAction.RefreshContent)

                // Then
                awaitItem() // updated state
            }
        }

    @Test
    fun `When dismiss location banner, state is updated`() =
        startTest {
            // Given
            val fakeLocationHandler =
                FakeLocationHandler(
                    permissionEnabled = false,
                    currentLocation = FakeLocationHandler.closeToParkLocation,
                    locationSink = MutableSharedFlow(),
                )
            val fakeParkRepo =
                FakeParkRepository(
                    isError = false,
                    locationHandler = fakeLocationHandler,
                )
            val eventRepo = FakeEventRepository(isError = false)
            val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)

            createViewModel(
                parkRepository = fakeParkRepo,
                locationHandler = fakeLocationHandler,
                passRepository = fakeTicketRepo,
                eventRepository = eventRepo,
            )
            underTest.state.test {
                awaitItem() // loading state
                awaitItem() // content state

                // When
                underTest.onViewAction(DismissLocationBanner)

                // Then
                awaitItem().showEnableLocation.shouldBeFalse() // updated state
            }
        }

    @Test
    fun `given an events component fails, when retry is clicked, component reload`() =
        startTest {
            // Given
            val fakeLocationHandler =
                FakeLocationHandler(
                    permissionEnabled = true,
                    currentLocation = FakeLocationHandler.closeToParkLocation,
                    locationSink = MutableSharedFlow(),
                )
            val fakeParkRepo =
                FakeParkRepository(
                    isError = false,
                    locationHandler = fakeLocationHandler,
                )
            val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)
            val eventRepo = FakeEventRepository(isError = true)

            // When
            createViewModel(
                parkRepository = fakeParkRepo,
                locationHandler = fakeLocationHandler,
                passRepository = fakeTicketRepo,
                eventRepository = eventRepo,
            )

            underTest.state.test {
                awaitItem() // loading state
                awaitItem() // content state

                val eventsComponent = awaitItem().contentItems[4]
                (eventsComponent as EventsComponent).errorMessage.shouldNotBeNull()

                underTest.onViewAction(ReloadContent(eventsComponent.id))
            }
        }

    @Test
    fun `given there are no featured events, when screen loads, then events are omitted and components are updated`() =
        startTest {
            // Given
            val fakeLocationHandler =
                FakeLocationHandler(
                    permissionEnabled = false,
                    currentLocation = FakeLocationHandler.closeToParkLocation,
                    locationSink = MutableSharedFlow(),
                )
            val fakeParkRepo =
                FakeParkRepository(
                    isError = false,
                    locationHandler = fakeLocationHandler,
                )
            val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = true)
            val eventRepo =
                FakeEventRepository(
                    isError = false,
                    hasEvents = false,
                    delayRequests = true,
                )

            // When
            createViewModel(
                parkRepository = fakeParkRepo,
                locationHandler = fakeLocationHandler,
                passRepository = fakeTicketRepo,
                eventRepository = eventRepo,
            )

            val expectedComponentCount = 3
            underTest.state.test {
                with(awaitItem()) {
                    contentItems.shouldBeEmpty()
                    errorMessage.shouldBeNull()
                }
                with(awaitItem()) {
                    contentItems.count() shouldBe expectedComponentCount
                    with(contentItems[2]) {
                        isStartBlock.shouldBeTrue()
                        isEndBlock.shouldBeFalse()
                    }
                }
                with(awaitItem()) {
                    contentItems.count() shouldBe expectedComponentCount - 1
                    with(contentItems[1]) {
                        isEndBlock.shouldBeFalse()
                    }
                }
            }
        }

    @Test
    fun `given location permissions denied, when permission state changes, then screen updates`() =
        startTest {
            // Given
            val fakeLocationHandler =
                FakeLocationHandler(
                    permissionEnabled = false,
                    currentLocation = FakeLocationHandler.closeToParkLocation,
                    locationSink = MutableSharedFlow(),
                )
            val fakeParkRepo =
                FakeParkRepository(
                    isError = false,
                    locationHandler = fakeLocationHandler,
                )
            val fakeTicketRepo = FakePassRepository(isError = false, isEmpty = false)
            val eventRepo = FakeEventRepository(isError = false)

            createViewModel(
                parkRepository = fakeParkRepo,
                locationHandler = fakeLocationHandler,
                passRepository = fakeTicketRepo,
                eventRepository = eventRepo,
            )

            underTest.state.test {
                awaitItem()
                awaitItem()
                awaitItem().showEnableLocation.shouldBeTrue()
                expectNoEvents()

                // When
                fakeLocationHandler.permissionEnabled = true
                underTest.onViewAction(RefreshLocationPermissions)

                // Then
                awaitItem().showEnableLocation.shouldBeFalse()
            }
        }

    private fun createViewModel(
        errorHandler: ErrorHandler = get(),
        stringResolver: StringResolver = get(),
        localeProvider: LocaleProvider = get(),
        qmSessionManager: QMSessionManager = FakeQMSessionManager(),
        parkRepository: ParkRepository,
        locationHandler: LocationHandler,
        passRepository: PassRepository,
        eventRepository: EventRepository,
        uiMapper: AwayFromParkUiMapper =
            AwayFromParkUiMapper(
                stringResolver = stringResolver,
                dateTimeProvider = dateTimeProvider,
                locationHandler = locationHandler,
                localeProvider = localeProvider,
                eventUiMapper =
                EventUiMapper(
                    stringResolver = stringResolver,
                    localeProvider = localeProvider,
                ),
            ),
        eventBus: EventBus = fakeEventBus,
    ) {
        underTest =
            AwayFromParkViewModel(
                errorHandler = errorHandler,
                parkRepository = parkRepository,
                locationHandler = locationHandler,
                passRepository = passRepository,
                eventRepository = eventRepository,
                stringResolver = stringResolver,
                uiMapper = uiMapper,
                eventBus = eventBus,
                analyticsHandler = AnalyticsHandler(emptyList()),
                qmSessionManager = qmSessionManager,
            )
    }
}
