package com.sixflags.kmp.map.presentation.filters

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.map.MapRepository
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeMapRepository
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.map.fakes.FakeMapHandler
import com.sixflags.kmp.map.presentation.MapHandler
import com.sixflags.kmp.map.presentation.filters.model.FiltersAction.ApplyFilters
import com.sixflags.kmp.map.presentation.filters.model.FiltersAction.ToggleFilter
import com.sixflags.kmp.map.presentation.filters.model.SelectedState.ALL
import com.sixflags.kmp.map.presentation.filters.model.SelectedState.NONE
import com.sixflags.kmp.map.presentation.filters.model.SelectedState.PART
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Test

internal class FiltersViewModelTest : BaseTest<FiltersViewModel>() {

    private val fakeCategories = MutableStateFlow<List<Int>>(emptyList())
    private val fakeMapHandler = FakeMapHandler(fakeCategories)

    override lateinit var underTest: FiltersViewModel

    @Test
    fun `on init, filters are loaded`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val parkRepo = FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)
        val mapRepo = FakeMapRepository(isError = false)

        // When
        createViewModel(
            parkRepository = parkRepo,
            mapRepository = mapRepo,
            mapHandler = fakeMapHandler,
        )

        // Then
        underTest.state.test {
            with(awaitItem()) {
                inProgress shouldBe true
            }

            with(awaitItem()) {
                inProgress shouldBe false
                filters.shouldNotBeEmpty()
            }
        }
    }

    @Test
    fun `given filters are loaded, a parent filter with children can be toggled`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val parkRepo = FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)
        val mapRepo = FakeMapRepository(isError = false)

        createViewModel(
            parkRepository = parkRepo,
            mapRepository = mapRepo,
            mapHandler = fakeMapHandler,
        )

        val fakeFilters = FakeMapRepository.fakeMapCategories
        val fakeFilter = fakeFilters.first()

        underTest.state.test {
            awaitItem() // Loading state
            awaitItem() // Content State

            // When
            underTest.onViewAction(ToggleFilter(filterId = fakeFilter.id))

            // Then
            with(awaitItem()) {
                val toggledFilter = filters.first { it.id == fakeFilter.id }
                toggledFilter.isSelected shouldBe ALL
                toggledFilter.children.forEach { it.isSelected shouldBe ALL }
            }

            // When
            underTest.onViewAction(ToggleFilter(filterId = fakeFilter.id))

            // Then
            with(awaitItem()) {
                val toggledFilter = filters.first { it.id == fakeFilter.id }
                toggledFilter.isSelected shouldBe NONE
                toggledFilter.children.forEach { it.isSelected shouldBe NONE }
            }
        }
    }

    @Test
    fun `given filters are loaded, a child filter can be toggled`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val parkRepo = FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)
        val mapRepo = FakeMapRepository(isError = false)

        createViewModel(
            parkRepository = parkRepo,
            mapRepository = mapRepo,
            mapHandler = fakeMapHandler,
        )

        val fakeFilters = FakeMapRepository.fakeMapCategories
        val fakeFilter = fakeFilters.first().children.first()

        underTest.state.test {
            awaitItem() // Loading state
            awaitItem() // Content State

            // When
            underTest.onViewAction(ToggleFilter(filterId = fakeFilter.id))

            // Then
            with(awaitItem()) {
                val toggledFilter = filters
                    .flatMap { it.children }
                    .first { it.id == fakeFilter.id }
                toggledFilter.isSelected shouldBe ALL
                val toggledFilterParent = filters.first { it.children.contains(toggledFilter) }
                toggledFilterParent.isSelected shouldBe ALL
            }

            // When
            underTest.onViewAction(ToggleFilter(filterId = fakeFilter.id))

            // Then
            with(awaitItem()) {
                val toggledFilter = filters
                    .flatMap { it.children }
                    .first { it.id == fakeFilter.id }
                toggledFilter.isSelected shouldBe NONE
                val toggledFilterParent = filters.first { it.children.contains(toggledFilter) }
                toggledFilterParent.isSelected shouldBe NONE
            }
        }
    }

    @Test
    fun `given filters are loaded, a parent filter without children can be toggled`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val parkRepo = FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)
        val mapRepo = FakeMapRepository(isError = false)

        createViewModel(
            parkRepository = parkRepo,
            mapRepository = mapRepo,
            mapHandler = fakeMapHandler,
        )

        val fakeFilters = FakeMapRepository.fakeMapCategories
        val fakeFilter = fakeFilters.last()

        underTest.state.test {
            awaitItem() // Loading state
            awaitItem() // Content State

            // When
            underTest.onViewAction(ToggleFilter(filterId = fakeFilter.id))

            // Then
            with(awaitItem()) {
                val toggledFilter = filters.first { it.id == fakeFilter.id }
                toggledFilter.isSelected shouldBe ALL
            }

            // When
            underTest.onViewAction(ToggleFilter(filterId = fakeFilter.id))

            // Then
            with(awaitItem()) {
                val toggledFilter = filters.first { it.id == fakeFilter.id }
                toggledFilter.isSelected shouldBe NONE
            }
        }
    }

    @Test
    fun `given filters are loaded, a parent can be partly toggled`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val parkRepo = FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)
        val mapRepo = FakeMapRepository(isError = false)

        createViewModel(
            parkRepository = parkRepo,
            mapRepository = mapRepo,
            mapHandler = fakeMapHandler,
        )

        val fakeFilterId = 4

        underTest.state.test {
            awaitItem() // Loading state
            awaitItem() // Content State

            // When
            underTest.onViewAction(ToggleFilter(filterId = fakeFilterId))

            // Then
            with(awaitItem()) {
                val toggledFilter = filters
                    .flatMap { it.children }
                    .first { it.id == fakeFilterId }
                toggledFilter.isSelected shouldBe ALL
                val toggledFilterParent = filters.first { it.children.contains(toggledFilter) }
                toggledFilterParent.isSelected shouldBe PART
                toggledFilterParent.children.any { it.isSelected == NONE }
                toggledFilterParent.children.any { it.isSelected == ALL }
            }
        }
    }

    @Test
    fun `given a partly toggled parent filter, it can be fully toggled`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val parkRepo = FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)
        val mapRepo = FakeMapRepository(isError = false)

        createViewModel(
            parkRepository = parkRepo,
            mapRepository = mapRepo,
            mapHandler = fakeMapHandler,
        )

        val fakeParentFilterId = 3
        val fakeFilterId = 4

        underTest.state.test {
            awaitItem() // Loading state
            awaitItem() // Content State

            underTest.onViewAction(ToggleFilter(filterId = fakeFilterId))

            with(awaitItem()) {
                val toggledFilter = filters
                    .flatMap { it.children }
                    .first { it.id == fakeFilterId }
                toggledFilter.isSelected shouldBe ALL
                val toggledFilterParent = filters.first { it.children.contains(toggledFilter) }
                toggledFilterParent.isSelected shouldBe PART
                toggledFilterParent.children.any { it.isSelected == NONE }
                toggledFilterParent.children.any { it.isSelected == ALL }
            }

            // When
            underTest.onViewAction(ToggleFilter(filterId = fakeParentFilterId))

            // Then
            with(awaitItem()) {
                val toggledFilter = filters.first { it.id == fakeParentFilterId }
                toggledFilter.isSelected shouldBe ALL
                toggledFilter.children.forEach { it.isSelected shouldBe ALL }
            }
        }
    }

    @Test
    fun `given selected filters, filters can be applied`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val parkRepo = FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)
        val mapRepo = FakeMapRepository(isError = false)

        createViewModel(
            parkRepository = parkRepo,
            mapRepository = mapRepo,
            mapHandler = fakeMapHandler,
        )

        underTest.state.test {
            awaitItem() // Loading state
            awaitItem() // Content State

            underTest.onViewAction(ToggleFilter(filterId = 1))
            awaitItem()
            underTest.onViewAction(ToggleFilter(filterId = 4))
            awaitItem()

            // When
            underTest.onViewAction(ApplyFilters)

            // Then
            fakeMapHandler.categories().test {
                awaitItem() // init
                awaitItem() shouldContainExactlyInAnyOrder listOf(2, 4)
            }

            with(awaitItem()) {
                shouldNavigateBackToMap shouldBe true
            }
        }
    }

    @Test
    fun `given selected filters, filters can be applied (2)`() = startTest {
        // Given
        val fakeLocationHandler = FakeLocationHandler(
            permissionEnabled = true,
            currentLocation = FakeLocationHandler.insideParkLocation,
            locationSink = MutableSharedFlow(),
        )

        val parkRepo = FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
        parkRepo.setSelectedPark(1)
        val mapRepo = FakeMapRepository(isError = false)

        createViewModel(
            parkRepository = parkRepo,
            mapRepository = mapRepo,
            mapHandler = fakeMapHandler,
        )

        underTest.state.test {
            awaitItem() // Loading state
            awaitItem() // Content State

            underTest.onViewAction(ToggleFilter(filterId = 6))
            awaitItem()
            underTest.onViewAction(ToggleFilter(filterId = 1))
            awaitItem()

            // When
            underTest.onViewAction(ApplyFilters)

            // Then
            fakeMapHandler.categories().test {
                awaitItem() // init
                awaitItem() shouldContainExactlyInAnyOrder listOf(6, 2)
            }

            with(awaitItem()) {
                shouldNavigateBackToMap shouldBe true
            }
        }
    }

    private fun createViewModel(
        parkRepository: ParkRepository,
        mapRepository: MapRepository,
        mapHandler: MapHandler,
        uiMapper: FiltersUiMapper = FiltersUiMapper(),
    ) {
        underTest = FiltersViewModel(
            parkRepository = parkRepository,
            mapRepository = mapRepository,
            mapHandler = mapHandler,
            uiMapper = uiMapper,
            analyticsHandler = AnalyticsHandler(emptyList()),
        )
    }
}
