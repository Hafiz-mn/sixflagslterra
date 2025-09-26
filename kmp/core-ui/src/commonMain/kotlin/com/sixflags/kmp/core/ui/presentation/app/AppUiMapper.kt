package com.sixflags.kmp.core.ui.presentation.app

import com.sixflags.kmp.core.domain.model.Folio
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.NAVDRAWER_BUYMOREPASSES_CAPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.NAVDRAWER_BUYPASSES_CAPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.NAVDRAWER_MYPARKS_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.NAVDRAWER_NOPASSES_CAPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.NAVDRAWER_PASSESCOUNT_PLURAL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.NAVDRAWER_PASSESCOUNT_SINGULAR
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.NAVDRAWER_SEEALLPARKS_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.NAVDRAWER_SIXFLAGSHOME_LABEL
import com.sixflags.kmp.core.ui.presentation.app.model.NavDrawerItemIcon.EXCLAMATION
import com.sixflags.kmp.core.ui.presentation.app.model.NavDrawerItemIcon.LOCATION
import com.sixflags.kmp.core.ui.presentation.app.model.NavDrawerItemIcon.TICKET
import com.sixflags.kmp.core.ui.presentation.app.model.NavDrawerSubItem
import com.sixflags.kmp.core.ui.presentation.app.model.NavDrawerSubItem.Action
import com.sixflags.kmp.core.ui.presentation.app.model.NavDrawerSubItem.Empty
import com.sixflags.kmp.core.ui.presentation.app.model.NavDrawerUiModel
import com.sixflags.kmp.core.ui.presentation.app.model.NavItemDestination.AWAY_FROM_PARK
import com.sixflags.kmp.core.ui.presentation.app.model.NavItemDestination.NONE
import com.sixflags.kmp.core.ui.presentation.app.model.NavItemDestination.SELECT_PARK
import com.sixflags.kmp.core.utils.StringResolver

internal class AppUiMapper(
    private val stringResolver: StringResolver,
) {

    fun mapFolios(
        folios: List<Folio>,
        parks: List<Park>,
        gamingPassCount: Int,
    ): List<NavDrawerUiModel> {
        val parkNavItems = folios.filter { folio -> folio.isFolioActive }.groupBy { it.homeParkId }.mapNotNull { (parkId, passes) ->
            parks.firstOrNull { it.id == parkId }?.let { park ->
                val passesCount = folios.count { folio -> folio.parkIds.contains(parkId) && folio.isFolioActive }
                mapParkNavItem(park, passesCount + gamingPassCount)
            }
        }
        return buildList {
            add(
                NavDrawerUiModel(
                    title = stringResolver.resolve(NAVDRAWER_SIXFLAGSHOME_LABEL),
                    icon = EXCLAMATION,
                    destination = AWAY_FROM_PARK,
                    subItems = emptyList(),
                ),
            )
            add(
                NavDrawerUiModel(
                    title = stringResolver.resolve(NAVDRAWER_MYPARKS_LABEL),
                    icon = TICKET,
                    destination = NONE,
                    subItems = buildList {
                        if (parkNavItems.isEmpty()) {
                            add(Empty(stringResolver.resolve(NAVDRAWER_NOPASSES_CAPTION)))
                            add(Action(stringResolver.resolve(NAVDRAWER_BUYPASSES_CAPTION)))
                        } else {
                            addAll(parkNavItems)
                            add(Action(stringResolver.resolve(NAVDRAWER_BUYMOREPASSES_CAPTION)))
                        }
                    },
                ),
            )
            add(
                NavDrawerUiModel(
                    title = stringResolver.resolve(NAVDRAWER_SEEALLPARKS_LABEL),
                    icon = LOCATION,
                    destination = SELECT_PARK,
                    subItems = emptyList(),
                ),
            )
        }
    }

    private fun mapParkNavItem(park: Park, passCount: Int): NavDrawerSubItem.Park {
        return NavDrawerSubItem.Park(
            parkId = park.id,
            parkName = park.name,
            captionText = stringResolver.resolve(
                id = if (passCount == 1) {
                    NAVDRAWER_PASSESCOUNT_SINGULAR
                } else {
                    NAVDRAWER_PASSESCOUNT_PLURAL
                },
                args = arrayOf(passCount.toString()),
            ),
        )
    }
}
