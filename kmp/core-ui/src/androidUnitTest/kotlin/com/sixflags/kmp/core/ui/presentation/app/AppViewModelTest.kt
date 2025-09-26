package com.sixflags.kmp.core.ui.presentation.app

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.sixflags.kmp.core.domain.gaming.GamingRepository
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.model.Event
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.FakeEventBus
import com.sixflags.kmp.core.test.fakes.FakeGamingRepository
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakePassRepository
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.NAVDRAWER_SEEALLPARKS_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.NAVDRAWER_SIXFLAGSHOME_LABEL
import com.sixflags.kmp.core.ui.presentation.AndroidSavedStateWrapper
import com.sixflags.kmp.core.ui.presentation.SavedStateWrapper
import com.sixflags.kmp.core.ui.presentation.app.model.NavDrawerSubItem.Action
import com.sixflags.kmp.core.ui.presentation.app.model.NavDrawerSubItem.Empty
import com.sixflags.kmp.core.ui.sessionManager.FakeQMSessionManager
import com.sixflags.kmp.core.ui.sessionManager.QMSessionManager
import com.sixflags.kmp.core.utils.EventBus
import com.sixflags.kmp.core.utils.FakeLocationHandler
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.MutableSharedFlow
import org.koin.test.get
import kotlin.test.Test

@Suppress("ktlint:standard:max-line-length")
internal class AppViewModelTest : BaseTest<AppViewModel>() {
    private val fakeEvents = MutableSharedFlow<Event>()
    private val fakeEventBus: EventBus = FakeEventBus(fakeEvents)
    private val fakeSavedStateHandler: SavedStateWrapper =
        AndroidSavedStateWrapper(
            SavedStateHandle(
                mapOf("fakeKey" to 1),
            ),
        )
    override lateinit var underTest: AppViewModel

    @Test
    fun `given nav drawer items are built, the first item should be Six Flags Home`() {
        startTest {
            val fakeLocationHandler =
                FakeLocationHandler(
                    permissionEnabled = true,
                    currentLocation = FakeLocationHandler.awayFromParkLocation,
                    locationSink = MutableSharedFlow(),
                )

            val fakeParkRepo =
                FakeParkRepository(
                    isError = false,
                    locationHandler = fakeLocationHandler,
                )

            val fakeTicketRepo =
                FakePassRepository(
                    isError = false,
                    isEmpty = false,
                )

            val fakeGamingRepository =
                FakeGamingRepository(
                    isError = false,
                    isEmpty = false,
                )

            createViewModel(
                parkRepository = fakeParkRepo,
                passRepository = fakeTicketRepo,
                gamingRepository = fakeGamingRepository,
                savedStateWrapper = fakeSavedStateHandler,
            )

            underTest.state.test {
                with(awaitItem()) {
                    drawerItems.isEmpty()
                }
                with(awaitItem()) {
                    drawerItems[0].title.shouldBe(NAVDRAWER_SIXFLAGSHOME_LABEL)
                }
            }
        }
    }

    @Test
    fun `given nav drawer items are built, the last item should be See All Parks`() {
        startTest {
            val fakeLocationHandler =
                FakeLocationHandler(
                    permissionEnabled = true,
                    currentLocation = FakeLocationHandler.awayFromParkLocation,
                    locationSink = MutableSharedFlow(),
                )

            val fakeParkRepo =
                FakeParkRepository(
                    isError = false,
                    locationHandler = fakeLocationHandler,
                )

            val fakeTicketRepo =
                FakePassRepository(
                    isError = false,
                    isEmpty = false,
                )

            val fakeGamingRepository =
                FakeGamingRepository(
                    isError = false,
                    isEmpty = false,
                )

            createViewModel(
                parkRepository = fakeParkRepo,
                passRepository = fakeTicketRepo,
                gamingRepository = fakeGamingRepository,
                savedStateWrapper = fakeSavedStateHandler,
            )

            underTest.state.test {
                with(awaitItem()) {
                    drawerItems.isEmpty()
                }
                with(awaitItem()) {
                    drawerItems.last().title.shouldBe(NAVDRAWER_SEEALLPARKS_LABEL)
                }
            }
        }
    }

    @Test
    fun `given user has no tickets, when nav drawer items are built, then item list contains no passes caption`() {
        startTest {
            val fakeLocationHandler =
                FakeLocationHandler(
                    permissionEnabled = true,
                    currentLocation = FakeLocationHandler.awayFromParkLocation,
                    locationSink = MutableSharedFlow(),
                )

            val fakeParkRepo =
                FakeParkRepository(
                    isError = false,
                    locationHandler = fakeLocationHandler,
                )

            val fakeTicketRepo =
                FakePassRepository(
                    isError = false,
                    isEmpty = true,
                )

            val fakeGamingRepository =
                FakeGamingRepository(
                    isError = false,
                    isEmpty = false,
                )

            val buyPassesCaption =
                Empty(StringAssetIdentifiers.NAVDRAWER_NOPASSES_CAPTION)

            createViewModel(
                parkRepository = fakeParkRepo,
                passRepository = fakeTicketRepo,
                gamingRepository = fakeGamingRepository,
                savedStateWrapper = fakeSavedStateHandler,
            )

            underTest.state.test {
                with(awaitItem()) {
                    drawerItems.isEmpty()
                }
                with(awaitItem()) {
                    drawerItems[1].subItems.contains(buyPassesCaption).shouldBeTrue()
                }
            }
        }
    }

    @Test
    fun `given user has no tickets, when nav drawer items are built, then item list contains buy passes button`() {
        startTest {
            val fakeLocationHandler =
                FakeLocationHandler(
                    permissionEnabled = true,
                    currentLocation = FakeLocationHandler.awayFromParkLocation,
                    locationSink = MutableSharedFlow(),
                )

            val fakeParkRepo =
                FakeParkRepository(
                    isError = false,
                    locationHandler = fakeLocationHandler,
                )

            val fakeTicketRepo =
                FakePassRepository(
                    isError = false,
                    isEmpty = true,
                )

            val buyPassesAction =
                Action(StringAssetIdentifiers.NAVDRAWER_BUYPASSES_CAPTION)

            val fakeGamingRepository =
                FakeGamingRepository(
                    isError = false,
                    isEmpty = false,
                )

            createViewModel(
                parkRepository = fakeParkRepo,
                passRepository = fakeTicketRepo,
                gamingRepository = fakeGamingRepository,
                savedStateWrapper = fakeSavedStateHandler,
            )

            underTest.state.test {
                with(awaitItem()) {
                    drawerItems.isEmpty()
                }
                with(awaitItem()) {
                    drawerItems[1].subItems.contains(buyPassesAction).shouldBeTrue()
                }
            }
        }
    }

    @Suppress("detekt:MaxLineLength")
    @Test
    fun `given user has at least one ticket, when nav drawer items are built, then item list contains buy more passes button`() {
        startTest {
            val fakeLocationHandler =
                FakeLocationHandler(
                    permissionEnabled = true,
                    currentLocation = FakeLocationHandler.awayFromParkLocation,
                    locationSink = MutableSharedFlow(),
                )

            val fakeParkRepo =
                FakeParkRepository(
                    isError = false,
                    locationHandler = fakeLocationHandler,
                )

            val fakeTicketRepo =
                FakePassRepository(
                    isError = false,
                    isEmpty = false,
                )

            val buyMorePassesAction =
                Action(StringAssetIdentifiers.NAVDRAWER_BUYMOREPASSES_CAPTION)

            val fakeGamingRepository =
                FakeGamingRepository(
                    isError = false,
                    isEmpty = false,
                )

            createViewModel(
                parkRepository = fakeParkRepo,
                passRepository = fakeTicketRepo,
                gamingRepository = fakeGamingRepository,
                savedStateWrapper = fakeSavedStateHandler,
            )

            underTest.state.test {
                with(awaitItem()) {
                    drawerItems.isEmpty()
                }
                with(awaitItem()) {
                    drawerItems[1].subItems.contains(buyMorePassesAction).shouldBeTrue()
                }
            }
        }
    }

    private fun createViewModel(
        eventBus: EventBus = fakeEventBus,
        uiMapper: AppUiMapper = AppUiMapper(get()),
        qmSessionManager: QMSessionManager = FakeQMSessionManager(),
        parkRepository: ParkRepository,
        passRepository: PassRepository,
        gamingRepository: GamingRepository,
        savedStateWrapper: SavedStateWrapper,
    ) {
        underTest =
            AppViewModel(
                eventBus = eventBus,
                uiMapper = uiMapper,
                parkRepository = parkRepository,
                passRepository = passRepository,
                savedStateWrapper = savedStateWrapper,
                gamingRepository = gamingRepository,
                qmSessionManager = qmSessionManager,
            )
    }
}
