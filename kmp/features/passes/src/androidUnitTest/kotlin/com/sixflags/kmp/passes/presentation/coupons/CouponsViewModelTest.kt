package com.sixflags.kmp.passes.presentation.coupons

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakePassRepository
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.junit.Test
import org.koin.test.get

internal class CouponsViewModelTest : BaseTest<CouponsViewModel>() {

    override lateinit var underTest: CouponsViewModel

    @Test
    fun `given init args, header is set up correctly`() = startTest {
        // Given
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)

        // When
        createViewModel(passRepository = fakeRepo)

        // Then
        underTest.state.test {
            with(awaitItem()) {
                titleText.isNotEmpty()
                couponType shouldBe CouponTypeUiModel.DINING
            }
        }
    }

    @Test
    fun `given init args, filtered list of attraction coupons is returned successfully`() =
        startTest {
            // Given
            val args = CouponsViewModel.Args(
                folioId = "8f4b5eb0-7ba2-ed11-8173-005056ae41ac",
                couponType = CouponTypeUiModel.ATTRACTIONS,
                mediaNumber = "1",
                parkId = 1,
            )
            val fakeRepo = FakePassRepository(isError = false, isEmpty = false)

            // When
            createViewModel(
                args = args,
                passRepository = fakeRepo,
            )

            underTest.state.test {
                // header set state
                awaitItem()

                // Then
                with(awaitItem()) {
                    inProgress shouldBe false
                    coupons.shouldNotBeEmpty()
                    errorMessage.shouldBeNull()
                }
            }
        }

    @Test
    fun `given init args, filtered list of retail coupons is returned successfully`() = startTest {
        // Given
        val args = CouponsViewModel.Args(
            folioId = "8f4b5eb0-7ba2-ed11-8173-005056ae41ac",
            couponType = CouponTypeUiModel.RETAIL,
            mediaNumber = "1",
            parkId = 1,
        )
        val fakeRepo = FakePassRepository(isError = false, isEmpty = false)

        // When
        createViewModel(
            args = args,
            passRepository = fakeRepo,
        )

        underTest.state.test {
            // header set state
            awaitItem()

            // Then
            with(awaitItem()) {
                inProgress shouldBe false
                coupons.shouldNotBeEmpty()
                errorMessage.shouldBeNull()
            }
        }
    }

    @Test
    fun `given init args, filtered list of admissions coupons is returned successfully`() =
        startTest {
            // Given
            val args = CouponsViewModel.Args(
                folioId = "8f4b5eb0-7ba2-ed11-8173-005056ae41ac",
                couponType = CouponTypeUiModel.ADMISSIONS,
                mediaNumber = "1",
                parkId = 1,
            )
            val fakeRepo = FakePassRepository(isError = false, isEmpty = false)

            // When
            createViewModel(
                args = args,
                passRepository = fakeRepo,
            )

            underTest.state.test {
                // header set state
                awaitItem()

                // Then
                with(awaitItem()) {
                    inProgress shouldBe false
                    coupons.shouldNotBeEmpty()
                    errorMessage.shouldBeNull()
                }
            }
        }

    @Test
    fun `given init args, error is thrown if coupons can't be returned`() = startTest {
        // Given
        val fakeRepo = FakePassRepository(isError = true, isEmpty = false)

        // When
        createViewModel(passRepository = fakeRepo)

        underTest.state.test {
            // header set state
            awaitItem()

            // Then
            with(awaitItem()) {
                inProgress shouldBe false
                errorMessage.shouldNotBeNull()
            }
        }
    }

    private fun createViewModel(
        args: CouponsViewModel.Args = CouponsViewModel.Args(
            folioId = "8f4b5eb0-7ba2-ed11-8173-005056ae41ac",
            couponType = CouponTypeUiModel.DINING,
            mediaNumber = "1",
            parkId = 1,
        ),
        passRepository: PassRepository = get(),
        errorHandler: ErrorHandler = get(),
        uiMapper: CouponsUiMapper = CouponsUiMapper(
            stringResolver = get(),
            dateTimeProvider = get(),
            localeProvider = get(),
        ),
    ) {
        underTest = CouponsViewModel(
            args = args,
            passRepository = passRepository,
            errorHandler = errorHandler,
            uiMapper = uiMapper,
        )
    }
}
