package com.sixflags.kmp.dining.presentation.diningpass

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType
import com.sixflags.kmp.core.domain.restaurant.model.Restaurant
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem
import com.sixflags.kmp.core.model.Location
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.dining.fakes.FakeAnalyticsHandler
import com.sixflags.kmp.dining.fakes.FakeDiningBagRepository
import com.sixflags.kmp.dining.presentation.RestaurantMenuHandler
import com.sixflags.kmp.dining.presentation.diningpass.model.DiningPassAction
import com.sixflags.kmp.dining.presentation.diningpass.model.DiningPassState
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import org.koin.core.component.get
import kotlin.test.Test

internal class DiningPassViewModelTest : BaseTest<DiningPassViewModel>() {

    private val fakeBagRepository = FakeDiningBagRepository(isError = false)
    private val fakeMenuHandler = RestaurantMenuHandler()
    private val fakeDiningPassHandler = DiningPassHandler()
    private val fakeAnalyticsHandler = AnalyticsHandler(emptyList())

    override lateinit var underTest: DiningPassViewModel

    @Test
    fun `initial state is loaded correctly`() = startTest {
        createViewModel()

        underTest.state.test {
            val state = awaitItem() // Get the initial state
            state shouldBe DiningPassState.initState()
        }
    }

    @Test
    fun `when clear credits is invoked, pass holders and meal items are cleared`() = startTest {
        createViewModel()

        underTest.onViewAction(DiningPassAction.ClearCredits)

        underTest.state.test {
            val state = awaitItem()
            state.passHolders.shouldBeEmpty()
            state.mealItems.shouldBeEmpty()
        }
    }

    @Test
    fun `dismiss pass holder sheet updates displayPassHolderSheet to false`() = startTest {
        createViewModel()

        underTest.onViewAction(DiningPassAction.DismissPassHolderSheet)

        underTest.state.test {
            val state = awaitItem()
            state.displayPassHolderSheet shouldBe false
        }
    }

    @Test
    fun `when ApplyDiningPassComplete is invoked, analytics event is logged`() = startTest {
        // Use our test implementation of AnalyticsService
        val testAnalyticsService = FakeAnalyticsHandler()
        val analyticsHandler = AnalyticsHandler(listOf(testAnalyticsService))

        // Create the ViewModel with the custom analytics handler
        underTest = DiningPassViewModel(
            bagRepository = fakeBagRepository,
            menuHandler = fakeMenuHandler,
            uiMapper = PassHolderUiMapper(
                stringResolver = get(),
            ),
            diningPassHandler = fakeDiningPassHandler,
            analyticsHandler = analyticsHandler,
        )

        // Set up a restaurant and menu item to simulate a real scenario
        val selectedRestaurant = Restaurant(
            id = 1,
            cuisines = emptyList(),
            isFeatured = false,
            name = "Test Restaurant",
            thumbnailUrl = "http://image.url/thumbnail.jpg",
            imageUrl = "http://image.url/image.jpg",
            hasMobileFoodOrdering = true,
            acceptsDiningPass = true,
            description = "A nice place to eat",
            location = Location(latitude = 0.0, longitude = 0.0),
            sponsor = null,
        )

        fakeMenuHandler.postSelectedRestaurant(selectedRestaurant)

        val richMenuItem = RestaurantMenuItem.RichMenuItem(
            id = "1",
            name = "Item 1",
            description = "Delicious item",
            calories = "200",
            imageUrl = "http://image.url",
            baseCost = 10.0,
            flavors = emptyList(),
            extras = emptyList(),
            ingredients = emptyList(),
            diningPlanType = DiningPlanType.MEAL,
            allergens = null,
            combos = emptyList(),
        )

        fakeMenuHandler.postMenuItems(listOf(richMenuItem))

        fakeBagRepository.addToBag(
            itemId = "1",
            quantity = 1,
            modifiers = emptyList(),
            unitPrice = 10.0,
        )

        // Trigger the ApplyDiningPassComplete action
        underTest.onViewAction(DiningPassAction.ApplyDiningPassComplete)

        // Retrieve the logged event
        val loggedEvent = testAnalyticsService.loggedEvents.firstOrNull()

        // Compare the `restaurant param` map of both events
        loggedEvent?.params?.get("restaurant_id") shouldBe selectedRestaurant.id.toString()
    }

    private fun createViewModel() {
        underTest = DiningPassViewModel(
            bagRepository = fakeBagRepository,
            menuHandler = fakeMenuHandler,
            uiMapper = PassHolderUiMapper(stringResolver = get()),
            diningPassHandler = fakeDiningPassHandler,
            analyticsHandler = fakeAnalyticsHandler,
        )
    }
}
