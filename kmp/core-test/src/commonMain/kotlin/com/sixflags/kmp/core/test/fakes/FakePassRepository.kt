package com.sixflags.kmp.core.test.fakes

import com.sixflags.kmp.core.api.data.api.core.model.ErrorApiModel
import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.db.dao.FolioDao
import com.sixflags.kmp.core.domain.model.Folio
import com.sixflags.kmp.core.domain.model.FolioRedeemable
import com.sixflags.kmp.core.domain.model.FolioRedeemableType
import com.sixflags.kmp.core.domain.model.LicensePlateValidation
import com.sixflags.kmp.core.domain.model.PassExistsException
import com.sixflags.kmp.core.domain.model.PassLevel
import com.sixflags.kmp.core.domain.model.PassType
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.domain.pass.model.Coupon
import com.sixflags.kmp.core.domain.pass.model.CouponPreview
import com.sixflags.kmp.core.domain.pass.model.CouponType
import com.sixflags.kmp.core.domain.pass.model.EComOrder
import com.sixflags.kmp.core.domain.pass.model.OrderDetails
import com.sixflags.kmp.core.domain.pass.model.PassProduct
import com.sixflags.kmp.core.domain.pass.model.ProductBenefit
import com.sixflags.kmp.core.domain.pass.model.ProductPricing
import com.sixflags.kmp.core.test.FakeRepository
import com.soywiz.klock.DateTime
import com.soywiz.klock.DateTimeRange
import kotlinx.coroutines.flow.Flow

class FakePassRepository(
    override var isError: Boolean,
    private val isEmpty: Boolean,
    private val folioDao: FolioDao? = null,
    private val hasMultipleDiningPlan: Boolean = true,
    private val isUpdatePassFlow: Boolean = false,
) : PassRepository, FakeRepository {

    override fun observeFolios(refreshData: Boolean, includeExpired: Boolean): Flow<List<Folio>> {
        return flowResult { if (isEmpty) emptyList() else fakeFolios }
    }

    override suspend fun getAllOrders(
        email: String,
        phone: String,
    ): RepositoryResult<List<EComOrder>> = repositoryResult { fakeEComOrders }

    override suspend fun getOrderItems(orderNumber: String): RepositoryResult<OrderDetails> {
        return repositoryResult { fakeOrderDetails }
    }

    override suspend fun addFolio(folio: Folio) {
        folioDao?.addFolio(folio)
    }

    override suspend fun addFolios(folios: List<Folio>) {
        folios.forEach { folioDao?.addFolio(it) }
    }

    override suspend fun getCouponsByType(
        folioId: String,
        type: CouponType,
        mediaNumber: String,
    ): RepositoryResult<List<CouponPreview>> {
        return repositoryResult { fakeCouponPreviews.filter { coupon -> coupon.type == type } }
    }

    override suspend fun getCoupons(
        folioId: String,
        mediaNumber: String,
    ): RepositoryResult<List<CouponPreview>> {
        return repositoryResult { fakeCouponPreviews }
    }

    override suspend fun updateSpeedyLicensePlate(
        redeemableId: String,
        licensePlate: String?,
        licensePlate2: String?,
    ): RepositoryResult<ErrorApiModel> {
        return repositoryResult {
            ErrorApiModel()
        }
    }

    override suspend fun validateEditSpeedyLicensePlate(redeemableId: String): RepositoryResult<LicensePlateValidation> {
        return repositoryResult {
            LicensePlateValidation(
                isEditable = true,
                validationMessage = "",
            )
        }
    }

    override suspend fun getCouponByCode(couponCode: String): RepositoryResult<Coupon> {
        return repositoryResult { fakeCoupon }
    }

    override suspend fun getAvailablePassProducts(park: Park): RepositoryResult<List<PassProduct>> {
        return repositoryResult {
            val fakePasses = fakePassProducts.toMutableList()
            fakePasses.add(index = 1, fakeGroupPassProduct)
            fakePasses
        }
    }

    override suspend fun updateFolioMedia(
        folioId: String,
        mediaNumber: String,
    ): RepositoryResult<Folio> {
        return repositoryResult { fakeFolios.first().copy(mediaNumber = mediaNumber) }
    }

    override suspend fun updateFolioActivation(
        isActive: Boolean,
        folioId: String,
    ): RepositoryResult<Folio> {
        TODO("Not yet implemented")
    }

    override suspend fun getDiningPassCount(): RepositoryResult<Int> {
        return repositoryResult { if (hasMultipleDiningPlan) 2 else 1 }
    }

    override suspend fun findFolio(
        mediaNumber: String,
        lastName: String?,
        parkId: Park?,
    ): RepositoryResult<Folio> {
        val exception = when (isUpdatePassFlow) {
            true -> PassExistsException(
                hasSameMedia = false,
                reason = "",
                folioId = fakeFolios.first().id,
            )

            false -> IllegalStateException()
        }
        return repositoryResult(exception) {
            fakeFolios.first()
        }
    }

    override suspend fun getFolioById(folioId: String): RepositoryResult<Folio> {
        return repositoryResult { fakeFolios.first { it.id == folioId } }
    }

    override fun clearCoupons() {}

    companion object {
        val fakeFolios = listOf(
            Folio(
                id = "118c58bd-9a08-4370-ba42-7a5d1fdca952",
                parkIds = listOf(1),
                mediaNumber = "1234567",
                firstName = "Legolas",
                lastName = "Greenleaf",
                passLevel = PassLevel.OTHER,
                name = "Day ticket",
                homeParkId = 1,
                passType = PassType.DAY,
                hasMembershipLoyalty = false,
                colorCode = "",
                rawPassLevel = "",
                hasActiveParkingCoupon = false,
                redeemables = listOf(
                    FolioRedeemable(
                        id = "1-1",
                        type = FolioRedeemableType.GATE_ADMISSION,
                        title = "Gate Admission",
                        validityRange = DateTimeRange(
                            DateTime(2020, 5, 1),
                            DateTime(2024, 4, 30),
                        ),
                        licensePlate = "EBFY78468",
                        licensePlate2 = "IUK937793",
                        hasSpeedy = true,
                        passTypeId = 2,
                        isAllParkPassport = true,
                    ),
                    FolioRedeemable(
                        id = "1-2",
                        type = FolioRedeemableType.PARKING,
                        title = "Parking",
                        validityRange = DateTimeRange(
                            DateTime(2020, 5, 1),
                            DateTime(2024, 4, 30),
                        ),
                        licensePlate = "EBFY78468",
                        licensePlate2 = "IUK937793",
                        hasSpeedy = true,
                        passTypeId = 2,
                        isAllParkPassport = true,
                    ),
                    FolioRedeemable(
                        id = "1-3",
                        type = FolioRedeemableType.DINING,
                        title = "Dining Pass",
                        validityRange = DateTimeRange(
                            DateTime(2020, 5, 1),
                            DateTime(2024, 4, 30),
                        ),
                        licensePlate = "EBFY78468",
                        licensePlate2 = "IUK937793",
                        hasSpeedy = true,
                        passTypeId = 2,
                        isAllParkPassport = true,
                    ),
                    FolioRedeemable(
                        id = "1-4",
                        type = FolioRedeemableType.FLASH_PASS,
                        title = "FlashPAss",
                        validityRange = DateTimeRange(
                            DateTime(2020, 5, 1),
                            DateTime(2024, 4, 30),
                        ),
                        licensePlate = "EBFY78468",
                        licensePlate2 = "IUK937793",
                        hasSpeedy = true,
                        passTypeId = 2,
                        isAllParkPassport = true,
                    ),
                    FolioRedeemable(
                        id = "1-2",
                        type = FolioRedeemableType.PARKING,
                        title = "Parking",
                        validityRange = DateTimeRange(
                            DateTime(2020, 5, 1),
                            DateTime(2024, 4, 30),
                        ),
                        licensePlate = "EBFY78468",
                        licensePlate2 = "IUK937793",
                        hasSpeedy = true,
                        passTypeId = 2,
                        isAllParkPassport = true,
                    ),
                ),
                isFolioActive = true,
                passTypeId = 2,
                isAllParkPassport = true,
                redemptionDate = "2024-04-26T14:30:45.7",
            ),
            Folio(
                id = "8f4b5eb0-7ba2-ed11-8173-005056ae41ac",
                parkIds = listOf(1),
                mediaNumber = "2345",
                firstName = "Legolas",
                lastName = "Greenleaf",
                passLevel = PassLevel.GOLD,
                name = "2025 Gold Pass",
                homeParkId = 1,
                passType = PassType.SEASON,
                hasMembershipLoyalty = false,
                colorCode = "",
                rawPassLevel = "",
                hasActiveParkingCoupon = false,
                redeemables = listOf(
                    FolioRedeemable(
                        id = "2-1",
                        type = FolioRedeemableType.GATE_ADMISSION,
                        title = "Gate Admission",
                        validityRange = DateTimeRange(
                            DateTime(2020, 5, 1),
                            DateTime(2021, 4, 30),
                        ),
                        licensePlate = "EBFY78468",
                        licensePlate2 = "IUK937793",
                        hasSpeedy = true,
                        passTypeId = 2,
                        isAllParkPassport = true,
                    ),
                    FolioRedeemable(
                        id = "2-2",
                        type = FolioRedeemableType.DINING,
                        title = "Dining Pass",
                        validityRange = DateTimeRange(
                            DateTime(2020, 5, 1),
                            DateTime(2024, 4, 30),
                        ),
                        licensePlate = "EBFY78468",
                        licensePlate2 = "IUK937793",
                        hasSpeedy = true,
                        passTypeId = 2,
                        isAllParkPassport = true,
                    ),
                ),
                isFolioActive = true,
                passTypeId = 2,
                isAllParkPassport = true,
                redemptionDate = "2024-04-26T14:30:45.7",
            ),
            Folio(
                id = "ccd2e7ad-afac-4c35-be80-212cbf76e820",
                parkIds = listOf(1),
                mediaNumber = "3456",
                firstName = "Legolas",
                lastName = "Greenleaf",
                passLevel = PassLevel.DIAMOND,
                name = "2025 Diamond Pass",
                homeParkId = 1,
                passType = PassType.EVENT,
                hasMembershipLoyalty = false,
                colorCode = "",
                rawPassLevel = "",
                hasActiveParkingCoupon = true,
                redeemables = listOf(
                    FolioRedeemable(
                        id = "3-1",
                        type = FolioRedeemableType.GATE_ADMISSION,
                        title = "Gate Admission",
                        validityRange = DateTimeRange(
                            DateTime(2020, 5, 1),
                            DateTime(2021, 4, 30),
                        ),
                        licensePlate = null,
                        licensePlate2 = null,
                        hasSpeedy = false,
                        passTypeId = 2,
                        isAllParkPassport = true,
                    ),
                    FolioRedeemable(
                        id = "3-2",
                        type = FolioRedeemableType.PARKING,
                        title = "Parking",
                        validityRange = DateTimeRange(
                            DateTime(2020, 5, 1),
                            DateTime(2021, 4, 30),
                        ),
                        licensePlate = null,
                        licensePlate2 = null,
                        hasSpeedy = false,
                        passTypeId = 2,
                        isAllParkPassport = true,
                    ),
                ),
                isFolioActive = true,
                passTypeId = 2,
                isAllParkPassport = true,
                redemptionDate = "2024-04-26T14:30:45.7",
            ),
            Folio(
                id = "3078298e-cad7-4e3c-8070-3b0b0b66a667",
                parkIds = listOf(1),
                mediaNumber = "3456",
                firstName = "Legolas",
                lastName = "Greenleaf",
                passLevel = PassLevel.PLATINUM,
                name = "2025 Diamond Pass",
                homeParkId = 1,
                passType = PassType.OTHER,
                hasActiveParkingCoupon = false,
                redeemables = listOf(
                    FolioRedeemable(
                        id = "4-1",
                        type = FolioRedeemableType.GATE_ADMISSION,
                        title = "Gate Admission",
                        validityRange = DateTimeRange(
                            DateTime(2020, 5, 1),
                            DateTime(2021, 4, 30),
                        ),
                        licensePlate = "EBFY78468",
                        licensePlate2 = "IUK937793",
                        hasSpeedy = true,
                        passTypeId = 2,
                        isAllParkPassport = true,
                    ),
                ),
                hasMembershipLoyalty = false,
                colorCode = "",
                rawPassLevel = "",
                isFolioActive = true,
                passTypeId = 2,
                isAllParkPassport = true,
                redemptionDate = "2024-04-26T14:30:45.7",
            ),
            Folio(
                id = "3078298e-cad7-4e3c-8070-3b0b0b66a667",
                parkIds = listOf(1),
                mediaNumber = "3456",
                firstName = "Legolas",
                lastName = "Greenleaf",
                passLevel = PassLevel.SPEEDY,
                name = "2025 Diamond Pass",
                homeParkId = 1,
                passType = PassType.OTHER,
                hasActiveParkingCoupon = false,
                redeemables = listOf(
                    FolioRedeemable(
                        id = "4-1",
                        type = FolioRedeemableType.PARKING,
                        title = "Gate Admission",
                        validityRange = DateTimeRange(
                            DateTime(2020, 5, 1),
                            DateTime(2021, 4, 30),
                        ),
                        licensePlate = "EBFY78468",
                        licensePlate2 = "IUK937793",
                        hasSpeedy = true,
                        passTypeId = 2,
                        isAllParkPassport = true,
                    ),
                ),
                hasMembershipLoyalty = false,
                colorCode = "",
                rawPassLevel = "",
                isFolioActive = true,
                redemptionDate = "2024-04-26T14:30:45.7",
                passTypeId = 2,
                isAllParkPassport = true,
            ),
        )

        val fakeEComOrders = listOf(
            EComOrder(
                number = "800051026",
                date = DateTime(year = 2023, month = 2, day = 27),
            ),
            EComOrder(
                number = "800051056",
                date = DateTime(year = 2021, month = 2, day = 27),
            ),
        )

        val fakeOrderDetails = OrderDetails(
            orderNumber = "335254243",
            orderDate = DateTime(year = 2023, month = 2, day = 27),
            folios = listOf(
                fakeFolios.first(),
                fakeFolios.first().copy(id = "n8923nf0293f", mediaNumber = "1684650684860"),
            ),
        )

        val fakeCouponPreviews = listOf(
            CouponPreview(
                name = "\$2 Off Sports Bottle Holder",
                code = "2018MEMFD003",
                type = CouponType.RETAIL,
                validity = DateTimeRange(
                    from = DateTime(year = 2022, month = 1, day = 21),
                    to = DateTime(year = 2023, month = 1, day = 20),
                ),
                availableQuantity = 0,
                usedQuantity = 0,
                isRedeemed = false,
                isUnlimited = false,
                mediaNumber = "",
                excludeBarcode = true,
                validAt = listOf(1, 24, 40),
                redemptionDate = "2024-04-26T14:30:45.7",
            ),
            CouponPreview(
                name = "5% off Most Food & Beverages",
                code = "2018MEMFD003",
                type = CouponType.DINING,
                validity = DateTimeRange(
                    from = DateTime(year = 2019, month = 12, day = 18),
                    to = DateTime(year = 2100, month = 1, day = 1),
                ),
                availableQuantity = 0,
                usedQuantity = 0,
                isRedeemed = false,
                isUnlimited = false,
                mediaNumber = "",
                excludeBarcode = true,
                validAt = listOf(1, 24, 40),
                redemptionDate = "2024-04-26T14:30:45.7",
            ),
            CouponPreview(
                name = "\$5 Off Paid Attractions",
                code = "NATLAT100",
                type = CouponType.ATTRACTIONS,
                validity = DateTimeRange(
                    from = DateTime(year = 2019, month = 5, day = 6),
                    to = DateTime(year = 2099, month = 12, day = 31),
                ),
                availableQuantity = 0,
                usedQuantity = 0,
                isRedeemed = false,
                isUnlimited = false,
                mediaNumber = "",
                excludeBarcode = true,
                validAt = listOf(1, 24, 40),
                redemptionDate = "2024-04-26T14:30:45.7",
            ),
            CouponPreview(
                name = "GOLD PLUS EXCLUSIVE - 20% off Admission",
                code = "MMGPFG041",
                type = CouponType.ADMISSIONS,
                validity = DateTimeRange(
                    from = DateTime(year = 2021, month = 12, day = 30),
                    to = DateTime(year = 2023, month = 1, day = 1),
                ),
                availableQuantity = 0,
                usedQuantity = 0,
                isRedeemed = false,
                isUnlimited = false,
                mediaNumber = "",
                excludeBarcode = true,
                validAt = listOf(1, 24, 40),
                redemptionDate = "2024-04-26T14:30:45.7",
            ),
            CouponPreview(
                name = "GOLD PLUS EXCLUSIVE - 20% off Admission",
                code = "MMGPFG041",
                type = CouponType.GAMES,
                validity = DateTimeRange(
                    from = DateTime(year = 2021, month = 12, day = 30),
                    to = DateTime(year = 2023, month = 1, day = 1),
                ),
                availableQuantity = 0,
                usedQuantity = 0,
                isRedeemed = false,
                isUnlimited = false,
                mediaNumber = "",
                excludeBarcode = true,
                validAt = listOf(1, 24, 40),
                redemptionDate = "2024-04-26T14:30:45.7",
            ),
            CouponPreview(
                name = "GOLD PLUS EXCLUSIVE - 20% off Admission",
                code = "MMGPFG041",
                type = CouponType.OTHER,
                validity = DateTimeRange(
                    from = DateTime(year = 2021, month = 12, day = 30),
                    to = DateTime(year = 2023, month = 1, day = 1),
                ),
                availableQuantity = 0,
                usedQuantity = 0,
                isRedeemed = false,
                isUnlimited = false,
                mediaNumber = "",
                excludeBarcode = true,
                validAt = listOf(1, 24, 40),
                redemptionDate = "2024-04-26T14:30:45.7",
            ),
        )

        val fakeCoupon = Coupon(
            name = "20% off F&B",
            type = CouponType.ATTRACTIONS,
            displayDate = "End of season",
            description = "Eat as much as you want with 20% off",
            terms = "none!",
            validAtParkIds = listOf(1),
            expiryDate = listOf(DateTimeRange(from = DateTime(2023, 1, 1), DateTime(2023, 1, 1))),
        )

        val fakeCoupons = listOf(
            Coupon(
                name = "20% off F&B",
                type = CouponType.ATTRACTIONS,
                displayDate = "End of season",
                description = "Eat as much as you want with 20% off",
                terms = "none!",
                validAtParkIds = listOf(1),
                expiryDate = listOf(
                    DateTimeRange(
                        from = DateTime(2024, 1, 1),
                        DateTime(2024, 1, 1),
                    ),
                ),
            ),
            Coupon(
                name = "40% off F&B",
                type = CouponType.DINING,
                displayDate = "",
                description = "Eat as much as you want with 20% off",
                terms = "none!",
                validAtParkIds = listOf(1),
                expiryDate = listOf(
                    DateTimeRange(
                        from = DateTime(2025, 1, 1),
                        DateTime(2025, 1, 1),
                    ),
                ),
            ),
            Coupon(
                name = "20% off F&B",
                type = CouponType.GAMES,
                displayDate = "End of season",
                description = "Eat as much as you want with 20% off",
                terms = "none!",
                validAtParkIds = listOf(1),
                expiryDate = listOf(
                    DateTimeRange(
                        from = DateTime(2028, 1, 1),
                        DateTime(2028, 1, 1),
                    ),
                ),
            ),
            Coupon(
                name = "20% off F&B",
                type = CouponType.OTHER,
                displayDate = "",
                description = "Eat as much as you want with 20% off",
                terms = "none!",
                validAtParkIds = listOf(1),
                expiryDate = listOf(
                    DateTimeRange(
                        from = DateTime(2028, 1, 1),
                        DateTime(2028, 1, 1),
                    ),
                ),
            ),
        )

        val fakeGroupPassProduct = PassProduct(
            id = "groupPass",
            accessoId = "groupPass",
            title = "Group Pass",
            description = "",
            benefits = emptyList(),
            pricing = ProductPricing.OneOff(49.99),
            passLevel = PassLevel.OTHER,
            purchaseUrl = "https://www.sixflags.com/overtexas/?keyword=wizard",
            isAllParkPassport = true,
        )

        val fakePassProducts = listOf(
            PassProduct(
                id = "3078298e-cad7-4e3c-8070-3b0b0b66a664",
                title = "Gold Pass",
                description = "Access 1 park for a year",
                benefits = listOf(
                    ProductBenefit(
                        text = "Free parking on the day",
                        isIncluded = true,
                    ),
                    ProductBenefit(
                        text = "Access to all rides",
                        isIncluded = true,
                    ),
                    ProductBenefit(
                        text = "Discounts on dining",
                        isIncluded = false,
                    ),
                    ProductBenefit(
                        text = "Fast access to skip queues on rides",
                        isIncluded = false,
                    ),
                ),
                pricing = ProductPricing.Monthly(
                    downPayment = 11.99,
                    monthlyPrice = 7.99,
                    totalPrice = 179.99,
                ),
                passLevel = PassLevel.GOLD,
                accessoId = "goldsp",
                purchaseUrl = "https://www.sixflags.com/overtexas/?keyword=wizard",
                isAllParkPassport = true,
            ),
            PassProduct(
                id = "3078298e-cad7-4e3c-8070-6b0b0b66a667",
                title = "Gold Pass",
                description = "Access all parks for a year",
                benefits = listOf(
                    ProductBenefit(
                        text = "Free parking on the day",
                        isIncluded = true,
                    ),
                    ProductBenefit(
                        text = "Access to all rides",
                        isIncluded = true,
                    ),
                    ProductBenefit(
                        text = "Unlimited visits to your choice of park",
                        isIncluded = true,
                    ),
                    ProductBenefit(
                        text = "Discounts on dining",
                        isIncluded = true,
                    ),
                    ProductBenefit(
                        text = "Fast access to skip queues on rides",
                        isIncluded = false,
                    ),
                ),
                pricing = ProductPricing.Monthly(
                    downPayment = 11.99,
                    monthlyPrice = 7.99,
                    totalPrice = 179.99,
                ),
                passLevel = PassLevel.PLATINUM,
                accessoId = "platinumsp",
                purchaseUrl = "https://www.sixflags.com/overtexas/?keyword=wizard",
                isAllParkPassport = true,
            ),
            PassProduct(
                id = "5078298e-cad7-4e3c-8070-6b0b0b66a667",
                title = "Diamond Pass",
                description = "Access 1 park for a year",
                benefits = emptyList(),
                pricing = ProductPricing.Monthly(
                    downPayment = 11.99,
                    monthlyPrice = 7.99,
                    totalPrice = 179.99,
                ),
                passLevel = PassLevel.DIAMOND,
                accessoId = "diamondsp",
                purchaseUrl = "https://www.sixflags.com/overtexas/?keyword=wizard",
                isAllParkPassport = true,
            ),
            PassProduct(
                id = "3078298e-cad7-fg3c-8070-6b0b0b66a667",
                title = "Day Pass",
                description = "Access 1 park for 1 day only",
                benefits = emptyList(),
                pricing = ProductPricing.OneOff(49.99),
                passLevel = PassLevel.OTHER,
                accessoId = "daypass",
                purchaseUrl = "https://www.sixflags.com/overtexas/?keyword=wizard",
                isAllParkPassport = true,
            ),
        )
    }
}
