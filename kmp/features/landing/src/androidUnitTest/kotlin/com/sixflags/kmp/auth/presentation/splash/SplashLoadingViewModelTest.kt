package com.sixflags.kmp.auth.presentation.splash

import app.cash.turbine.test
import com.russhwolf.settings.MapSettings
import com.russhwolf.settings.set
import com.sixflags.kmp.auth.domain.auth.AuthRepository
import com.sixflags.kmp.auth.domain.onboarding.OnboardingRepository
import com.sixflags.kmp.auth.fakes.FakeAuthRepository
import com.sixflags.kmp.auth.fakes.FakeOnboardingRepository
import com.sixflags.kmp.auth.presentation.splash.model.SplashLoadingAction.SkipAppUpdate
import com.sixflags.kmp.core.data.local.SettingsDao.Companion.KEY_ONBOARDING_COMPLETE
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.model.Event
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.FakeEventBus
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.ui.model.RootDestination
import com.sixflags.kmp.core.ui.model.RootDestination.AwayFromPark
import com.sixflags.kmp.core.ui.model.RootDestination.ParkHome
import com.sixflags.kmp.core.ui.model.RootDestinationChange
import com.sixflags.kmp.core.ui.utils.FakeRemoteConfigHelper
import com.sixflags.kmp.core.ui.utils.RemoteConfigHelper
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.EventBus
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.LocationHandler
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableSharedFlow
import org.koin.test.get
import kotlin.test.Test

@Suppress("ktlint:standard:max-line-length")
internal class SplashLoadingViewModelTest : BaseTest<SplashLoadingViewModel>() {
    override lateinit var underTest: SplashLoadingViewModel
    private val fakeSettings = MapSettings()
    private val fakeEvents = MutableSharedFlow<Event>()
    private val fakeEventBus = FakeEventBus(fakeEvents)

    @Test
    fun `given no errors and user has not onboarded when screen loads then navigate to park home`() =
        startTest {
            // Given
            val locationHandlerFake = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.insideParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val authRepoFake = FakeAuthRepository(isError = false)
            val parkRepoFake = FakeParkRepository(isError = false, locationHandlerFake)
            val onboardingRepoFake = FakeOnboardingRepository(isError = false, fakeSettings)
            fakeSettings[KEY_ONBOARDING_COMPLETE] = false

            fakeEvents.test events@{
                // When
                createViewModel(
                    locationHandler = locationHandlerFake,
                    eventBus = fakeEventBus,
                    authRepository = authRepoFake,
                    onboardingRepository = onboardingRepoFake,
                    parkRepository = parkRepoFake,
                    remoteConfigHelper = FakeRemoteConfigHelper(),
                )
                // Then
                underTest.state.test state@{
                    with(this@state.awaitItem()) {
                        error.shouldBeNull()
                    }
                    expectNoEvents()
                }
                with(this@events.awaitItem()) {
                    this.shouldBeInstanceOf<RootDestinationChange>()
                    this.destination shouldBe RootDestination.Onboarding
                }
            }
        }

    @Test
    fun `given no errors and user has onboarded and is within a park when screen loads then navigate to park home`() =
        startTest {
            // Given
            val locationHandlerFake = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.insideParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val authRepoFake = FakeAuthRepository(isError = false)
            val parkRepoFake = FakeParkRepository(isError = false, locationHandlerFake)
            val onboardingRepoFake = FakeOnboardingRepository(isError = false, fakeSettings)
            fakeSettings[KEY_ONBOARDING_COMPLETE] = true

            fakeEvents.test events@{
                // When
                createViewModel(
                    locationHandler = locationHandlerFake,
                    eventBus = fakeEventBus,
                    authRepository = authRepoFake,
                    onboardingRepository = onboardingRepoFake,
                    parkRepository = parkRepoFake,
                    remoteConfigHelper = FakeRemoteConfigHelper(),
                )
                // Then
                underTest.state.test state@{
                    with(this@state.awaitItem()) {
                        error.shouldBeNull()
                    }
                    expectNoEvents()
                }
                with(this@events.awaitItem()) {
                    this.shouldBeInstanceOf<RootDestinationChange>()
                    this.destination.shouldBeInstanceOf<ParkHome>()
                }
            }
        }

    @Test
    fun `given no errors and user has onboarded and is outside a park when screen loads then navigate to away from park`() =
        startTest {
            // Given
            val locationHandlerFake = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.awayFromParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val authRepoFake = FakeAuthRepository(isError = false)
            val parkRepoFake = FakeParkRepository(isError = false, locationHandlerFake)
            val onboardingRepoFake = FakeOnboardingRepository(isError = false, fakeSettings)
            fakeSettings[KEY_ONBOARDING_COMPLETE] = true

            fakeEvents.test events@{
                // When
                createViewModel(
                    locationHandler = locationHandlerFake,
                    eventBus = fakeEventBus,
                    authRepository = authRepoFake,
                    onboardingRepository = onboardingRepoFake,
                    parkRepository = parkRepoFake,
                    remoteConfigHelper = FakeRemoteConfigHelper(),
                )
                // Then
                underTest.state.test state@{
                    with(this@state.awaitItem()) {
                        error.shouldBeNull()
                    }
                    expectNoEvents()
                }
                with(this@events.awaitItem()) {
                    this.shouldBeInstanceOf<RootDestinationChange>()
                    this.destination.shouldBeInstanceOf<AwayFromPark>()
                }
            }
        }

    @Test
    fun `Given authentication fails, when screen loads then error is displayed and no navigation event happens`() =
        startTest {
            // Given
            val locationHandlerFake = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.insideParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val authRepoFake = FakeAuthRepository(isError = true)
            val parkRepoFake = FakeParkRepository(isError = false, locationHandlerFake)
            val onboardingRepoFake = FakeOnboardingRepository(isError = false, fakeSettings)

            fakeEvents.test events@{
                // When
                createViewModel(
                    locationHandler = locationHandlerFake,
                    eventBus = fakeEventBus,
                    authRepository = authRepoFake,
                    onboardingRepository = onboardingRepoFake,
                    parkRepository = parkRepoFake,
                    remoteConfigHelper = FakeRemoteConfigHelper(),
                )
                // Then
                underTest.state.test state@{
                    with(this@state.awaitItem()) {
                        error.shouldBeNull()
                    }
                    with(this@state.awaitItem()) {
                        error.shouldNotBeNull()
                    }
                    expectNoEvents()
                }
                this@events.expectNoEvents()
            }
        }

    @Test
    fun `Given user denied location and has onboarded, when screen loads then navigate to away from park`() =
        startTest {
            // Given
            val locationHandlerFake = FakeLocationHandler(
                permissionEnabled = false,
                currentLocation = FakeLocationHandler.insideParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val authRepoFake = FakeAuthRepository(isError = false)
            val parkRepoFake = FakeParkRepository(isError = false, locationHandlerFake)
            val onboardingRepoFake = FakeOnboardingRepository(isError = false, fakeSettings)
            fakeSettings[KEY_ONBOARDING_COMPLETE] = true

            fakeEvents.test events@{
                // When
                createViewModel(
                    locationHandler = locationHandlerFake,
                    eventBus = fakeEventBus,
                    authRepository = authRepoFake,
                    onboardingRepository = onboardingRepoFake,
                    parkRepository = parkRepoFake,
                    remoteConfigHelper = FakeRemoteConfigHelper(),
                )
                // Then
                underTest.state.test state@{
                    with(this@state.awaitItem()) {
                        error.shouldBeNull()
                    }
                    expectNoEvents()
                }
                with(this@events.awaitItem()) {
                    this.shouldBeInstanceOf<RootDestinationChange>()
                    this.destination.shouldBeInstanceOf<AwayFromPark>()
                }
            }
        }

    @Test
    fun `given an app update is required, state is update correctly`() =
        startTest {
            // Given
            val locationHandlerFake = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.insideParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val authRepoFake = FakeAuthRepository(isError = false)
            val parkRepoFake = FakeParkRepository(isError = false, locationHandlerFake)
            val onboardingRepoFake = FakeOnboardingRepository(isError = false, fakeSettings)
            fakeSettings[KEY_ONBOARDING_COMPLETE] = false

            // When
            createViewModel(
                locationHandler = locationHandlerFake,
                eventBus = fakeEventBus,
                authRepository = authRepoFake,
                onboardingRepository = onboardingRepoFake,
                parkRepository = parkRepoFake,
                remoteConfigHelper = FakeRemoteConfigHelper(updateRequired = true),
            )

            // Then
            underTest.state.test {
                awaitItem().attemptForcedAppUpdate shouldBe true
            }
        }

    @Test
    fun `given an app update is required but update is not available, state is update correctly`() =
        startTest {
            // Given
            val locationHandlerFake = FakeLocationHandler(
                permissionEnabled = true,
                currentLocation = FakeLocationHandler.insideParkLocation,
                locationSink = MutableSharedFlow(),
            )
            val authRepoFake = FakeAuthRepository(isError = false)
            val parkRepoFake = FakeParkRepository(isError = false, locationHandlerFake)
            val onboardingRepoFake = FakeOnboardingRepository(isError = false, fakeSettings)
            fakeSettings[KEY_ONBOARDING_COMPLETE] = false

            createViewModel(
                locationHandler = locationHandlerFake,
                eventBus = fakeEventBus,
                authRepository = authRepoFake,
                onboardingRepository = onboardingRepoFake,
                parkRepository = parkRepoFake,
                remoteConfigHelper = FakeRemoteConfigHelper(updateRequired = true),
            )

            fakeEvents.test events@{
                underTest.state.test {
                    awaitItem().attemptForcedAppUpdate shouldBe true
                }

                // When
                underTest.onViewAction(SkipAppUpdate)

                // Then
                with(this@events.awaitItem()) {
                    this.shouldBeInstanceOf<RootDestinationChange>()
                    this.destination shouldBe RootDestination.Onboarding
                }
            }
        }

    private fun createViewModel(
        errorHandler: ErrorHandler = get(),
        locationHandler: LocationHandler,
        eventBus: EventBus,
        authRepository: AuthRepository,
        onboardingRepository: OnboardingRepository,
        parkRepository: ParkRepository,
        remoteConfigHelper: RemoteConfigHelper,
    ) {
        underTest = SplashLoadingViewModel(
            errorHandler = errorHandler,
            locationHandler = locationHandler,
            eventBus = eventBus,
            authRepository = authRepository,
            onboardingRepository = onboardingRepository,
            parkRepository = parkRepository,
            remoteConfigHelper = remoteConfigHelper,
        )
    }
}
