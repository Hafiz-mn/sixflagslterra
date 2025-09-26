package com.sixflags.kmp.dining.presentation.orders.list

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.dining.domain.FoodOrderRepository
import com.sixflags.kmp.dining.fakes.FakeFoodOrderRepository
import com.sixflags.kmp.dining.presentation.orders.list.model.FoodOrderListAction
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldBeEmpty
import org.junit.Test
import org.koin.test.get

internal class FoodOrderListViewModelTest : BaseTest<FoodOrderListViewModel>() {

    override lateinit var underTest: FoodOrderListViewModel

    @Test
    fun `given repository success, when screen loads, then orders are displayed`() = startTest {
        val foodOrderRepository = FakeFoodOrderRepository(isError = false)
        val parkRepository = FakeParkRepository(isError = false, FakeLocationHandler())
        parkRepository.setSelectedPark(1)
        createViewModel(foodOrderRepository, parkRepository)

        underTest.state.test {
            with(awaitItem()) {
                inProgress.shouldBeTrue()
                items.shouldBeEmpty()
            }
            with(awaitItem()) {
                inProgress.shouldBeFalse()
                items.shouldNotBeEmpty()
            }

            underTest.onViewAction(FoodOrderListAction)
            expectNoEvents()
        }
    }

    @Test
    fun `given repository success, when screen loads, then orders displayed are sorted by most recent`() =
        startTest {
            val foodOrderRepository = FakeFoodOrderRepository(isError = false)
            val parkRepository = FakeParkRepository(isError = false, FakeLocationHandler())
            parkRepository.setSelectedPark(1)
            createViewModel(foodOrderRepository, parkRepository)

            underTest.state.test {
                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    items.shouldBeEmpty()
                }
                with(awaitItem()) {
                    items[0].restaurantName.shouldBe("Tin Roof Tavern")
                    items[1].restaurantName.shouldBe("Johnny Rockets")
                    items[2].restaurantName.shouldBe("Dusty Dans")
                    items[3].restaurantName.shouldBe("All American Cafe")
                    items[4].restaurantName.shouldBe("Granny's Grill")
                }

                underTest.onViewAction(FoodOrderListAction)
                expectNoEvents()
            }
        }

    private fun createViewModel(
        foodOrderRepository: FoodOrderRepository,
        parkRepository: ParkRepository,
    ) {
        underTest = FoodOrderListViewModel(
            foodOrderRepository = foodOrderRepository,
            parkRepository = parkRepository,
            uiMapper = FoodOrderListUiMapper(
                stringResolver = get(),
                localeProvider = get(),
            ),
        )
    }
}
