package com.sixflags.kmp.passes.presentation

import com.sixflags.kmp.core.api.data.api.core.addTrackingParams
import com.sixflags.kmp.core.domain.gaming.model.GameType
import com.sixflags.kmp.core.domain.gaming.model.GamingReservation
import com.sixflags.kmp.core.domain.model.Folio
import com.sixflags.kmp.core.domain.model.FolioRedeemableType
import com.sixflags.kmp.core.domain.model.PassLevel
import com.sixflags.kmp.core.domain.model.PassType.DAY
import com.sixflags.kmp.core.domain.model.PassType.DINING
import com.sixflags.kmp.core.domain.model.PassType.SEASON
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.pass.model.CouponType
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BUYPASS_ALLPARKSPASSPORT_ELIGIBLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.DATE_RANGE_CONTENT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MYPASSES_FILTER_ALL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MYPASSES_FILTER_DAY
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MYPASSES_FILTER_EVENT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MYPASSES_FILTER_SEASON
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.PASSBENEFITS_CONTENT_BENEFITSTITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.PASSBENEFITS_DININGPLAN_ACTIVECAPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.PASSBENEFITS_DININGPLAN_INACTIVECAPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.PASSBENEFITS_DININGPLAN_INACTIVETITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.PASSBENEFITS_FLASHPASS_CAPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.PASSBENEFITS_FLASHPASS_TITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.PASSBENEFITS_OFFERS_ADMISSIONSTITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.PASSBENEFITS_OFFERS_ANYTIME
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.PASSBENEFITS_OFFERS_ATTRACTIONSTITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.PASSBENEFITS_OFFERS_DININGTITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.PASSBENEFITS_OFFERS_GAMESTITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.PASSBENEFITS_OFFERS_OTHER
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.PASSBENEFITS_OFFERS_RETAILTITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.PASSBENEFITS_PARKING_ACTIVECAPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.PASSBENEFITS_PARKING_INACTIVECAPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.PASSBENEFITS_PARKING_TITLE
import com.sixflags.kmp.core.ui.extensions.asLabel
import com.sixflags.kmp.core.ui.model.FormInput
import com.sixflags.kmp.core.ui.model.SpeedyPassUiModel
import com.sixflags.kmp.core.ui.model.licensePlateValidator
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnUiModel
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.passes.extensions.toPassColorUiModel
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel.ADMISSIONS
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel.ATTRACTIONS
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel.GAMES
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel.OTHER
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel.RETAIL
import com.sixflags.kmp.passes.presentation.model.DropDownUiModel
import com.sixflags.kmp.passes.presentation.model.PassUiModel
import com.sixflags.kmp.passes.presentation.model.SpeedyEditPlatesUiModel
import com.sixflags.kmp.passes.presentation.model.TicketUiModel
import com.sixflags.kmp.passes.presentation.model.toSharedPassType
import com.sixflags.kmp.passes.presentation.mypasses.model.EditLicensePlateInputId
import com.sixflags.kmp.passes.presentation.mypasses.model.MyPassesFilterUiModel
import com.sixflags.kmp.passes.presentation.mypasses.model.PassFilter
import com.sixflags.kmp.passes.presentation.mypasses.model.PassFilter.EVENT
import com.sixflags.kmp.passes.presentation.mypasses.model.PassType
import com.sixflags.kmp.passes.presentation.passbenefits.model.CouponCategoryUiModel
import com.sixflags.kmp.passes.presentation.passbenefits.model.PassBenefitIcon
import com.sixflags.kmp.passes.presentation.passbenefits.model.PassBenefitIcon.DINING_PASS
import com.sixflags.kmp.passes.presentation.passbenefits.model.PassBenefitIcon.FLASH_PASS
import com.sixflags.kmp.passes.presentation.passbenefits.model.PassBenefitIcon.FRIGHT_FEST
import com.sixflags.kmp.passes.presentation.passbenefits.model.PassBenefitIcon.GATE_ADMISSION
import com.sixflags.kmp.passes.presentation.passbenefits.model.PassBenefitIcon.PARKING
import com.sixflags.kmp.passes.presentation.passbenefits.model.PassBenefitListItem
import com.sixflags.kmp.passes.presentation.passbenefits.model.PassBenefitsState

private const val SFGA = 5
private const val SFMM = 6

internal class PassesUiMapper(
    private val stringResolver: StringResolver,
    private val dateTimeProvider: DateTimeProvider,
    private val localeProvider: LocaleProvider,
) {
    fun mapFolios(
        folios: List<Folio>,
        updatedFolioId: String?,
    ): List<PassUiModel> {
        return folios.map { folio -> mapPass(folio, updatedFolioId) }
    }

    fun mapPassFilters(
        gamingReservations: List<GamingReservation>,
        folios: List<Folio>,
        selectedFilter: PassFilter,
    ): List<MyPassesFilterUiModel> = buildList {
        val allFilter = MyPassesFilterUiModel(
            id = PassFilter.ALL,
            text = getString(
                MYPASSES_FILTER_ALL,
                arrayOf((gamingReservations.size + folios.size).toString()),
            ),
            isSelected = selectedFilter == PassFilter.ALL,
        )
        add(allFilter)
        val filters = folios.groupBy { it.passType }.mapNotNull { (type, passes) ->
            val filterPassCount = passes.count().toString()
            val itHasDailyTickets = folios.any { it.passType == DAY }
            val dailyFilterTotalCount = passes.count() + folios.count { it.passType == DINING }

            if (!itHasDailyTickets) {
                when (type) {
                    SEASON -> MyPassesFilterUiModel(
                        id = PassFilter.SEASON,
                        text = getString(MYPASSES_FILTER_SEASON, arrayOf(filterPassCount)),
                        isSelected = selectedFilter == PassFilter.SEASON,
                    )

                    DINING -> MyPassesFilterUiModel(
                        id = PassFilter.DAY,
                        text = getString(
                            MYPASSES_FILTER_DAY,
                            arrayOf(folios.count { it.passType == DINING }.toString()),
                        ),
                        isSelected = selectedFilter == PassFilter.DAY,
                    )

                    else -> null
                }
            } else {
                when (type) {
                    SEASON -> MyPassesFilterUiModel(
                        id = PassFilter.SEASON,
                        text = getString(MYPASSES_FILTER_SEASON, arrayOf(filterPassCount)),
                        isSelected = selectedFilter == PassFilter.SEASON,
                    )

                    DAY -> MyPassesFilterUiModel(
                        id = PassFilter.DAY,
                        text = getString(
                            MYPASSES_FILTER_DAY,
                            arrayOf(dailyFilterTotalCount.toString()),
                        ),
                        isSelected = selectedFilter == PassFilter.DAY,
                    )

                    else -> null
                }
            }
        }
        addAll(filters)

        if (gamingReservations.isNotEmpty()) {
            val eventFilter = MyPassesFilterUiModel(
                id = EVENT,
                text = getString(
                    MYPASSES_FILTER_EVENT,
                    arrayOf(gamingReservations.count().toString()),
                ),
                isSelected = selectedFilter == EVENT,
            )
            add(eventFilter)
        }
    }

    fun mapSpeedyEditPlatesModel(
        park: Park?,
        folios: List<PassUiModel>,
        qmSID: String,
        qmUID: String,
    ): SpeedyEditPlatesUiModel {
        return SpeedyEditPlatesUiModel(
            seasonPasses = folios
                .filter { it.passType == PassType.SEASON && !it.isNewPass }
                .map {
                    SpeedyPassUiModel(
                        folioId = it.folioId,
                        ownerName = it.ownerName,
                        passName = it.passName,
                        mediaNumber = it.mediaNumber,
                        passColor = it.passColor,
                        hasSpeedy = it.hasSpeedyAssociated,
                    )
                },
            parkDailyUrl = addTrackingParams(park?.speedyDailyStoreUrl.orEmpty(), qmSID, qmUID),
            parkSeasonUrl = addTrackingParams(park?.speedySeasonStoreUrl.orEmpty(), qmSID, qmUID),
            hasSpeedyLogoAccess = park?.hasSpeedyLogoAccess ?: false,
        )
    }

    fun mapPassBenefitsUiModel(
        park: Park,
        selectedPark: Int,
        folio: Folio,
        qmSID: String,
        qmUID: String,
    ): PassBenefitsState {
        val now = dateTimeProvider.now()
        val isAllParkPassport =
            folio.isAllParkPassport || folio.redeemables.any { it.isAllParkPassport }
        val hasActiveDiningPlan = folio.hasActiveDiningPlan(now)
        val hasActiveParking = folio.hasActiveParking(now)
        val hasActiveFlashPass = folio.hasActiveFlashPass(now)
        val hasActiveFrightFest =
            folio.hasActiveFrightFest(now) && (selectedPark == SFGA || selectedPark == SFMM)
        val hasActiveAttractionPass = folio.hasActiveAttractionPass(now)
        val hasActiveGoKart = folio.hasActiveGoKart(now)
        val hasActiveDiscountedFriend = folio.hasActiveDiscountedFriend(now)
        val hasActiveGateAdmission = folio.isActive(now)
        val activeBenefits = buildList {
            if (isAllParkPassport) {
                add(
                    PassBenefitListItem(
                        icon = PassBenefitIcon.ALL_PARK_PASSPORT,
                        title = getString(BUYPASS_ALLPARKSPASSPORT_ELIGIBLE),
                        caption = null,
                        url = null,
                    ),
                )
            }
            if (hasActiveFrightFest) {
                val frightFest =
                    folio.redeemables.first { it.type == FolioRedeemableType.ALT_GATE_ADMISSION }.title
                add(
                    PassBenefitListItem(
                        icon = FRIGHT_FEST,
                        title = frightFest,
                        caption = getString(PASSBENEFITS_DININGPLAN_ACTIVECAPTION),
                        url = null,
                    ),
                )
            }
            if (hasActiveDiningPlan) {
                val diningTitle =
                    folio.redeemables.first { it.type == FolioRedeemableType.DINING }.title
                add(
                    PassBenefitListItem(
                        icon = DINING_PASS,
                        title = diningTitle,
                        caption = getString(PASSBENEFITS_DININGPLAN_ACTIVECAPTION),
                        url = null,
                    ),
                )
            }
            if (hasActiveParking) {
                val parkingTitle =
                    folio.redeemables.firstOrNull { it.type == FolioRedeemableType.PARKING }?.title
                add(
                    PassBenefitListItem(
                        icon = PARKING,
                        title = parkingTitle ?: getString(PASSBENEFITS_PARKING_TITLE),
                        caption = getString(PASSBENEFITS_PARKING_ACTIVECAPTION),
                        url = null,
                    ),
                )
            }
            if (hasActiveFlashPass) {
                val flashPassTitle =
                    folio.redeemables.first { it.type == FolioRedeemableType.FLASH_PASS }.title
                add(
                    PassBenefitListItem(
                        icon = FLASH_PASS,
                        title = flashPassTitle,
                        caption = getString(PASSBENEFITS_DININGPLAN_ACTIVECAPTION),
                        url = null,
                    ),
                )
            }
            if (hasActiveAttractionPass) {
                val attractionPassTitle =
                    folio.redeemables.first { it.type == FolioRedeemableType.ATTRACTION_PASS }.title
                add(
                    PassBenefitListItem(
                        icon = PassBenefitIcon.ATTRACTIONS,
                        title = attractionPassTitle,
                        caption = getString(PASSBENEFITS_DININGPLAN_ACTIVECAPTION),
                        url = null,
                    ),
                )
            }
            if (hasActiveDiscountedFriend) {
                val discountedFriendTitle =
                    folio.redeemables.first { it.type == FolioRedeemableType.NON_REDEEMABLE }.title
                add(
                    PassBenefitListItem(
                        icon = PassBenefitIcon.DISCOUNTED_FRIEND,
                        title = discountedFriendTitle,
                        caption = getString(PASSBENEFITS_DININGPLAN_ACTIVECAPTION),
                        url = null,
                    ),
                )
            }
            if (hasActiveGoKart) {
                val goKartTitle =
                    folio.redeemables.first { it.type == FolioRedeemableType.GO_KARTS }.title
                add(
                    PassBenefitListItem(
                        icon = PassBenefitIcon.GO_KARTS,
                        title = goKartTitle,
                        caption = getString(PASSBENEFITS_DININGPLAN_ACTIVECAPTION),
                        url = null,
                    ),
                )
            }
            if (hasActiveGateAdmission) {
                val flashPassTitle =
                    folio.redeemables.first { it.type == FolioRedeemableType.GATE_ADMISSION }.title
                add(
                    PassBenefitListItem(
                        icon = GATE_ADMISSION,
                        title = flashPassTitle,
                        caption = getString(PASSBENEFITS_DININGPLAN_ACTIVECAPTION),
                        url = null,
                    ),
                )
            }
        }
        val inactiveBenefits = buildList {
            if (!park.flashPassPurchaseUrl.isNullOrEmpty() && !hasActiveFlashPass) {
                add(
                    PassBenefitListItem(
                        icon = FLASH_PASS,
                        title = getString(PASSBENEFITS_FLASHPASS_TITLE),
                        caption = getString(PASSBENEFITS_FLASHPASS_CAPTION),
                        url = addTrackingParams(park.flashPassPurchaseUrl, qmSID, qmUID),
                    ),
                )
            }
            if (!hasActiveDiningPlan) {
                add(
                    PassBenefitListItem(
                        icon = DINING_PASS,
                        title = getString(PASSBENEFITS_DININGPLAN_INACTIVETITLE),
                        caption = getString(PASSBENEFITS_DININGPLAN_INACTIVECAPTION),
                        url = addTrackingParams(park.diningPurchaseUrl, qmSID, qmUID),
                    ),
                )
            }
            if (!hasActiveParking) {
                add(
                    PassBenefitListItem(
                        icon = PARKING,
                        title = getString(PASSBENEFITS_PARKING_TITLE),
                        caption = getString(PASSBENEFITS_PARKING_INACTIVECAPTION),
                        url = addTrackingParams(park.parkingPurchaseUrl, qmSID, qmUID),
                    ),
                )
            }
        }
        return PassBenefitsState(
            inProgress = false,
            errorMessage = null,
            pass = mapPass(folio, null),
            benefitsHeader = getString(PASSBENEFITS_CONTENT_BENEFITSTITLE, arrayOf(folio.name)),
            activeBenefits = activeBenefits,
            inactiveBenefits = inactiveBenefits,
            coupons = emptyList(),
            couponsInProgress = true,
            deviceWalletItem = null,
            dialogState = DialogState.None,
            shouldNavigateHomeScreen = false,
            couponsPreview = emptyList(),
            listParks = emptyList(),
            parkSelected = DropDownUiModel(
                id = 0,
                value = "",
            ),
            dropDownParkSelected = 0,
        )
    }

    fun mapGamingReservation(reservation: GamingReservation): TicketUiModel {
        return TicketUiModel(
            id = reservation.id,
            ownerName = "${reservation.player.firstName} ${reservation.player.lastName}".trim(),
            time = stringResolver.resolve(
                DATE_RANGE_CONTENT,
                arrayOf(
                    reservation.startTime.format(localeProvider.getDisplayTimeFormat()),
                    reservation.endTime.format(localeProvider.getDisplayTimeFormat()),
                ),
            ),
            station = GameType.fromId(reservation.stationType).asLabel(stringResolver),
        )
    }

    private fun mapPass(
        folio: Folio,
        updatedFolioId: String?,
    ): PassUiModel {
        val typeValidation = when (folio.passLevel) {
            PassLevel.SPEEDY -> FolioRedeemableType.PARKING
            PassLevel.DINING -> FolioRedeemableType.DINING
            PassLevel.FRIGHT_FEST -> FolioRedeemableType.ALT_GATE_ADMISSION
            else -> FolioRedeemableType.GATE_ADMISSION
        }
        val expiryDate =
            if (typeValidation == FolioRedeemableType.PARKING || typeValidation == FolioRedeemableType.DINING) {
                null
            } else {
                folio.redeemables.firstOrNull { it.type == typeValidation }?.validityRange?.to
            }
        return PassUiModel(
            folioId = folio.id,
            ownerName = folio.ownerName.trim(),
            passName = folio.name,
            mediaNumber = folio.mediaNumber,
            expiryDate = expiryDate?.format(localeProvider.getDisplayDateForCouponExpiry()),
            passColor = folio.passLevel.toPassColorUiModel(),
            showUpdatedPill = folio.id == updatedFolioId,
            hasSpeedyAssociated = folio.redeemables.any { it.hasSpeedy },
            speedyRedeemableId = folio.redeemables.firstOrNull { it.hasSpeedy }?.id,
            passType = folio.passType.toSharedPassType(),
            dataForms = getLicensePlatesInputFields(folio),
            isFolioActive = folio.isFolioActive,
            isExpired = folio.isPassExpired(dateTimeProvider.now()) && folio.isFolioActive,
            isUsed = folio.isPassUsed(dateTimeProvider.now()),
            isNewPass = isNewPass(folio.passLevel),
            hasBenefitsToShow = hasValidBenefit(folio),
        )
    }

    private fun isNewPass(passLevel: PassLevel): Boolean {
        return passLevel == PassLevel.MEMBERSHIP_PRESTIGE ||
            passLevel == PassLevel.MEMBERSHIP_GOLD ||
            passLevel == PassLevel.SILVER ||
            passLevel == PassLevel.GOLD ||
            passLevel == PassLevel.PRESTIGE
    }

    private fun hasValidBenefit(folio: Folio): Boolean {
        val now = dateTimeProvider.now()
        // add new benefits check condition here
        val totalBenefits = listOf(
            folio.hasActiveDiningPlan(now),
            folio.hasActiveParking(now),
            folio.hasActiveFlashPass(now),
            folio.hasActiveDiscountedFriend(now),
            folio.hasActiveGoKart(now),
            folio.hasActiveAttractionPass(now),
            folio.isActive(now),
        ).count { it }

        return totalBenefits > 1
    }

    private fun getLicensePlatesInputFields(folio: Folio): List<FormInput<EditLicensePlateInputId>> {
        val notCharacterValidator = licensePlateValidator(
            error = stringResolver.resolve(StringAssetIdentifiers.ERROR_DEFAULT_LICENSEPLATE),
        )

        var formInputList = listOf<FormInput<EditLicensePlateInputId>>()
        folio.redeemables.forEach {
            formInputList = if (it.hasSpeedy || folio.passLevel == PassLevel.SPEEDY) {
                listOf(
                    FormInput(
                        id = EditLicensePlateInputId.LICENSE_PLATE_ONE,
                        label = stringResolver.resolve(StringAssetIdentifiers.ADDON_LICENSEPLATE_EDITFORM_ONE),
                        value = it.licensePlate.orEmpty(),
                        validator = notCharacterValidator,
                    ),
                )
            } else {
                listOf()
            }
        }
        return formInputList
    }

    fun mapCouponCategories(couponTypes: Set<CouponType>): List<CouponCategoryUiModel> {
        return couponTypes.map { type ->
            val uiType = when (type) {
                CouponType.ADMISSIONS -> ADMISSIONS
                CouponType.ATTRACTIONS -> ATTRACTIONS
                CouponType.DINING -> CouponTypeUiModel.DINING
                CouponType.GAMES -> GAMES
                CouponType.RETAIL -> RETAIL
                CouponType.OTHER -> OTHER
            }
            val titleText = when (type) {
                CouponType.ADMISSIONS -> getString(PASSBENEFITS_OFFERS_ADMISSIONSTITLE)
                CouponType.ATTRACTIONS -> getString(PASSBENEFITS_OFFERS_ATTRACTIONSTITLE)
                CouponType.DINING -> getString(PASSBENEFITS_OFFERS_DININGTITLE)
                CouponType.GAMES -> getString(PASSBENEFITS_OFFERS_GAMESTITLE)
                CouponType.RETAIL -> getString(PASSBENEFITS_OFFERS_RETAILTITLE)
                CouponType.OTHER -> getString(PASSBENEFITS_OFFERS_OTHER)
            }
            CouponCategoryUiModel(
                type = uiType,
                title = titleText,
                caption = getString(PASSBENEFITS_OFFERS_ANYTIME),
            )
        }
    }

    private fun getString(
        id: String,
        args: Array<Any> = emptyArray(),
    ): String {
        return stringResolver.resolve(id, args)
    }

    fun mapAddOns(
        addOns: List<AddOnUiModel>,
        qmSID: String,
        qmUID: String,
    ): List<AddOnUiModel> {
        return addOns.map {
            it.copy(url = addTrackingParams(it.url, qmSID, qmUID))
        }
    }
}
