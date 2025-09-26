package com.sixflags.kmp.passes.fakes

import com.sixflags.kmp.core.api.data.api.core.model.ApiResult
import com.sixflags.kmp.core.api.data.api.core.model.ErrorApiModel
import com.sixflags.kmp.core.test.FakeApi
import com.sixflags.kmp.passes.data.api.FolioApi
import com.sixflags.kmp.passes.data.api.model.CouponApiModel
import com.sixflags.kmp.passes.data.api.model.CouponDetailApiModel
import com.sixflags.kmp.passes.data.api.model.CouponsApiModel
import com.sixflags.kmp.passes.data.api.model.DateTimeRangeApiModel
import com.sixflags.kmp.passes.data.api.model.EComOrderApiModel
import com.sixflags.kmp.passes.data.api.model.EComOrdersApiModel
import com.sixflags.kmp.passes.data.api.model.FolioApiModel
import com.sixflags.kmp.passes.data.api.model.FolioOrderApiModel
import com.sixflags.kmp.passes.data.api.model.FolioOrderItemApiModel
import com.sixflags.kmp.passes.data.api.model.FolioPreviewApiModel
import com.sixflags.kmp.passes.data.api.model.LicensePlatesValidationApiModel
import com.sixflags.kmp.passes.data.api.model.OrderItemsApiModel
import com.sixflags.kmp.passes.data.api.model.PassApiModel
import com.sixflags.kmp.passes.data.api.model.PassBenefitApiModel
import com.sixflags.kmp.passes.data.api.model.PassPricesApiModel
import com.sixflags.kmp.passes.data.api.model.PassesApiModel
import com.sixflags.kmp.passes.data.api.model.RedeemableApiModel
import com.sixflags.kmp.passes.domain.PassConstants.COUPON_CODE_PARKING
import com.sixflags.kmp.passes.domain.PassConstants.COUPON_TYPE_ADMISSIONS
import com.sixflags.kmp.passes.domain.PassConstants.COUPON_TYPE_ATTRACTIONS
import com.sixflags.kmp.passes.domain.PassConstants.COUPON_TYPE_FOOD
import com.sixflags.kmp.passes.domain.PassConstants.COUPON_TYPE_GAMES
import com.sixflags.kmp.passes.domain.PassConstants.COUPON_TYPE_RETAIL
import com.sixflags.kmp.passes.domain.PassConstants.REDEMPTION_TYPE_ADMISSION
import com.sixflags.kmp.passes.domain.PassConstants.REDEMPTION_TYPE_DINING
import com.sixflags.kmp.passes.domain.PassConstants.REDEMPTION_TYPE_FLASH_PASS
import com.sixflags.kmp.passes.domain.PassConstants.REDEMPTION_TYPE_PARKING

internal class FakeFolioApi(
    override val isError: Boolean,
    private val hasExpired: Boolean = false,
    private val isSeasonPass: Boolean = false,
) : FakeApi, FolioApi {

    override suspend fun getFolio(
        mediaNumber: String,
        lastName: String?,
    ): ApiResult<FolioPreviewApiModel> = apiResult {
        val folio = fakeFolios(hasExpired, isSeasonPass).first()
        FolioPreviewApiModel(folioId = folio.id)
    }

    override suspend fun getFolioRedeemables(folioId: String): ApiResult<FolioApiModel> =
        apiResult { fakeFolios(hasExpired, isSeasonPass).first { it.id == folioId } }

    override suspend fun getFolioCoupons(folioId: String): ApiResult<CouponsApiModel> =
        apiResult { fakeCoupons }

    override suspend fun getCoupon(couponCode: String): ApiResult<CouponDetailApiModel> =
        apiResult { fakeCouponDetail }

    override suspend fun fetchAllOrders(
        email: String,
        phone: String,
    ): ApiResult<EComOrdersApiModel> = apiResult { fakeOrders }

    override suspend fun fetchOrderItems(orderNumber: String): ApiResult<OrderItemsApiModel> =
        apiResult { if (hasExpired) expiredFakeOrderItems else fakeOrderItems }

    override suspend fun fetchPassesForPark(parkId: Int): ApiResult<PassesApiModel> = apiResult {
        fakePasses
    }

    override suspend fun getAppleWalletPassData(endpoint: String): ApiResult<ByteArray> {
        return apiResult { ByteArray(0) }
    }

    override suspend fun updateLicensePlates(
        redeemableId: String,
        licensePlate: String?,
        licensePlate2: String?,
    ): ApiResult<ErrorApiModel> {
        return apiResult {
            ErrorApiModel(
                message = "",
            )
        }
    }

    override suspend fun getLicensePlatesValidation(redeemableId: String): ApiResult<LicensePlatesValidationApiModel> {
        return apiResult {
            LicensePlatesValidationApiModel(
                isEditable = true,
                validationMessage = "",
            )
        }
    }

    companion object {
        fun fakeFolios(hasExpired: Boolean, isSeasonPass: Boolean = false) = listOf(
            FolioApiModel(
                id = "118c58bd-9a08-4370-ba42-7a5d1fdca952",
                firstName = "Legolas",
                lastName = "Greenleaf",
                redeemables = listOf(
                    RedeemableApiModel(
                        id = "123",
                        productLevelName = "Diamond",
                        folioId = "123",
                        name = "Gate admission",
                        type = REDEMPTION_TYPE_ADMISSION,
                        redeemableDates = listOf(
                            DateTimeRangeApiModel(
                                startDateTime = "2014-01-22T00:00:00",
                                endDateTime = if (hasExpired) "2015-01-22T00:00:00" else "2099-01-22T00:00:00",
                            ),
                        ),
                        productLevelDisplayName = "",
                        licensePlate = "ABC37",
                        licensePlate2 = "ZYX37",
                        isAllParkPassport = true,
                        passTypeId = 2,
                    ),
                    RedeemableApiModel(
                        id = "123",
                        productLevelName = "Gold Plus",
                        folioId = "123",
                        name = "Gate admission",
                        type = REDEMPTION_TYPE_DINING,
                        redeemableDates = listOf(
                            DateTimeRangeApiModel(
                                startDateTime = "2014-01-22T00:00:00",
                                endDateTime = if (hasExpired) "2015-01-22T00:00:00" else "2099-01-22T00:00:00",
                            ),
                        ),
                        productLevelDisplayName = "Dining",
                        licensePlate = "ABC37",
                        licensePlate2 = "ZYX37",
                        isAllParkPassport = true,
                        passTypeId = 2,
                    ),
                    RedeemableApiModel(
                        id = "123",
                        productLevelName = "Oro",
                        folioId = "123",
                        name = "Gate admission",
                        type = REDEMPTION_TYPE_DINING,
                        redeemableDates = listOf(
                            DateTimeRangeApiModel(
                                startDateTime = "2014-01-22T00:00:00",
                                endDateTime = if (hasExpired) "2015-01-22T00:00:00" else "2099-01-22T00:00:00",
                            ),
                        ),
                        productLevelDisplayName = "Dining",
                        licensePlate = "ABC37",
                        licensePlate2 = "ZYX37",
                        isAllParkPassport = true,
                        passTypeId = 2,
                    ),
                    RedeemableApiModel(
                        id = "123",
                        productLevelName = "Platinum",
                        folioId = "123",
                        name = "Gate admission",
                        type = REDEMPTION_TYPE_PARKING,
                        redeemableDates = listOf(
                            DateTimeRangeApiModel(
                                startDateTime = "2014-01-22T00:00:00",
                                endDateTime = if (hasExpired) "2015-01-22T00:00:00" else "2099-01-22T00:00:00",
                            ),
                        ),
                        productLevelDisplayName = "Parking",
                        licensePlate = "ABC37",
                        licensePlate2 = "ZYX37",
                        isAllParkPassport = true,
                        passTypeId = 2,
                    ),
                    RedeemableApiModel(
                        id = "123",
                        productLevelName = "Gold",
                        folioId = "123",
                        name = "Flash pass",
                        type = REDEMPTION_TYPE_FLASH_PASS,
                        redeemableDates = listOf(
                            DateTimeRangeApiModel(
                                startDateTime = "2014-01-22T00:00:00",
                                endDateTime = if (hasExpired) "2015-01-22T00:00:00" else "2099-01-22T00:00:00",
                            ),
                        ),
                        productLevelDisplayName = "Flash Pass",
                        licensePlate = "ABC37",
                        licensePlate2 = "ZYX37",
                        isAllParkPassport = true,
                        passTypeId = 2,
                    ),
                    RedeemableApiModel(
                        id = "123",
                        productLevelName = "Gold",
                        folioId = "123",
                        name = "Some new redeemable",
                        type = "unknown redeemable",
                        redeemableDates = listOf(
                            DateTimeRangeApiModel(
                                startDateTime = "2014-01-22T00:00:00",
                                endDateTime = if (hasExpired) "2015-01-22T00:00:00" else "2099-01-22T00:00:00",
                            ),
                        ),
                        productLevelDisplayName = "new redeemable",
                        licensePlate = "",
                        licensePlate2 = "",
                        isAllParkPassport = true,
                        passTypeId = 2,
                    ),
                ),
                mediaNumber = "1234567",
                passLevel = "GOLD",
                passType = if (isSeasonPass) "Season Pass" else "Regular",
                passTypeId = 1,
                terms = "none",
                validParkIds = listOf(1),
                homeParkId = 1,
                hasMembershipLoyalty = false,
                colorCode = "",
                isAllParkPassport = true,
            ),
            FolioApiModel(
                id = "8f4b5eb0-7ba2-ed11-8173-005056ae41ac",
                firstName = "Legolas",
                lastName = "Greenleaf",
                redeemables = listOf(
                    RedeemableApiModel(
                        id = "123",
                        productLevelName = "Gold",
                        folioId = "123",
                        name = "Gate admission",
                        type = REDEMPTION_TYPE_ADMISSION,
                        redeemableDates = listOf(
                            DateTimeRangeApiModel(
                                startDateTime = "2014-01-22T00:00:00",
                                endDateTime = if (hasExpired) "2015-01-22T00:00:00" else "2099-01-22T00:00:00",
                            ),
                        ),
                        productLevelDisplayName = "",
                        licensePlate = "ABC37",
                        licensePlate2 = "ZYX37",
                        isAllParkPassport = true,
                        passTypeId = 2,
                    ),
                    RedeemableApiModel(
                        id = "123",
                        productLevelName = "Gold",
                        folioId = "123",
                        name = "Gate admission",
                        type = REDEMPTION_TYPE_DINING,
                        redeemableDates = listOf(
                            DateTimeRangeApiModel(
                                startDateTime = "2014-01-22T00:00:00",
                                endDateTime = if (hasExpired) "2015-01-22T00:00:00" else "2099-01-22T00:00:00",
                            ),
                        ),
                        productLevelDisplayName = "Dining",
                        licensePlate = "",
                        licensePlate2 = "",
                        isAllParkPassport = true,
                        passTypeId = 2,
                    ),
                ),
                mediaNumber = "1234567",
                passLevel = "ORO",
                passTypeId = 1,
                passType = null,
                terms = "none",
                validParkIds = listOf(1),
                homeParkId = 1,
                hasMembershipLoyalty = false,
                colorCode = "",
                isAllParkPassport = true,
            ),
            FolioApiModel(
                id = "ccd2e7ad-afac-4c35-be80-212cbf76e820",
                firstName = "Legolas",
                lastName = "Greenleaf",
                redeemables = listOf(
                    RedeemableApiModel(
                        id = "123",
                        productLevelName = "Gold",
                        folioId = "123",
                        name = "Gate admission",
                        type = REDEMPTION_TYPE_ADMISSION,
                        redeemableDates = listOf(
                            DateTimeRangeApiModel(
                                startDateTime = "2014-01-22T00:00:00",
                                endDateTime = if (hasExpired) "2015-01-22T00:00:00" else "2099-01-22T00:00:00",
                            ),
                        ),
                        productLevelDisplayName = "",
                        licensePlate = "ABC37",
                        licensePlate2 = "ZYX37",
                        isAllParkPassport = true,
                        passTypeId = 2,
                    ),
                    RedeemableApiModel(
                        id = "123",
                        productLevelName = "Gold",
                        folioId = "123",
                        name = "Gate admission",
                        type = REDEMPTION_TYPE_PARKING,
                        redeemableDates = listOf(
                            DateTimeRangeApiModel(
                                startDateTime = "2014-01-22T00:00:00",
                                endDateTime = if (hasExpired) "2015-01-22T00:00:00" else "2099-01-22T00:00:00",
                            ),
                        ),
                        productLevelDisplayName = "Parking",
                        licensePlate = "ABC37",
                        licensePlate2 = "ZYX37",
                        isAllParkPassport = true,
                        passTypeId = 2,
                    ),
                ),
                mediaNumber = "1234567",
                passLevel = "GOLD PLUS",
                passType = "Regular",
                passTypeId = 1,
                terms = "none",
                validParkIds = listOf(1),
                homeParkId = 1,
                hasMembershipLoyalty = false,
                colorCode = "",
                isAllParkPassport = true,
            ),
            FolioApiModel(
                id = "3078298e-cad7-4e3c-8070-3b0b0b66a667",
                firstName = "Legolas",
                lastName = "Greenleaf",
                redeemables = listOf(
                    RedeemableApiModel(
                        id = "123",
                        productLevelName = "Gold",
                        folioId = "123",
                        name = "Gate admission",
                        type = REDEMPTION_TYPE_ADMISSION,
                        redeemableDates = listOf(
                            DateTimeRangeApiModel(
                                startDateTime = "2014-01-22T00:00:00",
                                endDateTime = if (hasExpired) "2015-01-22T00:00:00" else "2099-01-22T00:00:00",
                            ),
                        ),
                        productLevelDisplayName = "",
                        licensePlate = "ABC37",
                        licensePlate2 = "ZYX37",
                        isAllParkPassport = true,
                        passTypeId = 2,
                    ),
                ),
                mediaNumber = "1234567",
                passLevel = "GOLD",
                passType = "Regular",
                passTypeId = 1,
                terms = "none",
                validParkIds = listOf(1),
                homeParkId = 1,
                hasMembershipLoyalty = false,
                colorCode = "",
                isAllParkPassport = true,
            ),
            FolioApiModel(
                id = "3078298e-cad7-4e3c-8070-3b0b0b66a667",
                firstName = "Legolas",
                lastName = "Greenleaf",
                redeemables = listOf(
                    RedeemableApiModel(
                        id = "123",
                        productLevelName = "Gold",
                        folioId = "123",
                        name = "Gate admission",
                        type = REDEMPTION_TYPE_ADMISSION,
                        redeemableDates = listOf(
                            DateTimeRangeApiModel(
                                startDateTime = "2014-01-22T00:00:00",
                                endDateTime = if (hasExpired) "2015-01-22T00:00:00" else "2099-01-22T00:00:00",
                            ),
                        ),
                        productLevelDisplayName = "",
                        licensePlate = "ABC37",
                        licensePlate2 = "ZYX37",
                        isAllParkPassport = true,
                        passTypeId = 2,
                    ),
                ),
                mediaNumber = "1234567",
                passLevel = "OR",
                passType = "Regular",
                passTypeId = 1,
                terms = "none",
                validParkIds = listOf(1),
                homeParkId = 1,
                hasMembershipLoyalty = false,
                colorCode = "",
                isAllParkPassport = true,
            ),
            FolioApiModel(
                id = "3078298e-cad7-4e3c-8070-3b0b0b66a667",
                firstName = "Legolas",
                lastName = "Greenleaf",
                redeemables = listOf(
                    RedeemableApiModel(
                        id = "123",
                        productLevelName = "Gold",
                        folioId = "123",
                        name = "Gate admission",
                        type = REDEMPTION_TYPE_ADMISSION,
                        redeemableDates = listOf(
                            DateTimeRangeApiModel(
                                startDateTime = "2014-01-22T00:00:00",
                                endDateTime = if (hasExpired) "2015-01-22T00:00:00" else "2099-01-22T00:00:00",
                            ),
                        ),
                        productLevelDisplayName = "",
                        licensePlate = "ABC37",
                        licensePlate2 = "ZYX37",
                        isAllParkPassport = true,
                        passTypeId = 2,
                    ),
                ),
                mediaNumber = "1234567",
                passLevel = "DIAMOND",
                passType = "Regular",
                passTypeId = 1,
                terms = "none",
                validParkIds = listOf(1),
                homeParkId = 1,
                hasMembershipLoyalty = false,
                colorCode = "",
                isAllParkPassport = true,
            ),
            FolioApiModel(
                id = "3078298e-cad7-4e3c-8070-3b0b0b66a667",
                firstName = "Legolas",
                lastName = "Greenleaf",
                redeemables = listOf(
                    RedeemableApiModel(
                        id = "123",
                        productLevelName = "Gold",
                        folioId = "123",
                        name = "Gate admission",
                        type = REDEMPTION_TYPE_ADMISSION,
                        redeemableDates = listOf(
                            DateTimeRangeApiModel(
                                startDateTime = "2014-01-22T00:00:00",
                                endDateTime = if (hasExpired) "2015-01-22T00:00:00" else "2099-01-22T00:00:00",
                            ),
                        ),
                        productLevelDisplayName = "",
                        licensePlate = "ABC37",
                        licensePlate2 = "ZYX37",
                        isAllParkPassport = true,
                        passTypeId = 2,
                    ),
                ),
                mediaNumber = "1234567",
                passLevel = "OR PLUS",
                passType = "Regular",
                passTypeId = 1,
                terms = "none",
                validParkIds = listOf(1),
                homeParkId = 1,
                hasMembershipLoyalty = false,
                colorCode = "",
                isAllParkPassport = true,
            ),
            FolioApiModel(
                id = "3078298e-cad7-4e3c-8070-3b0b0b66a667",
                firstName = "Legolas",
                lastName = "Greenleaf",
                redeemables = listOf(
                    RedeemableApiModel(
                        id = "123",
                        productLevelName = "Gold",
                        folioId = "123",
                        name = "Gate admission",
                        type = REDEMPTION_TYPE_ADMISSION,
                        redeemableDates = listOf(
                            DateTimeRangeApiModel(
                                startDateTime = "2014-01-22T00:00:00",
                                endDateTime = if (hasExpired) "2015-01-22T00:00:00" else "2099-01-22T00:00:00",
                            ),
                        ),
                        productLevelDisplayName = "",
                        licensePlate = "ABC37",
                        licensePlate2 = "ZYX37",
                        isAllParkPassport = true,
                        passTypeId = 2,
                    ),
                ),
                mediaNumber = "1234567",
                passLevel = "PLATINE",
                passTypeId = 1,
                passType = "Regular",
                terms = "none",
                validParkIds = listOf(1),
                homeParkId = 1,
                hasMembershipLoyalty = false,
                colorCode = "",
                isAllParkPassport = true,
            ),
            FolioApiModel(
                id = "3078298e-cad7-4e3c-8070-3b0b0b66a667",
                firstName = "Legolas",
                lastName = "Greenleaf",
                redeemables = listOf(
                    RedeemableApiModel(
                        id = "123",
                        productLevelName = "Gold",
                        folioId = "123",
                        name = "Gate admission",
                        type = REDEMPTION_TYPE_ADMISSION,
                        redeemableDates = listOf(
                            DateTimeRangeApiModel(
                                startDateTime = "2014-01-22T00:00:00",
                                endDateTime = if (hasExpired) "2015-01-22T00:00:00" else "2099-01-22T00:00:00",
                            ),
                        ),
                        productLevelDisplayName = "",
                        licensePlate = "ABC37",
                        licensePlate2 = "ZYX37",
                        isAllParkPassport = true,
                        passTypeId = 2,
                    ),
                ),
                mediaNumber = "1234567",
                passLevel = "DIAMANT ÉLITE",
                passType = "Regular",
                passTypeId = 1,
                terms = "none",
                validParkIds = listOf(1),
                homeParkId = 1,
                hasMembershipLoyalty = false,
                colorCode = "",
                isAllParkPassport = true,
            ),
            FolioApiModel(
                id = "3078298e-cad7-4e3c-8070-3b0b0b66a660",
                firstName = null,
                lastName = null,
                redeemables = listOf(
                    RedeemableApiModel(
                        id = "123",
                        productLevelName = "Speedy General",
                        folioId = "123",
                        name = "Speedy General",
                        type = REDEMPTION_TYPE_PARKING,
                        redeemableDates = listOf(
                            DateTimeRangeApiModel(
                                startDateTime = "2014-01-22T00:00:00",
                                endDateTime = if (hasExpired) "2015-01-22T00:00:00" else "2099-01-22T00:00:00",
                            ),
                        ),
                        productLevelDisplayName = "",
                        licensePlate = "ABC37",
                        licensePlate2 = "ZYX37",
                        isAllParkPassport = true,
                        passTypeId = 2,
                    ),
                ),
                mediaNumber = "1234567",
                passLevel = "Speedy General",
                passType = "",
                passTypeId = 1,
                terms = "none",
                validParkIds = listOf(1),
                homeParkId = 1,
                hasMembershipLoyalty = false,
                colorCode = "",
                isAllParkPassport = true,
            ),
            FolioApiModel(
                id = "3078298e-cad7-4e3c-7070-3b0b0b66a661",
                firstName = null,
                lastName = null,
                redeemables = listOf(
                    RedeemableApiModel(
                        id = "123",
                        productLevelName = "Speedy General",
                        folioId = "123",
                        name = "Speedy General",
                        type = REDEMPTION_TYPE_PARKING,
                        redeemableDates = listOf(
                            DateTimeRangeApiModel(
                                startDateTime = "2014-01-22T00:00:00",
                                endDateTime = if (hasExpired) "2015-01-22T00:00:00" else "2099-01-22T00:00:00",
                            ),
                        ),
                        productLevelDisplayName = "",
                        licensePlate = "",
                        licensePlate2 = "",
                        isAllParkPassport = true,
                        passTypeId = 2,
                    ),
                ),
                mediaNumber = "1234567",
                passLevel = "Speedy General",
                passType = "",
                passTypeId = 1,
                terms = "none",
                validParkIds = listOf(1),
                homeParkId = 1,
                hasMembershipLoyalty = false,
                colorCode = "",
                isAllParkPassport = true,
            ),
        )

        val fakeOrders = EComOrdersApiModel(
            orders = listOf(
                EComOrderApiModel(
                    number = "800051026",
                    date = "2023-02-01T09:20:12",
                ),
                EComOrderApiModel(
                    number = "800051026",
                    date = "2022-02-01T09:20:12",
                ),
            ),
        )

        val fakeOrderItems = OrderItemsApiModel(
            orderDate = "2023-01-01T09:20:12",
            orderNumber = "335254243",
            folios = listOf(
                FolioOrderApiModel(
                    folioId = "8f4b5eb0-7ba2-ed11-8173-005056ae41ac",
                    items = listOf(
                        FolioOrderItemApiModel(
                            id = "123",
                            name = "2023 Season Pass",
                            redemptionType = REDEMPTION_TYPE_ADMISSION,
                            validDateRanges = listOf(
                                DateTimeRangeApiModel(
                                    startDateTime = "2023-01-01T09:20:12",
                                    endDateTime = "2024-01-01T09:20:12",
                                ),
                            ),
                            productType = "Season Pass",
                            productLevel = "Platinum",
                            parkIds = listOf(1, 2, 3),
                        ),
                    ),
                    homeParkId = 1,
                    firstName = "Legolas",
                    lastName = "Greenlead",
                    mediaNumber = "98765432109876543210",
                ),
                FolioOrderApiModel(
                    folioId = "8f4b5eb0-7ba2-ed11-8173-445056ae41ac",
                    items = listOf(
                        FolioOrderItemApiModel(
                            id = "123",
                            name = null,
                            redemptionType = REDEMPTION_TYPE_DINING,
                            validDateRanges = listOf(
                                DateTimeRangeApiModel(
                                    startDateTime = "2023-01-01T09:20:12",
                                    endDateTime = "2024-01-01T09:20:12",
                                ),
                            ),
                            productLevel = "Platinum",
                            parkIds = listOf(1, 2, 3),
                            productType = "Season Pass",
                        ),
                    ),
                    homeParkId = 1,
                    firstName = "Legolas",
                    lastName = "Greenlead",
                    mediaNumber = "12345678901234567890",
                ),
                FolioOrderApiModel(
                    folioId = "8f4b5eb0-7ba2-ed11-8173-445056ae41ac",
                    items = listOf(
                        FolioOrderItemApiModel(
                            id = "123",
                            name = null,
                            redemptionType = REDEMPTION_TYPE_DINING,
                            validDateRanges = listOf(
                                DateTimeRangeApiModel(
                                    startDateTime = "2020-01-01T09:20:12",
                                    endDateTime = "2022-01-01T09:20:12",
                                ),
                            ),
                            productLevel = "Platinum",
                            parkIds = listOf(1, 2, 3),
                            productType = "Day",
                        ),
                    ),
                    homeParkId = 1,
                    firstName = "Legolas",
                    lastName = "Greenlead",
                    mediaNumber = "12345678901234567890",
                ),
                FolioOrderApiModel(
                    folioId = "8f4b5eb0-7ba2-ed11-8173-445056ae41ac",
                    items = listOf(
                        FolioOrderItemApiModel(
                            id = "123",
                            name = null,
                            redemptionType = REDEMPTION_TYPE_DINING,
                            validDateRanges = listOf(
                                DateTimeRangeApiModel(
                                    startDateTime = "2020-01-01T09:20:12",
                                    endDateTime = "2022-01-01T09:20:12",
                                ),
                            ),
                            productLevel = "Platinum",
                            parkIds = listOf(1, 2, 3),
                            productType = "Day",
                        ),
                    ),
                    homeParkId = 1,
                    firstName = "Legolas",
                    lastName = "Greenlead",
                    mediaNumber = "12345678901234567890",
                ),
                FolioOrderApiModel(
                    folioId = "7f4b5eb0-7ba2-ed11-8173-445056ae41ac",
                    items = listOf(
                        FolioOrderItemApiModel(
                            id = "123",
                            name = null,
                            redemptionType = REDEMPTION_TYPE_ADMISSION,
                            validDateRanges = listOf(
                                DateTimeRangeApiModel(
                                    startDateTime = "2022-01-01T09:20:12",
                                    endDateTime = "2023-01-01T09:20:12",
                                ),
                            ),
                            productLevel = "Platinum",
                            parkIds = listOf(1, 2, 3),
                            productType = "Season Pass",
                        ),
                    ),
                    homeParkId = 1,
                    firstName = "Legolas",
                    lastName = "Greenlead",
                    mediaNumber = "111111111222222222",
                ),
                FolioOrderApiModel(
                    folioId = "7f4b5eb0-7ba2-ed11-8173-445056ae41ad",
                    items = listOf(
                        FolioOrderItemApiModel(
                            id = "123",
                            name = null,
                            redemptionType = REDEMPTION_TYPE_PARKING,
                            validDateRanges = listOf(
                                DateTimeRangeApiModel(
                                    startDateTime = "2022-01-01T09:20:12",
                                    endDateTime = "2023-01-01T09:20:12",
                                ),
                            ),
                            productLevel = "Speedy General",
                            parkIds = listOf(1, 2, 3),
                            productType = "Season Pass",
                        ),
                    ),
                    homeParkId = 1,
                    firstName = null,
                    lastName = null,
                    mediaNumber = "111111111222222222",
                ),
                FolioOrderApiModel(
                    folioId = "7f4b5eb0-7ba2-ed11-8173-445056ae41ac",
                    items = listOf(
                        FolioOrderItemApiModel(
                            id = "123",
                            name = null,
                            redemptionType = REDEMPTION_TYPE_PARKING,
                            validDateRanges = listOf(
                                DateTimeRangeApiModel(
                                    startDateTime = "2022-01-01T09:20:12",
                                    endDateTime = "2023-01-01T09:20:12",
                                ),
                            ),
                            productLevel = "Speedy Preferred",
                            parkIds = listOf(1, 2, 3),
                            productType = "Season Pass",
                        ),
                    ),
                    homeParkId = 1,
                    firstName = null,
                    lastName = null,
                    mediaNumber = "111111111222222222",
                ),
                FolioOrderApiModel(
                    folioId = "7f4b5eb0-7ba2-ed11-8173-445056ae41ac",
                    items = listOf(
                        FolioOrderItemApiModel(
                            id = "123",
                            name = null,
                            redemptionType = REDEMPTION_TYPE_ADMISSION,
                            validDateRanges = listOf(
                                DateTimeRangeApiModel(
                                    startDateTime = "2022-01-01T09:20:12",
                                    endDateTime = "2023-01-01T09:20:12",
                                ),
                            ),
                            productLevel = "Oro",
                            parkIds = listOf(1, 2, 3),
                            productType = "Season Pass",
                        ),
                    ),
                    homeParkId = 1,
                    firstName = "Legolas",
                    lastName = "Greenlead",
                    mediaNumber = "111111111222222222",
                ),
                FolioOrderApiModel(
                    folioId = "7f4b5eb0-7ba2-ed11-8173-445056ae41ac",
                    items = listOf(
                        FolioOrderItemApiModel(
                            id = "123",
                            name = null,
                            redemptionType = REDEMPTION_TYPE_ADMISSION,
                            validDateRanges = listOf(
                                DateTimeRangeApiModel(
                                    startDateTime = "2022-01-01T09:20:12",
                                    endDateTime = "2023-01-01T09:20:12",
                                ),
                            ),
                            productLevel = "Or Plus",
                            parkIds = listOf(1, 2, 3),
                            productType = "Season Pass",
                        ),
                    ),
                    homeParkId = 1,
                    firstName = "Legolas",
                    lastName = "Greenlead",
                    mediaNumber = "111111111222222222",
                ),
                FolioOrderApiModel(
                    folioId = "7f4b5eb0-7ba2-ed11-8173-445056ae41ac",
                    items = listOf(
                        FolioOrderItemApiModel(
                            id = "123",
                            name = null,
                            redemptionType = REDEMPTION_TYPE_ADMISSION,
                            validDateRanges = listOf(
                                DateTimeRangeApiModel(
                                    startDateTime = "2022-01-01T09:20:12",
                                    endDateTime = "2023-01-01T09:20:12",
                                ),
                            ),
                            productLevel = "DIAMANT",
                            parkIds = listOf(1, 2, 3),
                            productType = "Season Pass",
                        ),
                    ),
                    homeParkId = 1,
                    firstName = "Legolas",
                    lastName = "Greenlead",
                    mediaNumber = "111111111222222222",
                ),
                FolioOrderApiModel(
                    folioId = "7f4b5eb0-7ba2-ed11-8173-445056ae41ac",
                    items = listOf(
                        FolioOrderItemApiModel(
                            id = "123",
                            name = null,
                            redemptionType = REDEMPTION_TYPE_ADMISSION,
                            validDateRanges = listOf(
                                DateTimeRangeApiModel(
                                    startDateTime = "2022-01-01T09:20:12",
                                    endDateTime = "2023-01-01T09:20:12",
                                ),
                            ),
                            productLevel = "DIAMOND ELITE",
                            parkIds = listOf(1, 2, 3),
                            productType = "Season Pass",
                        ),
                    ),
                    homeParkId = 1,
                    firstName = "Legolas",
                    lastName = "Greenlead",
                    mediaNumber = "111111111222222222",
                ),
            ),
        )

        val expiredFakeOrderItems = OrderItemsApiModel(
            orderDate = "2023-01-01T09:20:12",
            orderNumber = "335254243",
            folios = listOf(
                FolioOrderApiModel(
                    folioId = "8f4b5eb0-7ba2-ed11-8173-005056ae41ac",
                    items = listOf(
                        FolioOrderItemApiModel(
                            id = "123",
                            name = "2023 Season Pass",
                            redemptionType = REDEMPTION_TYPE_ADMISSION,
                            validDateRanges = listOf(
                                DateTimeRangeApiModel(
                                    startDateTime = "2023-01-01T09:20:12",
                                    endDateTime = "2023-01-01T09:20:12",
                                ),
                            ),
                            productType = "Season Pass",
                            productLevel = "Platinum",
                            parkIds = listOf(1, 2, 3),
                        ),
                    ),
                    homeParkId = 1,
                    firstName = "Legolas",
                    lastName = "Greenlead",
                    mediaNumber = "98765432109876543210",
                ),
            ),
        )

        val fakeCoupons = CouponsApiModel(
            coupons = listOf(
                CouponApiModel(
                    name = "Free Parking - Expired",
                    availableQuantity = 1,
                    usedQuantity = 2,
                    couponCode = COUPON_CODE_PARKING,
                    type = COUPON_TYPE_RETAIL,
                    validDates = listOf(
                        DateTimeRangeApiModel(
                            startDateTime = "2021-01-21T00:00:00",
                            endDateTime = "2021-01-20T23:59:59",
                        ),
                    ),
                    isUnlimited = false,
                    excludeBarcode = false,
                    validAt = listOf(1, 2, 3),
                ),
                CouponApiModel(
                    name = "Free Parking - Valid",
                    availableQuantity = 1,
                    usedQuantity = 2,
                    couponCode = COUPON_CODE_PARKING,
                    type = COUPON_TYPE_RETAIL,
                    validDates = listOf(
                        DateTimeRangeApiModel(
                            startDateTime = "2021-01-21T00:00:00",
                            endDateTime = "2025-01-20T23:59:59",
                        ),
                    ),
                    isUnlimited = false,
                    excludeBarcode = false,
                    validAt = listOf(1, 2, 3),
                ),
                CouponApiModel(
                    name = "Free Parking - Invalid",
                    availableQuantity = 0,
                    usedQuantity = 0,
                    couponCode = COUPON_CODE_PARKING,
                    type = COUPON_TYPE_RETAIL,
                    validDates = emptyList(),
                    isUnlimited = false,
                    excludeBarcode = false,
                    validAt = listOf(1, 2, 3),
                ),
                CouponApiModel(
                    name = "\$2 Off Sports Bottle Holder",
                    availableQuantity = 0,
                    usedQuantity = 0,
                    couponCode = "NATLRTL030",
                    type = COUPON_TYPE_RETAIL,
                    validDates = listOf(
                        DateTimeRangeApiModel(
                            startDateTime = "2022-01-21T00:00:00",
                            endDateTime = "2023-01-20T23:59:59",
                        ),
                    ),
                    isUnlimited = false,
                    excludeBarcode = false,
                    validAt = listOf(1, 2, 3),
                ),
                CouponApiModel(
                    name = "5% off Most Food & Beverages",
                    availableQuantity = 0,
                    usedQuantity = 0,
                    couponCode = "2018MEMFD003",
                    type = COUPON_TYPE_FOOD,
                    validDates = listOf(
                        DateTimeRangeApiModel(
                            startDateTime = "2019-12-18T00:00:00",
                            endDateTime = "2100-01-01T23:59:59",
                        ),
                    ),
                    isUnlimited = false,
                    excludeBarcode = false,
                    validAt = listOf(1, 2, 3),
                ),
                CouponApiModel(
                    name = "\$5 Off Paid Attractions",
                    availableQuantity = 0,
                    usedQuantity = 0,
                    couponCode = "NATLAT100",
                    type = COUPON_TYPE_ATTRACTIONS,
                    validDates = listOf(
                        DateTimeRangeApiModel(
                            startDateTime = "2019-05-06T00:00:00",
                            endDateTime = "2099-12-31T23:59:59",
                        ),
                    ),
                    isUnlimited = false,
                    excludeBarcode = false,
                    validAt = listOf(1, 2, 3),
                ),
                CouponApiModel(
                    name = "GOLD PLUS EXCLUSIVE - 20% off Admission",
                    availableQuantity = 0,
                    usedQuantity = 0,
                    couponCode = "MMGPFG041",
                    type = COUPON_TYPE_ADMISSIONS,
                    validDates = listOf(
                        DateTimeRangeApiModel(
                            startDateTime = "2021-12-30T00:00:00",
                            endDateTime = "2023-01-01T23:59:59",
                        ),
                    ),
                    isUnlimited = false,
                    excludeBarcode = false,
                    validAt = listOf(1, 2, 3),
                ),
                CouponApiModel(
                    name = "GOLD PLUS EXCLUSIVE - 20% off Admission",
                    availableQuantity = 0,
                    usedQuantity = 0,
                    couponCode = "MMGPFG041",
                    type = COUPON_TYPE_GAMES,
                    validDates = listOf(
                        DateTimeRangeApiModel(
                            startDateTime = "2021-12-30T00:00:00",
                            endDateTime = "2023-01-01T23:59:59",
                        ),
                    ),
                    isUnlimited = false,
                    excludeBarcode = false,
                    validAt = listOf(1, 2, 3),
                ),
                CouponApiModel(
                    name = "GOLD PLUS EXCLUSIVE - 20% off Admission",
                    availableQuantity = 0,
                    usedQuantity = 0,
                    couponCode = "MMGPFG041",
                    type = "CouponTypeUnknown",
                    validDates = listOf(
                        DateTimeRangeApiModel(
                            startDateTime = "2021-12-30T00:00:00",
                            endDateTime = "2023-01-01T23:59:59",
                        ),
                    ),
                    isUnlimited = false,
                    excludeBarcode = false,
                    validAt = listOf(1, 2, 3),
                ),
            ),
        )

        val fakeCouponDetail = CouponDetailApiModel(
            name = "my coupon",
            description = "some description",
            displayDate = "end of season",
            category = "some category",
            terms = "no terms",
            validParkIds = listOf(1),
            validDates = listOf(
                DateTimeRangeApiModel(
                    startDateTime = "2021-12-30T00:00:00",
                    endDateTime = "2023-01-01T23:59:59",
                ),
            ),
        )

        val fakeCouponDetailEmpty = CouponDetailApiModel(
            name = "my coupon",
            description = "some description",
            displayDate = null,
            category = "some category",
            terms = "no terms",
            validParkIds = listOf(1),
            validDates = listOf(
                DateTimeRangeApiModel(
                    startDateTime = "2021-12-30T00:00:00",
                    endDateTime = "2023-01-01T23:59:59",
                ),
            ),
        )

        val fakePasses = PassesApiModel(
            passes = listOf(
                PassApiModel(
                    title = "Day Pass",
                    description = "Access any park for 1 day only",
                    accessoId = "platinumsp",
                    benefits = listOf(
                        PassBenefitApiModel(
                            "Included 1",
                            included = true,
                        ),
                        PassBenefitApiModel(
                            "Included 2",
                            included = true,
                        ),
                        PassBenefitApiModel(
                            "Excluded 1",
                            included = false,
                        ),
                    ),
                    prices = PassPricesApiModel(
                        downPayment = null,
                        monthlyPrice = null,
                        currentPrice = 79.99,
                    ),
                    purchaseUrl = "https://www.sixflags.com/overtexas/?keyword=memorialsaleplatinumsp",
                ),
                PassApiModel(
                    title = "Gold Pass",
                    description = "Access 3 parks any time for 1 year",
                    accessoId = "goldsp",
                    benefits = listOf(
                        PassBenefitApiModel(
                            "Included 1",
                            included = true,
                        ),
                        PassBenefitApiModel(
                            "Included 2",
                            included = true,
                        ),
                        PassBenefitApiModel(
                            "Excluded 1",
                            included = false,
                        ),
                    ),
                    prices = PassPricesApiModel(
                        downPayment = 11.99,
                        monthlyPrice = 9.99,
                        currentPrice = 179.99,
                    ),
                    purchaseUrl = "https://www.sixflags.com/overtexas/?keyword=memorialsaleplatinumsp",
                ),
                PassApiModel(
                    title = "Gold Pass",
                    description = "Access 3 parks any time for 1 year",
                    accessoId = "wizard",
                    benefits = emptyList(),
                    prices = PassPricesApiModel(
                        downPayment = 11.99,
                        monthlyPrice = 9.99,
                        currentPrice = 179.99,
                    ),
                    purchaseUrl = "https://www.sixflags.com/overtexas/?keyword=memorialsaleplatinumsp",
                ),
                PassApiModel(
                    title = "Gold Pass",
                    description = "Access 3 parks any time for 1 year",
                    accessoId = "diamondsp",
                    benefits = emptyList(),
                    prices = PassPricesApiModel(
                        downPayment = 11.99,
                        monthlyPrice = 9.99,
                        currentPrice = 179.99,
                    ),
                    purchaseUrl = "https://www.sixflags.com/overtexas/?keyword=memorialsaleplatinumsp",
                ),
                PassApiModel(
                    title = "Or Pass",
                    description = "Access 3 parks any time for 1 year",
                    accessoId = "diamondsp",
                    benefits = emptyList(),
                    prices = PassPricesApiModel(
                        downPayment = 11.99,
                        monthlyPrice = 9.99,
                        currentPrice = 179.99,
                    ),
                    purchaseUrl = "https://www.sixflags.com/overtexas/?keyword=memorialsaleplatinumsp",
                ),
                PassApiModel(
                    title = "Platine Pass",
                    description = "Access 3 parks any time for 1 year",
                    accessoId = "diamondsp",
                    benefits = emptyList(),
                    prices = PassPricesApiModel(
                        downPayment = 11.99,
                        monthlyPrice = 9.99,
                        currentPrice = 179.99,
                    ),
                    purchaseUrl = "https://www.sixflags.com/overtexas/?keyword=memorialsaleplatinumsp",
                ),
                PassApiModel(
                    title = "Diamant Pass",
                    description = "Access 3 parks any time for 1 year",
                    accessoId = "diamondsp",
                    benefits = emptyList(),
                    prices = PassPricesApiModel(
                        downPayment = 11.99,
                        monthlyPrice = 9.99,
                        currentPrice = 179.99,
                    ),
                    purchaseUrl = "https://www.sixflags.com/overtexas/?keyword=memorialsaleplatinumsp",
                ),
                PassApiModel(
                    title = "Diamant Élite Pass",
                    description = "Access 3 parks any time for 1 year",
                    accessoId = "diamondsp",
                    benefits = emptyList(),
                    prices = PassPricesApiModel(
                        downPayment = 11.99,
                        monthlyPrice = 9.99,
                        currentPrice = 179.99,
                    ),
                    purchaseUrl = "https://www.sixflags.com/overtexas/?keyword=memorialsaleplatinumsp",
                ),
                PassApiModel(
                    title = "Oro Pass",
                    description = "Access 3 parks any time for 1 year",
                    accessoId = "diamondsp",
                    benefits = emptyList(),
                    prices = PassPricesApiModel(
                        downPayment = 11.99,
                        monthlyPrice = 9.99,
                        currentPrice = 179.99,
                    ),
                    purchaseUrl = "https://www.sixflags.com/overtexas/?keyword=memorialsaleplatinumsp",
                ),
            ),
        )
    }
}
