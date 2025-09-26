package com.sixflags.kmp.passes.presentation.orders

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakePassRepository
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.passes.presentation.orders.model.OrdersAction.Retry
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import org.junit.Test
import org.koin.test.get

internal class OrdersViewModelTest : BaseTest<OrdersViewModel>() {

    override lateinit var underTest: OrdersViewModel

    @Test
    fun `on init, state is updated with orders`() = startTest {
        // Given
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)

        // When
        createViewModel(passRepository = fakeRepo)

        // Then
        underTest.state.test {
            with(awaitItem()) {
                inProgress.shouldBeTrue()
                errorMessage.shouldBeNull()
                orders.isEmpty()
            }

            with(awaitItem()) {
                inProgress.shouldBeFalse()
                errorMessage.shouldBeNull()
                orders.isNotEmpty()
            }
        }
    }

    @Test
    fun `on init, if an error occurs, state is updated with error`() = startTest {
        // Given
        val fakeRepo = FakePassRepository(isError = true, isEmpty = false)

        // When
        createViewModel(passRepository = fakeRepo)

        // Then
        underTest.state.test {
            with(awaitItem()) {
                inProgress.shouldBeTrue()
                errorMessage.shouldBeNull()
                orders.isEmpty()
            }

            with(awaitItem()) {
                inProgress.shouldBeFalse()
                errorMessage.shouldNotBeNull()
                orders.isEmpty()
            }
        }
    }

    @Test
    fun `on retry after error, state is updated with orders`() = startTest {
        // Given
        val fakeRepo = FakePassRepository(isError = true, isEmpty = false)

        // When
        createViewModel(passRepository = fakeRepo)

        // Then
        underTest.state.test {
            with(awaitItem()) {
                inProgress.shouldBeTrue()
                errorMessage.shouldBeNull()
                orders.isEmpty()
            }

            with(awaitItem()) {
                inProgress.shouldBeFalse()
                errorMessage.shouldNotBeNull()
                orders.isEmpty()
            }

            fakeRepo.isError = false

            underTest.onViewAction(Retry)

            with(awaitItem()) {
                inProgress.shouldBeTrue()
                errorMessage.shouldBeNull()
                orders.isEmpty()
            }

            with(awaitItem()) {
                inProgress.shouldBeFalse()
                errorMessage.shouldBeNull()
                orders.isNotEmpty()
            }
        }
    }

    private fun createViewModel(
        args: OrdersViewModel.Args = OrdersViewModel.Args(
            email = "jane@sixflags.com",
            phone = "1234568890",
        ),
        passRepository: PassRepository,
        errorHandler: ErrorHandler = get(),
        uiMapper: OrdersUiMapper = OrdersUiMapper(),
    ) {
        underTest = OrdersViewModel(
            args = args,
            passRepository = passRepository,
            errorHandler = errorHandler,
            uiMapper = uiMapper,
        )
    }
}
