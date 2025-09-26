package com.sixflags.kmp.passes.presentation.coupons

import com.sixflags.kmp.core.domain.pass.model.CouponType
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakePassRepository
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.COUPONS_VALIDITY_LABEL
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.DateTimeUtils.DISPLAY_DATE_US
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel
import io.kotest.inspectors.shouldForOne
import io.kotest.matchers.shouldBe
import org.junit.Test
import org.koin.test.get
import org.koin.test.inject

@Suppress("ktlint:standard:max-line-length")
internal class CouponsUiMapperTest : BaseTest<CouponsUiMapper>() {
    override lateinit var underTest: CouponsUiMapper

    private val fakeStringResolver: StringResolver by inject()

    @Test
    fun `given Coupon is mapped correctly to CouponUiModel`() {
        // Given
        createMapper()
        val fakeCoupon = FakePassRepository.fakeCouponPreviews.first()

        // When
        val result = underTest.mapCoupon(fakeCoupon)

        // Then
        result?.name shouldBe fakeCoupon.name
    }

    @Test
    fun `given all coupon types is mapped correctly to coupon ui model`() {
        createMapper()

        val couponTypes = CouponType.values().toList()

        val results = couponTypes.map { underTest.mapCouponType(it) }

        results.shouldForOne {
            it shouldBe CouponTypeUiModel.ATTRACTIONS
        }
        results.shouldForOne {
            it shouldBe CouponTypeUiModel.ADMISSIONS
        }
        results.shouldForOne {
            it shouldBe CouponTypeUiModel.DINING
        }
        results.shouldForOne {
            it shouldBe CouponTypeUiModel.GAMES
        }
        results.shouldForOne {
            it shouldBe CouponTypeUiModel.RETAIL
        }
        results.shouldForOne {
            it shouldBe CouponTypeUiModel.OTHER
        }
    }

    @Test
    fun `given a coupon, when it has both display date and a valid expiry date, it's validity text is correctly formatted`() {
        createMapper()

        val fakeCoupon = FakePassRepository.fakeCoupons.first()

        val result = underTest.mapValidityText(fakeCoupon)

        val formattedDates: List<String> = with(fakeCoupon.expiryDate) {
            listOf(
                firstOrNull()?.from?.date?.format(DISPLAY_DATE_US).orEmpty(),
                firstOrNull()?.to?.date?.format(DISPLAY_DATE_US).orEmpty(),
                lastOrNull()?.from?.date?.format(DISPLAY_DATE_US).orEmpty(),
                lastOrNull()?.to?.date?.format(DISPLAY_DATE_US).orEmpty(),
            )
        }
        val args = arrayOf(fakeCoupon.displayDate) + formattedDates.toTypedArray()

        result shouldBe fakeStringResolver.resolve(COUPONS_VALIDITY_LABEL, arrayOf(fakeCoupon.displayDate, args))
    }

    @Test
    fun `given a coupon, when it has no display date but a valid expiry date, it's validity text is correctly formatted`() {
        createMapper()

        val fakeCoupon = FakePassRepository.fakeCoupons[1]

        val result = underTest.mapValidityText(fakeCoupon)

        result shouldBe fakeCoupon.expiryDate.first().to.format(DISPLAY_DATE_US)
    }

    @Test
    fun `given a coupon, when it has a display date but an invalid expiry date, it's validity text is correctly formatted`() {
        createMapper()

        val fakeCoupon = FakePassRepository.fakeCoupons[2]

        val result = underTest.mapValidityText(fakeCoupon)

        result shouldBe fakeCoupon.displayDate
    }

    @Test
    fun `given a coupon, when it has no display date and an invalid expiry date, it's validity text is correctly formatted`() {
        createMapper()

        val fakeCoupon = FakePassRepository.fakeCoupons[3]

        val result = underTest.mapValidityText(fakeCoupon)

        result shouldBe ""
    }

    private fun createMapper(
        stringResolver: StringResolver = get(),
        dateTimeProvider: DateTimeProvider = get(),
        localeProvider: LocaleProvider = get(),
    ) {
        underTest = CouponsUiMapper(
            stringResolver = stringResolver,
            dateTimeProvider = dateTimeProvider,
            localeProvider = localeProvider,
        )
    }
}
