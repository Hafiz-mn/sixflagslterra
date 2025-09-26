package com.sixflags.kmp.passes.domain

import com.sixflags.kmp.core.api.data.api.core.containsWholeWord
import com.sixflags.kmp.core.api.data.api.core.sanitiseUrl
import com.sixflags.kmp.core.db.FolioDbModel
import com.sixflags.kmp.core.db.FolioRedeemableDbModel
import com.sixflags.kmp.core.domain.model.Folio
import com.sixflags.kmp.core.domain.model.FolioRedeemable
import com.sixflags.kmp.core.domain.model.FolioRedeemableType
import com.sixflags.kmp.core.domain.model.FolioRedeemableType.ALT_GATE_ADMISSION
import com.sixflags.kmp.core.domain.model.FolioRedeemableType.ATTRACTION_PASS
import com.sixflags.kmp.core.domain.model.FolioRedeemableType.FLASH_PASS
import com.sixflags.kmp.core.domain.model.FolioRedeemableType.GATE_ADMISSION
import com.sixflags.kmp.core.domain.model.FolioRedeemableType.GO_KARTS
import com.sixflags.kmp.core.domain.model.FolioRedeemableType.PARKING
import com.sixflags.kmp.core.domain.model.FolioRedeemableType.SPEEDY_PASS
import com.sixflags.kmp.core.domain.model.FolioRedeemableType.UNKNOWN
import com.sixflags.kmp.core.domain.model.LicensePlateValidation
import com.sixflags.kmp.core.domain.model.PassLevel
import com.sixflags.kmp.core.domain.model.PassLevel.DIAMOND
import com.sixflags.kmp.core.domain.model.PassLevel.GOLD
import com.sixflags.kmp.core.domain.model.PassLevel.MEMBERSHIP_GOLD
import com.sixflags.kmp.core.domain.model.PassLevel.MEMBERSHIP_PRESTIGE
import com.sixflags.kmp.core.domain.model.PassLevel.PLATINUM
import com.sixflags.kmp.core.domain.model.PassLevel.PRESTIGE
import com.sixflags.kmp.core.domain.model.PassLevel.SILVER
import com.sixflags.kmp.core.domain.model.PassLevel.SPEEDY
import com.sixflags.kmp.core.domain.model.PassType
import com.sixflags.kmp.core.domain.model.PassType.DAY
import com.sixflags.kmp.core.domain.model.PassType.EVENT
import com.sixflags.kmp.core.domain.model.PassType.SEASON
import com.sixflags.kmp.core.domain.pass.model.Coupon
import com.sixflags.kmp.core.domain.pass.model.CouponPreview
import com.sixflags.kmp.core.domain.pass.model.CouponType
import com.sixflags.kmp.core.domain.pass.model.CouponType.ADMISSIONS
import com.sixflags.kmp.core.domain.pass.model.CouponType.ATTRACTIONS
import com.sixflags.kmp.core.domain.pass.model.CouponType.DINING
import com.sixflags.kmp.core.domain.pass.model.CouponType.GAMES
import com.sixflags.kmp.core.domain.pass.model.CouponType.OTHER
import com.sixflags.kmp.core.domain.pass.model.CouponType.RETAIL
import com.sixflags.kmp.core.domain.pass.model.EComOrder
import com.sixflags.kmp.core.domain.pass.model.PassProduct
import com.sixflags.kmp.core.domain.pass.model.ProductBenefit
import com.sixflags.kmp.core.domain.pass.model.ProductPricing.Monthly
import com.sixflags.kmp.core.domain.pass.model.ProductPricing.OneOff
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MYPASSES_PASSCONTENT_BENEFIT_FRIGHTFEST
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MYPASSES_PASSCONTENT_FRIGHTFEST_TITLE
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.core.utils.UUID
import com.sixflags.kmp.core.utils.parseDateTime
import com.sixflags.kmp.passes.data.api.model.CouponApiModel
import com.sixflags.kmp.passes.data.api.model.CouponDetailApiModel
import com.sixflags.kmp.passes.data.api.model.EComOrderApiModel
import com.sixflags.kmp.passes.data.api.model.FolioApiModel
import com.sixflags.kmp.passes.data.api.model.FolioOrderApiModel
import com.sixflags.kmp.passes.data.api.model.FolioOrderItemApiModel
import com.sixflags.kmp.passes.data.api.model.LicensePlatesValidationApiModel
import com.sixflags.kmp.passes.data.api.model.PassApiModel
import com.sixflags.kmp.passes.data.api.model.PassBenefitApiModel
import com.sixflags.kmp.passes.data.api.model.RedeemableApiModel
import com.sixflags.kmp.passes.domain.PassConstants.ANNUAL_PASS
import com.sixflags.kmp.passes.domain.PassConstants.COMBO_SEASON_PASS
import com.sixflags.kmp.passes.domain.PassConstants.COUPON_TYPE_ADMISSIONS
import com.sixflags.kmp.passes.domain.PassConstants.COUPON_TYPE_ATTRACTIONS
import com.sixflags.kmp.passes.domain.PassConstants.COUPON_TYPE_FOOD
import com.sixflags.kmp.passes.domain.PassConstants.COUPON_TYPE_GAMES
import com.sixflags.kmp.passes.domain.PassConstants.COUPON_TYPE_RETAIL
import com.sixflags.kmp.passes.domain.PassConstants.DIAMOND_ELITE_PASS
import com.sixflags.kmp.passes.domain.PassConstants.DIAMOND_ELITE_PASS_FRENCH
import com.sixflags.kmp.passes.domain.PassConstants.DIAMOND_PASS
import com.sixflags.kmp.passes.domain.PassConstants.DIAMOND_PASS_FRENCH
import com.sixflags.kmp.passes.domain.PassConstants.DINING_PASS
import com.sixflags.kmp.passes.domain.PassConstants.DINING_PASS_UNLIMITED
import com.sixflags.kmp.passes.domain.PassConstants.GOLD_MEMBERSHIP_PASS
import com.sixflags.kmp.passes.domain.PassConstants.GOLD_PASS
import com.sixflags.kmp.passes.domain.PassConstants.GOLD_PASS_FRENCH
import com.sixflags.kmp.passes.domain.PassConstants.GOLD_PASS_SPANISH
import com.sixflags.kmp.passes.domain.PassConstants.GOLD_PLUS_PASS
import com.sixflags.kmp.passes.domain.PassConstants.GOLD_PLUS_PASS_FRENCH
import com.sixflags.kmp.passes.domain.PassConstants.LEGACY_MEMBER
import com.sixflags.kmp.passes.domain.PassConstants.MEMBERSHIP_PASS
import com.sixflags.kmp.passes.domain.PassConstants.MEMBERSHIP_PASS_2025
import com.sixflags.kmp.passes.domain.PassConstants.NEW_GOLD_PASS
import com.sixflags.kmp.passes.domain.PassConstants.PLATINUM_PASS
import com.sixflags.kmp.passes.domain.PassConstants.PLATINUM_PASS_FRENCH
import com.sixflags.kmp.passes.domain.PassConstants.PRESTIGE_MEMBERSHIP_PASS
import com.sixflags.kmp.passes.domain.PassConstants.PRESTIGE_PASS
import com.sixflags.kmp.passes.domain.PassConstants.PRESTIGE_PASS_TYPE
import com.sixflags.kmp.passes.domain.PassConstants.REDEMPTION_TYPE_ADMISSION
import com.sixflags.kmp.passes.domain.PassConstants.REDEMPTION_TYPE_ALT_ADMISSION
import com.sixflags.kmp.passes.domain.PassConstants.REDEMPTION_TYPE_ATTRACTION
import com.sixflags.kmp.passes.domain.PassConstants.REDEMPTION_TYPE_DINING
import com.sixflags.kmp.passes.domain.PassConstants.REDEMPTION_TYPE_FLASH_PASS
import com.sixflags.kmp.passes.domain.PassConstants.REDEMPTION_TYPE_GO_KARTS
import com.sixflags.kmp.passes.domain.PassConstants.REDEMPTION_TYPE_PARKING
import com.sixflags.kmp.passes.domain.PassConstants.REDEMPTION_TYPE_SPEEDY_PASS
import com.sixflags.kmp.passes.domain.PassConstants.REDEMPTION_TYPE_VIP
import com.sixflags.kmp.passes.domain.PassConstants.SEASON_PASS
import com.sixflags.kmp.passes.domain.PassConstants.SILVER_PASS
import com.sixflags.kmp.passes.domain.PassConstants.SILVER_PASS_TYPE
import com.soywiz.klock.DateTimeRange

@Suppress("ktlint:standard:max-line-length")
internal class PassRepositoryMapper(
    private val dateTimeProvider: DateTimeProvider,
    private val stringResolver: StringResolver,
) {
    fun mapOrders(apiModel: EComOrderApiModel): EComOrder {
        return EComOrder(
            number = apiModel.number,
            date = apiModel.date.parseDateTime(),
        )
    }

    fun mapFolio(folio: FolioOrderApiModel): Folio? {
        val now = dateTimeProvider.now()
        var isSpeedyLevel = false
        // Business decision - Users can only add folios that have a gate admission and that
        // has not yet expired. We need to find the first redeemable that is [REDEMPTION_TYPE_ADMISSION]
        // then verify that it has a date range with an end date greater than today
        return folio.items.firstOrNull { folioItem ->
            isSpeedyLevel = folioItem.isSpeedyLevel()
            if (isSpeedyLevel) {
                folioItem.redemptionType == REDEMPTION_TYPE_PARKING
            } else {
                folioItem.redemptionType == REDEMPTION_TYPE_ALT_ADMISSION || folioItem.redemptionType == REDEMPTION_TYPE_ADMISSION || folioItem.redemptionType == REDEMPTION_TYPE_DINING
            }
        }?.let { gateRedemption ->
            gateRedemption.validDateRanges.sortedBy { it.endDateTime }
                .lastOrNull { dateRangeApiModel ->
                    dateRangeApiModel.endDateTime.parseDateTime().date >= now.date
                }?.run {
                    Folio(
                        id = folio.folioId,
                        name =
                        if (!gateRedemption.productLevel.uppercase()
                                .contains(REDEMPTION_NONE)
                        ) {
                            "${gateRedemption.productLevel} ${gateRedemption.productType}"
                        } else if (gateRedemption.isFrightFest(passType = mapPassType(gateRedemption.productType))) {
                            stringResolver.resolve(MYPASSES_PASSCONTENT_FRIGHTFEST_TITLE)
                        } else {
                            getOrderRedeemableType(
                                folio.items,
                            )
                        },
                        homeParkId = folio.homeParkId,
                        firstName = folio.firstName.orEmpty(),
                        lastName = folio.lastName.orEmpty(),
                        mediaNumber = folio.mediaNumber,
                        passType = mapPassType(gateRedemption.productType),
                        passTypeId = null,
                        passLevel = mapPassLevel(gateRedemption.productLevel, isSpeedyLevel),
                        parkIds = gateRedemption.parkIds,
                        redeemables = mapFolioOrderRedeemables(folio.items),
                        hasMembershipLoyalty = false,
                        colorCode = "",
                        rawPassLevel = gateRedemption.productLevel,
                        // Safe to default this to false here as this will be updated when the user
                        // navigates to the pass screen and passes are all refreshed.
                        hasActiveParkingCoupon = false,
                        isFolioActive = true,
                        redemptionDate = "",
                        isAllParkPassport = false,
                    )
                }
        }
    }

    private fun mapFolioOrderRedeemables(items: List<FolioOrderItemApiModel>): List<FolioRedeemable> {
        return items.mapNotNull { orderItem ->
            // All redeemables are mapped to a folio, regardless of whether or not they have expired.
            // We need to take the date range with the largest endDateTime as a redeemable can
            // have multiple date ranges.
            orderItem.validDateRanges.maxByOrNull { it.endDateTime }?.let { validOn ->
                FolioRedeemable(
                    id = orderItem.id,
                    type = mapFolioRedeemableType(orderItem.redemptionType),
                    passTypeId = null,
                    title = orderItem.productType,
                    validityRange =
                    DateTimeRange(
                        from = validOn.startDateTime.parseDateTime(),
                        to = validOn.endDateTime.parseDateTime(),
                    ),
                    licensePlate = null,
                    licensePlate2 = null,
                    hasSpeedy = orderItem.isSpeedyLevel(),
                    isAllParkPassport = false,
                )
            }
        }
    }

    fun mapFolios(folios: List<Pair<FolioDbModel, List<FolioRedeemableDbModel>>>): List<Folio> {
        return folios.map(this::mapFolio)
    }

    fun mapFolio(pair: Pair<FolioDbModel, List<FolioRedeemableDbModel>>): Folio {
        val folio = pair.first
        val redeemables = pair.second
        return Folio(
            id = folio.id,
            name = folio.passTitle,
            homeParkId = folio.homeParkId,
            firstName = folio.firstName,
            lastName = folio.lastName,
            mediaNumber = folio.mediaNumber,
            passType = PassType.valueOf(folio.passType),
            passLevel = PassLevel.valueOf(folio.passLevel),
            passTypeId = folio.passTypeId?.toInt(),
            parkIds = folio.parkIds,
            redeemables = mapDbFolioRedeemables(redeemables),
            hasMembershipLoyalty = folio.hasLoyalty,
            colorCode = folio.colorCode,
            rawPassLevel = folio.rawPassLevel,
            hasActiveParkingCoupon = folio.hasParkingCoupon,
            isFolioActive = folio.isActive ?: true,
            redemptionDate = folio.redemptionDate,
            isAllParkPassport = folio.isAllParkPassport ?: false,
        )
    }

    private fun mapDbFolioRedeemables(redeemables: List<FolioRedeemableDbModel>): List<FolioRedeemable> {
        return redeemables.map { redeemable ->
            FolioRedeemable(
                id = redeemable.id,
                type = FolioRedeemableType.valueOf(redeemable.type),
                passTypeId = redeemable.passTypeId?.toInt(),
                title = redeemable.name,
                validityRange = redeemable.validRange,
                licensePlate = redeemable.licensePlate.orEmpty(),
                licensePlate2 = redeemable.licensePlate2.orEmpty(),
                hasSpeedy = redeemable.hasSpeedy ?: false,
                isAllParkPassport = redeemable.isAllParkPassport ?: false,
            )
        }
    }

    fun mapFolio(
        folio: FolioApiModel,
        hasParkingCoupon: Boolean = false,
        isFolioActive: Boolean? = true,
    ): Folio {
        return Folio(
            id = folio.id,
            name =
            if (folio.passLevel.containsWholeWord(PassConstants.PASS_LEVEL_NEW_WALLET)
            ) {
                getRedeemableType(folio.redeemables)
            } else if (!folio.passLevel.uppercase()
                    .contains(REDEMPTION_NONE)
            ) {
                "${folio.passLevel} ${folio.passType ?: ""}"
            } else if (folio.isFrightFest(passType = mapPassType(folio.passType.orEmpty()))) {
                stringResolver.resolve(MYPASSES_PASSCONTENT_FRIGHTFEST_TITLE)
            } else {
                getRedeemableType(
                    folio.redeemables,
                )
            },
            homeParkId = folio.homeParkId,
            firstName = folio.firstName.orEmpty(),
            lastName = folio.lastName.orEmpty(),
            mediaNumber = folio.mediaNumber,
            passLevel = mapPassLevel(
                folio.passLevel,
                folio.isSpeedy(),
                folio.isFrightFest(mapPassType(folio.passType.orEmpty())),
            ),
            passType = mapPassType(identifier = folio.passType.orEmpty(), isMembership = folio.isMembership()),
            passTypeId = folio.passTypeId,
            parkIds = getValidParkIds(folio.validParkIds, mapPassLevel(folio.passLevel)),
            redeemables = mapFolioRedeemables(folio.redeemables, folio.homeParkId),
            hasMembershipLoyalty = folio.hasMembershipLoyalty ?: false,
            colorCode = folio.colorCode,
            rawPassLevel = folio.passLevel,
            hasActiveParkingCoupon = hasParkingCoupon,
            isFolioActive = isFolioActive ?: true,
            redemptionDate = folio.redemptionDate,
            isAllParkPassport = folio.isAllParkPassport,
        )
    }

    private fun getValidParkIds(
        validParkIds: List<Int>,
        passLevel: PassLevel,
    ): List<Int> {
        return if (passLevel == SILVER) {
            validParkIds.filter { !WATER_PARKS_LIST.contains(it) }
        } else {
            validParkIds
        }
    }

    fun mapLicensePlateValidation(licensePlateValidation: LicensePlatesValidationApiModel): LicensePlateValidation {
        return LicensePlateValidation(
            isEditable = licensePlateValidation.isEditable,
            validationMessage = licensePlateValidation.validationMessage,
        )
    }

    private fun mapFolioRedeemables(
        redeemables: List<RedeemableApiModel>,
        parkId: Int,
    ): List<FolioRedeemable> {
        return redeemables
            .mapNotNull { apiModel ->
                // All redeemables are mapped to a folio, regardless of whether or not they have expired.
                // We need to take the date range with the largest endDateTime as a redeemable can
                // have multiple date ranges.
                apiModel.redeemableDates.maxByOrNull { it.endDateTime }?.let { dateRange ->
                    val type = mapFolioRedeemableType(apiModel.type)
                    val title =
                        when (type) {
                            FLASH_PASS, GATE_ADMISSION, GO_KARTS, ATTRACTION_PASS -> apiModel.name
                            ALT_GATE_ADMISSION -> stringResolver.resolve(
                                MYPASSES_PASSCONTENT_BENEFIT_FRIGHTFEST,
                            )
                            else -> apiModel.productLevelDisplayName
                        }
                    FolioRedeemable(
                        id = apiModel.id,
                        type = type,
                        passTypeId = apiModel.passTypeId,
                        title = title,
                        validityRange = DateTimeRange(
                            from = dateRange.startDateTime.parseDateTime(),
                            to = dateRange.endDateTime.parseDateTime(),
                        ),
                        licensePlate = apiModel.licensePlate,
                        licensePlate2 = apiModel.licensePlate2,
                        hasSpeedy = apiModel.hasSpeedy() && shouldShowSpeedy(parkId),
                        isAllParkPassport = apiModel.isAllParkPassport,
                    )
                }
            }
    }

    private fun getRedeemableType(redeemableList: List<RedeemableApiModel>): String {
        return redeemableList.firstOrNull()?.name ?: ""
    }

    private fun getOrderRedeemableType(redeemableList: List<FolioOrderItemApiModel>): String {
        return redeemableList.firstOrNull()?.name ?: ""
    }

    private fun shouldShowSpeedy(parkId: Int): Boolean {
        /*return when (parkId) {
            7, 5, 45 -> false
            else -> true
        }*/
        return true
    }

    private fun mapFolioRedeemableType(type: String?): FolioRedeemableType {
        return when (type) {
            REDEMPTION_TYPE_DINING -> FolioRedeemableType.DINING
            REDEMPTION_TYPE_PARKING -> PARKING
            REDEMPTION_TYPE_ADMISSION -> GATE_ADMISSION
            REDEMPTION_TYPE_FLASH_PASS, REDEMPTION_TYPE_VIP -> FLASH_PASS
            REDEMPTION_TYPE_SPEEDY_PASS -> SPEEDY_PASS
            REDEMPTION_TYPE_ALT_ADMISSION -> ALT_GATE_ADMISSION
            // REDEMPTION_TYPE_NON_REDEEMABLE -> NON_REDEEMABLE
            REDEMPTION_TYPE_GO_KARTS -> GO_KARTS
            REDEMPTION_TYPE_ATTRACTION -> ATTRACTION_PASS
            else -> UNKNOWN
        }
    }

    fun mapApiModelsToCoupons(
        apiModels: List<CouponApiModel>,
        mediaNumber: String,
        redemptionDate: String,
    ): List<CouponPreview> {
        return apiModels.mapNotNull { mapApiModelToCoupon(it, mediaNumber, redemptionDate) }
    }

    fun mapCouponDetail(apiModel: CouponDetailApiModel): Coupon {
        return Coupon(
            name = apiModel.name,
            type = mapCouponType(apiModel.category),
            displayDate = apiModel.displayDate.orEmpty(),
            description = apiModel.description,
            terms = apiModel.terms,
            validAtParkIds = apiModel.validParkIds,
            expiryDate = apiModel.validDates.map {
                DateTimeRange(
                    it.startDateTime.parseDateTime(),
                    it.endDateTime.parseDateTime(),
                )
            },
        )
    }

    fun mapPasses(passes: List<PassApiModel>): List<PassProduct> {
        return passes.map { pass ->
            val pricing =
                if (pass.prices.downPayment != null && pass.prices.monthlyPrice != null) {
                    Monthly(
                        downPayment = pass.prices.downPayment,
                        monthlyPrice = pass.prices.monthlyPrice,
                        totalPrice = pass.prices.currentPrice,
                    )
                } else {
                    OneOff(pass.prices.currentPrice)
                }
            PassProduct(
                id = UUID.randomUUIDAsString(),
                title = pass.title,
                description = pass.description,
                benefits = mapBenefits(pass.benefits),
                pricing = pricing,
                passLevel = mapPassLevel(passIdentifier = pass.title),
                accessoId = pass.accessoId,
                // .trim() adding as a dirty hack around BE sending some urls with white spaces at beginning and end
                purchaseUrl = pass.purchaseUrl.trim().sanitiseUrl(),
                isAllParkPassport = pass.benefits.any {
                    it.text.contains(ALL_PARK_PASSPORT_BENEFIT_VALIDATOR, ignoreCase = true) && it.included
                },
            )
        }
    }

    private fun mapBenefits(benefits: List<PassBenefitApiModel>): List<ProductBenefit> {
        return benefits
            .filter { it.text.isNotEmpty() && it.text != ALL_PARK_PASSPORT_BENEFIT_VALIDATOR }
            .map {
                ProductBenefit(
                    text = it.text,
                    isIncluded = it.included,
                )
            }
    }

    /**
     * Maps the [passIdentifier] into a [PassLevel] by validating the known possible values of this
     * [passIdentifier]. There is no unique identifier provided by the backend for these different
     * pass levels, so this manual slightly hacky approach is the only real solution.
     */
    private fun mapPassLevel(
        passIdentifier: String,
        isSpeedyPass: Boolean = false,
        isFrightFest: Boolean = false,
    ): PassLevel {
        val identifier = passIdentifier.uppercase()

        fun isGoldPass(): Boolean {
            return with(identifier) {
                containsWholeWord(GOLD_PASS) ||
                    containsWholeWord(GOLD_PLUS_PASS) ||
                    containsWholeWord(GOLD_PASS_FRENCH) ||
                    containsWholeWord(GOLD_PASS_SPANISH) ||
                    containsWholeWord(GOLD_PLUS_PASS_FRENCH)
            }
        }

        fun isDiamondPass(): Boolean {
            return with(identifier) {
                contains(DIAMOND_PASS) ||
                    contains(DIAMOND_ELITE_PASS) ||
                    contains(DIAMOND_PASS_FRENCH) ||
                    contains(DIAMOND_ELITE_PASS_FRENCH)
            }
        }

        fun isPlatinumPass(): Boolean {
            return with(identifier) {
                contains(PLATINUM_PASS) || contains(PLATINUM_PASS_FRENCH)
            }
        }

        fun isDiningPass(): Boolean {
            return with(identifier) {
                contains(DINING_PASS_UNLIMITED) || contains(DINING_PASS)
            }
        }

        fun isSilverPass(): Boolean {
            return with(identifier) {
                containsWholeWord(SILVER_PASS) || containsWholeWord(SILVER_PASS_TYPE)
            }
        }

        fun isPrestigePass(): Boolean {
            return with(identifier) {
                containsWholeWord(PRESTIGE_PASS) || containsWholeWord(PRESTIGE_PASS_TYPE)
            }
        }

        fun isNewGoldPass(): Boolean {
            return with(identifier) {
                containsWholeWord(NEW_GOLD_PASS)
            }
        }

        fun isMembershipGold(): Boolean {
            return with(identifier) {
                containsWholeWord(GOLD_MEMBERSHIP_PASS)
            }
        }

        fun isMembershipPrestige(): Boolean {
            return with(identifier) {
                containsWholeWord(PRESTIGE_MEMBERSHIP_PASS)
            }
        }

        fun isLegacyMember(): Boolean {
            return with(identifier) {
                contains(LEGACY_MEMBER)
            }
        }

        return when {
            isNewGoldPass() -> GOLD
            isGoldPass() -> GOLD
            isDiamondPass() -> DIAMOND
            isPlatinumPass() -> PLATINUM
            isSpeedyPass -> SPEEDY
            isDiningPass() -> PassLevel.DINING
            isFrightFest -> PassLevel.FRIGHT_FEST
            isSilverPass() -> SILVER
            isPrestigePass() -> PRESTIGE
            isLegacyMember() -> PassLevel.LEGACY
            isMembershipGold() -> MEMBERSHIP_GOLD
            isMembershipPrestige() -> MEMBERSHIP_PRESTIGE
            else -> PassLevel.OTHER
        }
    }

    private fun mapApiModelToCoupon(
        apiModel: CouponApiModel,
        mediaNumber: String,
        redemptionDate: String?,
    ): CouponPreview? {
        return apiModel.validDates.firstOrNull()?.let { validOn ->
            CouponPreview(
                name = apiModel.name,
                availableQuantity = apiModel.availableQuantity,
                usedQuantity = apiModel.usedQuantity,
                code = apiModel.couponCode,
                type = mapCouponType(apiModel.type),
                validity =
                DateTimeRange(
                    from = validOn.startDateTime.parseDateTime(),
                    to = validOn.endDateTime.parseDateTime(),
                ),
                isUnlimited = apiModel.isUnlimited,
                isRedeemed = apiModel.isRedeemed(),
                mediaNumber = mediaNumber,
                excludeBarcode = apiModel.excludeBarcode,
                validAt = apiModel.validAt,
                redemptionDate = redemptionDate,
            )
        }
    }

    private fun mapCouponType(type: String): CouponType {
        return when (type) {
            COUPON_TYPE_ADMISSIONS -> ADMISSIONS
            COUPON_TYPE_ATTRACTIONS -> ATTRACTIONS
            COUPON_TYPE_FOOD -> DINING
            COUPON_TYPE_GAMES -> GAMES
            COUPON_TYPE_RETAIL -> RETAIL
            else -> OTHER
        }
    }

    /**
     * Maps the [identifier] into a [PassType] by validating the known possible values of this
     * [identifier]. There is no unique identifier provided by the backend for these different
     * pass types, so this manual slightly hacky approach is the only real solution.
     */
    private fun mapPassType(
        identifier: String,
        isEvent: Boolean = false,
        isMembership: Boolean = false,
    ): PassType {
        return when {
            isMembership || identifier.contains(MEMBERSHIP_PASS_2025) -> PassType.MEMBERSHIP
            isEvent -> EVENT
            identifier.contains(DINING_PASS_UNLIMITED, ignoreCase = true) ||
                identifier.contains(
                    DINING_PASS,
                    ignoreCase = true,
                )
            -> PassType.DINING

            identifier.contains(ANNUAL_PASS, ignoreCase = true) ||
                identifier.contains(SEASON_PASS, ignoreCase = true) ||
                identifier.contains(COMBO_SEASON_PASS, ignoreCase = true) ||
                identifier.contains(MEMBERSHIP_PASS, ignoreCase = true) -> SEASON

            else -> DAY
        }
    }
}

const val REDEMPTION_NONE = "NONE"
const val ALL_PARK_PASSPORT_BENEFIT_VALIDATOR = "All Park Passport Eligible"
private val WATER_PARKS_LIST = listOf(13, 47, 46, 44, 42, 10, 23, 11, 48)
