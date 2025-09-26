package com.sixflags.kmp.show.presentation.showlist

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.show.ShowRepository
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeDateTimeProvider
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakeShowRepository
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.SHOWS_TITLE
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler.Companion.insideParkLocation
import com.sixflags.kmp.show.presentation.ShowUiMapper
import com.sixflags.kmp.show.presentation.model.ShowTypeUiModel
import com.sixflags.kmp.show.presentation.showlist.model.ShowListAction.Retry
import com.sixflags.kmp.show.presentation.showlist.model.ShowListAction.SelectShowTypeFilter
import io.kotest.inspectors.shouldForAll
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.koin.test.get
import kotlin.test.Test

internal class ShowListViewModelTest : BaseTest<ShowListViewModel>() {

    override lateinit var underTest: ShowListViewModel

    @Test
    fun `on init, state is updated with a list of shows`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = insideParkLocation,
        )
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)
        val showRepo = FakeShowRepository(isError = false)

        // When
        createViewModel(
            parkRepository = parkRepo,
            showRepository = showRepo,
        )

        // Then
        underTest.state.test {
            awaitItem().inProgress shouldBe true

            with(awaitItem()) {
                inProgress shouldBe false
                shows.shouldNotBeEmpty()
                titleText shouldBe SHOWS_TITLE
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
        parkRepo.setSelectedPark(1)
        val showRepo = FakeShowRepository(isError = true)

        // When
        createViewModel(
            parkRepository = parkRepo,
            showRepository = showRepo,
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
    fun `when user select show type filter, then shows matches the selected type`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = insideParkLocation,
        )
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)
        val showRepo = FakeShowRepository(isError = false)

        // When
        createViewModel(
            parkRepository = parkRepo,
            showRepository = showRepo,
        )

        // Then
        underTest.state.test {
            with(awaitItem()) {
                inProgress shouldBe true
                selectedShowType.shouldBeNull()
            }

            awaitItem()

            val testShowType = ShowTypeUiModel.SHOWS
            underTest.onViewAction(SelectShowTypeFilter(testShowType))
            with(awaitItem()) {
                inProgress shouldBe false
                selectedShowType shouldBe testShowType
                shows.shouldNotBeEmpty()
                shows.shouldForAll { it.type shouldBe testShowType }
            }
        }
    }

    @Test
    fun `on retry after error, state is updated with a show list`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = insideParkLocation,
        )
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)
        val showRepo = FakeShowRepository(isError = true)

        // When
        createViewModel(
            parkRepository = parkRepo,
            showRepository = showRepo,
        )

        // Then
        underTest.state.test {
            awaitItem().inProgress shouldBe true

            with(awaitItem()) {
                errorMessage shouldNotBe null
                inProgress shouldBe false
                shows.shouldBeEmpty()
            }

            showRepo.isError = false

            underTest.onViewAction(Retry)

            with(awaitItem()) {
                inProgress shouldBe true
                errorMessage shouldBe null
                shows.shouldBeEmpty()
            }

            with(awaitItem()) {
                inProgress shouldBe false
                errorMessage shouldBe null
                shows.shouldNotBeEmpty()
            }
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
    ) {
        underTest = ShowListViewModel(
            parkRepository = parkRepository,
            showRepository = showRepository,
            uiMapper = uiMapper,
            errorHandler = errorHandler,
            analyticsHandler = AnalyticsHandler(emptyList()),
        )
    }
}
