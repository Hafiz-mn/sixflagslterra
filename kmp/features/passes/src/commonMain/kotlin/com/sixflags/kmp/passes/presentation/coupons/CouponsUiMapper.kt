package com.sixflags.kmp.passes.presentation.coupons

import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.pass.model.Coupon
import com.sixflags.kmp.core.domain.pass.model.CouponPreview
import com.sixflags.kmp.core.domain.pass.model.CouponType
import com.sixflags.kmp.core.domain.pass.model.CouponType.ADMISSIONS
import com.sixflags.kmp.core.domain.pass.model.CouponType.ATTRACTIONS
import com.sixflags.kmp.core.domain.pass.model.CouponType.DINING
import com.sixflags.kmp.core.domain.pass.model.CouponType.GAMES
import com.sixflags.kmp.core.domain.pass.model.CouponType.OTHER
import com.sixflags.kmp.core.domain.pass.model.CouponType.RETAIL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.COUPONS_ADMISSIONS_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.COUPONS_ATTRACTIONS_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.COUPONS_DINING_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.COUPONS_EXPIRATION_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.COUPONS_FUTURESEASON_CONTENT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.COUPONS_FUTUREVALID_CONTENT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.COUPONS_GAMES_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.COUPONS_OTHER_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.COUPONS_REMAINING_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.COUPONS_RETAILANDSPONSOR_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.COUPONS_TODAY_EXPIRATION_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.COUPONS_TOMORROW_EXPIRATION_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.COUPONS_VALIDAT_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.COUPONS_VALIDITY_DATES_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.COUPONS_VALIDITY_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.COUPONS_VALIDUNTIL_CONTENT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.COUPONS_VALID_SEASON_LABEL
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.passes.presentation.coupons.model.CouponUiModel
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel
import com.soywiz.klock.DateTimeRange

private const val MAX_YEARS_TO_DISPLAY_COUPON_EXPIRY = 2
private const val MAX_DAYS_TO_DISPLAY_WARNING_EXPIRY = 7
private const val FUTURE_COUPON_END_SEASON = 2100
private const val YEAR_FORMAT = "yyyy"

internal class CouponsUiMapper(
    private val stringResolver: StringResolver,
    private val dateTimeProvider: DateTimeProvider,
    private val localeProvider: LocaleProvider,
) {

    fun mapCoupon(couponPreview: CouponPreview): CouponUiModel? {
        if (couponPreview.validity.to.year >= dateTimeProvider.now().year) {
            val timeSpan = DateTimeRange(
                from = dateTimeProvider.now(),
                to = couponPreview.validity.to,
            ).span

            val expirationDayWarning =
                (couponPreview.validity.to - dateTimeProvider.now()).days <= MAX_DAYS_TO_DISPLAY_WARNING_EXPIRY && couponPreview.validity.from <= dateTimeProvider.now()

            val validUntilDateText =
                if (couponPreview.validity.from > dateTimeProvider.now() && !expirationDayWarning) {
                    if (couponPreview.validity.to.year.year == FUTURE_COUPON_END_SEASON) {
                        stringResolver.resolve(
                            id = COUPONS_FUTURESEASON_CONTENT,
                            args = arrayOf(
                                couponPreview.validity.from.format(localeProvider.getDisplayDateFormat()),
                                dateTimeProvider.now().format(YEAR_FORMAT),
                            ),
                        )
                    } else {
                        stringResolver.resolve(
                            id = COUPONS_FUTUREVALID_CONTENT,
                            args = arrayOf(
                                couponPreview.validity.from.format(localeProvider.getDisplayDateFormat()),
                                couponPreview.validity.to.format(localeProvider.getDisplayDateFormat()),
                            ),
                        )
                    }
                } else if (timeSpan.totalYears <= MAX_YEARS_TO_DISPLAY_COUPON_EXPIRY && !expirationDayWarning) {
                    stringResolver.resolve(
                        id = COUPONS_VALIDUNTIL_CONTENT,
                        args = arrayOf(couponPreview.validity.to.format(localeProvider.getDisplayDateFormat())),
                    )
                } else {
                    if (timeSpan.totalYears > MAX_YEARS_TO_DISPLAY_COUPON_EXPIRY && !expirationDayWarning) {
                        stringResolver.resolve(
                            id = COUPONS_VALID_SEASON_LABEL,
                            args = arrayOf(dateTimeProvider.now().format(YEAR_FORMAT)),
                        )
                    } else if (expirationDayWarning) {
                        when (timeSpan.days) {
                            1 -> stringResolver.resolve(id = COUPONS_TOMORROW_EXPIRATION_LABEL)
                            0 -> stringResolver.resolve(id = COUPONS_TODAY_EXPIRATION_LABEL)
                            else -> stringResolver.resolve(
                                id = COUPONS_EXPIRATION_LABEL,
                                args = arrayOf(timeSpan.days),
                            )
                        }
                    } else {
                        ""
                    }
                }

            val remainingText =
                if (!couponPreview.isUnlimited && couponPreview.usedQuantity > 0 && couponPreview.availableQuantity > 0) {
                    val totalRemaining =
                        couponPreview.availableQuantity + couponPreview.availableQuantity
                    stringResolver.resolve(
                        id = COUPONS_REMAINING_LABEL,
                        args = arrayOf(couponPreview.availableQuantity, totalRemaining),
                    )
                } else {
                    ""
                }

            return CouponUiModel(
                name = couponPreview.name,
                code = couponPreview.code,
                validityText = validUntilDateText,
                remainingText = remainingText,
                expirationDayWarning = expirationDayWarning,
                isRedeemed = couponPreview.isRedeemed,
                mediaNumber = couponPreview.mediaNumber,
                excludeBarcode = couponPreview.excludeBarcode,
            )
        } else {
            return null
        }
    }

    fun mapCouponType(type: CouponType): CouponTypeUiModel {
        return when (type) {
            ATTRACTIONS -> CouponTypeUiModel.ATTRACTIONS
            ADMISSIONS -> CouponTypeUiModel.ADMISSIONS
            DINING -> CouponTypeUiModel.DINING
            GAMES -> CouponTypeUiModel.GAMES
            RETAIL -> CouponTypeUiModel.RETAIL
            OTHER -> CouponTypeUiModel.OTHER
        }
    }

    fun mapCouponTypeUiModel(type: CouponTypeUiModel): CouponType {
        return when (type) {
            CouponTypeUiModel.ADMISSIONS -> ADMISSIONS
            CouponTypeUiModel.ATTRACTIONS -> ATTRACTIONS
            CouponTypeUiModel.DINING -> DINING
            CouponTypeUiModel.GAMES -> GAMES
            CouponTypeUiModel.RETAIL -> RETAIL
            CouponTypeUiModel.OTHER -> OTHER
        }
    }

    fun getTitleForCouponType(couponType: CouponTypeUiModel): String {
        return when (couponType) {
            CouponTypeUiModel.ADMISSIONS -> getString(COUPONS_ADMISSIONS_LABEL)
            CouponTypeUiModel.ATTRACTIONS -> getString(COUPONS_ATTRACTIONS_LABEL)
            CouponTypeUiModel.DINING -> getString(COUPONS_DINING_LABEL)
            CouponTypeUiModel.GAMES -> getString(COUPONS_GAMES_LABEL)
            CouponTypeUiModel.RETAIL -> getString(COUPONS_RETAILANDSPONSOR_LABEL)
            CouponTypeUiModel.OTHER -> getString(COUPONS_OTHER_LABEL)
        }
    }

    fun mapPassTerms(terms: String, parks: List<Park>): String {
        return buildString {
            appendLine(terms)
            append("<p>${stringResolver.resolve(COUPONS_VALIDAT_LABEL)}")
            parks.map(::mapParkName)
                .forEach {
                    append("<br>$it")
                }
            append("</p>")
        }
    }

    fun mapValidityText(coupon: Coupon): String {
        val timeSpan = DateTimeRange(
            from = dateTimeProvider.now(),
            to = coupon.expiryDate.first().to.date.dateTimeDayStart,
        ).span

        val validUntilDateText = if (timeSpan.totalYears <= MAX_YEARS_TO_DISPLAY_COUPON_EXPIRY) {
            coupon.expiryDate.first().to.date.format(localeProvider.getDisplayDateFormat())
        } else {
            ""
        }

        val displayDate = when {
            validUntilDateText.isNotEmpty() && coupon.displayDate.isNotEmpty() -> {
                if (coupon.expiryDate.size > 1) {
                    val firstFromDate =
                        coupon.expiryDate.firstOrNull()?.from?.date?.format(localeProvider.getDisplayDateFormat())
                    val secondFromDate =
                        coupon.expiryDate.lastOrNull()?.from?.date?.format(localeProvider.getDisplayDateFormat())
                    val firstToDate =
                        coupon.expiryDate.firstOrNull()?.to?.date?.format(localeProvider.getDisplayDateFormat())
                    val secondToDate =
                        coupon.expiryDate.lastOrNull()?.to?.date?.format(localeProvider.getDisplayDateFormat())
                    val args = arrayOf<Any>(
                        coupon.displayDate,
                        firstFromDate ?: "",
                        firstToDate ?: "",
                        secondFromDate ?: "",
                        secondToDate ?: "",
                    )
                    stringResolver.resolve(COUPONS_VALIDITY_DATES_LABEL, args)
                } else {
                    val args = arrayOf<Any>(coupon.displayDate, validUntilDateText)
                    stringResolver.resolve(COUPONS_VALIDITY_LABEL, args)
                }
            }

            coupon.displayDate.isNotEmpty() -> coupon.displayDate

            validUntilDateText.isNotEmpty() -> validUntilDateText

            else -> ""
        }

        return displayDate
    }

    private fun mapParkName(park: Park): String {
        return " • ${park.name}"
    }

    private fun getString(id: String): String = stringResolver.resolve(id)
}
