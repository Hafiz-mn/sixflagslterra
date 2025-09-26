package com.sixflags.kmp.dining.presentation.menu

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.restaurant.BagRepository
import com.sixflags.kmp.core.domain.restaurant.RestaurantRepository
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakeRestaurantRepository
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RESTAURANTMENU_LOCATIONTOAST_BEINPARK
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RESTAURANTMENU_LOCATIONTOAST_SHARELOCATION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RESTAURANTMENU_SEARCH_NORESULT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RESTAURANTMENU_SEARCH_QUANTITYRESULT
import com.sixflags.kmp.core.ui.deeplinks.DynamicLinkGenerator
import com.sixflags.kmp.core.ui.deeplinks.FakeDynamicLinkGenerator
import com.sixflags.kmp.core.ui.model.SponsorUiModel
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState.MessageWithActions
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.dining.fakes.FakeBagRepository
import com.sixflags.kmp.dining.presentation.RestaurantMenuHandler
import com.sixflags.kmp.dining.presentation.menu.model.MenuUiModel.MenuItemUiModel
import com.sixflags.kmp.dining.presentation.menu.model.MenuUiModel.MenuItemUiModel.RichItemUiModel
import com.sixflags.kmp.dining.presentation.menu.model.MenuUiModel.MenuItemUiModel.SimpleItemUiModel
import com.sixflags.kmp.dining.presentation.menu.model.RestaurantMenuAction.DismissLocationNotice
import com.sixflags.kmp.dining.presentation.menu.model.RestaurantMenuAction.NavigateBack
import com.sixflags.kmp.dining.presentation.menu.model.RestaurantMenuAction.Refresh
import com.sixflags.kmp.dining.presentation.menu.model.RestaurantMenuAction.SearchMenu
import com.sixflags.kmp.dining.presentation.menu.model.RestaurantMenuAction.SelectCategory
import com.sixflags.kmp.dining.presentation.menu.model.RestaurantMenuAction.ToggleSearch
import io.kotest.inspectors.shouldForAll
import io.kotest.inspectors.shouldForExactly
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotBeEmpty
import io.kotest.matchers.types.shouldBeInstanceOf
import org.koin.test.get
import kotlin.test.Test

internal class RestaurantMenuViewModelTest : BaseTest<RestaurantMenuViewModel>() {

    private val restaurantMenuHandler = RestaurantMenuHandler()
    override lateinit var underTest: RestaurantMenuViewModel

    @Test
    fun `given restaurant has food ordering when screen loads then rich menu content is displayed`() =
        startTest {
            // Given
            val fakeDynamicLinkGenerator = FakeDynamicLinkGenerator()
            val repo = FakeRestaurantRepository(isError = false)
            val bagRepo = FakeBagRepository(isError = false)
            val parkRepo = FakeParkRepository(isError = false, FakeLocationHandler())
            parkRepo.setSelectedPark(1)
            val restaurant =
                FakeRestaurantRepository.fakeRestaurants.first { it.hasMobileFoodOrdering }
            val locationHandler = FakeLocationHandler(currentLocation = FakeLocationHandler.closeToParkLocation)

            // When
            createViewModel(
                restaurantId = restaurant.id,
                restaurantRepository = repo,
                parkRepository = parkRepo,
                bagRepository = bagRepo,
                dynamicLinkGenerator = fakeDynamicLinkGenerator,
                locationHandler = locationHandler,
            )

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    errorMessage.shouldBeNull()
                }
                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    errorMessage.shouldBeNull()
                    restaurantName shouldBe restaurant.name
                    restaurantDescription shouldBe restaurant.description
                    showFoodOrderingPill.shouldBeTrue()
                    menuItems.filterIsInstance<MenuItemUiModel>().shouldForAll { uiModel ->
                        uiModel.shouldBeInstanceOf<RichItemUiModel>()
                    }
                    shareUrl.shouldNotBeEmpty()
                    sponsor.shouldBeInstanceOf<SponsorUiModel>()
                }
            }
        }

    @Test
    fun `given restaurant does not have food ordering when screen loads then simple menu content is displayed`() =
        startTest {
            // Given
            val fakeDynamicLinkGenerator = FakeDynamicLinkGenerator()
            val repo = FakeRestaurantRepository(isError = false)
            val bagRepo = FakeBagRepository(isError = false)
            val parkRepo = FakeParkRepository(isError = false, FakeLocationHandler())
            parkRepo.setSelectedPark(1)
            val restaurant = FakeRestaurantRepository.fakeRestaurants.first {
                !it.hasMobileFoodOrdering
            }
            val locationHandler = FakeLocationHandler(currentLocation = FakeLocationHandler.closeToParkLocation)

            // When
            createViewModel(
                restaurantId = restaurant.id,
                restaurantRepository = repo,
                parkRepository = parkRepo,
                bagRepository = bagRepo,
                dynamicLinkGenerator = fakeDynamicLinkGenerator,
                locationHandler = locationHandler,
            )

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    errorMessage.shouldBeNull()
                }
                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    errorMessage.shouldBeNull()
                    restaurantName shouldBe restaurant.name
                    restaurantDescription shouldBe ""
                    showFoodOrderingPill.shouldBeFalse()
                    menuItems.filterIsInstance<MenuItemUiModel>().shouldForAll { uiModel ->
                        uiModel.shouldBeInstanceOf<SimpleItemUiModel>()
                    }
                    shareUrl.shouldNotBeEmpty()
                    sponsor.shouldBeInstanceOf<SponsorUiModel>()
                }
            }
        }

    @Test
    fun `on init, share CTA is hidden if a share url cannot be generated`() =
        startTest {
            // Given
            val fakeDynamicLinkGenerator = FakeDynamicLinkGenerator(hasError = true)
            val repo = FakeRestaurantRepository(isError = false)
            val bagRepo = FakeBagRepository(isError = false)
            val parkRepo = FakeParkRepository(isError = false, FakeLocationHandler())
            parkRepo.setSelectedPark(1)
            val restaurant =
                FakeRestaurantRepository.fakeRestaurants.first { it.hasMobileFoodOrdering }
            val locationHandler = FakeLocationHandler(currentLocation = FakeLocationHandler.closeToParkLocation)

            // When
            createViewModel(
                restaurantId = restaurant.id,
                restaurantRepository = repo,
                parkRepository = parkRepo,
                bagRepository = bagRepo,
                dynamicLinkGenerator = fakeDynamicLinkGenerator,
                locationHandler = locationHandler,
            )

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    errorMessage.shouldBeNull()
                }
                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    errorMessage.shouldBeNull()
                    restaurantName shouldBe restaurant.name
                    restaurantDescription shouldBe restaurant.description
                    showFoodOrderingPill.shouldBeTrue()
                    menuItems.filterIsInstance<MenuItemUiModel>().shouldForAll { uiModel ->
                        uiModel.shouldBeInstanceOf<RichItemUiModel>()
                    }
                    shareUrl shouldBe ""
                    sponsor.shouldBeInstanceOf<SponsorUiModel>()
                }
            }
        }

    @Test
    fun `given an error occurs when screen loads then error is displayed`() =
        startTest {
            // Given
            val fakeDynamicLinkGenerator = FakeDynamicLinkGenerator()
            val repo = FakeRestaurantRepository(isError = true)
            val bagRepo = FakeBagRepository(isError = false)
            val parkRepo = FakeParkRepository(isError = false, FakeLocationHandler())
            parkRepo.setSelectedPark(1)
            val locationHandler = FakeLocationHandler(currentLocation = FakeLocationHandler.closeToParkLocation)

            // When
            createViewModel(
                restaurantId = 999,
                restaurantRepository = repo,
                parkRepository = parkRepo,
                bagRepository = bagRepo,
                dynamicLinkGenerator = fakeDynamicLinkGenerator,
                locationHandler = locationHandler,
            )

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    errorMessage.shouldBeNull()
                }
                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    errorMessage.shouldNotBeNull()
                    menuItems.shouldBeEmpty()
                    sponsor.shouldBeNull()
                }
            }
        }

    @Test
    fun `given a menu displayed when search is toggled ui is updated`() = startTest {
        // Given
        val fakeDynamicLinkGenerator = FakeDynamicLinkGenerator()
        val repo = FakeRestaurantRepository(isError = false)
        val bagRepo = FakeBagRepository(isError = false)
        val parkRepo = FakeParkRepository(isError = false, FakeLocationHandler())
        parkRepo.setSelectedPark(1)
        val locationHandler = FakeLocationHandler(currentLocation = FakeLocationHandler.closeToParkLocation)

        createViewModel(
            restaurantId = 1,
            restaurantRepository = repo,
            parkRepository = parkRepo,
            bagRepository = bagRepo,
            dynamicLinkGenerator = fakeDynamicLinkGenerator,
            locationHandler = locationHandler,
        )

        underTest.state.test {
            awaitItem() // Loading State
            awaitItem().isSearching.shouldBeFalse() // Content State

            // When
            underTest.onViewAction(ToggleSearch())

            // Then
            awaitItem().isSearching.shouldBeTrue()

            // When
            underTest.onViewAction(ToggleSearch())

            // Then
            awaitItem().isSearching.shouldBeFalse()

            // When
            underTest.onViewAction(ToggleSearch(false))

            // Then
            awaitItem().isSearching.shouldBeTrue()
        }
    }

    @Test
    fun `given a menu when search is updated then restaurant menu is filtered`() = startTest {
        val fakeDynamicLinkGenerator = FakeDynamicLinkGenerator()
        val repo = FakeRestaurantRepository(isError = false)
        val bagRepo = FakeBagRepository(isError = false)
        val parkRepo = FakeParkRepository(isError = false, FakeLocationHandler())
        parkRepo.setSelectedPark(1)
        val locationHandler = FakeLocationHandler(currentLocation = FakeLocationHandler.closeToParkLocation)

        createViewModel(
            restaurantId = 1,
            restaurantRepository = repo,
            parkRepository = parkRepo,
            bagRepository = bagRepo,
            dynamicLinkGenerator = fakeDynamicLinkGenerator,
            locationHandler = locationHandler,
        )

        underTest.state.test {
            awaitItem() // Loading State
            awaitItem().isSearching.shouldBeFalse() // Content State
            // When
            val resultsQuery = "burger"
            underTest.onViewAction(SearchMenu(resultsQuery))

            // Then
            with(awaitItem()) {
                isSearching.shouldBeTrue()
                searchText shouldBe resultsQuery
                menuItems.shouldForAll { menuItem ->
                    menuItem.shouldBeInstanceOf<MenuItemUiModel>()
                }
                menuItems.count() shouldBe 1
                searchResultCaption shouldBe RESTAURANTMENU_SEARCH_QUANTITYRESULT
            }

            // When
            val noResultsQuery = "238rwlfnlwef"
            underTest.onViewAction(SearchMenu(noResultsQuery))

            with(awaitItem()) {
                isSearching.shouldBeTrue()
                searchText shouldBe noResultsQuery
                menuItems.shouldBeEmpty()
                searchResultCaption shouldBe RESTAURANTMENU_SEARCH_NORESULT
            }
        }
    }

    @Test
    fun `given a menu when a category is clicked then it shows selected on the ui`() = startTest {
        val fakeDynamicLinkGenerator = FakeDynamicLinkGenerator()
        val repo = FakeRestaurantRepository(isError = false)
        val bagRepo = FakeBagRepository(isError = false)
        val parkRepo = FakeParkRepository(isError = false, FakeLocationHandler())
        parkRepo.setSelectedPark(1)
        val locationHandler = FakeLocationHandler(currentLocation = FakeLocationHandler.closeToParkLocation)

        createViewModel(
            restaurantId = 1,
            restaurantRepository = repo,
            parkRepository = parkRepo,
            bagRepository = bagRepo,
            dynamicLinkGenerator = fakeDynamicLinkGenerator,
            locationHandler = locationHandler,
        )

        underTest.state.test {
            awaitItem() // Loading state
            val filters = awaitItem().filters // content state

            filters.shouldForAll { it.isSelected.shouldBeFalse() }

            // When - Selecting a category should mark it as selected
            underTest.onViewAction(SelectCategory(filters.first().categoryId))
            // Then
            with(awaitItem().filters) {
                first().isSelected.shouldBeTrue()
                // All but 1 should be isSelected = false
                shouldForExactly(count() - 1) {
                    it.isSelected.shouldBeFalse()
                }
            }

            // When - Selecting a different category should set only it as selected
            underTest.onViewAction(SelectCategory(filters.last().categoryId))
            // Then
            with(awaitItem().filters) {
                last().isSelected.shouldBeTrue()
                // All but 1 should be isSelected = false
                shouldForExactly(count() - 1) {
                    it.isSelected.shouldBeFalse()
                }
            }

            // When - Re-selecting a selected category should set all as unselected
            underTest.onViewAction(SelectCategory(filters.last().categoryId))
            // Then
            with(awaitItem().filters) {
                // All should be isSelected = false
                shouldForExactly(count()) {
                    it.isSelected.shouldBeFalse()
                }
            }
        }
    }

    @Test
    fun `given items in bag, when navigate back then dialog is displayed`() = startTest {
        // Given
        val fakeDynamicLinkGenerator = FakeDynamicLinkGenerator()
        val repo = FakeRestaurantRepository(isError = false)
        val bagRepo = FakeBagRepository(isError = false)
        val parkRepo = FakeParkRepository(isError = false, FakeLocationHandler())
        parkRepo.setSelectedPark(1)
        val locationHandler = FakeLocationHandler(currentLocation = FakeLocationHandler.closeToParkLocation)

        val restaurant =
            FakeRestaurantRepository.fakeRestaurants.first { it.hasMobileFoodOrdering }
        createViewModel(
            restaurantId = restaurant.id,
            restaurantRepository = repo,
            parkRepository = parkRepo,
            bagRepository = bagRepo,
            dynamicLinkGenerator = fakeDynamicLinkGenerator,
            locationHandler = locationHandler,
        )

        underTest.state.test {
            awaitItem() // Loading state
            awaitItem().displayBagCta.shouldBeFalse()
            bagRepo.addToBag(
                itemId = "123",
                quantity = 1,
                modifiers = emptyList(),
                unitPrice = 9.99,
            )
            awaitItem().displayBagCta.shouldBeTrue()

            // When
            underTest.onViewAction(NavigateBack)
            // Then
            with(awaitItem()) {
                shouldNavigateBack.shouldBeFalse()
                dialogState.shouldBeInstanceOf<MessageWithActions>()
                (dialogState as MessageWithActions).secondaryAction.invoke()
            }
            with(awaitItem()) {
                shouldNavigateBack.shouldBeFalse()
                dialogState.shouldBeInstanceOf<DialogState.None>()
            }

            // When
            underTest.onViewAction(NavigateBack)
            // Then
            with(awaitItem()) {
                shouldNavigateBack.shouldBeFalse()
                dialogState.shouldBeInstanceOf<MessageWithActions>()
                (dialogState as MessageWithActions).primaryAction.invoke()
            }
            with(awaitItem()) {
                shouldNavigateBack.shouldBeTrue()
                dialogState.shouldBeInstanceOf<DialogState.None>()
            }
        }
    }

    @Test
    fun `given empty bag, when navigate back then screen navigates back`() = startTest {
        // Given
        val fakeDynamicLinkGenerator = FakeDynamicLinkGenerator()
        val repo = FakeRestaurantRepository(isError = false)
        val bagRepo = FakeBagRepository(isError = false)
        val parkRepo = FakeParkRepository(isError = false, FakeLocationHandler())
        parkRepo.setSelectedPark(1)
        val restaurant = FakeRestaurantRepository.fakeRestaurants.first { it.hasMobileFoodOrdering }
        val locationHandler = FakeLocationHandler(currentLocation = FakeLocationHandler.closeToParkLocation)

        createViewModel(
            restaurantId = restaurant.id,
            restaurantRepository = repo,
            parkRepository = parkRepo,
            bagRepository = bagRepo,
            dynamicLinkGenerator = fakeDynamicLinkGenerator,
            locationHandler = locationHandler,
        )

        underTest.state.test {
            awaitItem() // Loading state
            awaitItem().displayBagCta.shouldBeFalse()
            expectNoEvents()

            // When
            underTest.onViewAction(NavigateBack)
            // Then
            with(awaitItem()) {
                shouldNavigateBack.shouldBeTrue()
                dialogState.shouldBeInstanceOf<DialogState.None>()
            }
            expectNoEvents()
        }
    }

    @Test
    fun `given user is not at the park, notification toast is displayed`() = startTest {
        // Given
        val fakeDynamicLinkGenerator = FakeDynamicLinkGenerator()
        val repo = FakeRestaurantRepository(isError = false)
        val bagRepo = FakeBagRepository(isError = false)
        val parkRepo = FakeParkRepository(isError = false, FakeLocationHandler())
        parkRepo.setSelectedPark(1)
        val restaurant = FakeRestaurantRepository.fakeRestaurants.first { it.hasMobileFoodOrdering }
        val locationHandler = FakeLocationHandler()

        createViewModel(
            restaurantId = restaurant.id,
            restaurantRepository = repo,
            parkRepository = parkRepo,
            bagRepository = bagRepo,
            dynamicLinkGenerator = fakeDynamicLinkGenerator,
            locationHandler = locationHandler,
        )

        // Then
        underTest.state.test {
            with(awaitItem()) {
                locationToastMessage.shouldBeNull()
            }
            with(awaitItem()) {
                locationToastMessage.shouldNotBeNull()
                locationToastMessage.shouldBe(RESTAURANTMENU_LOCATIONTOAST_BEINPARK)
            }
        }
    }

    @Test
    fun `given user has location disabled, notification toast is displayed`() = startTest {
        // Given
        val fakeDynamicLinkGenerator = FakeDynamicLinkGenerator()
        val repo = FakeRestaurantRepository(isError = false)
        val bagRepo = FakeBagRepository(isError = false)
        val parkRepo = FakeParkRepository(isError = false, FakeLocationHandler())
        parkRepo.setSelectedPark(1)
        val restaurant = FakeRestaurantRepository.fakeRestaurants.first { it.hasMobileFoodOrdering }
        val locationHandler = FakeLocationHandler(permissionEnabled = false)

        createViewModel(
            restaurantId = restaurant.id,
            restaurantRepository = repo,
            parkRepository = parkRepo,
            bagRepository = bagRepo,
            dynamicLinkGenerator = fakeDynamicLinkGenerator,
            locationHandler = locationHandler,
        )

        // Then
        underTest.state.test {
            with(awaitItem()) {
                locationToastMessage.shouldBeNull()
            }
            with(awaitItem()) {
                locationToastMessage.shouldNotBeNull()
                locationToastMessage.shouldBe(RESTAURANTMENU_LOCATIONTOAST_SHARELOCATION)
            }
        }
    }

    @Test
    fun `given location notice is displayed, when user dismisses it then screen location text is null`() = startTest {
        // Given
        val fakeDynamicLinkGenerator = FakeDynamicLinkGenerator()
        val repo = FakeRestaurantRepository(isError = false)
        val bagRepo = FakeBagRepository(isError = false)
        val parkRepo = FakeParkRepository(isError = false, FakeLocationHandler())
        parkRepo.setSelectedPark(1)
        val locationHandler = FakeLocationHandler()

        createViewModel(
            restaurantId = 1,
            restaurantRepository = repo,
            parkRepository = parkRepo,
            bagRepository = bagRepo,
            dynamicLinkGenerator = fakeDynamicLinkGenerator,
            locationHandler = locationHandler,
        )

        underTest.state.test {
            awaitItem().locationToastMessage.shouldBeNull()

            awaitItem().locationToastMessage.shouldNotBeNull()

            // When
            underTest.onViewAction(DismissLocationNotice)

            // Then
            awaitItem().locationToastMessage.shouldBeNull()
        }
    }

    @Test
    fun `given menu is displayed when pull refresh then content is refreshed`() =
        startTest {
            // Given
            val fakeDynamicLinkGenerator = FakeDynamicLinkGenerator()
            val repo = FakeRestaurantRepository(isError = false)
            val bagRepo = FakeBagRepository(isError = false)
            val parkRepo = FakeParkRepository(isError = false, FakeLocationHandler())
            parkRepo.setSelectedPark(1)
            val restaurant =
                FakeRestaurantRepository.fakeRestaurants.first { it.hasMobileFoodOrdering }
            val locationHandler = FakeLocationHandler(currentLocation = FakeLocationHandler.closeToParkLocation)

            // When
            createViewModel(
                restaurantId = restaurant.id,
                restaurantRepository = repo,
                parkRepository = parkRepo,
                bagRepository = bagRepo,
                dynamicLinkGenerator = fakeDynamicLinkGenerator,
                locationHandler = locationHandler,
            )

            // Then
            underTest.state.test {
                awaitItem()
                awaitItem()
                underTest.onViewAction(Refresh)
                awaitItem().isRefreshing.shouldBeTrue()
                awaitItem().isRefreshing.shouldBeFalse()
            }
        }

    private fun createViewModel(
        restaurantId: Int,
        restaurantRepository: RestaurantRepository,
        parkRepository: ParkRepository,
        bagRepository: BagRepository,
        errorHandler: ErrorHandler = get(),
        stringResolver: StringResolver = get(),
        uiMapper: RestaurantMenuUiMapper = RestaurantMenuUiMapper(stringResolver),
        dynamicLinkGenerator: DynamicLinkGenerator,
        locationHandler: LocationHandler,
    ) {
        underTest = RestaurantMenuViewModel(
            args = RestaurantMenuViewModel.Args(restaurantId),
            restaurantRepository = restaurantRepository,
            errorHandler = errorHandler,
            uiMapper = uiMapper,
            parkRepository = parkRepository,
            restaurantMenuHandler = restaurantMenuHandler,
            stringResolver = stringResolver,
            bagRepository = bagRepository,
            dynamicLinkGenerator = dynamicLinkGenerator,
            locationHandler = locationHandler,
            analyticsHandler = AnalyticsHandler(emptyList()),
        )
    }
}
