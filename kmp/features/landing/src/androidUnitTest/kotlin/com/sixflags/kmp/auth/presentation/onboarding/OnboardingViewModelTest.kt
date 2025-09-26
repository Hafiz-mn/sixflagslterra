package com.sixflags.kmp.auth.presentation.onboarding

import app.cash.turbine.test
import com.russhwolf.settings.MapSettings
import com.russhwolf.settings.Settings
import com.sixflags.kmp.auth.domain.onboarding.OnboardingRepository
import com.sixflags.kmp.auth.fakes.FakeOnboardingRepository
import com.sixflags.kmp.auth.presentation.onboarding.model.OnboardingAction.Continue
import com.sixflags.kmp.auth.presentation.onboarding.model.OnboardingAction.LocationPermComplete
import com.sixflags.kmp.auth.presentation.onboarding.model.OnboardingAction.NotificationPermComplete
import com.sixflags.kmp.core.data.local.SettingsDao.Companion.KEY_ONBOARDING_COMPLETE
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.model.Event
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.FakeEventBus
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.model.RootDestination.AwayFromPark
import com.sixflags.kmp.core.ui.model.RootDestination.ParkHome
import com.sixflags.kmp.core.ui.model.RootDestinationChange
import com.sixflags.kmp.core.utils.EventBus
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.LocationHandler
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.comparables.shouldBeEqualComparingTo
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlin.test.Test

@Suppress("ktlint:standard:max-line-length")
internal class OnboardingViewModelTest : BaseTest<OnboardingViewModel>() {

    override lateinit var underTest: OnboardingViewModel

    private val fakeSettings: Settings = MapSettings()

    private val fakeEvents = MutableSharedFlow<Event>()
    private val fakeEventBus = FakeEventBus(fakeEvents)

    @Test
    fun `on init, value props data loads successfully`() = startTest {
        // Given
        val repositoryFake = FakeOnboardingRepository(isError = false, settings = fakeSettings)
        val locationHandlerFake = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
            locationSink = MutableSharedFlow(),
        )
        val fakeParksRepository = FakeParkRepository(isError = false, locationHandlerFake)

        // When
        createViewModel(
            onboardingRepository = repositoryFake,
            parkRepository = fakeParksRepository,
            locationHandler = locationHandlerFake,
        )

        // Then
        underTest.state.test {
            with(awaitItem()) {
                valuePropSteps.size.shouldBeEqualComparingTo(0)
            }

            with(awaitItem()) {
                valuePropSteps.size.shouldBeEqualComparingTo(3)
            }
        }
    }

    @Test
    fun `on Continue, current value prop index is updated`() = startTest {
        // Given
        val repositoryFake = FakeOnboardingRepository(isError = false, settings = fakeSettings)
        val locationHandlerFake = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
            locationSink = MutableSharedFlow(),
        )
        val fakeParksRepository = FakeParkRepository(isError = false, locationHandlerFake)

        // When
        createViewModel(
            onboardingRepository = repositoryFake,
            parkRepository = fakeParksRepository,
            locationHandler = locationHandlerFake,
        )

        // Then
        underTest.state.test {
            with(awaitItem()) {
                valuePropSteps.size.shouldBeEqualComparingTo(0)
            }

            with(awaitItem()) {
                valuePropSteps.size.shouldBeEqualComparingTo(3)
            }

            underTest.onViewAction(Continue)

            with(awaitItem()) {
                currentValuePropIndex.shouldBeEqualComparingTo(1)
                valuePropSteps.size.shouldBeEqualComparingTo(3)
            }
        }
    }

    @Test
    fun `Given user is on AWARENESS prop, onContinue notification permissions are requested`() =
        startTest {
            // Given
            val repositoryFake = FakeOnboardingRepository(isError = false, settings = fakeSettings)
            val locationHandlerFake = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.insideParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeParksRepository = FakeParkRepository(isError = false, locationHandlerFake)

            // When
            createViewModel(
                onboardingRepository = repositoryFake,
                parkRepository = fakeParksRepository,
                locationHandler = locationHandlerFake,
            )

            // Then
            underTest.state.test {
                awaitItem() // LoadingState
                awaitItem().shouldRequestNotificationPerms.shouldBeFalse()
                underTest.onViewAction(Continue)
                awaitItem().shouldRequestNotificationPerms.shouldBeFalse()
                underTest.onViewAction(Continue)
                awaitItem().shouldRequestNotificationPerms.shouldBeTrue()
            }
        }

    @Test
    fun `Given user is on AWARENESS prop, when location perm flow completes, next prop is displayed`() =
        startTest {
            // Given
            val repositoryFake = FakeOnboardingRepository(isError = false, settings = fakeSettings)
            val locationHandlerFake = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.insideParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeParksRepository = FakeParkRepository(isError = false, locationHandlerFake)

            // When
            createViewModel(
                onboardingRepository = repositoryFake,
                parkRepository = fakeParksRepository,
                locationHandler = locationHandlerFake,
            )

            // Then
            underTest.state.test {
                awaitItem() // Loading state
                awaitItem().currentValuePropIndex shouldBe 0
                underTest.onViewAction(Continue)
                awaitItem().currentValuePropIndex shouldBe 1
                underTest.onViewAction(Continue)
                awaitItem().currentValuePropIndex shouldBe 1
                underTest.onViewAction(NotificationPermComplete)
                awaitItem().currentValuePropIndex shouldBe 2
            }
        }

    @Test
    fun `Given user is on PERSONALIZATION prop and location services enabled, onContinue notification permissions are requested`() =
        startTest {
            // Given
            val repositoryFake = FakeOnboardingRepository(isError = false, settings = fakeSettings)
            val locationHandlerFake = FakeLocationHandler(
                permissionEnabled = true,
                hasLocationServices = true,
                currentLocation = FakeLocationHandler.insideParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeParksRepository = FakeParkRepository(isError = false, locationHandlerFake)

            // When
            createViewModel(
                onboardingRepository = repositoryFake,
                parkRepository = fakeParksRepository,
                locationHandler = locationHandlerFake,
            )

            // Then
            underTest.state.test {
                awaitItem() // Loading state
                awaitItem().shouldRequestLocationPerms.shouldBeFalse()
                underTest.onViewAction(Continue)
                awaitItem().shouldRequestLocationPerms.shouldBeFalse()
                underTest.onViewAction(Continue)
                awaitItem().shouldRequestLocationPerms.shouldBeFalse()
                underTest.onViewAction(NotificationPermComplete)
                awaitItem().shouldRequestLocationPerms.shouldBeFalse()
                underTest.onViewAction(Continue)
                awaitItem().shouldRequestLocationPerms.shouldBeTrue()
            }
        }

    @Test
    fun `Given user is on PERSONALIZATION prop and location services enabled, when location perm flow completes, onboarding is completed`() =
        startTest {
            // Given
            val repositoryFake = FakeOnboardingRepository(isError = false, settings = fakeSettings)
            val locationHandlerFake = FakeLocationHandler(
                permissionEnabled = true,
                hasLocationServices = true,
                currentLocation = FakeLocationHandler.insideParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeParksRepository = FakeParkRepository(isError = false, locationHandlerFake)

            // When
            createViewModel(
                onboardingRepository = repositoryFake,
                parkRepository = fakeParksRepository,
                locationHandler = locationHandlerFake,
            )

            // Then
            underTest.state.test {
                underTest.onViewAction(LocationPermComplete)
                cancelAndConsumeRemainingEvents()
            }
            // Then
            fakeSettings.getBooleanOrNull(KEY_ONBOARDING_COMPLETE)?.shouldBeTrue()
        }

    @Test
    fun `Given user is on PERSONALIZATION prop and location services disabled, onboarding is completed`() =
        startTest {
            // Given
            val repositoryFake = FakeOnboardingRepository(isError = false, settings = fakeSettings)
            val locationHandlerFake = FakeLocationHandler(
                permissionEnabled = true,
                hasLocationServices = false,
                currentLocation = FakeLocationHandler.insideParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeParksRepository = FakeParkRepository(isError = false, locationHandlerFake)

            // When
            createViewModel(
                onboardingRepository = repositoryFake,
                parkRepository = fakeParksRepository,
                locationHandler = locationHandlerFake,
            )

            // Then
            underTest.state.test {
                awaitItem() // Loading state
                awaitItem().shouldRequestLocationPerms.shouldBeFalse()
                underTest.onViewAction(Continue)
                awaitItem().shouldRequestLocationPerms.shouldBeFalse()
                underTest.onViewAction(Continue)
                awaitItem().shouldRequestLocationPerms.shouldBeFalse()
                underTest.onViewAction(NotificationPermComplete)
                awaitItem().shouldRequestLocationPerms.shouldBeFalse()
                underTest.onViewAction(Continue)
                awaitItem().shouldRequestLocationPerms.shouldBeFalse()
            }
            // Then
            fakeSettings.getBooleanOrNull(KEY_ONBOARDING_COMPLETE)?.shouldBeTrue()
        }

    @Test
    fun `on Continue, expect no events if continuing isn't possible`() = startTest {
        // Given
        val repositoryFake = FakeOnboardingRepository(isError = false, settings = fakeSettings)
        val locationHandlerFake = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
            locationSink = MutableSharedFlow(),
        )
        val fakeParksRepository = FakeParkRepository(isError = false, locationHandlerFake)

        // When
        createViewModel(
            onboardingRepository = repositoryFake,
            parkRepository = fakeParksRepository,
            locationHandler = locationHandlerFake,
        )

        // Then
        underTest.state.test {
            with(awaitItem()) {
                valuePropSteps.size.shouldBeEqualComparingTo(0)
            }

            with(awaitItem()) {
                valuePropSteps.size.shouldBeEqualComparingTo(3)
            }

            underTest.onViewAction(Continue)

            with(awaitItem()) {
                currentValuePropIndex.shouldBeEqualComparingTo(1)
                valuePropSteps.size.shouldBeEqualComparingTo(3)
            }

            underTest.onViewAction(Continue)

            expectNoEvents()
        }
    }

    @Test
    fun `given user is inside park, when onboarding completes, navigate to park home`() =
        startTest {
            // Given
            val repositoryFake = FakeOnboardingRepository(isError = false, settings = fakeSettings)
            val locationHandlerFake = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.insideParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeParksRepository = FakeParkRepository(isError = false, locationHandlerFake)

            fakeSettings.putBoolean(KEY_ONBOARDING_COMPLETE, false)

            // When
            createViewModel(
                onboardingRepository = repositoryFake,
                parkRepository = fakeParksRepository,
                locationHandler = locationHandlerFake,
            )

            fakeEvents.test {
                underTest.onViewAction(LocationPermComplete)
                val event = awaitItem()
                (event as RootDestinationChange).destination.shouldBeInstanceOf<ParkHome>()
            }
        }

    @Test
    fun `given user is not near a park, when onboarding completes, navigate to away from park`() =
        startTest {
            // Given
            val repositoryFake = FakeOnboardingRepository(isError = false, settings = fakeSettings)
            val locationHandlerFake = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeParksRepository = FakeParkRepository(isError = false, locationHandlerFake)

            // When
            createViewModel(
                onboardingRepository = repositoryFake,
                parkRepository = fakeParksRepository,
                locationHandler = locationHandlerFake,
            )

            fakeEvents.test {
                underTest.onViewAction(LocationPermComplete)
                val event = awaitItem()
                (event as RootDestinationChange).destination.shouldBeInstanceOf<AwayFromPark>()
            }
        }

    @Test
    fun `given user has location disabled, when onboarding completes, navigate to away from park`() =
        startTest {
            // Given
            val repositoryFake = FakeOnboardingRepository(isError = false, settings = fakeSettings)
            val locationHandlerFake = FakeLocationHandler(
                permissionEnabled = false,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val fakeParksRepository = FakeParkRepository(isError = false, locationHandlerFake)

            // When
            createViewModel(
                onboardingRepository = repositoryFake,
                parkRepository = fakeParksRepository,
                locationHandler = locationHandlerFake,
            )

            fakeEvents.test {
                underTest.onViewAction(LocationPermComplete)
                val event = awaitItem()
                (event as RootDestinationChange).destination.shouldBeInstanceOf<AwayFromPark>()
            }
        }

    private fun createViewModel(
        onboardingRepository: OnboardingRepository,
        parkRepository: ParkRepository,
        locationHandler: LocationHandler,
        eventBus: EventBus = fakeEventBus,
    ) {
        underTest = OnboardingViewModel(
            onboardingRepository = onboardingRepository,
            parkRepository = parkRepository,
            eventBus = eventBus,
            locationHandler = locationHandler,
            analyticsHandler = AnalyticsHandler(emptyList()),
        )
    }
}
