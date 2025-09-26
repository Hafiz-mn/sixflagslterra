package com.sixflags.kmp.passes.presentation.buypass

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakePassRepository
import com.sixflags.kmp.core.ui.sessionManager.FakeQMSessionManager
import com.sixflags.kmp.core.ui.sessionManager.QMSessionManager
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.passes.presentation.buypass.list.BuyPassViewModel
import com.sixflags.kmp.passes.presentation.buypass.list.model.BuyPassAction
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldBeEmpty
import io.kotest.matchers.string.shouldNotBeEmpty
import org.koin.core.component.get
import kotlin.test.Test

internal class BuyPassViewModelTest : BaseTest<BuyPassViewModel>() {

    private val passProductsHandler = PassProductsHandler()
    override lateinit var underTest: BuyPassViewModel

    @Test
    fun `given repository succeeds, when screen loads with parkId, then products are displayed`() =
        startTest {
            // Given
            val parkId = 1
            val fakeLocationHandler = FakeLocationHandler()
            val parkRepository = FakeParkRepository(isError = false, fakeLocationHandler)
            val passRepository = FakePassRepository(isError = false, isEmpty = false)
            val expectedProducts =
                FakePassRepository.fakePassProducts + FakePassRepository.fakeGroupPassProduct

            // When
            createViewModel(
                parkId = parkId,
                parkRepository = parkRepository,
                passRepository = passRepository,
            )

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    error.shouldBeNull()
                    passes.shouldBeEmpty()
                    parkName.shouldBeEmpty()
                }
                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    error.shouldBeNull()
                    passes.count() shouldBe expectedProducts.count()
                    parkName.shouldNotBeEmpty()
                }

                passProductsHandler.productList.test productState@{
                    this@productState.awaitItem() shouldContainExactlyInAnyOrder expectedProducts
                }
            }
        }

    @Test
    fun `given repository succeeds, when screen loads without a park Id, then products are displayed`() =
        startTest {
            // Given
            val parkId = 1
            val fakeLocationHandler = FakeLocationHandler()
            val parkRepository = FakeParkRepository(isError = false, fakeLocationHandler)
            // Set the selected park in the repository
            parkRepository.setSelectedPark(parkId)
            val passRepository = FakePassRepository(isError = false, isEmpty = false)
            val expectedProducts =
                FakePassRepository.fakePassProducts + FakePassRepository.fakeGroupPassProduct

            // When
            createViewModel(
                parkId = null,
                parkRepository = parkRepository,
                passRepository = passRepository,
            )

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    error.shouldBeNull()
                    passes.shouldBeEmpty()
                    parkName.shouldBeEmpty()
                }
                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    error.shouldBeNull()
                    passes.count() shouldBe expectedProducts.count()
                    parkName.shouldNotBeEmpty()
                }
            }
        }

    @Test
    fun `given repository fails, when screen loads, error is displayed`() = startTest {
        // Given
        val parkId = 1
        val fakeLocationHandler = FakeLocationHandler()
        val parkRepository = FakeParkRepository(isError = false, fakeLocationHandler)
        val passRepository = FakePassRepository(isError = true, isEmpty = false)

        // When
        createViewModel(
            parkId = parkId,
            parkRepository = parkRepository,
            passRepository = passRepository,
        )

        // Then
        underTest.state.test {
            with(awaitItem()) {
                inProgress.shouldBeTrue()
                error.shouldBeNull()
                passes.shouldBeEmpty()
                parkName.shouldBeEmpty()
            }
            with(awaitItem()) {
                inProgress.shouldBeFalse()
                error.shouldNotBeEmpty()
                passes.shouldBeEmpty()
                parkName.shouldBeEmpty()
            }
        }
    }

    @Test
    fun `given retry action after repository fails, when screen loads, then products are displayed`() =
        startTest {
            // Given
            val parkId = 1
            val fakeLocationHandler = FakeLocationHandler()
            val parkRepository = FakeParkRepository(isError = false, fakeLocationHandler)
            val passRepository = FakePassRepository(isError = true, isEmpty = false)
            val expectedProducts =
                FakePassRepository.fakePassProducts + FakePassRepository.fakeGroupPassProduct

            // When
            createViewModel(
                parkId = parkId,
                parkRepository = parkRepository,
                passRepository = passRepository,
            )

            // Then
            underTest.state.test {
                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    error.shouldBeNull()
                    passes.shouldBeEmpty()
                    parkName.shouldBeEmpty()
                }
                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    error.shouldNotBeEmpty()
                    passes.shouldBeEmpty()
                    parkName.shouldBeEmpty()
                }

                passRepository.isError = false

                underTest.onViewAction(BuyPassAction.Retry)

                with(awaitItem()) {
                    inProgress.shouldBeTrue()
                    error.shouldBeNull()
                    passes.shouldBeEmpty()
                    parkName.shouldBeEmpty()
                }

                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    error.shouldBeNull()
                    passes.count() shouldBe expectedProducts.count()
                    parkName.shouldNotBeEmpty()
                }
            }
        }

    private fun createViewModel(
        parkId: Int?,
        parkRepository: ParkRepository,
        passRepository: PassRepository,
        stringResolver: StringResolver = get(),
        uiMapper: BuyPassUiMapper = BuyPassUiMapper(stringResolver),
        errorHandler: ErrorHandler = get(),
        qmSessionManager: QMSessionManager = FakeQMSessionManager(),
    ) {
        underTest = BuyPassViewModel(
            args = BuyPassViewModel.Args(parkId),
            parkRepository = parkRepository,
            passRepository = passRepository,
            errorHandler = errorHandler,
            uiMapper = uiMapper,
            passProductsHandler = passProductsHandler,
            qmSessionManager = qmSessionManager,
        )
    }
}
