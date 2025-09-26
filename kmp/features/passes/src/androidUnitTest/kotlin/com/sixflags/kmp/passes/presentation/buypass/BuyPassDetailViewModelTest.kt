package com.sixflags.kmp.passes.presentation.buypass

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakePassRepository
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.sessionManager.FakeQMSessionManager
import com.sixflags.kmp.core.ui.sessionManager.QMSessionManager
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.passes.presentation.buypass.detail.BuyPassDetailViewModel
import io.kotest.assertions.throwables.shouldNotThrow
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import org.junit.Test
import org.koin.test.get

internal class BuyPassDetailViewModelTest : BaseTest<BuyPassDetailViewModel>() {

    private val passProductsHandler = PassProductsHandler()
    override lateinit var underTest: BuyPassDetailViewModel

    private val fakeLocationHandler = FakeLocationHandler(hasLocationServices = true)

    @Test
    fun `given passes are set, when screen loads with a selected park, passes are displayed`() =
        startTest {
            // Given
            val selectedParkId = 1
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            parkRepo.setSelectedPark(selectedParkId)
            val fakeProducts =
                FakePassRepository.fakePassProducts + FakePassRepository.fakeGroupPassProduct
            passProductsHandler.postProductList(fakeProducts)

            createViewModel(
                parkId = null,
                productId = fakeProducts.last().id,
                parkRepository = parkRepo,
            )

            underTest.state.test {
                awaitItem().passes.shouldBeEmpty()
                with(awaitItem()) {
                    passes.count() shouldBe fakeProducts.count()
                    initIndex shouldBe fakeProducts.lastIndex
                }
            }
        }

    @Test
    fun `given passes are set, when screen loads without a selected park, passes are displayed`() =
        startTest {
            // Given
            val selectedParkId = 1
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            // parkRepo.setSelectedPark(selectedParkId)
            val fakeProducts =
                FakePassRepository.fakePassProducts + FakePassRepository.fakeGroupPassProduct
            passProductsHandler.postProductList(fakeProducts)

            createViewModel(
                parkId = selectedParkId,
                productId = fakeProducts.last().id,
                parkRepository = parkRepo,
            )

            underTest.state.test {
                awaitItem().passes.shouldBeEmpty()
                with(awaitItem()) {
                    passes.count() shouldBe fakeProducts.count()
                    initIndex shouldBe fakeProducts.lastIndex
                }
            }
        }

    @Test
    fun `given screen has loaded, buy_passes_checkout event is created correctly`() =
        startTest {
            // Given
            val selectedParkId = 1
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            parkRepo.setSelectedPark(selectedParkId)
            val fakeProducts = FakePassRepository.fakePassProducts
            passProductsHandler.postProductList(fakeProducts)

            createViewModel(
                parkId = null,
                productId = fakeProducts.last().id,
                parkRepository = parkRepo,
            )

            underTest.state.test {
                awaitItem() // Loading
                awaitItem() // Content

                // When
                underTest.sendBuyPassAnalyticsEvent(passId = fakeProducts.first().id)
            }
        }

    @Test
    fun `when recording analytics event, when pass product contains no ID then app does not crash`() = startTest {
        shouldNotThrow<Exception> {
            // Given
            val selectedParkId = 1
            val parkRepo =
                FakeParkRepository(isError = false, locationHandler = fakeLocationHandler)
            parkRepo.setSelectedPark(selectedParkId)
            val fakeProducts = FakePassRepository.fakePassProducts
            passProductsHandler.postProductList(fakeProducts)

            createViewModel(
                parkId = null,
                productId = fakeProducts.last().id,
                parkRepository = parkRepo,
            )

            underTest.state.test {
                awaitItem()
                awaitItem()
                underTest.sendBuyPassAnalyticsEvent("1234")
                underTest.sendBuyPassAnalyticsEvent(fakeProducts.first().id)
            }
        }
    }

    private fun createViewModel(
        parkId: Int?,
        productId: String,
        parkRepository: ParkRepository,
        stringResolver: StringResolver = get(),
        qmSessionManager: QMSessionManager = FakeQMSessionManager(),
    ) {
        underTest = BuyPassDetailViewModel(
            passProductsHandler = passProductsHandler,
            parkRepository = parkRepository,
            uiMapper = BuyPassUiMapper(stringResolver),
            args = BuyPassDetailViewModel.Args(parkId, productId),
            analyticsHandler = AnalyticsHandler(emptyList()),
            qmSessionManager = qmSessionManager,
        )
    }
}
