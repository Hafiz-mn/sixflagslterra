package com.sixflags.kmp.dining.presentation.confirmation

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.restaurant.BagRepository
import com.sixflags.kmp.core.domain.restaurant.RestaurantRepository
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem.RichMenuItem
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakeRestaurantRepository
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BAG_ERROR_PAYMENTFAILED
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BAG_ERROR_TOTALLOADFAIL
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.dining.fakes.FakeBagRepository
import com.sixflags.kmp.dining.presentation.RestaurantMenuHandler
import com.sixflags.kmp.dining.presentation.bag.BagUiMapper
import com.sixflags.kmp.dining.presentation.bag.model.BagPaymentState.None
import com.sixflags.kmp.dining.presentation.bag.model.BagPaymentState.ProcessPayment
import com.sixflags.kmp.dining.presentation.bag.model.OrderCompleteState
import com.sixflags.kmp.dining.presentation.bag.model.OrderCompleteState.Failed
import com.sixflags.kmp.dining.presentation.bag.model.OrderCompleteState.Success
import com.sixflags.kmp.dining.presentation.confirmation.model.ConfirmFoodOrderAction.CancelPayment
import com.sixflags.kmp.dining.presentation.confirmation.model.ConfirmFoodOrderAction.CompleteOrder
import com.sixflags.kmp.dining.presentation.confirmation.model.ConfirmFoodOrderAction.PaymentFailed
import com.sixflags.kmp.dining.presentation.confirmation.model.ConfirmFoodOrderAction.ReloadTotals
import com.sixflags.kmp.dining.presentation.confirmation.model.ConfirmFoodOrderAction.StartPayment
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotBeEmpty
import io.kotest.matchers.string.shouldStartWith
import io.kotest.matchers.types.shouldBeInstanceOf
import org.junit.Test
import org.koin.test.get

internal class ConfirmFoodOrderViewModelTest : BaseTest<ConfirmFoodOrderViewModel>() {

    private val menuHandler = RestaurantMenuHandler()
    override lateinit var underTest: ConfirmFoodOrderViewModel

    @Test
    fun `given repository success when screen loads order is displayed with quantity`() =
        startTest {
            // Given
            val fakeBagRepo = FakeBagRepository(isError = false, isZeroTotal = false)
            val fakeRestRepo = FakeRestaurantRepository(isError = false)
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
            parkRepo.setSelectedPark(1)

            // When
            initViewModelWithData(
                bagRepository = fakeBagRepo,
                restaurantRepository = fakeRestRepo,
                parkRepository = parkRepo,
            )

            // Then
            underTest.state.test {
                awaitItem()
                awaitItem()
                with(awaitItem()) {
                    restaurantName.shouldNotBeEmpty()
                    bagItems.first().title.shouldStartWith("1x")
                    orderTotals.inProgress.shouldBeFalse()
                    orderTotals.lines.shouldNotBeEmpty()
                    orderTotals.error.shouldBeNull()
                }
            }
        }

    @Test
    fun `given repository error when screen loads order is displayed with error`() =
        startTest {
            // Given
            val fakeBagRepo = FakeBagRepository(isError = true, isZeroTotal = false)
            val fakeRestRepo = FakeRestaurantRepository(isError = false)
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
            parkRepo.setSelectedPark(1)

            // When
            initViewModelWithData(
                bagRepository = fakeBagRepo,
                restaurantRepository = fakeRestRepo,
                parkRepository = parkRepo,
            )

            // Then
            underTest.state.test {
                awaitItem()
                awaitItem()
                with(awaitItem()) {
                    restaurantName.shouldNotBeEmpty()
                    bagItems.first().title.shouldStartWith("1x")
                    orderTotals.inProgress.shouldBeFalse()
                    orderTotals.error shouldBe BAG_ERROR_TOTALLOADFAIL
                }
            }
        }

    @Test
    fun `given an active bag when start payment is clicked the payment sdk is launched`() =
        startTest {
            // Given
            val fakeBagRepo = FakeBagRepository(isError = false, isZeroTotal = false)
            val fakeRestRepo = FakeRestaurantRepository(isError = false)
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
            parkRepo.setSelectedPark(1)

            // When
            initViewModelWithData(
                bagRepository = fakeBagRepo,
                restaurantRepository = fakeRestRepo,
                parkRepository = parkRepo,
            )

            underTest.state.test {
                awaitItem() // Loading state
                awaitItem()
                with(awaitItem()) {
                    paymentState.shouldBeInstanceOf<None>()
                    inProgress.shouldBeFalse()
                }
                underTest.onViewAction(StartPayment)
                awaitItem()
                with(awaitItem()) {
                    paymentState.shouldBeInstanceOf<ProcessPayment>()
                    inProgress.shouldBeTrue()
                }
                expectNoEvents()
            }
        }

    @Test
    fun `given an active bag, when payment is cancelled the SDK is closed`() = startTest {
        // Given
        val fakeBagRepo = FakeBagRepository(isError = false, isZeroTotal = false)
        val fakeRestRepo = FakeRestaurantRepository(isError = false)
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
        parkRepo.setSelectedPark(1)

        // When
        initViewModelWithData(
            bagRepository = fakeBagRepo,
            restaurantRepository = fakeRestRepo,
            parkRepository = parkRepo,
        )
        underTest.state.test {
            awaitItem() // Loading state
            awaitItem()
            with(awaitItem()) {
                paymentState.shouldBeInstanceOf<None>()
                inProgress.shouldBeFalse()
            }
            underTest.onViewAction(StartPayment)
            awaitItem()
            with(awaitItem()) {
                paymentState.shouldBeInstanceOf<ProcessPayment>()
                inProgress.shouldBeTrue()
            }

            underTest.onViewAction(CancelPayment)

            with(awaitItem()) {
                paymentState.shouldBeInstanceOf<None>()
                inProgress.shouldBeFalse()
            }
        }
    }

    @Test
    fun `given an active bag, when payment fails, error is displayed`() = startTest {
        // Given
        val fakeBagRepo = FakeBagRepository(isError = false, isZeroTotal = false)
        val fakeRestRepo = FakeRestaurantRepository(isError = false)
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
        parkRepo.setSelectedPark(1)

        // When
        initViewModelWithData(
            bagRepository = fakeBagRepo,
            restaurantRepository = fakeRestRepo,
            parkRepository = parkRepo,
        )
        underTest.state.test {
            awaitItem() // Loading state
            awaitItem()
            with(awaitItem()) {
                paymentState.shouldBeInstanceOf<None>()
                inProgress.shouldBeFalse()
            }
            underTest.onViewAction(StartPayment)
            awaitItem()
            with(awaitItem()) {
                paymentState.shouldBeInstanceOf<ProcessPayment>()
                inProgress.shouldBeTrue()
            }

            val failedMessage = "Card Declined"
            underTest.onViewAction(PaymentFailed(failedMessage))

            with(awaitItem()) {
                paymentState.shouldBeInstanceOf<None>()
                inProgress.shouldBeFalse()
                orderTotals.error shouldBe failedMessage
            }
        }
    }

    @Test
    fun `given payment has completed, when order complete is success, screen navigates to success`() =
        startTest {
            // Given
            val fakeBagRepo = FakeBagRepository(isError = false, isZeroTotal = false)
            val fakeRestRepo = FakeRestaurantRepository(isError = false)
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
            parkRepo.setSelectedPark(1)

            // When
            initViewModelWithData(
                bagRepository = fakeBagRepo,
                restaurantRepository = fakeRestRepo,
                parkRepository = parkRepo,
            )
            underTest.state.test {
                awaitItem() // Loading state
                awaitItem()
                with(awaitItem()) {
                    paymentState.shouldBeInstanceOf<None>()
                    inProgress.shouldBeFalse()
                    orderState.shouldBeInstanceOf<OrderCompleteState.None>()
                }

                underTest.onViewAction(CompleteOrder("nonce", "visa"))

                awaitItem().inProgress.shouldBeTrue()
                with(awaitItem()) {
                    orderState.shouldBeInstanceOf<Success>()
                }
                cancelAndConsumeRemainingEvents()
            }
        }

    @Test
    fun `given bag total is 0 when start payment, order is completed`() = startTest {
        // Given
        val fakeBagRepo = FakeBagRepository(isError = false, isZeroTotal = true)
        val fakeRestRepo = FakeRestaurantRepository(isError = false)
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
        parkRepo.setSelectedPark(1)

        // When
        initViewModelWithData(
            bagRepository = fakeBagRepo,
            restaurantRepository = fakeRestRepo,
            parkRepository = parkRepo,
        )

        underTest.state.test {
            awaitItem() // init state
            awaitItem() // loading totals state
            awaitItem() // total state
            expectNoEvents()

            underTest.onViewAction(StartPayment)
            with(awaitItem()) {
                inProgress.shouldBeTrue()
                paymentState.shouldBeInstanceOf<None>()
            }
        }
    }

    @Test
    fun `given payment token cannot be fetched, when startpayment, then error is displayed`() = startTest {
        // Given
        val fakeBagRepo = FakeBagRepository(isError = false, isZeroTotal = false)
        val fakeRestRepo = FakeRestaurantRepository(isError = false)
        val parkRepo =
            FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
        parkRepo.setSelectedPark(1)

        // When
        initViewModelWithData(
            bagRepository = fakeBagRepo,
            restaurantRepository = fakeRestRepo,
            parkRepository = parkRepo,
        )

        underTest.state.test {
            awaitItem() // init state
            awaitItem() // loading totals state
            awaitItem() // total state
            expectNoEvents()

            fakeBagRepo.isError = true
            underTest.onViewAction(StartPayment)
            with(awaitItem()) {
                inProgress.shouldBeTrue()
                paymentState.shouldBeInstanceOf<None>()
            }
            with(awaitItem()) {
                inProgress.shouldBeFalse()
                orderTotals.error.shouldNotBeNull()
            }
        }
    }

    @Test
    fun `given repository error when user clicks place order then order is completed and navigates to error screen`() =
        startTest {
            // Given
            val fakeBagRepo = FakeBagRepository(isError = false, isZeroTotal = false)
            val fakeRestRepo = FakeRestaurantRepository(isError = false)
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
            parkRepo.setSelectedPark(1)

            // When
            initViewModelWithData(
                bagRepository = fakeBagRepo,
                restaurantRepository = fakeRestRepo,
                parkRepository = parkRepo,
            )

            // Then
            underTest.state.test {
                awaitItem() // Init state
                awaitItem() // Loading state
                awaitItem() // content state
                fakeBagRepo.isError = true
                underTest.onViewAction(CompleteOrder("fake-none", "fake-visa"))
                awaitItem().inProgress.shouldBeTrue()
                awaitItem().orderState.shouldBeInstanceOf<Failed>()
                cancelAndConsumeRemainingEvents()
            }
        }

    @Test
    fun `given repository success when reload totals, new totals are displayed`() =
        startTest {
            // Given
            val fakeBagRepo = FakeBagRepository(isError = true, isZeroTotal = false)
            val fakeRestRepo = FakeRestaurantRepository(isError = false)
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
            parkRepo.setSelectedPark(1)

            // When
            initViewModelWithData(
                bagRepository = fakeBagRepo,
                restaurantRepository = fakeRestRepo,
                parkRepository = parkRepo,
            )

            // Then
            underTest.state.test {
                awaitItem() // Init state
                awaitItem() // Loading state
                awaitItem().orderTotals.error.shouldNotBeNull() // content state
                fakeBagRepo.isError = false
                underTest.onViewAction(ReloadTotals)
                awaitItem().orderTotals.error.shouldBeNull()
            }
        }

    @Test
    fun `given payment fails, when no message is provided, generic message is displayed`() =
        startTest {
            // Given
            val fakeBagRepo = FakeBagRepository(isError = false, isZeroTotal = false)
            val fakeRestRepo = FakeRestaurantRepository(isError = false)
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = FakeLocationHandler())
            parkRepo.setSelectedPark(1)

            // When
            initViewModelWithData(
                bagRepository = fakeBagRepo,
                restaurantRepository = fakeRestRepo,
                parkRepository = parkRepo,
            )

            // Then
            underTest.state.test {
                awaitItem() // Init state
                awaitItem() // Loading state
                awaitItem() // Content state
                underTest.onViewAction(PaymentFailed(cause = null))
                awaitItem().orderTotals.error shouldBe BAG_ERROR_PAYMENTFAILED
            }
        }

    private suspend fun initViewModelWithData(
        restaurantId: Int = 1,
        bagRepository: BagRepository,
        restaurantRepository: RestaurantRepository,
        stringResolver: StringResolver = get(),
        parkRepository: ParkRepository,
    ) {
        val menuItems = FakeRestaurantRepository.fakeRichMenu
            .flatMap { it.menuItems }
            .filterIsInstance<RichMenuItem>()
        menuHandler.postMenuItems(menuItems)
        bagRepository.addToBag(
            itemId = menuItems.first().id,
            quantity = 1,
            modifiers = emptyList(),
            unitPrice = 9.99,
        )
        underTest = ConfirmFoodOrderViewModel(
            args = ConfirmFoodOrderViewModel.Args(restaurantId),
            bagRepository = bagRepository,
            restaurantRepository = restaurantRepository,
            restaurantMenuHandler = menuHandler,
            bagUiMapper = BagUiMapper(stringResolver),
            stringResolver = stringResolver,
            analyticsHandler = AnalyticsHandler(emptyList()),
            parkRepository = parkRepository,
            errorHandler = get(),
        )
    }
}
