package com.sixflags.kmp.passes.presentation.coupons

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakePassRepository
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.passes.presentation.coupons.CouponDetailsViewModel.Args
import com.sixflags.kmp.passes.presentation.coupons.model.CouponDetailAction
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel.ATTRACTIONS
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldBeEmpty
import io.kotest.matchers.string.shouldNotBeEmpty
import org.junit.Test
import org.koin.test.get

internal class CouponDetailViewModelTest : BaseTest<CouponDetailsViewModel>() {

    override lateinit var underTest: CouponDetailsViewModel

    @Test
    fun `given repository succeeds when screen loads coupon is displayed`() = startTest {
        // Given
        val repo = FakePassRepository(isError = false, isEmpty = false)
        val fakeLocationHandler = FakeLocationHandler()
        val parkRepo = FakeParkRepository(isError = false, fakeLocationHandler)
        val couponType = ATTRACTIONS

        // When
        createViewModel(
            args = Args("123", couponType, "1"),
            repo = repo,
            parkRepo = parkRepo,
        )

        // Then
        underTest.state.test {
            with(awaitItem()) {
                inProgress.shouldBeTrue()
                type shouldBe couponType
                titleText.shouldBeEmpty()
            }
            with(awaitItem()) {
                inProgress.shouldBeFalse()
                type shouldBe couponType
                titleText.shouldNotBeEmpty()
            }

            underTest.onViewAction(CouponDetailAction)

            expectNoEvents()
        }
    }

    private fun createViewModel(
        args: Args,
        repo: PassRepository,
        stringResolver: StringResolver = get(),
        dateTimeProvider: DateTimeProvider = get(),
        localeProvider: LocaleProvider = get(),
        parkRepo: ParkRepository,
    ) {
        underTest = CouponDetailsViewModel(
            args = args,
            passRepository = repo,
            uiMapper = CouponsUiMapper(stringResolver, dateTimeProvider, localeProvider),
            parkRepository = parkRepo,
        )
    }
}
