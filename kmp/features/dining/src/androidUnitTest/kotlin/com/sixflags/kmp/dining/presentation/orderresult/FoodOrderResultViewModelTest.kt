package com.sixflags.kmp.dining.presentation.orderresult

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.restaurant.RestaurantRepository
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.FakeWayFindingHandler
import com.sixflags.kmp.core.test.fakes.FakeRestaurantRepository
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.FOODORDERRESULT_ACTION_GETDIRECTIONS
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.FOODORDERRESULT_ACTION_VIEWORDER
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.dining.domain.FoodOrderRepository
import com.sixflags.kmp.dining.fakes.FakeFoodOrderRepository
import com.sixflags.kmp.dining.presentation.orderresult.model.FoodOrderResultAction.StartWayFinding
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldBeEmpty
import io.kotest.matchers.string.shouldNotBeEmpty
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Test
import org.koin.core.component.get

internal class FoodOrderResultViewModelTest : BaseTest<FoodOrderResultViewModel>() {

    private val wayFindingHandler = FakeWayFindingHandler(MutableStateFlow(null))
    override lateinit var underTest: FoodOrderResultViewModel

    @Test
    fun `given order has succeeded, when screen loads, then order details are displayed`() =
        startTest {
            val foodOrderRepo = FakeFoodOrderRepository(isError = false)
            val restRepo = FakeRestaurantRepository(isError = false)
            createViewModel(
                orderId = "123",
                foodOrderRepository = foodOrderRepo,
                restaurantRepository = restRepo,
            )

            underTest.state.test {
                awaitItem() // Init state
                with(awaitItem()) {
                    restaurantName.shouldNotBeEmpty()
                    orderId.shouldNotBeEmpty()
                    inProgress.shouldBeFalse()
                    primaryCTAText shouldBe FOODORDERRESULT_ACTION_GETDIRECTIONS
                    secondaryCTAText shouldBe FOODORDERRESULT_ACTION_VIEWORDER
                    showSecondaryCTA.shouldBeTrue()
                    error.shouldBeNull()
                }
            }
        }

    @Test
    fun `given order has failed, when screen loads, then error is displayed`() = startTest {
        val foodOrderRepo = FakeFoodOrderRepository(isError = false)
        val restRepo = FakeRestaurantRepository(isError = false)
        createViewModel(
            orderId = null,
            foodOrderRepository = foodOrderRepo,
            restaurantRepository = restRepo,
        )

        underTest.state.test {
            awaitItem() // Init state
            with(awaitItem()) {
                restaurantName.shouldNotBeEmpty()
                orderId.shouldBeEmpty()
                inProgress.shouldBeFalse()
                primaryCTAText.shouldBeEmpty()
                showSecondaryCTA.shouldBeFalse()
                error.shouldNotBeNull()
            }
        }
    }

    @Test
    fun `given order succeeds, when wayfinding clicked, wayfinding handler triggers event`() =
        startTest {
            val foodOrderRepo = FakeFoodOrderRepository(isError = false)
            val restRepo = FakeRestaurantRepository(isError = false)
            createViewModel(
                orderId = "123",
                foodOrderRepository = foodOrderRepo,
                restaurantRepository = restRepo,
            )
            underTest.state.test state@{
                awaitItem() // Init state
                awaitItem() // content state

                wayFindingHandler.locations().test wayfinding@{
                    underTest.onViewAction(StartWayFinding)
                    this@wayfinding.awaitItem()
                }
            }
        }

    @Test
    fun `given restaurant is not found, when screen loads state is updated without restaurant name`() =
        startTest {
            val foodOrderRepo = FakeFoodOrderRepository(isError = false)
            val restRepo = FakeRestaurantRepository(isError = true)
            createViewModel(
                orderId = "123",
                foodOrderRepository = foodOrderRepo,
                restaurantRepository = restRepo,
            )
            underTest.state.test {
                awaitItem() // Init state
                with(awaitItem()) {
                    restaurantName.shouldBeEmpty()
                    orderId.shouldNotBeEmpty()
                    inProgress.shouldBeFalse()
                    primaryCTAText shouldBe FOODORDERRESULT_ACTION_GETDIRECTIONS
                    secondaryCTAText shouldBe FOODORDERRESULT_ACTION_VIEWORDER
                    showSecondaryCTA.shouldBeTrue()
                    error.shouldBeNull()
                }
            }
        }

    @Test
    fun `given repository fails when way finding triggered, no changes happen`() = startTest {
        val foodOrderRepo = FakeFoodOrderRepository(isError = false)
        val restRepo = FakeRestaurantRepository(isError = true)
        createViewModel(
            orderId = "123",
            foodOrderRepository = foodOrderRepo,
            restaurantRepository = restRepo,
        )
        underTest.state.test state@{
            awaitItem() // Init state

            wayFindingHandler.locations().test wayFinding@{
                awaitItem()
                underTest.onViewAction(StartWayFinding)
                this@wayFinding.expectNoEvents()
            }
            this@state.cancelAndIgnoreRemainingEvents()
        }
    }

    private fun createViewModel(
        orderId: String?,
        foodOrderRepository: FoodOrderRepository,
        restaurantRepository: RestaurantRepository,
        stringResolver: StringResolver = get(),
    ) {
        underTest = FoodOrderResultViewModel(
            args = FoodOrderResultViewModel.Args(1, orderId),
            restaurantRepository = restaurantRepository,
            foodOrderRepository = foodOrderRepository,
            stringResolver = stringResolver,
            wayFindingHandler = wayFindingHandler,
        )
    }
}
