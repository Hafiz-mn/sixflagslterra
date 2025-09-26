package com.sixflags.kmp.home.presentation

import com.sixflags.kmp.core.api.data.api.core.addTrackingParams
import com.sixflags.kmp.core.domain.model.Folio
import com.sixflags.kmp.core.domain.model.PassLevel
import com.sixflags.kmp.core.domain.model.PassType
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.ui.analytics.events.TermsEvents.FaqViewIntent
import com.sixflags.kmp.core.ui.analytics.events.TermsEvents.GuestSafetyViewIntent
import com.sixflags.kmp.core.ui.analytics.events.TermsEvents.HealthSafetyViewIntent
import com.sixflags.kmp.core.ui.analytics.events.TermsEvents.ParkPoliciesViewIntent
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.AWAYFROMPARK_PLANVISITACTION_FAQ
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.AWAYFROMPARK_PLANVISITACTION_GUESTSAFETY
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.AWAYFROMPARK_PLANVISITACTION_HEALTHSAFETY
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.AWAYFROMPARK_PLANVISITACTION_PARKPOLICIES
import com.sixflags.kmp.core.ui.model.PassColorUiModel
import com.sixflags.kmp.core.ui.model.SpeedyPassUiModel
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.home.presentation.model.AccessibilityLinks
import com.sixflags.kmp.home.presentation.model.ParkVisitLink

fun Park.mapAccessibilityLinks(stringResolver: StringResolver, qmSID: String, qmUID: String): AccessibilityLinks {
    val linksList = buildList {
        if (healthSafetyUrl != null) {
            add(
                ParkVisitLink(
                    labelText = stringResolver.resolve(AWAYFROMPARK_PLANVISITACTION_HEALTHSAFETY),
                    url = addTrackingParams(healthSafetyUrl!!, qmSID, qmUID),
                    analyticsEvent = HealthSafetyViewIntent,
                    tag = HEALTH_AND_SAFETY_TAG,
                ),
            )
        }
        if (guestSafetyUrl != null) {
            add(
                ParkVisitLink(
                    labelText = stringResolver.resolve(AWAYFROMPARK_PLANVISITACTION_GUESTSAFETY),
                    url = addTrackingParams(guestSafetyUrl!!, qmSID, qmUID),
                    analyticsEvent = GuestSafetyViewIntent,
                    tag = GUEST_SAFETY_TAG,
                ),
            )
        }
        if (parkPoliciesUrl != null) {
            add(
                ParkVisitLink(
                    labelText = stringResolver.resolve(AWAYFROMPARK_PLANVISITACTION_PARKPOLICIES),
                    url = addTrackingParams(parkPoliciesUrl!!, qmSID, qmUID),
                    analyticsEvent = ParkPoliciesViewIntent,
                    tag = PARK_POLICIES_TAG,
                ),
            )
        }
        if (accessibilityFaqUrl != null) {
            add(
                ParkVisitLink(
                    labelText = stringResolver.resolve(AWAYFROMPARK_PLANVISITACTION_FAQ),
                    url = addTrackingParams(accessibilityFaqUrl!!, qmSID, qmUID),
                    analyticsEvent = FaqViewIntent,
                    tag = GUIDE_FAQ_TAG,
                ),
            )
        }
    }

    return AccessibilityLinks(
        accessibilityGuideUrl = addTrackingParams(accessibilityGuideUrl ?: "", qmSID, qmUID),
        parkVisitLinks = linksList,
    )
}

fun mapPassesUiModel(folios: List<Folio>): List<SpeedyPassUiModel> {
    return folios.filter { it.passType == PassType.SEASON }.map { folio ->
        SpeedyPassUiModel(
            folioId = folio.id,
            ownerName = folio.ownerName.trim(),
            passName = folio.name,
            mediaNumber = folio.mediaNumber,
            passColor = folio.passLevel.toPassColorUiModel(),
            hasSpeedy = folio.passLevel == PassLevel.SPEEDY,
        )
    }
}

fun PassLevel.toPassColorUiModel(): PassColorUiModel {
    return when (this) {
        PassLevel.GOLD -> PassColorUiModel.GOLD
        PassLevel.PLATINUM -> PassColorUiModel.PLATINUM
        PassLevel.DIAMOND -> PassColorUiModel.DIAMOND
        PassLevel.SPEEDY -> PassColorUiModel.SPEEDY
        PassLevel.DINING -> PassColorUiModel.DINING
        PassLevel.FRIGHT_FEST -> PassColorUiModel.FRIGHT_FEST
        PassLevel.PRESTIGE -> PassColorUiModel.PRESTIGE
        PassLevel.SILVER -> PassColorUiModel.SILVER
        PassLevel.LEGACY -> PassColorUiModel.LEGACY
        else -> PassColorUiModel.OTHER
    }
}

// TODO: Try and move these to `UiTags`
// These have been put here temporarily as `UiTags` isn't accessible in this module
private const val HEALTH_AND_SAFETY_TAG = "auto_HealthSafety"
private const val GUEST_SAFETY_TAG = "auto_GuestSafety"
private const val PARK_POLICIES_TAG = "auto_ParkPolicies"
private const val GUIDE_FAQ_TAG = "auto_FAQ"
